package libraryManager.controller;

import libraryManager.entity.Category;
import libraryManager.service.BookService;
import libraryManager.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Controller phục vụ trang chủ công khai ({@code /}) và trang xem chi tiết sách ({@code /books/detail}).
 */
@Controller
public class HomeController {

    private final BookService bookService;
    private final CategoryService categoryService;

    /**
     * Khởi tạo {@link HomeController}.
     *
     * @param bookService     dịch vụ truy vấn sách
     * @param categoryService dịch vụ truy vấn danh mục
     */
    public HomeController(BookService bookService, CategoryService categoryService) {
        this.bookService = bookService;
        this.categoryService = categoryService;
    }

    /**
     * Hiển thị trang chủ danh mục sách, hỗ trợ tìm kiếm theo từ khóa và lọc theo danh mục.
     *
     * @param q          từ khóa tìm kiếm (tùy chọn)
     * @param categoryId mã danh mục cần lọc (tùy chọn)
     * @param model      đối tượng truyền dữ liệu ra view
     * @return tên view {@code books/list}
     */
    @GetMapping({"/", ""})
    public String listBooks(@RequestParam(name = "q", required = false) String q,
                            @RequestParam(name = "categoryId", required = false) Long categoryId,
                            Model model) {
        List<Category> categories = categoryService.listAll();
        model.addAttribute("categories", categories);
        model.addAttribute("books", bookService.search(q, categoryId));
        model.addAttribute("q", q);
        model.addAttribute("selectedCatId", categoryId);
        return "books/list";
    }

    /**
     * Hiển thị thông tin chi tiết của một đầu sách theo mã định danh.
     *
     * @param id    mã định danh đầu sách
     * @param model đối tượng truyền thông tin đầu sách ra view
     * @return tên view {@code books/detail}
     */
    @GetMapping("/books/detail")
    public String detail(@RequestParam(name = "id") Long id, Model model) {
        bookService.findById(id).ifPresent(book -> model.addAttribute("book", book));
        return "books/detail";
    }
}
