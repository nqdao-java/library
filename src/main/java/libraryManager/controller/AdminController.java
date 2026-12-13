package libraryManager.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller điều hướng đường dẫn {@code /admin/dashboard} sang trang tổng quan có số liệu {@code /admin/home}.
 */
@Controller
public class AdminController {

    /**
     * Chuyển hướng yêu cầu từ {@code /admin/dashboard} về {@code /admin/home}.
     *
     * @return chuỗi redirect tới {@code /admin/home}
     */
    @GetMapping("/admin/dashboard")
    public String dashboard() {
        return "redirect:/admin/home";
    }
}
