# Mô tả sự tương tác giữa các đối tượng

## Tổng quan

Trong quá trình thực thi, ba lớp đối tượng (`Customers`, `Rental`, `Movie`) tương tác với nhau để tạo ra hóa đơn thuê phim.

## Luồng tương tác chính

```
Main
 │
 ├──► tạo Movie (Rogue One, Frozen, Star Wars III)
 ├──► tạo Rental (gắn Movie + số ngày thuê)
 ├──► tạo Customers (John) → addRental × 3
 │
 └──► gọi customer.statement()
           │
           ├──► Customers tự hỏi từng Rental: "phim gì? mấy ngày?"
           │         Rental.getMovie()       → trả về Movie
           │         Rental.getDaysRented()  → trả về số ngày
           │
           ├──► Customers hỏi tiếp Movie: "mày loại gì?"
           │         Movie.getPriceCode()    → trả về loại phim
           │
           ├──► Customers tự tính tiền dựa trên loại phim (switch-case)
           │
           └──► Customers tự định dạng & trả về chuỗi kết quả
```

---

## Vấn đề:

Lớp `Customers` đang **gánh quá nhiều trách nhiệm** — điều này làm lộ ra sự thiếu hoàn chỉnh trong thiết kế:

| Trách nhiệm | Đang nằm ở | Nên nằm ở |
|---|---|---|
| Tính tiền theo loại phim | `Customers.statement()` | `Movie` |
| Cộng điểm thưởng | `Customers.statement()` | `Rental` |
| Định dạng chuỗi kết quả | `Customers.statement()` | Tách thành method riêng |

> `Movie` chỉ đóng vai trò **thụ động** — bị hỏi rồi trả dữ liệu, không tự xử lý logic gì.  
> `Rental` cũng chỉ làm cầu nối đơn giản, không chịu trách nhiệm tính toán nào.  
> Toàn bộ logic dồn vào `Customers` → vi phạm nguyên tắc **Single Responsibility**.

---

## Các cải tiến cần thiết

Để giải quyết các vấn đề trên và nâng cao chất lượng mã nguồn, hệ thống cần được tái cấu trúc (refactoring) dựa trên các tiêu chí sau:

### 1. Khả năng đọc hiểu (Readability)
- **Tách phương thức (Extract Method):** Phương thức `statement()` quá dài và làm quá nhiều việc. Cần tách các đoạn logic tính toán số tiền (amount) và điểm thưởng (frequent renter points) thành các phương thức nhỏ, có tên gọi rõ ràng, dễ hiểu (ví dụ: `getCharge()`, `getFrequentRenterPoints()`).
- **Đổi tên biến và lớp:** Lớp `Customers` nên đổi thành `Customer` (số ít) để phản ánh đúng nó đại diện cho một khách hàng.
- **Loại bỏ Magic Numbers:** Các con số như `1.5`, `2`, `3` trong câu lệnh `switch` cần được thay thế bằng các hằng số có tên mô tả mục đích của chúng. Cấu trúc lưu trữ dữ liệu tập hợp nên chuyển từ `Vector` sang `List` hoặc `ArrayList` theo chuẩn của Java hiện đại.

### 2. Khả năng bảo trì (Maintainability)
- **Di chuyển logic tính toán (Move Method):** Logic tính toán chi phí hiện tại được đặt ở `Customer`, dẫn đến việc sửa đổi một luật tính toán giá phim phải sửa trong lớp khách hàng. Cần di chuyển logic tính phí (`amount`) vào lớp `Rental` (hoặc sâu hơn là vào `Movie`), giúp cô lập sự thay đổi.
- **Giảm thiểu độ phức tạp:** Bằng cách di chuyển logic, `Customer.statement()` sẽ trở thành một nơi chỉ thực hiện lặp qua các mục thuê và gọi các phương thức tương ứng, giúp dễ dàng bảo trì và sửa lỗi hơn.

### 3. Khả năng tái sử dụng (Reusability)
- **Tách riêng việc tính toán và định dạng đầu ra:** Phương thức `statement()` hiện tại vừa thực hiện tính toán tiền/điểm, vừa xây dựng chuỗi văn bản đầu ra. Cần bóc tách quá trình định dạng output (thành chuỗi ASCII) ra khỏi quá trình tính toán. Nhờ đó, logic tính toán (như tính tổng thanh toán, tổng điểm) có thể được tái sử dụng nếu cần in hóa đơn dưới dạng HTML hay XML mà không cần viết lại mã tính tiền.

### 4. Khả năng mở rộng (Extensibility)
- **Thay thế lệnh điều kiện bằng Đa hình (Replace Conditional with Polymorphism):** Câu lệnh `switch-case` dựa trên loại phim (`priceCode`) gây khó khăn khi cần thêm một loại phim mới (ví dụ: phim 3D, phim kinh điển). Thay vì dùng `switch-case`, nên áp dụng **State** hoặc **Strategy Pattern** cho thuộc tính giá của lớp `Movie`. Khi có loại phim mới, chỉ cần tạo một lớp kế thừa tính chất/giá cả mới mà không phải sửa đổi cấu trúc mã cũ (Tuân thủ nguyên lý Đóng/Mở - Open/Closed Principle).
