// Compares results with the answer key in expected.json.
//   Scanner reports:  node verify/check.mjs --profile vulnerable --reports reports
//   Your program:     node verify/check.mjs --profile vulnerable --findings my-findings.json
import { existsSync, readFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { parseArgs } from 'node:util';

const here = dirname(fileURLToPath(import.meta.url));
const json = (path) => JSON.parse(readFileSync(path, 'utf8'));
const { values: args } = parseArgs({
  options: { profile: { type: 'string' }, reports: { type: 'string' }, findings: { type: 'string' } },
});
const expected = json(join(here, 'expected.json'))[args.profile];
if (!expected || !args.reports === !args.findings) {
  console.error('Usage: check.mjs --profile clean|demo|vulnerable|round2|round3|round4 (--reports DIR | --findings FILE)');
  process.exit(2);
}

let failures = 0;
const check = (ok, text) => {
  if (!ok) failures++;
  console.log(`${ok ? 'PASS' : 'FAIL'}  ${text}`);
};

const matches = (want, got) =>
  want.type === got.type &&
  (!want.cve || want.cve === got.cve) &&
  (!want.package || want.package === got.package?.split(/[:/]/).pop()) &&
  (!want.file || (got.file ?? '').replaceAll('\\', '/').split('/').pop() === want.file) &&
  (!want.rule || want.rule === got.rule) &&
  (!want.cwe || [got.cwe ?? []].flat().some((c) => new RegExp(`^${want.cwe}(\\D|$)`).test(c)));

// Same issue from two tools gives the same key. Different lines stay separate.
const key = (f) =>
  f.type === 'sca' ? `sca|${f.cve}|${f.package}|${f.version}`
  : f.type === 'container' ? `container|${f.cve}|${f.package}|${f.version}`
  : f.type === 'licence' ? `licence|${f.package}`
  : f.type === 'secret' ? `secret|${f.file}|${f.line}`
  : f.type === 'sast' ? `sast|${f.file}|${f.line}|${[f.cwe].flat()[0]}`
  : `${f.type}|${f.rule}|${f.file}|${f.line}`;

function readReports(dir) {
  const all = [];
  const read = (name, parse) => {
    const path = join(dir, name);
    if (!existsSync(path)) return check(false, `${name} exists`);
    try {
      const before = all.length;
      parse(json(path));
      check(true, `${name} is readable (${all.length - before} results)`);
    } catch (e) {
      check(false, `${name} is readable: ${e.message}`);
    }
  };
  const trivy = (report) => {
    for (const r of report.Results ?? []) {
      for (const v of r.Vulnerabilities ?? []) {
        // App libraries inside the image are the same findings as in the source scan.
        all.push({ type: r.Class === 'os-pkgs' ? 'container' : 'sca', cve: v.VulnerabilityID,
          package: v.PkgName.split(':').pop(), version: v.InstalledVersion, severity: v.Severity });
      }
      for (const s of r.Secrets ?? []) all.push({ type: 'secret', file: r.Target, line: s.StartLine });
    }
  };
  read('semgrep.json', (r) => r.results.forEach((x) => all.push({ type: 'sast', rule: x.check_id,
    file: x.path, line: x.start.line, cwe: x.extra.metadata?.cwe })));
  read('trivy-fs.json', trivy);
  read('trivy-image.json', trivy);
  const grype = (r) => r.matches.forEach((m) => all.push({
    type: ['deb', 'apk', 'rpm'].includes(m.artifact.type) ? 'container' : 'sca',
    // Grype reports GHSA ids. The CVE is in relatedVulnerabilities.
    cve: [m.vulnerability, ...(m.relatedVulnerabilities ?? [])].map((v) => v.id)
      .find((id) => id.startsWith('CVE-')) ?? m.vulnerability.id,
    package: m.artifact.name, version: m.artifact.version, severity: m.vulnerability.severity }));
  read('grype.json', grype);
  read('grype-image.json', grype);
  read('gitleaks.json', (r) => r.forEach((s) => all.push({ type: 'secret', file: s.File, line: s.StartLine })));
  read('checkov.json', (r) => [r].flat().forEach((part) => (part.results?.failed_checks ?? []).forEach((c) =>
    all.push({ type: 'iac', rule: c.check_id, file: c.file_path, line: c.file_line_range?.[0] }))));
  read('sbom.json', (r) => {
    if (r.bomFormat !== 'CycloneDX' || !r.components?.length) throw new Error('not a CycloneDX SBOM with components');
    const deny = new Set(json(join(here, '../policy/licences.json')).deny);
    for (const c of r.components) {
      const names = (c.licenses ?? []).map((l) => l.expression ?? l.license?.id ?? l.license?.name ?? '');
      if (names.some((n) => deny.has(n) || /affero/i.test(n))) all.push({ type: 'licence', package: c.name });
    }
  });
  return all;
}

const raw = args.reports ? readReports(args.reports) : json(args.findings);
const unique = [...new Map(raw.map((f) => [key(f), f])).values()];

for (const want of expected.findings) {
  const found = unique.filter((f) => matches(want, f)).length;
  // "absent" entries are false-positive controls: they must not be reported.
  if (want.absent) check(found === 0, `Not reported: ${want.name} (found ${found})`);
  else check(found >= (want.count ?? 1), `${want.name} (found ${found})`);
}

if (args.reports) {
  const percent = raw.length ? Math.round(((raw.length - unique.length) / raw.length) * 100) : 0;
  console.log(`INFO  ${raw.length} raw, ${unique.length} unique, ${percent}% duplicates`);
  if (expected.minDuplicateReductionPercent) {
    check(percent >= expected.minDuplicateReductionPercent, `Duplicates are at least ${expected.minDuplicateReductionPercent}%`);
  }
} else {
  check(unique.length === raw.length, `No duplicates left (${raw.length - unique.length} found)`);
  const ranked = [...raw].sort((a, b) => b.score - a.score);
  check(raw.every((f) => Number.isFinite(f.score)), 'Every finding has a numeric score');
  const top = ranked.slice(0, 10);
  for (const want of expected.findings.filter((w) => w.critical)) {
    check(top.filter((f) => matches(want, f)).length >= (want.count ?? 1), `Top 10 includes: ${want.name}`);
  }
  if (expected.findings.some((w) => w.kev)) check(ranked[0]?.kev === true, 'Top finding is KEV-listed');
  for (const want of expected.findings.filter((w) => 'reachable' in w)) {
    const got = raw.find((f) => matches(want, f));
    if (got && 'reachable' in got) check(got.reachable === want.reachable, `Reachable=${want.reachable}: ${want.name}`);
  }
}

if (args.profile === 'clean') {
  const blocking = unique.filter((f) => ['secret', 'licence'].includes(f.type) || f.kev ||
    (f.type === 'sca' && /critical/i.test(f.severity ?? '')));
  check(blocking.length === 0, `Nothing blocks the gate (${blocking.map(key).join(', ') || 'none'})`);
}

console.log(failures ? `\n${failures} check(s) failed` : '\nAll checks passed');
process.exit(failures ? 1 : 0);
