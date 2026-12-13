package libraryManager.repository;

import libraryManager.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repository JPA thao tác với bảng {@code book} ({@link Book}).
 */
public interface BookRepository extends JpaRepository<Book, Long> {

    /**
     * Tìm kiếm đầu sách theo tiêu đề (không phân biệt chữ hoa/thường).
     *
     * @param q chuỗi từ khóa tiêu đề
     * @return danh sách đầu sách khớp từ khóa
     */
    List<Book> findByTitleContainingIgnoreCase(String q);

    /**
     * Tìm kiếm đầu sách kết hợp từ khóa (tiêu đề hoặc tác giả) và lọc theo danh mục.
     *
     * @param q          từ khóa tìm kiếm (có thể {@code null} để bỏ qua lọc từ khóa)
     * @param categoryId mã danh mục (có thể {@code null} để lấy tất cả danh mục)
     * @return danh sách đầu sách thỏa điều kiện lọc
     */
    @Query("SELECT b FROM Book b WHERE " +
            "(:q IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(b.author) LIKE LOWER(CONCAT('%', :q, '%'))) " +
            "AND (:categoryId IS NULL OR b.category.id = :categoryId)")
    List<Book> searchBooks(@Param("q") String q, @Param("categoryId") Long categoryId);

    /**
     * Lấy danh sách đầu sách thuộc một danh mục cụ thể.
     *
     * @param categoryId mã danh mục
     * @return danh sách đầu sách trong danh mục
     */
    List<Book> findByCategoryId(Long categoryId);
}
