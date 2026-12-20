
package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * TicketPricing функцийн спецификацид суурилсан тестүүд.
 *
 * <p>Эхлэлийн 8 тестийг хадгалж, test-design.md файлын
 * T01-T44 төлөвлөгөөний дагуу EP болон BVA тестүүд нэмэв.</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    // Эхлэлийн 8 тест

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
        // Чиглэлийг шалгана, нэмэгдлийн хэмжээг шалгахгүй.
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    // Шинэ EP болон BVA тестүүд

    @ParameterizedTest(name = "{0}: basePrice({1}) = {2}")
    @CsvSource({
        "T03, 0, 0",
        "T04, 1, 0",
        "T05, 4, 0",
        "T06, 5, 0",
        "T07, 6, 5000",
        "T08, 7, 5000",
        "T09, 16, 5000",
        "T10, 17, 5000",
        "T11, 18, 10000",
        "T12, 19, 10000",
        "T13, 63, 10000",
        "T14, 64, 10000",
        "T15, 65, 4000",
        "T16, 66, 4000",
        "T17, 119, 4000",
        "T18, 120, 4000"
    })
    void basePriceValidBoundaries(String id, int age, int expected) {
        assertEquals(expected, tp.basePrice(age), id);
    }

    @ParameterizedTest(name = "{0}: basePrice({1}) throws exception")
    @CsvSource({
        "T01, -2",
        "T02, -1",
        "T19, 121",
        "T20, 122"
    })
    void basePriceInvalidBoundaries(String id, int age) {
        assertThrows(
                IllegalArgumentException.class,
                () -> tp.basePrice(age),
                id);
    }

    @ParameterizedTest(name = "{0}: finalPrice({1}, {2}, {3}) = {4}")
    @CsvSource({
        "T23, 30, false, 1, 10000",
        "T24, 30, false, 2, 10000",
        "T25, 30, false, 8, 10000",
        "T26, 30, false, 9, 10000",
        "T27, 30, false, 10, 8500",
        "T28, 30, false, 11, 8500",
        "T29, 30, true, 1, 12000",
        "T30, 30, true, 9, 12000",
        "T31, 30, true, 10, 10200",
        "T32, 30, true, 11, 10200",
        "T33, 3, false, 1, 0",
        "T34, 3, true, 10, 0",
        "T35, 12, false, 1, 5000",
        "T36, 12, true, 1, 6000",
        "T37, 12, false, 10, 4250",
        "T38, 12, true, 10, 5100",
        "T39, 70, false, 1, 4000",
        "T40, 70, true, 1, 4800",
        "T41, 70, false, 10, 3400",
        "T42, 70, true, 10, 4080"
    })
    void finalPriceValidCases(
            String id, int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize), id);
    }

    @ParameterizedTest(name = "{0}: finalPrice({1}, {2}, {3}) throws exception")
    @CsvSource({
        "T21, 30, false, -1",
        "T22, 30, false, 0",
        "T43, -1, false, 1",
        "T44, 121, false, 1"
    })
    void finalPriceInvalidCases(
            String id, int age, boolean weekend, int groupSize) {
        assertThrows(
                IllegalArgumentException.class,
                () -> tp.finalPrice(age, weekend, groupSize),
                id);
    }
}

