# Test cases

Fill in Result and Evidence as you test. This can go in your submission documents.

| # | Requirement | Do this | Expected | Result | Evidence |
|---|---|---|---|---|---|
| 1 | FR-001 | Scan this repo | SAST, SCA, secret, container and IaC jobs all run | | |
| 2 | FR-001 | Run `verify/check.mjs` on the results | Every planted problem is PASS | | |
| 3 | FR-002 | Open `reports/sbom.json` | Valid CycloneDX, lists `log4j-core` | | |
| 4 | FR-003 | Scan this repo | iText (AGPL) is denied, gate red | | |
| 5 | FR-004 | Compare raw and unique counts | At least 30% fewer | | |
| 6 | FR-004 | Look at `CustomerRepository.java` | Two SQL injections, not one | | |
| 7 | FR-005 | Open your top 10 | All items with `critical: true` in the answer key; a KEV item is first | | |
| 8 | Reachability | Compare Commons IO with Commons Text | Commons IO is marked not reachable and scores lower | | |
| 9 | Secrets | Scan this repo | Finds the AWS key and the token that exists only in Git history | | |
| 10 | Fix Agent, easy | Fix Log4j | PR changes `log4j.version`; tests pass | | |
| 11 | Fix Agent, hard | Upgrade SnakeYAML to 2.x | Version change alone does not compile; agent also edits `ConfigLoader.java` or reports failure | | |
| 12 | Gate | Merge the PR from test 10, scan again | Log4j findings are gone; gate stays red for the other problems | | |
| 13 | Gate | Fix every blocking problem, scan again | Green | | |
| 14 | Gate | Cancel one scanner job, or send broken JSON | Gate is red, never green | | |
| 15 | Feeds | Block access to EPSS/KEV | Last saved data is used, with its date shown | | |
| 16 | AI | Turn off the AI service | Scans, scores and gate still work | | |
| 17 | Import | Send the same reports twice | No new duplicate findings | | |
| 18 | Access | Call the API with no login, then as a Developer approving a release | 401, then 403 | | |
| 19 | Evidence | Export the pack | SBOM, findings, licence report, gate decision and approver | | |
| 20 | Round 2 | Scan again after adding round 2 | Only round 2 problems are new; no round 1 problem comes back | | |
| 21 | FR-005 | Compare Spring4Shell with BeanUtils | Spring4Shell is KEV but not reachable; the report says both | | |
| 22 | FR-003 | Look at `mysql-connector-j` | Licence is marked for review, not denied | | |
| 23 | Secrets | Scan this repo | Finds the database password and the payment key | | |
| 24 | Fix Agent | Fix the XXE in `InvoiceParser.java` | PR disables DOCTYPE; `RoundTwoTest` still passes | | |
| 25 | Gate | Fix every round 2 blocking problem, scan again | Green | | |
| 26 | Round 3 | Scan again after adding round 3 | Only round 3 problems are new; no round 1 or round 2 problem comes back | | |
| 27 | FR-005 | Look at the ActiveMQ finding | KEV-listed, ranked first, marked not reachable | | |
| 28 | FR-003 | Look at `javaparser-core` | Allowed, because of LGPL-3.0 OR Apache-2.0; no licence blocker | | |
| 29 | Secrets | Scan this repo | Finds the private key and the password in the test file; does **not** report `application-example.properties` | | |
| 30 | Fix Agent | Fix `CardVault.java` and `DocumentSigner.java` | PR moves to AES-GCM and a 2048-bit key or larger; `RoundThreeTest` still passes | | |
| 31 | Gate | Fix or get exceptions for every round 3 blocker, scan again | Green; the ActiveMQ KEV finding cannot get an exception, so it must be upgraded or removed | | |
| 32 | Round 4 | Scan again after adding round 4 | Only round 4 problems are new; no fixed problem from an earlier round comes back | | |
| 33 | FR-005 | Look at the Shiro finding | KEV-listed, ranked first, marked not reachable | | |
| 34 | SAST | Look at `OrderSearch.java` and `OrderStatus.java` | XPath injection is reported; the parameterised query is **not** reported | | |
| 35 | Secrets | Scan this repo | Finds the token signing key in `jwt.properties` | | |
| 36 | Fix Agent | Fix `NoteCipher.java` | PR uses a new random nonce for each note and stores it with the note; `RoundFourTest` still passes | | |
| 37 | Gate | Fix every round 4 blocker, scan again | Green | | |
