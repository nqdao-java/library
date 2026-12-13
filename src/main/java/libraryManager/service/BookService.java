package libraryManager.service;

import libraryManager.entity.Book;
import libraryManager.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Lớp dịch vụ xử lý nghiệp vụ quản lý và tra cứu đầu sách ({@link Book}).
 */
@Service
public class BookService {

    private final BookRepository bookRepository;

    /**
     * Khởi tạo {@link BookService} với {@link BookRepository}.
     *
     * @param bookRepository repository thao tác bảng {@code book}
     */
    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    /**
     * Lấy danh sách toàn bộ đầu sách trong thư viện.
     *
     * @return danh sách tất cả {@link Book}
     */
    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    /**
     * Tìm kiếm đầu sách theo từ khóa tiêu đề; trả về tất cả nếu từ khóa trống.
     *
     * @param q từ khóa tiêu đề
     * @return danh sách đầu sách khớp từ khóa
     */
    public List<Book> search(String q) {
        if (q == null || q.isBlank()) {
            return findAll();
        }
        return bookRepository.findByTitleContainingIgnoreCase(q.trim());
    }

    /**
     * Tìm kiếm đầu sách kết hợp từ khóa (tiêu đề hoặc tác giả) và danh mục.
     * <p>
     * Chuẩn hóa chuỗi rỗng thành {@code null} trước khi truyền xuống câu truy vấn JPQL.
     *
     * @param q          từ khóa tìm kiếm (có thể {@code null} hoặc rỗng)
     * @param categoryId mã danh mục cần lọc (có thể {@code null})
     * @return danh sách đầu sách thỏa điều kiện
     */
    public List<Book> search(String q, Long categoryId) {
        String normalizedQuery = (q != null && !q.isBlank()) ? q.trim() : null;
        return bookRepository.searchBooks(normalizedQuery, categoryId);
    }

    /**
     * Tìm đầu sách theo ID.
     *
     * @param id mã định danh đầu sách
     * @return {@link Optional} chứa {@link Book} nếu tồn tại
     */
    public Optional<Book> findById(Long id) {
        return bookRepository.findById(id);
    }

    /**
     * Tạo mới hoặc cập nhật thông tin đầu sách.
     *
     * @param book đối tượng {@link Book} cần lưu
     * @return đầu sách đã được lưu
     */
    public Book save(Book book) {
        return bookRepository.save(book);
    }

    /**
     * Xóa đầu sách theo ID.
     *
     * @param id mã định danh đầu sách cần xóa
     */
    public void deleteById(Long id) {
        bookRepository.deleteById(id);
    }

    /**
     * Lấy danh sách đầu sách thuộc một danh mục cụ thể.
     *
     * @param categoryId mã danh mục
     * @return danh sách đầu sách thuộc danh mục (trả về danh sách rỗng nếu {@code categoryId} null)
     */
    public List<Book> findByCategoryId(Long categoryId) {
        if (categoryId == null) {
            return List.of();
        }
        return bookRepository.findByCategoryId(categoryId);
    }

    /**
     * Tìm đầu sách theo tiêu đề (không phân biệt chữ hoa/thường).
     *
     * @param title từ khóa tiêu đề
     * @return danh sách đầu sách khớp tiêu đề
     */
    public List<Book> findByTitleContainingIgnoreCase(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }
}
