# Lab-02: Frameworks and principles

Pair: Choeng Kimlay (Student A, GitHub: `ChoengKimlay`), HAI Tongmeng (Student B, GitHub: `TongmengHAI`).

## Files changed in this lab

| File | New or changed | What and why |
|------|----------------|--------------|
| `canteen-core/pom.xml` | changed | Added `spotbugs-maven-plugin` 4.9.8.5 (SpotBugs 4.9.8, effort `Max`, threshold `Low`, `failOnError` `false`) bound to `verify`; challenge: `spotbugs-annotations` 4.9.8 (`provided`) and `failOnError` `true` |
| `canteen-core/src/main/java/edu/itc/canteen/core/Wallet.java` | changed (Lab-02 build, then fixed) | Replaced with Lab-02 build in Task 3; restored `synchronized` on `balance()` in Task 5 (fixes finding #2, `IS2_INCONSISTENT_SYNC`) |
| `canteen-core/src/main/java/edu/itc/canteen/core/PurchaseService.java` | changed (Lab-02 build, then fixed) | Replaced with Lab-02 build in Task 3; restored `if (!wallet.charge(charged))` check throwing `INSUFFICIENT_BALANCE` in Task 5 (fixes missed fault at line 38) |
| `canteen-core/src/main/java/edu/itc/canteen/core/SubsidyPolicy.java` | changed (Lab-02 build, then fixed) | Replaced with Lab-02 build in Task 3; added `meal == null ? 0 : ...` guard in Task 5 (fixes finding #1, `NP_NULL_ON_SOME_PATH`) |
| `canteen-core/src/main/java/edu/itc/canteen/core/RefundPolicy.java` | changed (Lab-02 build, then fixed) | Replaced with Lab-02 build in Task 3; restored `final` on `LATE_FEE` in Task 5 (fixes finding #3, `MS_SHOULD_BE_FINAL`) |
| `canteen-core/src/main/java/edu/itc/canteen/core/Card.java` | changed (challenge) | `@SuppressFBWarnings` on `verifyPin` with a justification (false alarm #6) |
| `canteen-core/src/main/java/edu/itc/canteen/core/Settlement.java` | changed (challenge) | `Report` compact constructor stores `List.copyOf(stalls)` (smells #4, #5) |
| `canteen-core/src/test/java/edu/itc/canteen/core/WalletVisibilityTest.java` | new (challenge) | Kiosk, app and reader threads on one wallet, 200 repetitions |
| `canteen-core/src/test/java/edu/itc/canteen/core/WalletTest.java` | changed | Kept all 5 Lab-01 tests and added the 4 Task 5 boundary/invariant tests |
| `canteen-core/src/test/java/edu/itc/canteen/core/CardTest.java` | new | Added 4 tests verifying PIN lockout, counter reset, blocked-card rejection/unblock, and expiry without counting an attempt |
| `canteen-core/src/test/java/edu/itc/canteen/core/PurchaseServiceTest.java` | new | Added 4 tests verifying insufficient balance rejection, meal-less basket subsidy, empty/null basket rejection, and daily-limit check order |
| `lab02/vv-classification.md` | new | Task 1: validation vs. verification classification of 12 checks and 2 border cases |
| `lab02/testing-vs-analysis.md` | new | Task 2: testing vs. analysis decisions for 4 properties and Young & Taylor (1989) links |
| `lab02/spotbugs-findings.md` | new | Task 3: SpotBugs metrics and sorted findings (faults, smells, false alarms) on Lab-01 and Lab-02 builds |
| `lab02/principles.md` | new | Task 4: Pezzè & Young's six testing principles on six classes and Lab-02 build assessment |
| `lab02/analysis.md` | new | Task 5: before/after metrics, failing tests on Lab-02 build, what-found-what table, and testing-vs-analysis argument |
| `lab02/README.md` | new | Task 5: change inventory, Lab-01 reuse summary, change log, and pair attribution |

## Lab-01 code reused unchanged

- **15 of 21 production classes** in `canteen-core/src/main/java/edu/itc/canteen/core/`: `AcademicCalendar`, `CardNumber`, `CardState`, `CardType`, `Category`, `Channel`, `DailyLedger`, `DailyLimitPolicy`, `Item`, `Menu`, `PurchaseRejectedException`, `Receipt`, `RefundService`, `TopUpPolicy`, and `Transaction`. `Card` and `Settlement` were unchanged until the challenge.
- **4 Lab-01 test classes** (`ProjectSmokeTest`, `SettlementImpactTest`, `SubsidyPolicyTest`, `TopUpPolicyTest` — 22 tests) plus the **5 existing Lab-01 tests** in `WalletTest` (27 Lab-01 tests reused unchanged; total suite is 39 tests after Task 5 and 239 with the challenge's `WalletVisibilityTest`).

## Change log

| Lab | Date | Summary |
|-----|------|---------|
| `lab-02` | 2026-12-11 | SpotBugs added, 3 faults and 1 smell fixed, 12 tests added (`mvn verify`: 39 tests, 0 failures, 3 baseline SpotBugs warnings) |
| `lab-02` challenge | 2026-12-11 | `@CheckReturnValue` on `Wallet.charge`, justified suppression, defensive copy in `Settlement.Report`, `failOnError` `true`, `WalletVisibilityTest` (`mvn verify`: 239 tests, 0 failures, 0 SpotBugs warnings) |

## Who did what

| Task | Student | Commit(s) |
|------|---------|-----------|
| Task 1: V&V classification (`lab02/vv-classification.md`) | A: Choeng Kimlay | `64cf22e` |
| Task 2: Testing vs. analysis (`lab02/testing-vs-analysis.md`) | B: HAI Tongmeng | `6d2acc1` |
| Task 3: SpotBugs setup, Lab-02 build, findings (`pom.xml`, 4 core classes, `lab02/spotbugs-findings.md`) | A: Choeng Kimlay | `9d0efac` |
| Task 4: The six principles (`lab02/principles.md`) | B: HAI Tongmeng | `3b92c1b` |
| Task 5: Tests and fixes (`WalletTest`, `CardTest`, `PurchaseServiceTest`, 4 core fixes) | A: Choeng Kimlay | `99466df` |
| Task 5: Analysis and README (`lab02/analysis.md`, `lab02/README.md`) | B: HAI Tongmeng | `85c44ba` |
| Challenge: annotation, suppression, defensive copy, `failOnError`, `WalletVisibilityTest`, section of `lab02/analysis.md` and README rows | A: Choeng Kimlay | this commit |
