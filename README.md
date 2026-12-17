# Security auditor sample repo

A small Java shop service with known, planted security problems. Add it to a DevSecOps auditor to test scanning, ranking, licence checks, fixes and the release gate.

> **Never deploy this app.** The secrets are random fakes. They belong to no account.

Correct gate result: **red**.

| Type | Planted problem | Where |
|---|---|---|
| Dependency | Log4Shell (KEV-listed), Text4Shell, SnakeYAML, Commons IO (never called) | `pom.xml` |
| Code | Two SQL injections | `CustomerRepository.java` |
| Code | Command injection | `NetworkTools.java` |
| Code | Unsafe deserialisation, MD5 | `Tokens.java` |
| Secret | Fake AWS key | `application.properties` |
| Secret | Fake GitHub token, only in Git history | `config/legacy.properties` |
| Infrastructure | Public S3 bucket, SSH open to the internet | `infra/terraform/main.tf` |
| Infrastructure | Privileged container | `infra/k8s/deployment.yaml` |
| Container | Old base image, runs as root | `Dockerfile` |
| Licence | iText (AGPL), denied by `policy/licences.json` | `pom.xml` |

`verify/expected.json` is the answer key (use the `vulnerable` profile). `TEST-CASES.md` lists the tests to run.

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
