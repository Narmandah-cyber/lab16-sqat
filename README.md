# Лаб 16 — Эцсийн нэгтгэсэн даалгавар

F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026)

- **Нэр:** Г. Нармандах
- **Код:** B232270057
- **Репозитори:** https://github.com/Narmandah-cyber/lab16-sqat
- **Хэлбэр:** ганцаарчилсан ажил; review-г self-review-ээр хийсэн (ruleset-ийн Required approvals = 0).

Кино театрын тасалбарын үнийн логик (`TicketPricing`) — Javadoc нь спецификаци, хэрэгжүүлэлтэд нуугдсан алдаатай.

## Орчин (`results/versions.txt`)

```
$ java -version
openjdk version "17.0.20.1" 2026-08-18
OpenJDK Runtime Environment Homebrew (build 17.0.20.1+0)
$ mvn -version
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Java version: 17.0.20.1, vendor: Homebrew
OS name: "mac os x", version: "26.6.2", arch: "aarch64", family: "mac"
```

## Эхлэлийн байдал — 100% хамралт, гэхдээ алдаатай код

| Хэмжүүр | Утга | Файл |
|---|---|---|
| Тест | 8, бүгд ногоон | `results/mvn-verify-start.txt` |
| Мөрийн хамралт | 18/18 (LINE_MISSED = 0) | `results/jacoco-start.csv` |
| Mutation score | **31 мутант, 23 үхсэн (74%)** | `results/pit-start.txt` |

Хамралт 100% байхад 8 мутант амьд үлдсэн: `ConditionalsBoundaryMutator` 7-оос 5 нь (29%),
`MathMutator` 4-өөс 1 нь, `RemoveConditionalMutator_ORDER_IF/ELSE` тус бүр 1. Энэ нь starter-ийн
тестүүд кодыг ажиллуулж байгаа ч зааг (`<` ↔ `<=`) болон тооцооны утгыг шалгадаггүйг харуулсан.

## Хэсэг 1 — Тест дизайн

