package libraryManager.repository;

import libraryManager.entity.BookItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository JPA thao tác với bảng {@code book_items} ({@link BookItem}).
 */
public interface BookItemRepository extends JpaRepository<BookItem, Long> {

    /**
     * Tìm kiếm bản sao vật lý theo mã vạch (không phân biệt chữ hoa/thường).
     *
     * @param q chuỗi mã vạch cần tìm
     * @return danh sách bản sao khớp mã vạch
     */
    List<BookItem> findByBarcodeContainingIgnoreCase(String q);
}
