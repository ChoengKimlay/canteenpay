# Lab-02 Task 3: SpotBugs findings on canteen-core

Pair: Choeng Kimlay (Student A), HAI Tongmeng (Student B).

Plugin: spotbugs-maven-plugin 4.9.8.5 (SpotBugs 4.9.8), effort Max, threshold Low. Command: `mvn verify -DskipTests` from `canteen-core`, JDK 25.0.2, Maven 3.10.0.

## Metrics (from target/site/spotbugs.html)

| Run | Lines analysed | High | Medium | Low | Total | Density |
|-----|----------------|------|--------|-----|-------|---------|
| Lab-01 code | 591 (31 classes) | 0 | 2 | 1 | 3 | 5.08 |
| Lab-02 build | 591 (31 classes) | 1 | 3 | 2 | 6 | 10.15 |

Density: warnings per thousand lines of non-commenting source statements. The Lab-01 run matches the expected output (3 warnings), so the Lab-01 fix left nothing behind. The Lab-02 build adds three warnings (#1, #2, #3); #4, #5 and #6 are the baseline.

## Findings, sorted: faults, then smells, then false alarms

| # | Bug pattern | Category | Confidence | Rank | Class:line | Verdict | Argument (failing input, or what the tool cannot know) |
|---|-------------|----------|------------|------|------------|---------|--------------------------------------------------------|
| 1 | NP_NULL_ON_SOME_PATH | CORRECTNESS | Medium | 8 | SubsidyPolicy:37 (null at 33, known null at 34) | fault | `meal` stays null when the basket holds no MEAL. Input: card CP-20270001-9 (scholarship student), basket `[ICED_COFFEE, NUM_ANSOM]`, 2027-03-15 12:30, subsidy not used: `subsidy(...)` throws `NullPointerException` instead of returning 0 (brief: "a basket of iced coffee and num ansom -> 0"), so `PurchaseService.purchase` fails for that student's lunch-time drink and snack. Task 5 test: `PurchaseServiceTest.basketWithoutMealGetsNoSubsidy`. |
| 2 | IS2_INCONSISTENT_SYNC | MT_CORRECTNESS | Low | 20 | Wallet:19 | fault | `balance()` reads `balance` without the lock that `credit`, `charge` and `transferTo` hold (8 of 9 accesses locked). Input: an interleaving, not a value: the app calls `credit(10_000)` on a 5,000 wallet while the kiosk calls `balance()`. Without a lock there is no happens-before edge (JLS 17.4), so the kiosk may keep reading 5,000 after the credit, and because `balance` is a non-volatile `long`, JLS 17.7 allows a torn read of half the old and half the new value, a balance that never existed and may lie outside [0, MAX_BALANCE]. The brief requires every wallet operation to be atomic. A test cannot refute this (see the challenge's 200 green runs); the argument is the memory model. |
| 3 | MS_SHOULD_BE_FINAL | MALICIOUS_CODE | High | 16 | RefundPolicy:16 | smell | `public static long LATE_FEE` is not final, so any code can write `RefundPolicy.LATE_FEE = 5_000` and change every refund in the JVM. True, but no class of `canteen-core` assigns it, so no input fails as the code is used today. It is the only public constant of the code base that is not final. Fix: `final`. |
| 4 | EI_EXPOSE_REP2 | MALICIOUS_CODE | Medium | 18 | Settlement$Report:17 | smell | Baseline. True of the record type: `new Report(list, ...)` keeps the caller's list. No failure in the code base: `settle()` passes `List.copyOf(lines)`. Fix: compact constructor with `List.copyOf` (left for the challenge). |
| 5 | EI_EXPOSE_REP | MALICIOUS_CODE | Medium | 18 | Settlement$Report:17 | smell | Baseline. `stalls()` returns the stored list; harmless once the list is immutable, and the only producer, `settle()`, stores an immutable `List.copyOf` (same fix as #4). |
| 6 | UWF_FIELD_NOT_INITIALIZED_IN_CONSTRUCTOR | STYLE | Low | 20 | Card:59 | false alarm | Baseline. `pin` is null after `issue()`, but `verifyPin` requires state ACTIVE (`require` at line 58), and only `activate()` and `unblock()` lead to ACTIVE, both of which set `pin` through `validPin`. The tool does not know the state protocol. |

Not reported, found in Task 5 (missed fault, lower-left cell): `PurchaseService:38` (Lab-02 build) ignores the `boolean` result of `wallet.charge(charged)`, so a purchase the balance does not cover gets a receipt. No detector fires, because SpotBugs only checks the return values of methods it knows must be checked (JDK methods on its list, or methods annotated `@CheckReturnValue`).

## Count

Faults: 2 (#1, #2). Smells: 3 (#3, #4, #5). False alarms: 1 (#6). Share of false alarms: 1 / 6 = 16.7 %.

## Low-confidence findings

- #2 IS2_INCONSISTENT_SYNC: the detector is unsure because the evidence is one unlocked access against eight locked ones (88 %), and an occasional unlocked read is sometimes deliberate (a racy read where a stale value is acceptable). It does not change the verdict: the brief requires every wallet operation to be atomic, and a stale or torn `long` breaks that, so this is a fault despite Low confidence and rank 20.
- #6 UWF_FIELD_NOT_INITIALIZED_IN_CONSTRUCTOR: the detector is unsure because `pin` is written in two methods and could be set before every read; it only sees that no constructor writes it. It does not change the verdict: the state protocol guarantees that `pin` is set before `verifyPin` dereferences it, so this is a false alarm.
