# Лаб 12 - B232270068 А.Баяржавхлан

## Туршилтын орчин

Java:
```
openjdk version "21.0.13.1" 2026-11-17
OpenJDK Runtime Environment (build 21.0.13.1+2-1-24.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 21.0.13.1+2-1-24.04.1-Ubuntu, mixed mode, sharing)
```

Maven:
```
Apache Maven 3.8.7
Maven home: /usr/share/maven
Java version: 21.0.13.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "6.8.0-151-generic", arch: "amd64", family: "unix"
```

## Хэсэг A: FSM (Mermaid)

```mermaid
stateDiagram-v2
    direction TB
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)

    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана, hasCoin=false (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)

    IDLE --> IDLE : refill(n) [n > 0] / gumballs += n (true)
    READY --> READY : refill(n) [n > 0] / gumballs += n (true)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n (true)
```

Нэмэлт: `refill(n) [n <= 0]` — аль ч төлөвт `false` буцааж, юу ч өөрчлөгдөхгүй.

## Хэсэг B: Шилжилтийн хүснэгт ба тестүүд

| №   | Эх төлөв | Event                 | Guard         | Очих төлөв  | Тестийн нэр                             |
| --- | -------- | --------------------- | ------------- | ----------- | --------------------------------------- |
| 0a  | \[*\]    | new GumballMachine(n) | n > 0         | IDLE        | `init_positive_goesToIdle`              |
| 0b  | \[*\]    | new GumballMachine(n) | n == 0        | SOLD_OUT    | `init_zero_goesToSoldOut`               |
| 1   | IDLE     | insertCoin            | -             | READY       | `idle_insertCoin_goesToReady`           |
| 2   | IDLE     | ejectCoin             | -             | IDLE        | `idle_ejectCoin_isIgnored`              |
| 3   | IDLE     | turnCrank             | -             | IDLE        | `idle_turnCrank_isIgnored`              |
| 4   | IDLE     | refill(n)             | n > 0         | IDLE        | `idle_refill_staysIdle`                 |
| 5   | READY    | insertCoin            | -             | READY       | `ready_insertCoin_isRejected`           |
| 6   | READY    | ejectCoin             | -             | IDLE        | `ready_ejectCoin_goesToIdle`            |
| 7   | READY    | turnCrank             | gumballs > 1  | IDLE        | `ready_turnCrank_manyLeft_goesToIdle`   |
| 8   | READY    | turnCrank             | gumballs == 1 | SOLD_OUT    | `ready_turnCrank_lastOne_goesToSoldOut` |
| 9   | READY    | refill(n)             | n > 0         | READY       | `ready_refill_staysReady`               |
| 10  | SOLD_OUT | insertCoin            | -             | SOLD_OUT    | `soldOut_insertCoin_isRejected`         |
| 11  | SOLD_OUT | ejectCoin             | -             | SOLD_OUT    | `soldOut_ejectCoin_isIgnored`           |
| 12  | SOLD_OUT | turnCrank             | -             | SOLD_OUT    | `soldOut_turnCrank_isIgnored`           |
| 13  | SOLD_OUT | refill(n)             | n > 0         | IDLE        | `soldOut_refill_goesToIdle`             |
| +   | аль ч    | refill(n)             | n <= 0        | өөрчлөлтгүй | `refill_nonPositive_isIgnored`          |

Үр дүн ([`results/mvn-test-B.txt`](results/mvn-test-B.txt)):

```
Tests run: 16, Failures: 1, Errors: 0, Skipped: 0
```

Улаан болсон тест: `ready_turnCrank_lastOne_goesToSoldOut` (№8) — `hasCoin` assert: `expected: <false> but was: <true>`.

## Хэсэг C: Мини bounded model checker

Checker: [`ExplorerTest.java`](src/test/java/mn/edu/must/sqat/ExplorerTest.java)

Гаралт ([`results/checker-bug.txt`](results/checker-bug.txt)):

```
=== Bounded model checker: гүн 0..5, эхний бохь [0, 1, 3] ===
Гүн 0: шалгасан 3, зөрчилтэй 0
Гүн 1: шалгасан 12, зөрчилтэй 0
Гүн 2: шалгасан 48, зөрчилтэй 1
Гүн 3: шалгасан 192, зөрчилтэй 7
Гүн 4: шалгасан 768, зөрчилтэй 35
Гүн 5: шалгасан 3072, зөрчилтэй 153
Нийт шалгасан дараалал: 4095
Зөрчилтэй дараалал: 196
Хамгийн богино сөрөг жишээ: эхний бохь=1, дараалал=[insertCoin, turnCrank], зөрчсөн инвариант=[I3] (төгсгөлийн төлөв: state=SOLD_OUT, gumballs=0, hasCoin=true)
```

```
Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
```

Хамгийн богино сөрөг жишээ: эхний бохь = 1, дараалал = `insertCoin → turnCrank`, зөрчсөн инвариант: **I3**.

## Хэсэг D: Засвар ба дахин баталгаажуулалт

### D1: Регресс тест (засварын өмнө)

Сөрөг жишээг `GumballMachineTest`-д энгийн JUnit тест болгосон: `regression_counterexample_n1_insertCoin_turnCrank` (эхний бохь = 1, `insertCoin → turnCrank`, дараа нь I1-I3-ийг шалгана).

Үр дүн ([`results/mvn-test-regression-red.txt`](results/mvn-test-regression-red.txt)) — УЛААН:

```
Tests run: 17, Failures: 2, Errors: 0, Skipped: 0
```

Унасан тестүүд: `regression_counterexample_n1_insertCoin_turnCrank` (I3) ба `ready_turnCrank_lastOne_goesToSoldOut` (№8, `hasCoin`).

### D2: Засвар

`turnCrank()`-ийн SOLD_OUT салбарт `hasCoin = false` мартагдсан байсан:

```diff
@@ -60,8 +60,8 @@ public class GumballMachine {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

Засварын дараах checker ([`results/checker-clean.txt`](results/checker-clean.txt)):

```
=== Bounded model checker: гүн 0..5, эхний бохь [0, 1, 3] ===
Гүн 0: шалгасан 3, зөрчилтэй 0
Гүн 1: шалгасан 12, зөрчилтэй 0
Гүн 2: шалгасан 48, зөрчилтэй 0
Гүн 3: шалгасан 192, зөрчилтэй 0
Гүн 4: шалгасан 768, зөрчилтэй 0
Гүн 5: шалгасан 3072, зөрчилтэй 0
Нийт шалгасан дараалал: 4095
Зөрчилтэй дараалал: 0
Зөрчил олдсонгүй (гүн 5 хүртэл)
```

Бүх тест, регресс орно ([`results/mvn-test-final.txt`](results/mvn-test-final.txt)) — НОГООН:

```
Tests run: 17, Failures: 0, Errors: 0, Skipped: 0 -- in mn.edu.must.sqat.GumballMachineTest
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- in mn.edu.must.sqat.ExplorerTest
Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
```

Регресс тест `regression_counterexample_n1_insertCoin_turnCrank`: улаан (D1) → ногоон (D2).
