# Security auditor test repo

A small Java shop service with known, planted security problems. Use it to test a DevSecOps auditor.

> **Never deploy the `vulnerable` or `demo` branch.** The secrets are random fakes. They belong to no account.

| Branch | Contains | Correct gate result |
|---|---|---|
| `main` | Clean code | Green |
| `vulnerable` | Every planted problem | Red |
| `demo` | `main` plus Log4j 2.14.1 only | Red, then green after one upgrade PR |

`verify/expected.json` is the answer key. `TEST-CASES.md` lists the tests to run.

## Use it

1. Push all branches to a GitLab project. The runner must allow privileged Docker-in-Docker.
2. Each pipeline saves scanner output in `reports/`. The `verify` job compares it with the answer key.
3. Set the CI/CD variables `AUDITOR_URL` and `AUDITOR_TOKEN` to send reports to your program. Adjust the path in `send-to-auditor` to match your API.

## Check your own program

Export its findings as a JSON list and run:

```
node verify/check.mjs --profile vulnerable --findings my-findings.json
```

Each finding needs `type`, `score` (higher is worse) and the fields that apply:

```json
[
  { "type": "sca", "cve": "CVE-2021-44228", "package": "log4j-core", "version": "2.14.1", "score": 100, "kev": true, "reachable": true },
  { "type": "sast", "cwe": "CWE-89", "file": "src/main/java/com/example/shop/CustomerRepository.java", "line": 30, "score": 90 }
]
```

`type` is `sca`, `sast`, `secret`, `iac`, `container` or `licence`. IaC findings also need `rule`, for example `CKV_AWS_20`.

## Merging traps built into this repo

- Trivy reports `CVE-…`; Grype usually reports `GHSA-…`, with the CVE under `relatedVulnerabilities`.
- Trivy names a package `group:artifact`; Grype uses only `artifact`.
- The two SQL injections are in one file but are different problems. Do not merge them.
- The app's libraries appear again in both container scans (Trivy and Grype).
