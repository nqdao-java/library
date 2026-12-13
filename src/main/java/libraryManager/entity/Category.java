package libraryManager.entity;

import jakarta.persistence.*;

/**
 * Thực thể đại diện cho danh mục phân loại sách ({@code Category}).
 * <p>
 * Ánh xạ tới bảng {@code categories} trong cơ sở dữ liệu.
 */
@Entity
@Table(name = "categories")
public class Category {

    /** Khóa chính tự tăng của danh mục. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tên danh mục sách (ví dụ: Lập trình, Cơ sở dữ liệu). */
    private String name;

    /** Mô tả chi tiết về danh mục. */
    private String description;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
