package libraryManager.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller phục vụ trang đăng nhập của hệ thống ({@code /auth/login}).
 */
@Controller
public class AuthController {

    /**
     * Hiển thị giao diện form đăng nhập.
     *
     * @return tên view {@code auth/login}
     */
    @GetMapping("/auth/login")
    public String login() {
        return "auth/login";
    }
}
