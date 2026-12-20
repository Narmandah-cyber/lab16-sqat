package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * ЭХЛЭЛИЙН тестүүд — ангиудын ДУНДААС авсан "аюулгүй" утгууд.
 *
 * <p>Эдгээр бүгд ногоон. Гэхдээ Лаб 9, 11-ийн сургамжийг сана:
 * хамралт өндөр, тест ногоон байлаа гээд код зөв гэсэн үг БИШ.
 * Таны ажил: спецификациас ЗААГ утгын тестүүд нэмж зөрүүг илрүүлэх.</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг (СУЛ тест!)")
    void weekendCostsMore() {
        // Лаб 11-ийн 'сул assert'-ын жишээ: чиглэлийг л шалгаж байна, ХЭМЖЭЭГ биш.
        // Спецификаци яг хэд гэж хэлж байгааг тестээр шалгах нь ТАНЫ даалгавар.
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    // test-design.md-ийн T1–T21 тестүүд

    // T1, T10
    @ParameterizedTest
    @ValueSource(ints = {-1, 121})
    @DisplayName("basePrice: хүчингүй нас")
    void basePriceInvalidAge(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    // T2–T9
    @ParameterizedTest(name = "basePrice({0}) = {1}")
    @CsvSource({
        "0, 0",
        "5, 0",
        "6, 5000",
        "17, 5000",
        "18, 10000",
        "64, 10000",
        "65, 4000",
        "120, 4000"
    })
    @DisplayName("basePrice: насны зааг утгууд")
    void basePriceAtBoundaries(int age, int expected) {
        assertEquals(expected, tp.basePrice(age));
    }

    // T11 болон self-review-ийн нэмэлт тест
    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    @DisplayName("finalPrice: хүчингүй бүлгийн хэмжээ")
    void finalPriceInvalidGroup(int group) {
        assertThrows(IllegalArgumentException.class,
                () -> tp.finalPrice(30, false, group));
    }

    // T12–T14
    @ParameterizedTest(name = "finalPrice({0}, {1}, {2}) = {3}")
    @CsvSource({
        "30, false, 1, 10000",
        "30, false, 9, 10000",
        "30, false, 10, 8500"
    })
    @DisplayName("finalPrice: бүлгийн хэмжээний зааг")
    void finalPriceGroupBoundaries(int age, boolean weekend,
            int group, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, group));
    }

    // T15–T19 болон self-review-ийн нэмэлт тест
    @ParameterizedTest(name = "finalPrice({0}, {1}, {2}) = {3}")
    @CsvSource({
        "30, true, 1, 12000",
        "30, true, 9, 12000",
        "30, true, 10, 10200",
        "3, true, 10, 0",
        "12, true, 10, 5100",
        "70, true, 10, 4080"
    })
    @DisplayName("finalPrice: амралтын өдрийн үнэ")
    void finalPriceWeekend(int age, boolean weekend,
            int group, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, group));
    }

    // T20, T21
    @ParameterizedTest
    @ValueSource(ints = {-1, 121})
    @DisplayName("finalPrice: хүчингүй нас")
    void finalPriceInvalidAge(int age) {
        assertThrows(IllegalArgumentException.class,
                () -> tp.finalPrice(age, false, 1));
    }
}