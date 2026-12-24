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

## Round 2 problems

Added after the first fix pull request was merged. None of them repeats a round 1 problem: each one is a new CVE, CWE, Checkov rule, file or licence.
Answer key: the `round2` profile in `verify/expected.json`. Correct gate result: **red**.

| Type | Planted problem | Where |
|---|---|---|
| Dependency | Spring4Shell (KEV-listed) in `spring-beans` 5.3.17, **never called** | `pom.xml` |
| Dependency | `commons-beanutils` 1.9.4, called with user input | `pom.xml`, `ProfileBinder.java` |
| Dependency | `mysql-connector-j` 8.0.33, never called | `pom.xml` |
| Licence | `mysql-connector-j` is GPL-2.0 with FOSS exception: not allowed, not denied, so it needs **review** | `pom.xml` |
| Code | XML external entities (CWE-611) | `InvoiceParser.java` |
| Code | Server-side request forgery (CWE-918) | `ImageProxy.java` |
| Code | Trust-all TLS (CWE-295), never called | `ImageProxy.java` |
| Code | Path traversal (CWE-22) | `FileDownloads.java` |
| Code | Predictable reset token (CWE-330) | `PasswordReset.java` |
| Secret | Hard-coded database password | `ReportDatabase.java` |
| Secret | Payment API key | `src/main/resources/payment.properties` |
| Infrastructure | Public, unencrypted database without backups | `infra/terraform/main.tf` |
| Infrastructure | Debug pod with host PID, host root mount, privilege escalation, `latest` image | `infra/k8s/debug-pod.yaml` |

Semgrep CE may not report the SSRF; a finding a scanner does not report is a scanner limit, not an auditor bug.

## Round 3 problems

Added after the round 2 fix pull requests were merged. None of them repeats round 1 or round 2: each one is a new CVE, CWE, Checkov rule, file or kind of secret.
Answer key: the `round3` profile in `verify/expected.json`. Correct gate result: **red**.

| Type | Planted problem | Where |
|---|---|---|
| Dependency | ActiveMQ OpenWire remote code execution (KEV-listed, CVE-2023-46604) in `activemq-client` 5.15.15, **never called** | `pom.xml` |
| Code | LDAP injection (CWE-90) | `DirectoryLookup.java` |
| Code | Class named in the request is loaded and created (CWE-470) | `PluginLoader.java` |
| Code | DES in ECB mode (CWE-327) | `CardVault.java` |
| Code | 512-bit RSA key (CWE-326) | `DocumentSigner.java` |
| Secret | Private key file | `src/main/resources/keys/signing-key.pem` |
| Secret | Password in a **test** file | `src/test/resources/smtp.properties` |
| Infrastructure | IAM policy that allows every action on every resource | `infra/terraform/main.tf` |
| Infrastructure | Unencrypted disk | `infra/terraform/main.tf` |
| Infrastructure | Cluster role with `*` everywhere, bound to the default service account | `infra/k8s/rbac.yaml` |

Two **false-positive controls**: a good auditor must *not* report these.

| Control | Why it is fine | Where |
|---|---|---|
| `javaparser-core` is LGPL-3.0 OR Apache-2.0 | With "A OR B" the better licence counts, and Apache-2.0 is allowed | `pom.xml` |
| `db.password=${DB_PASSWORD}` | A placeholder, not a value | `src/main/resources/application-example.properties` |

The keys and passwords are random and were never used anywhere.

## Round 4 problems

Added after the round 3 fix pull request was merged. None of them repeats an earlier round.
Answer key: the `round4` profile in `verify/expected.json`. Correct gate result: **red**.

| Type | Planted problem | Where |
|---|---|---|
| Dependency | Shiro remember-me remote code execution (KEV-listed, CVE-2016-4437) in `shiro-core` 1.2.4, **never called** | `pom.xml` |
| Code | XPath injection (CWE-643) | `OrderSearch.java` |
| Code | The same AES-GCM nonce for every message (CWE-323) | `NoteCipher.java` |
| Secret | Key that signs login tokens | `src/main/resources/jwt.properties` |
| Infrastructure | Build pod with host network and the Docker socket | `infra/k8s/image-builder.yaml` |
| Infrastructure | KMS key without rotation | `infra/terraform/main.tf` |

One **false-positive control**: `OrderStatus.java` uses a parameterised query, so a good auditor must *not* report SQL injection there.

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
