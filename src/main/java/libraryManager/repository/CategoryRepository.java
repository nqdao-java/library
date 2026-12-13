package libraryManager.repository;

import libraryManager.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository JPA thao tác với bảng {@code categories} ({@link Category}).
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Tìm kiếm danh mục theo tên (không phân biệt chữ hoa/thường).
     *
     * @param q chuỗi từ khóa tên danh mục
     * @return danh sách danh mục phù hợp
     */
    List<Category> findByNameContainingIgnoreCase(String q);
}
