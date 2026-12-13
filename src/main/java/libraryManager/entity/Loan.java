package libraryManager.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Thực thể đại diện cho giao dịch/phiếu mượn trả sách ({@code Loan}).
 * <p>
 * Ánh xạ tới bảng {@code loans}. Ghi nhận bản sao sách được mượn ({@link BookItem}),
 * người mượn, ngày mượn, hạn trả và ngày trả thực tế.
 */
@Entity
@Table(name = "loans")
public class Loan {

    /** Khóa chính tự tăng của phiếu mượn. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Bản sao vật lý được mượn trong giao dịch này. */
    @ManyToOne
    @JoinColumn(name = "book_item_id")
    private BookItem bookItem;

    /** Họ tên hoặc định danh người mượn sách. */
    private String borrowerName;

    /** Ngày lập phiếu mượn. */
    private LocalDate borrowDate;

    /** Ngày hẹn phải trả sách. */
    private LocalDate dueDate;

    /** Ngày trả sách thực tế ({@code null} nếu phiếu mượn đang mở). */
    private LocalDate returnDate;

    /**
     * Tính số ngày quá hạn của phiếu mượn dựa trên {@code dueDate} và {@code returnDate}
     * (hoặc ngày hiện tại nếu chưa trả sách).
     *
     * @return số ngày quá hạn (>= 0)
     */
    @Transient
    public long getOverdueDays() {
        if (dueDate == null) return 0;
        LocalDate end = returnDate != null ? returnDate : LocalDate.now();
        return Math.max(0, ChronoUnit.DAYS.between(dueDate, end));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BookItem getBookItem() { return bookItem; }
    public void setBookItem(BookItem bookItem) { this.bookItem = bookItem; }
    public String getBorrowerName() { return borrowerName; }
    public void setBorrowerName(String borrowerName) { this.borrowerName = borrowerName; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public void setBorrowDate(LocalDate borrowDate) { this.borrowDate = borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
}
