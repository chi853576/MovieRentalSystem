package model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CustomersTest {

    /**
     * Kiểm thử không hồi quy (non-regression test) cho phương thức statement().
     * Use case: John thuê 3 phim:
     *   - "Rogue One"     (NEW_RELEASE) trong 5 ngày  → 15.0
     *   - "Frozen"        (CHILDRENS)  trong 7 ngày  →  7.5
     *   - "Star Wars III" (REGULAR)    trong 4 ngày  →  5.0
     * Tổng: 27.5 | Điểm thưởng: 4
     */
    @Test
    public void testStatement() {
        // Arrange
        Movie rogueOne  = new Movie("Rogue One",    Movie.NEW_RELEASE);
        Movie frozen    = new Movie("Frozen",        Movie.CHILDRENS);
        Movie starWars  = new Movie("Star Wars III", Movie.REGULAR);

        Rental rental1  = new Rental(rogueOne, 5);
        Rental rental2  = new Rental(frozen,   7);
        Rental rental3  = new Rental(starWars, 4);

        Customers customer = new Customers("John");
        customer.addRental(rental1);
        customer.addRental(rental2);
        customer.addRental(rental3);

        // Giá trị mong đợi — được ghi nhận từ lần chạy đúng
        String expected =
            "Rental Record for John\n" +
            "\tRogue One\t15.0 \n" +
            "\tFrozen\t7.5 \n" +
            "\tStar Wars III\t5.0 \n" +
            "Amount owned is 27.5\n" +
            "You earned 4 frequent renter points";

        // Act
        String actual = customer.statement();

        // Assert
        assertEquals(expected, actual,
            "statement() phải trả về đúng hóa đơn với tổng tiền 27.5 và 4 điểm thưởng");
    }
}
