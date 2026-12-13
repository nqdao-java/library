package libraryManager.entity;

import jakarta.persistence.*;

/**
 * Thực thể đại diện cho một bản sao vật lý ({@code BookItem}) của một đầu sách ({@link Book}).
 * <p>
 * Ánh xạ tới bảng {@code book_items}. Mỗi bản sao có mã vạch ({@code barcode}) riêng,
 * vị trí lưu trữ trên kệ ({@code location}) và trạng thái lưu thông độc lập.
 */
@Entity
@Table(name = "book_items")
public class BookItem {

    /** Khóa chính tự tăng của bản sao. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Mã vạch định danh dán trên từng cuốn sách vật lý. */
    private String barcode;

    /** Đầu sách gốc mà bản sao này thuộc về. */
    @ManyToOne
    @JoinColumn(name = "book_id")
    private Book book;

    /** Vị trí lưu trữ thực tế trong thư viện (ví dụ: Tầng 2 - Kệ A3). */
    private String location;

    /** Trạng thái hiện tại của bản sao (AVAILABLE, BORROWED, LOST). */
    @Enumerated(EnumType.STRING)
    private Status status = Status.AVAILABLE;

    /** Tập hợp trạng thái vòng đời của bản sao vật lý. */
    public enum Status { AVAILABLE, BORROWED, LOST }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
