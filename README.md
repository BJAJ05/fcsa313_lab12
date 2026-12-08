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

OpenJDK 21 + Maven 3.8.7 орчинд ажиллуулахын тулд starter-ийн `pom.xml`-ийг зассан: `maven.compiler.release` 17 → 21, `maven-compiler-plugin` 3.13.0, `maven-resources-plugin` 3.3.1

`results/` доторх бүх гаралтыг ANSI escape sequence-гүй байлгахын тулд `ansi2txt`-ээр дамжуулж хадгалсан:
```bash
mvn clean test 2>&1 | ansi2txt | tee results/mvn-test-B.txt
mvn test -Dtest=ExplorerTest 2>&1 | ansi2txt | tee results/checker-bug.txt
```

## Хэсэг A: FSM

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

Нэмэлт: `refill(n) [n <= 0]` нь аль ч төлөвт `false` буцааж, юу ч өөрчлөгдөхгүй.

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

Улаан болсон тест: `ready_turnCrank_lastOne_goesToSoldOut` (№8) `hasCoin` assert: `expected: <false> but was: <true>`.

Эдгээр тест нь FSM-ийн 13 шилжилт, эхлэлийн 2 шилжилт болон `refill(n <= 0)` тус бүрийг дор хаяж нэг удаа ажиллуулж (шилжилтийн 100% хамралт), сонгосон бэлтгэлээс эхлэхэд очих төлөв, буцаах утга, үлдэгдэл, dispensed, hasCoin нь загвартай таарч байгааг баталж байна. Харин шилжилт бүрийг ганц бэлтгэлээс, бусад шилжилтээс тусад нь шалгадаг тул машин хүрч болох бүх төлөвт (шилжилтүүдийг дараалуулан хийсний дараах төлөвт) I1-I3 үргэлж биелнэ гэдгийг баталж чадахгүй. Жишээ нь SOLD_OUT-ийн тестүүд бүгд `new GumballMachine(0)`-оос эхэлдэг тул `turnCrank`-аар SOLD_OUT-д орсон машиныг огт шалгадаггүй, мөн тест алдааг барих эсэх нь бичсэн assert-аас бүрэн хамаарна.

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

8-р тест (`ready_turnCrank_lastOne_goesToSoldOut`) нь бэлтгэл (`new GumballMachine(1)`, `insertCoin`) ба event (`turnCrank`)-ээрээ яг энэ дарааллыг ажиллуулдаг бөгөөд `hasCoin` assert нь `expected: <false> but was: <true>` гэж унасан. Тухайн үед төлөв (SOLD_OUT), буцаах утга (true), үлдэгдэл (0), dispensed (1) бүгд зөв байсан тул зөвхөн төлөв, буцаах утга, үлдэгдэл/dispensed-ийг шалгадаг байсан бол тест ногоон гарч алдааг алгасах байсан. Checker-т ийм oracle-ийг тест бүрт гараар сонгох шаардлагагүй: I3 нь hasCoin-ийг бүх дараалал дээр автоматаар шалгаж, нэг алдаа 196 дараалалд нөлөөлж байгааг харуулсан (жишээ нь SOLD_OUT болсны дараа `refill(2)` хийхэд машин IDLE-д шилжсэн ч hasCoin=true хэвээр үлддэг).

## Хэсэг D: Засвар ба дахин баталгаажуулалт

### D1: Регресс тест (засварын өмнө)

Сөрөг жишээг `GumballMachineTest`-д энгийн JUnit тест болгосон: `regression_counterexample_n1_insertCoin_turnCrank` (эхний бохь = 1, `insertCoin → turnCrank`, дараа нь I1-I3-ийг шалгана).

Үр дүн ([`results/mvn-test-regression-red.txt`](results/mvn-test-regression-red.txt)) - УЛААН:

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

Бүх тест, регресс орно ([`results/mvn-test-final.txt`](results/mvn-test-final.txt)) - НОГООН:

```
Tests run: 17, Failures: 0, Errors: 0, Skipped: 0 -- in mn.edu.must.sqat.GumballMachineTest
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- in mn.edu.must.sqat.ExplorerTest
Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
```

Регресс тест `regression_counterexample_n1_insertCoin_turnCrank`: улаан (D1) → ногоон (D2).

"Гүн 5-д зөрчилгүй" гэдэг нь алдаагүй гэсэн баталгаа болохгүй, зөвхөн шалгасан хүрээн доторх баталгаа: 5-аас ихгүй урттай дараалал, эхний бохь {0, 1, 3}, `refill`-ийн ганц утга (2), зөвхөн I1-I3 шинж чанар; илүү урт дараалал шаарддаг эсвэл инвариантаар илэрхийлэгдээгүй алдаа (жишээ нь dispensed буруу тоологдох) илрэхгүй. Жишээ нь засварын дараа ч `new GumballMachine(1)` дээр `refill(Integer.MAX_VALUE)` гэсэн ганц алхам int халилтаар `gumballs = -2147483648` болгож I1-ийг зөрчдөг, гэвч checker зөвхөн `refill(2)`-ийг туршдаг тул үүнийг хардаггүй. Тиймээс "гүн 5 хүртэл зөрчилгүй" нь хүчтэй нотолгоо боловч бүрэн баталгаа биш.

## Дүгнэлт

Загвараас тест гаргах арга нь FSM-ийн шилжилт бүрийг шаардлагатай шууд холбосон, нэрээрээ аль шилжилт эвдэрснийг заадаг 16 жижиг тестийг өгсөн бөгөөд загварын гаралт (очих төлөв, буцаах утга, hasCoin) нь oracle болсон. Гэвч эдгээр тест шилжилтүүдийг бие даасан гэж үзэж, тус бүрийг ганц бэлтгэлээс шалгадаг тул алдааг барих эсэх нь бичсэн assert-аас шууд хамаарсан.
Инвариант шалгалт (bounded checker) нь тест бүрийн oracle-ийг I1-I3 гэсэн гурван ерөнхий шинж чанараар орлуулж, 4095 дарааллыг автоматаар тоочоод 196 зөрчлийг, тэр дундаа хамгийн богино сөрөг жишээг (эхний бохь 1, `insertCoin → turnCrank`) олсон. Энэ сөрөг жишээ шууд регресс тест болж, засварын дараа checker 0 зөрчил өгснөөр засварыг гүн 5 хүртэл баталгаажуулсан. Тест нь тодорхой зан төлөвийг ойлгомжтой баримтжуулж, алдаа гарвал хаана гэдгийг заадаг бол инвариант шалгалт нь урьдчилан бодоогүй дарааллуудыг системтэйгээр хайдаг тул хоёр арга бие биеэ нөхдөг.
TLA+ шиг багаж энэ лабын Хэсэг C-г "том" болгож, гараар бичсэн дарааллын тоочилтыг загварын хүрэх боломжтой бүх төлөвийг давхардалгүй бүрэн хайх, эхний бохь болон `refill(n)`-ийн утгыг ганц сонголт биш олонлогоор өгөх, гүнийг тогтмол 5-аар хязгаарлахгүй байх болгож өргөжүүлдэг. Мөн TLA+ нь safety инвариантаас гадна liveness (зоос хийсэн хэрэглэгч эцэстээ бохь эсвэл зоосоо авна) шинж чанар, зэрэгцээ болон nondeterministic үйлдлүүдийг шалгаж, кодоос өмнө дизайны шатанд загвар дээр алдааг олох боломж олгодог.
