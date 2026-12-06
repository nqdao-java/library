package libraryManager.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {
    /** Trang này không có dữ liệu thống kê; chuyển sang /admin/home (có số liệu). */
    @GetMapping("/admin/dashboard")
    public String dashboard() {
        return "redirect:/admin/home";
    }
}
