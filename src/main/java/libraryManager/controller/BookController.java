package libraryManager.controller;

import libraryManager.entity.Category;
import libraryManager.service.BookService;
import libraryManager.service.CategoryService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Controller phục vụ tra cứu danh mục sách công khai ({@code /books}).
 * <p>
 * Hỗ trợ tìm kiếm theo từ khóa (tiêu đề/tác giả) kết hợp lọc theo danh mục,
 * đồng thời phân tách giao diện hiển thị giữa quản trị viên và độc giả.
 */
@Controller
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;
    private final CategoryService categoryService;

    /**
     * Khởi tạo {@link BookController}.
     *
     * @param bookService     dịch vụ tra cứu sách
     * @param categoryService dịch vụ truy vấn danh mục
     */
    public BookController(BookService bookService, CategoryService categoryService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
    }

    /**
     * Hiển thị danh sách đầu sách kèm bộ lọc theo từ khóa và danh mục.
     *
     * @param q              từ khóa tiêu đề hoặc tác giả (tùy chọn)
     * @param categoryId     mã danh mục cần lọc (tùy chọn)
     * @param authentication thông tin phiên đăng nhập hiện tại
     * @param model          đối tượng truyền dữ liệu ra view
     * @return {@code admin/books/list} nếu là quản trị viên, ngược lại trả về {@code books/list}
     */
    @GetMapping
    public String list(@RequestParam(name = "q", required = false) String q,
                       @RequestParam(name = "categoryId", required = false) Long categoryId,
                       Authentication authentication,
                       Model model) {
        List<Category> categories = categoryService.listAll();
        model.addAttribute("categories", categories);
        model.addAttribute("books", bookService.search(q, categoryId));
        model.addAttribute("q", q);
        model.addAttribute("selectedCatId", categoryId);
        return isAdmin(authentication) ? "admin/books/list" : "books/list";
    }

    /**
     * Kiểm tra tài khoản hiện tại có quyền {@code ROLE_ADMIN} hay không.
     *
     * @param authentication đối tượng xác thực từ Spring Security
     * @return {@code true} nếu người dùng mang quyền {@code ROLE_ADMIN}
     */
    private boolean isAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
