import model.Customers;
import model.Movie;
import model.Rental;

public class Main {
    public static void main(String[] args) {

        // 1. Tạo các bộ phim
        Movie rogueOne   = new Movie("Rogue One",   Movie.NEW_RELEASE);
        Movie frozen     = new Movie("Frozen",      Movie.CHILDRENS);
        Movie starWars   = new Movie("Star Wars III", Movie.REGULAR);

        // 2. Tạo các lượt thuê
        Rental rental1 = new Rental(rogueOne,  5); // NEW_RELEASE - 5 ngày
        Rental rental2 = new Rental(frozen,    7); // CHILDRENS   - 7 ngày
        Rental rental3 = new Rental(starWars,  4); // REGULAR     - 4 ngày

        // 3. Tạo khách hàng và thêm các lượt thuê
        Customers customer = new Customers("John");
        customer.addRental(rental1);
        customer.addRental(rental2);
        customer.addRental(rental3);

        // 4. In thông tin hóa đơn ra màn hình
        System.out.println(customer.statement());
    }
}
