package libraryManager.controller;

import libraryManager.entity.User;
import libraryManager.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller quản trị tài khoản người dùng ({@code /admin/users}).
 * <p>
 * Cung cấp các chức năng liệt kê, tạo tài khoản, phân quyền vai trò,
 * khóa/mở khóa trạng thái và xóa người dùng.
 */
@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    /**
     * Khởi tạo {@link AdminUserController}.
     *
     * @param userService     dịch vụ quản lý người dùng
     * @param passwordEncoder bộ mã hóa mật khẩu BCrypt
     */
    public AdminUserController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Hiển thị danh sách toàn bộ tài khoản người dùng trong hệ thống.
     *
     * @param model đối tượng truyền danh sách người dùng ra view
     * @return tên view {@code admin/users/list}
     */
    @GetMapping
    public String list(Model model) {
        List<User> users = userService.findAll();
        model.addAttribute("users", users);
        return "admin/users/list";
    }

    /**
     * Hiển thị form tạo mới tài khoản người dùng.
     *
     * @param model đối tượng truyền thực thể {@link User}, danh sách vai trò và trạng thái ra view
     * @return tên view {@code admin/users/form}
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("roles", User.Role.values());
        model.addAttribute("statuses", User.Status.values());
        return "admin/users/form";
    }

    /**
     * Lưu thông tin người dùng (tạo mới hoặc cập nhật).
     * <p>
     * Khi cập nhật người dùng đã tồn tại:
     * <ul>
     *   <li>Giữ nguyên mật khẩu cũ nếu trường mật khẩu trên form để trống.</li>
     *   <li>Giữ nguyên thời điểm khởi tạo {@code createdAt}.</li>
     * </ul>
     *
     * @param user đối tượng {@link User} bind từ form
     * @return chuyển hướng về {@code /admin/users}
     */
    @PostMapping
    public String create(@ModelAttribute User user) {
        if (user.getId() != null) {
            User existing = userService.findById(user.getId()).orElseThrow();
            existing.setUsername(user.getUsername());
            existing.setFullName(user.getFullName());
            existing.setEmail(user.getEmail());
            if (user.getRole() != null) {
                existing.setRole(user.getRole());
            }
            if (user.getStatus() != null) {
                existing.setStatus(user.getStatus());
            }
            if (user.getPassword() != null && !user.getPassword().isBlank()) {
                existing.setPassword(passwordEncoder.encode(user.getPassword()));
            }
            userService.save(existing);
        } else {
            if (user.getPassword() != null && !user.getPassword().isBlank()) {
                user.setPassword(passwordEncoder.encode(user.getPassword()));
            }
            if (user.getStatus() == null) {
                user.setStatus(User.Status.ACTIVE);
            }
            userService.save(user);
        }
        return "redirect:/admin/users";
    }

    /**
     * Hiển thị form chỉnh sửa người dùng theo ID.
     * <p>
     * Xóa trường {@code password} trước khi đổ ra form để không làm lộ chuỗi hash BCrypt.
     *
     * @param id    mã định danh người dùng
     * @param model đối tượng truyền thông tin người dùng, vai trò và trạng thái ra view
     * @return tên view {@code admin/users/form}
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        User u = userService.findById(id).orElseThrow();
        u.setPassword("");
        model.addAttribute("user", u);
        model.addAttribute("roles", User.Role.values());
        model.addAttribute("statuses", User.Status.values());
        return "admin/users/form";
    }

    /**
     * Xóa tài khoản người dùng theo ID.
     *
     * @param id mã định danh người dùng cần xóa
     * @return chuyển hướng về {@code /admin/users}
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        userService.deleteById(id);
        return "redirect:/admin/users";
    }
}
