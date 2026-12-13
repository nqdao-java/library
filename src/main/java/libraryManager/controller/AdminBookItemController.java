package libraryManager.controller;

import libraryManager.entity.BookItem;
import libraryManager.repository.BookRepository;
import libraryManager.service.BookItemService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Controller quản trị bản sao vật lý của sách ({@code /admin/book-items}).
 * <p>
 * Hỗ trợ tìm kiếm theo mã vạch, xem chi tiết, thêm mới, cập nhật vị trí/trạng thái và xóa bản sao.
 */
@Controller
@RequestMapping("/admin/book-items")
public class AdminBookItemController {

    private final BookItemService bookItemService;
    private final BookRepository bookRepository;

    /**
     * Khởi tạo {@link AdminBookItemController}.
     *
     * @param bookItemService dịch vụ quản lý bản sao vật lý
     * @param bookRepository  repository truy vấn danh sách đầu sách
     */
    public AdminBookItemController(BookItemService bookItemService, BookRepository bookRepository) {
        this.bookItemService = bookItemService;
        this.bookRepository = bookRepository;
    }

    /**
     * Hiển thị danh sách bản sao vật lý, hỗ trợ tìm kiếm theo mã vạch.
     *
     * @param q     chuỗi mã vạch tìm kiếm (tùy chọn)
     * @param model đối tượng truyền dữ liệu ra view
     * @return tên view {@code admin/book-items/list}
     */
    @GetMapping
    public String list(@RequestParam(name = "q", required = false) String q, Model model) {
        model.addAttribute("items", bookItemService.search(q));
        model.addAttribute("q", q);
        return "admin/book-items/list";
    }

    /**
     * Hiển thị form tạo mới bản sao vật lý.
     *
     * @param model đối tượng truyền dữ liệu ra view
     * @return tên view {@code admin/book-items/form}
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("item", new BookItem());
        model.addAttribute("books", bookRepository.findAll());
        model.addAttribute("statuses", BookItem.Status.values());
        model.addAttribute("action", "/admin/book-items");
        return "admin/book-items/form";
    }

    /**
     * Lưu thông tin bản sao vật lý (tạo mới hoặc cập nhật).
     *
     * @param item đối tượng {@link BookItem} bind từ form
     * @return chuyển hướng về {@code /admin/book-items}
     */
    @PostMapping
    public String create(@ModelAttribute BookItem item) {
        bookItemService.save(item);
        return "redirect:/admin/book-items";
    }

    /**
     * Hiển thị form chỉnh sửa thông tin bản sao vật lý theo ID.
     *
     * @param id    mã định danh bản sao
     * @param model đối tượng truyền dữ liệu ra view
     * @return tên view {@code admin/book-items/form}
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        BookItem item = bookItemService.findById(id).orElseThrow();
        model.addAttribute("item", item);
        model.addAttribute("books", bookRepository.findAll());
        model.addAttribute("statuses", BookItem.Status.values());
        model.addAttribute("action", "/admin/book-items");
        return "admin/book-items/form";
    }

    /**
     * Xóa bản sao vật lý theo ID.
     *
     * @param id mã định danh bản sao cần xóa
     * @return chuyển hướng về {@code /admin/book-items}
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        bookItemService.deleteById(id);
        return "redirect:/admin/book-items";
    }

    /**
     * Hiển thị thông tin chi tiết của một bản sao vật lý.
     *
     * @param id    mã định danh bản sao
     * @param model đối tượng truyền dữ liệu ra view
     * @return tên view {@code admin/book-items/detail}
     */
    @GetMapping("/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        BookItem item = bookItemService.findById(id).orElseThrow();
        model.addAttribute("item", item);
        return "admin/book-items/detail";
    }
}