[`test-design.md`](test-design.md) — тест бичихээс **өмнө** тусдаа commit-оор (`56b6e8d`, PR #1-ийн эхний commit):
EP 11 анги (basePrice 6, finalPrice 5), BVA 7 зааг (-1/0, 5/6, 17/18, 64/65, 120/121, groupSize 0/1, 9/10),
21 тестийн төлөвлөгөө. Хүлээгдэх үр дүнг зөвхөн Javadoc-ийн спецификациас тооцсон.

## Хэсэг 2 — Хамгаалагдсан main

Ruleset `protect-main` (Active, target `main`, bypass хоосон): Require a pull request (approvals 0),
Require status checks → **`build`** + up to date, Block force pushes, Restrict deletions.
`results/direct-push-rejected.txt`:

```
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: - Changes must be made through a pull request.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
```

## Хэсэг 3 — PR #1: тестүүд алдааг илчилнэ

PR #1: https://github.com/Narmandah-cyber/lab16-sqat/pull/1 — commit-ийн дараалал:
`docs: test-design.md` → `test: T1–T21` (**улаан**, CI ❌) → `fix: алдаа #1` → `fix: алдаа #2` →
`fix: алдаа #3` (тус бүр зөвхөн `src/main`-ийн 1 мөр) → `test: … ногоон` (CI ✅). Merge commit-оор нэгтгэсэн
тул алдаа бүрийн засвар `main`-ийн түүхэнд тусдаа харагдана.

`results/mvn-test-red.txt`: `Tests run: 29, Failures: 6` — 6 унасан тест, **3 алдаа**:

| Алдаа № | Мөр/код | Спецификаци юу гэдэг | Тест яаж барив | Төрөл |
|---|---|---|---|---|
| 1 | `TicketPricing.java:36` `if (age <= 6) {` → `return 0;` | «0-5 нас (багачууд) — 0», «6-17 нас — 5000» | `basePriceAtBoundaries` [3] `basePrice(6)`: `expected: <5000> but was: <0>` | Зааг (off-by-one, 5/6) |
| 2 | `TicketPricing.java:42` `if (age > 65) {` → `return 4000;` | «65-120 нас (ахмад) — 4000» | `basePriceAtBoundaries` [7] `basePrice(65)`: `expected: <4000> but was: <10000>` | Зааг (`>` ↔ `>=`, 64/65) |
| 3 | `TicketPricing.java:55` `price = price + price / 20;` | «weekend үнэн бол суурь үнэ дээр 20% нэмэгдэл» | `finalPriceWeekend` [1] `(30, true, 1)`: `expected: <12000> but was: <10500>`; мөн [2] 10200/8925, [4] 5100/4462, [5] 4080/3570 | Тогтмол (`/20` = 5%, 20% биш) |

Алдаа №3 нэг мөр боловч weekend=true-ийн 4 тестийг унагаасан — унасан тестийн тоо (6) ≠ алдааны тоо (3).
`finalPrice(3, true, 10)` (суурь үнэ 0) ногоон үлдсэн, учир нь 0-ийн 5% ч, 20% ч 0.

Засварын дараа `results/mvn-verify-fixed.txt`: `Tests run: 29, Failures: 0`, `All coverage checks have been met`, `BUILD SUCCESS`.

**Self-review** (PR #1-ийн Files changed-д 3 inline сэтгэгдэл): `[Tests]` `finalPriceInvalidGroup` нь starter-ийн
`zeroGroupThrows`-тай давхардсан, сөрөг `groupSize` шалгаагүй; `[Tests]` weekend + 9 хүний кейс алга;
`[Readability]` 20, 85 «шидэт тоо». Эхний хоёрыг PR #2-т тест болгосон; гурав дахь нь — спецификацийн
хувийг кодонд шууд харуулах нь ойлгомжтой гэж үзэж хэвээр үлдээсэн.

## Хэсэг 4 — PR #2: mutation score

PR #2: https://github.com/Narmandah-cyber/lab16-sqat/pull/2

| Хэмжилт | Generated | Killed | Score | Файл |
|---|---|---|---|---|
| Starter (алдаатай код, 8 тест) | 31 | 23 | 74% | `results/pit-start.txt` |
| PR #1-ийн дараа (засварласан код, 29 тест) | 32 | 32 | **100%** | `results/pit-before.txt` |
| PR #2-ийн дараа (31 тест) | 32 | 32 | **100%** | `results/pit-after.txt` |

**Амьд мутант үлдээгүй шалтгаан.** Starter дээр амьд үлдсэн мутантуудын ихэнх нь `ConditionalsBoundaryMutator`
(`<=` → `<`, `>=` → `>`) байсан. PR #1-ийн BVA тестүүд заагийн **хоёр талыг** (5/6, 17/18, 64/65, 120/121,
9/10) яг утгаар шалгадаг тул ийм мутант бүр нэг талын тестийг улаан болгож үхдэг. `MathMutator`
(`*` ↔ `/`, `+` ↔ `-`)-ийг `finalPrice`-ийн яг тооцоолсон утгууд (12000, 10200, 5100, 4080) алсан —
starter-ийн `weekendCostsMore` зөвхөн «их эсэх»-ийг шалгадаг байсан тул ийм мутантын нэг нь амьд үлдэж байсан.
Засварласан кодонд мутант 31-ээс 32 болсон нь `price / 20`-ийн оронд `price * 20 / 100` (хоёр оператор)
болсноор `MathMutator`-ийн цэг 4-өөс 5 болсонтой холбоотой.

**Нэмсэн тестүүд.** Амьд мутант байхгүй тул score-ыг өсгөх боломжгүй байсан. Иймд self-review-ийн
2 олдворыг тест болгосон: `finalPriceInvalidGroup` (-1) ба `finalPriceWeekend` (30, true, 9) = 12000.
Эдгээр нь score-ыг өөрчлөөгүй ч сөрөг `groupSize` болон амралтын өдрийн хөнгөлөлтийн заагийг
регрессээс хамгаална.

## Дүгнэлт

Энэ лабораторийн ажлаар EP болон BVA техникийг ашиглан тестийн оролтын утгуудыг сонгож сурлаа. BVA
техникээр 6 болон 65 насны зааг дээрх хоёр алдааг илрүүлсэн. EP болон тусгай утгын тестээр амралтын
өдрийн нэмэгдэл, бүлгийн хөнгөлөлт, хүчингүй оролтуудыг шалгаж, нэмэгдлийн тооцоолол буруу байгааг
олсон. Эхний 8 тест бүгд амжилттай байсан ч насны ангиллын дундах утгуудыг шалгасан учраас зааг
дээрх алдааг илрүүлээгүй. Мөн амралтын өдрийн үнэ нэмэгдэж байгаа эсэхийг л шалгаснаас яг хэдэн
хувиар нэмэгдэж байгааг шалгаагүй. Кодын хамралт 100% байсан боловч mutation score 74% гарсан нь бүх
мөрийг ажиллуулах, алдааг илрүүлэх хоёр ялгаатай болохыг харуулсан. Зааг утгууд болон хүлээгдэх үр
дүнг тодорхой шалгасан тестүүд нэмснээр бүх мутантыг устгаж чадсан. Бодит ажил дээр эхлээд шаардлагыг
уншиж, тестийн төлөвлөгөө гаргаад, тест бичсэний дараа илэрсэн алдааг засах нь зөв гэж бодож байна.
Мөн кодын хамралтаас гадна mutation testing болон code review ашиглавал тестийн чанарыг илүү сайн
үнэлэх боломжтой.

## AI-ийн хэрэглээ

`test-design.md`, JUnit тестүүд, гурван алдааны засвар, self-review-ийн сэтгэгдлүүд болон дүгнэлтийг би
өөрөө бичсэн. Claude (Anthropic) нь Maven/git/GitHub-ийн командууд, `@ParameterizedTest`-ийн бүтцийн
жишээ, алдааг олох арга (улаан тест бүрийн оролтыг кодоор мөр мөрөөр мөшгөх)-ын тайлбар, засваруудыг
алдаа бүрээр тусдаа commit болгон хуваах команд, README-ийн хүснэгт ба PIT-ийн тайлбарын ноорогт
тусалсан; тест дизайны нэр томьёог Javadoc-той нийцүүлж засварласан. Үр дүнгийн тоо бүр `results/`-ийн
файлуудтай таарч байгааг шалгасан.
