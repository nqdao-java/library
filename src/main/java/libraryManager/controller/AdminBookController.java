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
 * Controller quản trị đầu sách ({@code /admin/books}).
 * <p>
 * Cung cấp các endpoint xem danh sách, tìm kiếm, xem chi tiết, thêm mới, chỉnh sửa và xóa đầu sách.
 */
@Controller
@RequestMapping("/admin/books")
public class AdminBookController {

    private final BookService bookService;
    private final CategoryService categoryService;

    /**
     * Khởi tạo {@link AdminBookController}.
     *
     * @param bookService     dịch vụ quản lý đầu sách
     * @param categoryService dịch vụ quản lý danh mục
     */
    public AdminBookController(BookService bookService, CategoryService categoryService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
    }

    /**
     * Hiển thị danh sách đầu sách trong trang quản trị, hỗ trợ tìm kiếm theo tiêu đề.
     *
     * @param q     từ khóa tìm kiếm (tùy chọn)
     * @param model đối tượng truyền dữ liệu ra view Thymeleaf
     * @return tên view {@code admin/books/list}
     */
    @GetMapping
    public String list(@RequestParam(name = "q", required = false) String q, Model model) {
        model.addAttribute("books", bookService.search(q));
        model.addAttribute("q", q);
        return "admin/books/list";
    }

    /**
     * Hiển thị form tạo mới đầu sách kèm danh sách danh mục.
     *
     * @param model đối tượng truyền dữ liệu ra view
     * @return tên view {@code admin/books/form}
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        List<Category> categories = categoryService.listAll();
        model.addAttribute("categories", categories);
        model.addAttribute("book", new Book());
        model.addAttribute("action", "/admin/books");
        return "admin/books/form";
    }

    /**
     * Lưu thông tin đầu sách (tạo mới hoặc cập nhật).
     *
     * @param book dữ liệu đầu sách bind từ form
     * @return chuyển hướng về trang danh sách {@code /admin/books}
     */
    @PostMapping
    public String create(@ModelAttribute Book book) {
        bookService.save(book);
        return "redirect:/admin/books";
    }

    /**
     * Hiển thị form chỉnh sửa thông tin đầu sách theo ID.
     *
     * @param id    mã định danh đầu sách
     * @param model đối tượng truyền dữ liệu ra view
     * @return tên view {@code admin/books/form}
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        Book book = bookService.findById(id).orElseThrow();
        model.addAttribute("categories", categoryService.listAll());
        model.addAttribute("book", book);
        model.addAttribute("action", "/admin/books");
        return "admin/books/form";
    }

    /**
     * Xóa đầu sách theo ID.
     *
     * @param id mã định danh đầu sách cần xóa
     * @return chuyển hướng về {@code /admin/books}
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        bookService.deleteById(id);
        return "redirect:/admin/books";
    }

    /**
     * Hiển thị trang chi tiết thông tin một đầu sách trong khu vực quản trị.
     *
     * @param id    mã định danh đầu sách
     * @param model đối tượng truyền dữ liệu ra view
     * @return tên view {@code admin/books/detail}
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        Book book = bookService.findById(id).orElseThrow();
        model.addAttribute("book", book);
        return "admin/books/detail";
    }
}
