package libraryManager.service;

import libraryManager.entity.Category;
import libraryManager.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Lớp dịch vụ xử lý nghiệp vụ quản lý danh mục sách ({@link Category}).
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    /**
     * Khởi tạo {@link CategoryService} với {@link CategoryRepository}.
     *
     * @param categoryRepository repository thao tác bảng {@code categories}
     */
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * Lấy danh sách toàn bộ danh mục sách.
     *
     * @return danh sách tất cả {@link Category}
     */
    public List<Category> listAll() {
        return categoryRepository.findAll();
    }

    /**
     * Tìm kiếm danh mục theo tên; trả về toàn bộ nếu từ khóa rỗng.
     *
     * @param q từ khóa tên danh mục
     * @return danh sách danh mục phù hợp
     */
    public List<Category> search(String q) {
        if (q == null || q.isBlank()) {
            return categoryRepository.findAll();
        }
        return categoryRepository.findByNameContainingIgnoreCase(q.trim());
    }

    /**
     * Tìm danh mục theo ID.
     *
     * @param id mã định danh danh mục
     * @return {@link Optional} chứa {@link Category} nếu tồn tại
     */
    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    /**
     * Tạo mới hoặc cập nhật danh mục sách.
     *
     * @param category đối tượng {@link Category} cần lưu
     * @return danh mục đã được lưu
     */
    public Category save(Category category) {
        return categoryRepository.save(category);
    }

    /**
     * Xóa danh mục sách theo ID.
     *
     * @param id mã định danh danh mục cần xóa
     */
    public void deleteById(Long id) {
        categoryRepository.deleteById(id);
    }
}
