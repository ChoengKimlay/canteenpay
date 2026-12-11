# Lab-02 analysis: what testing revealed, what analysis revealed

Pair: Choeng Kimlay (Student A), HAI Tongmeng (Student B). Numbers from our runs on the Lab-02 build (`9d0efac` source + Task 5 tests), then after our fixes (`99466df`).

## Numbers

| Measure | Lab-02 build | After our fixes |
|---------|--------------|-----------------|
| SpotBugs warnings (High / Medium / Low / total) | 1 / 3 / 2 / 6 (density 10.15) | 0 / 2 / 1 / 3 (density 5.08; baseline only) |
| Tests run / failures / errors (`mvn test`) | 39 / 1 / 2 | 39 / 0 / 0 |

Failing tests on the Lab-02 build (name: first line of the message):
- `PurchaseServiceTest.insufficientBalanceIsRejectedAndNothingIsCharged`: `java.lang.AssertionError: Expecting code to raise a throwable.` (line 36 — reveals missed fault `PurchaseService.java:38`)
- `PurchaseServiceTest.basketWithoutMealGetsNoSubsidy`: `java.lang.NullPointerException: Cannot invoke "edu.itc.canteen.core.Item.price()" because "meal" is null` (`SubsidyPolicy.java:37` — Task 3 finding #1)
- `SubsidyPolicyTest.aBasketWithoutAMealGetsNothing` (Lab-01 suite): `java.lang.NullPointerException: Cannot invoke "edu.itc.canteen.core.Item.price()" because "meal" is null` (`SubsidyPolicy.java:37` — Task 3 finding #1)

Post-fix `mvn verify` summary (`99466df`):
```text
[INFO] Tests run: 39, Failures: 0, Errors: 0, Skipped: 0
[INFO] --- spotbugs:4.9.8.5:check (spotbugs-check) @ canteen-core ---
[INFO] BugInstance size is 3
[INFO] Error size is 0
[INFO] Total bugs: 3
[ERROR] Low: Card.pin not initialized in constructor and dereferenced in edu.itc.canteen.core.Card.verifyPin(String, LocalDate) [edu.itc.canteen.core.Card] At Card.java:[line 59] UWF_FIELD_NOT_INITIALIZED_IN_CONSTRUCTOR
[ERROR] Medium: edu.itc.canteen.core.Settlement$Report.stalls() may expose internal representation by returning Settlement$Report.stalls [edu.itc.canteen.core.Settlement$Report] At Settlement.java:[line 17] EI_EXPOSE_REP
[ERROR] Medium: new edu.itc.canteen.core.Settlement$Report(List, long, long, long, long, long, long, long) may expose internal representation by storing an externally mutable object into Settlement$Report.stalls [edu.itc.canteen.core.Settlement$Report] At Settlement.java:[line 17] EI_EXPOSE_REP2
[INFO] BUILD SUCCESS
```

## What found what

| Seeded fault or smell (class:line, one line) | Found by a test? (which) | Found by SpotBugs? (pattern) | Found by both / one / neither |
|----------------------------------------------|--------------------------|------------------------------|-------------------------------|
| `SubsidyPolicy.java:37`: `meal.price()` dereferenced when basket has no `MEAL` (fault) | Yes (`PurchaseServiceTest.basketWithoutMealGetsNoSubsidy`, `SubsidyPolicyTest.aBasketWithoutAMealGetsNothing`) | Yes (`NP_NULL_ON_SOME_PATH`, finding #1) | Both |
| `PurchaseService.java:38`: ignored `boolean` return value of `wallet.charge(charged)` (fault) | Yes (`PurchaseServiceTest.insufficientBalanceIsRejectedAndNothingIsCharged`) | No (no `@CheckReturnValue` contract) | One (test only) |
| `Wallet.java:19`: `balance()` unsynchronized while 8 of 9 accesses are locked (fault) | No (all 9 `WalletTest` tests pass) | Yes (`IS2_INCONSISTENT_SYNC`, finding #2) | One (SpotBugs only) |
| `RefundPolicy.java:16`: `public static long LATE_FEE` missing `final` (smell) | No (no caller mutates `LATE_FEE`) | Yes (`MS_SHOULD_BE_FINAL`, finding #3) | One (SpotBugs only) |
| `PurchaseService.java:33–41`: check-then-act race across `spentOn`/`charge`/`record` & missing replay idempotency (unseeded gap) | No (single-threaded tests only) | No (each call is individually locked; no cross-call atomicity rule) | Neither |

## Argument

Out of the four seeded issues in the Lab-02 build, only one (`SubsidyPolicy:37`) was caught by both techniques; tests alone caught `PurchaseService:38` (1 of 4), and SpotBugs alone caught `Wallet:19` and `RefundPolicy:16` (2 of 4). Neither technique subsumes the other, which confirms our Task 2 split: **domain rules and local state machines** (balance boundaries in `Wallet`, PIN lockout in `Card`, purchase rejection order in `PurchaseService`, subsidy/fee arithmetic) belong to **testing**, because no general static detector knows what "covers the charge" or "third wrong PIN" means; **structural and concurrency invariants** (lock discipline on `Wallet.balance`, immutability of `RefundPolicy.LATE_FEE`, null-path hygiene) belong to **static analysis**, because they hold across all interleavings and callers without depending on sampled inputs.

Each green result carries its own inaccuracy. Our 39 passing tests are **optimistically** inaccurate: they only execute sampled values and single-threaded schedules, so they stayed completely green despite `Wallet:19` breaking thread safety and `RefundPolicy:16` exposing mutable state, and they still leave untested balances, refund windows, and concurrent schedules uncovered. Conversely, our SpotBugs run with only the 3 baseline warnings is **pessimistically** inaccurate on known patterns—flagging `Card.pin` (#6) as a false alarm because it ignores the `ACTIVE` state protocol—yet still **incomplete** whenever a contract is undeclared, which is why it stayed silent on `PurchaseService:38`. To catch what neither found, we should (1) teach SpotBugs the missing contract via `@CheckReturnValue` on `Wallet.charge` and fail the build on new warnings, (2) restore mandatory pull-request review so cross-method contracts are checked by humans, (3) add missing policy tests (`RefundPolicyTest`, `SettlementTest`), and (4) use finite-state model checking / concurrency analysis for cross-method check-then-act atomicity in `PurchaseService` and terminal replay idempotency.
