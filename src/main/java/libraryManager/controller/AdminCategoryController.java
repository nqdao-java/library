package libraryManager.controller;

import libraryManager.entity.Book;
import libraryManager.entity.Category;
import libraryManager.service.BookService;
import libraryManager.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller quản trị danh mục sách ({@code /admin/categories}).
 * <p>
 * Cung cấp các chức năng CRUD danh mục và xem danh sách đầu sách thuộc từng danh mục.
 */
@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    private final BookService bookService;
    private final CategoryService categoryService;

    /**
     * Khởi tạo {@link AdminCategoryController}.
     *
     * @param bookService     dịch vụ truy vấn sách theo danh mục
     * @param categoryService dịch vụ quản lý danh mục
     */
    public AdminCategoryController(BookService bookService, CategoryService categoryService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
    }

    /**
     * Hiển thị danh sách danh mục, hỗ trợ tìm kiếm theo tên.
     *
     * @param q     từ khóa tên danh mục (tùy chọn)
     * @param model đối tượng truyền dữ liệu ra view
     * @return tên view {@code admin/categories/list}
     */
    @GetMapping
    public String list(@RequestParam(name = "q", required = false) String q, Model model) {
        model.addAttribute("categories", categoryService.search(q));
        model.addAttribute("q", q);
        return "admin/categories/list";
    }

    /**
     * Hiển thị form tạo mới danh mục sách.
     *
     * @param model đối tượng truyền dữ liệu ra view
     * @return tên view {@code admin/categories/form}
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("category", new Category());
        model.addAttribute("action", "/admin/categories");
        return "admin/categories/form";
    }

    /**
     * Lưu danh mục sách (tạo mới hoặc cập nhật).
     *
     * @param category đối tượng {@link Category} bind từ form
     * @return chuyển hướng về {@code /admin/categories}
     */
    @PostMapping
    public String create(@ModelAttribute Category category) {
        categoryService.save(category);
        return "redirect:/admin/categories";
    }

    /**
     * Hiển thị form chỉnh sửa danh mục theo ID.
     *
     * @param id    mã định danh danh mục
     * @param model đối tượng truyền dữ liệu ra view
     * @return tên view {@code admin/categories/form}
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        Category category = categoryService.findById(id).orElseThrow();
        model.addAttribute("category", category);
        model.addAttribute("action", "/admin/categories");
        return "admin/categories/form";
    }

    /**
     * Hiển thị chi tiết danh mục cùng danh sách các đầu sách thuộc danh mục đó.
     *
     * @param id    mã định danh danh mục
     * @param model đối tượng truyền dữ liệu ra view
     * @return tên view {@code admin/categories/detail}
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        Category category = categoryService.findById(id).orElseThrow();
        List<Book> books = bookService.findByCategoryId(id);
        model.addAttribute("category", category);
        model.addAttribute("books", books);
        return "admin/categories/detail";
    }

    /**
     * Xóa danh mục theo ID.
     *
     * @param id mã định danh danh mục cần xóa
     * @return chuyển hướng về {@code /admin/categories}
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        categoryService.deleteById(id);
        return "redirect:/admin/categories";
    }
}
