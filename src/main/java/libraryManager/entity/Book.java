package libraryManager.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Thực thể đại diện cho một đầu sách (Book) trong danh mục thư viện.
 * <p>
 * Ánh xạ tới bảng {@code book} trong cơ sở dữ liệu MySQL.
 * Một đầu sách có thể sở hữu nhiều bản sao vật lý ({@link BookItem}) và thuộc về một danh mục ({@link Category}).
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Book {

    /** Khóa chính tự tăng của đầu sách. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Danh mục/thể loại chứa đầu sách này. */
    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    /** Mã tiêu chuẩn quốc tế ISBN của sách. */
    private String isbn;

    /** Tiêu đề (tên) của đầu sách. */
    private String title;

    /** Tên tác giả biên soạn sách. */
    private String author;

    /** Tên nhà xuất bản. */
    private String publisher;

    /** Năm xuất bản. */
    private Integer publishYear;

    /** Tóm tắt nội dung sách (tối đa 2000 ký tự). */
    @Column(length = 2000)
    private String summary;

    /** Trạng thái tổng quan của đầu sách (AVAILABLE / BORROWED). */
    @Enumerated(EnumType.STRING)
    private Status status = Status.AVAILABLE;

    /** Trạng thái khả dụng của đầu sách. */
    public enum Status {
        AVAILABLE, BORROWED
    }
}
