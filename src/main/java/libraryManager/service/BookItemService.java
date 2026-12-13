package libraryManager.service;

import libraryManager.entity.BookItem;
import libraryManager.repository.BookItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Lớp dịch vụ xử lý nghiệp vụ quản lý bản sao vật lý của sách ({@link BookItem}).
 */
@Service
public class BookItemService {

    private final BookItemRepository repo;

    /**
     * Khởi tạo {@link BookItemService} với {@link BookItemRepository}.
     *
     * @param repo repository thao tác bảng {@code book_items}
     */
    public BookItemService(BookItemRepository repo) {
        this.repo = repo;
    }

    /**
     * Lấy danh sách toàn bộ bản sao sách.
     *
     * @return danh sách tất cả {@link BookItem}
     */
    public List<BookItem> listAll() {
        return repo.findAll();
    }

    /**
     * Tìm kiếm bản sao theo mã vạch; trả về toàn bộ nếu từ khóa rỗng.
     *
     * @param q chuỗi mã vạch cần tìm
     * @return danh sách bản sao phù hợp
     */
    public List<BookItem> search(String q) {
        if (q == null || q.isBlank()) {
            return repo.findAll();
        }
        return repo.findByBarcodeContainingIgnoreCase(q.trim());
    }

    /**
     * Tìm bản sao theo ID.
     *
     * @param id mã định danh bản sao
     * @return {@link Optional} chứa bản sao nếu tìm thấy
     */
    public Optional<BookItem> findById(Long id) {
        return repo.findById(id);
    }

    /**
     * Tạo mới hoặc cập nhật thông tin bản sao sách.
     *
     * @param item đối tượng {@link BookItem} cần lưu
     * @return bản sao đã được lưu trong CSDL
     */
    public BookItem save(BookItem item) {
        return repo.save(item);
    }

    /**
     * Xóa bản sao sách theo ID.
     *
     * @param id mã định danh bản sao cần xóa
     */
    public void deleteById(Long id) {
        repo.deleteById(id);
    }
}
