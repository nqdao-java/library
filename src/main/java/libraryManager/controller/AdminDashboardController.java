package libraryManager.controller;

import libraryManager.repository.BookItemRepository;
import libraryManager.repository.BookRepository;
import libraryManager.repository.FineRepository;
import libraryManager.repository.LoanRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller hiển thị trang tổng quan quản trị ({@code /admin/home}).
 * <p>
 * Tổng hợp các số liệu thống kê nhanh gồm tổng số đầu sách, tổng số bản sao,
 * số phiếu mượn đang mở và số phiếu phạt chưa thu.
 */
@Controller
public class AdminDashboardController {

    private final BookRepository bookRepo;
    private final BookItemRepository itemRepo;
    private final LoanRepository loanRepo;
    private final FineRepository fineRepo;

    /**
     * Khởi tạo {@link AdminDashboardController} với các repository thống kê.
     *
     * @param bookRepo repository đầu sách
     * @param itemRepo repository bản sao vật lý
     * @param loanRepo repository phiếu mượn
     * @param fineRepo repository phiếu phạt
     */
    public AdminDashboardController(BookRepository bookRepo,
                                    BookItemRepository itemRepo,
                                    LoanRepository loanRepo,
                                    FineRepository fineRepo) {
        this.bookRepo = bookRepo;
        this.itemRepo = itemRepo;
        this.loanRepo = loanRepo;
        this.fineRepo = fineRepo;
    }

    /**
     * Truy vấn các chỉ số tổng quan thư viện và render trang {@code admin/dashboard}.
     *
     * @param model đối tượng truyền số liệu thống kê ra view
     * @return tên view {@code admin/dashboard}
     */
    @GetMapping("/admin/home")
    public String dashboard(Model model) {
        model.addAttribute("bookCount", bookRepo.count());
        model.addAttribute("itemCount", itemRepo.count());
        model.addAttribute("activeLoans", loanRepo.findByReturnDateIsNull().size());
        model.addAttribute("openFines", fineRepo.findByPaidFalse().size());
        return "admin/dashboard";
    }
}
