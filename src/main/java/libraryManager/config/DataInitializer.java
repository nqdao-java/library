package libraryManager.config;

import libraryManager.entity.User;
import libraryManager.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Cấu hình khởi tạo dữ liệu mặc định khi ứng dụng khởi động.
 * <p>
 * Đảm bảo hệ thống luôn có sẵn ít nhất một tài khoản quản trị ({@code admin})
 * để đăng nhập lần đầu vào trang quản trị.
 */
@Configuration
@Slf4j
public class DataInitializer {

    /**
     * Tạo {@link CommandLineRunner} kiểm tra và khởi tạo tài khoản {@code admin} mặc định
     * nếu chưa tồn tại trong bảng {@code users}.
     *
     * @param userService     dịch vụ thao tác với người dùng
     * @param passwordEncoder bộ mã hóa mật khẩu BCrypt
     * @return bean {@link CommandLineRunner} thực thi sau khi Spring Context khởi tạo xong
     */
    @Bean
    public CommandLineRunner createAdmin(UserService userService, PasswordEncoder passwordEncoder) {
        return args -> {
            String adminUsername = "admin";
            if (!userService.existsByUsername(adminUsername)) {
                User admin = new User();
                admin.setUsername(adminUsername);
                admin.setFullName("Administrator");
                admin.setEmail("admin@example.local");
                admin.setRole(User.Role.ADMIN);
                admin.setStatus(User.Status.ACTIVE);
                admin.setPassword(passwordEncoder.encode("admin"));
                userService.save(admin);
                log.info("Đã khởi tạo tài khoản quản trị mặc định (username: {}).", adminUsername);
            }
        };
    }
}
