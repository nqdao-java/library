package libraryManager.controller;

import libraryManager.service.FineService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller quản trị các khoản tiền phạt trễ hạn ({@code /admin/fines}).
 * <p>
 * Cho phép thủ thư/quản trị viên theo dõi danh sách phiếu phạt và xác nhận thu tiền phạt.
 */
@Controller
@RequestMapping("/admin/fines")
public class FineController {

    private final FineService fineService;

    /**
     * Khởi tạo {@link FineController}.
     *
     * @param fineService dịch vụ xử lý phiếu phạt
     */
    public FineController(FineService fineService) {
        this.fineService = fineService;
    }

    /**
     * Hiển thị danh sách toàn bộ phiếu phạt trong hệ thống.
     *
     * @param model đối tượng truyền danh sách phiếu phạt ra view
     * @return tên view {@code admin/fines}
     */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("fines", fineService.listAll());
        return "admin/fines";
    }

    /**
     * Đánh dấu một phiếu phạt đã được thanh toán.
     *
     * @param id mã định danh phiếu phạt
     * @return chuyển hướng về {@code /admin/fines}
     */
    @PostMapping("/{id}/pay")
    public String pay(@PathVariable("id") Long id) {
        fineService.payFine(id);
        return "redirect:/admin/fines";
    }
}
