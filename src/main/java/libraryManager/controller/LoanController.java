package libraryManager.controller;

import libraryManager.repository.BookItemRepository;
import libraryManager.service.LoanService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Controller quản trị nghiệp vụ mượn và trả sách ({@code /admin/loans}).
 * <p>
 * Cung cấp các màn hình liệt kê phiếu mượn đang mở, form lập phiếu mượn mới và thao tác trả sách.
 */
@Controller
@RequestMapping("/admin/loans")
public class LoanController {

    private final LoanService loanService;
    private final BookItemRepository bookItemRepository;

    /**
     * Khởi tạo {@link LoanController}.
     *
     * @param loanService        dịch vụ xử lý nghiệp vụ mượn/trả
     * @param bookItemRepository repository truy vấn danh sách bản sao vật lý
     */
    public LoanController(LoanService loanService, BookItemRepository bookItemRepository) {
        this.loanService = loanService;
        this.bookItemRepository = bookItemRepository;
    }

    /**
     * Hiển thị danh sách các phiếu mượn đang mở (chưa trả sách).
     *
     * @param model đối tượng truyền danh sách phiếu mượn ra view
     * @return tên view {@code admin/loans}
     */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("loans", loanService.openLoans());
        return "admin/loans";
    }

    /**
     * Hiển thị form lập phiếu mượn sách với danh sách các bản sao vật lý.
     *
     * @param model đối tượng truyền danh sách bản sao ra view
     * @return tên view {@code admin/borrow}
     */
    @GetMapping("/borrow")
    public String borrowForm(Model model) {
        model.addAttribute("items", bookItemRepository.findAll());
        return "admin/borrow";
    }

    /**
     * Xử lý yêu cầu lập phiếu mượn cho bản sao sách theo số ngày mượn mặc định của hệ thống.
     *
     * @param bookId       mã định danh bản sao sách được mượn
     * @param borrowerName tên người mượn
     * @return chuyển hướng về {@code /admin/loans}
     */
    @PostMapping("/borrow")
    public String borrow(@RequestParam(name = "bookId") Long bookId,
                         @RequestParam(name = "borrowerName") String borrowerName) {
        loanService.borrowBook(bookId, borrowerName, 0);
        return "redirect:/admin/loans";
    }

    /**
     * Xử lý yêu cầu trả sách cho phiếu mượn theo ID (tự động tính phạt nếu quá hạn).
     *
     * @param id mã định danh phiếu mượn
     * @return chuyển hướng về {@code /admin/loans}
     */
    @PostMapping("/{id}")
    public String returnLoan(@PathVariable("id") Long id) {
        loanService.returnBook(id);
        return "redirect:/admin/loans";
    }
}
