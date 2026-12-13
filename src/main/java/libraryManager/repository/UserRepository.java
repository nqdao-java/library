package libraryManager.repository;

import libraryManager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository JPA thao tác với bảng {@code users} ({@link User}).
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Tìm tài khoản người dùng theo tên đăng nhập.
     *
     * @param username tên đăng nhập cần tìm
     * @return {@link Optional} chứa {@link User} nếu tồn tại
     */
    Optional<User> findByUsername(String username);

    /**
     * Kiểm tra tên đăng nhập đã tồn tại trong hệ thống hay chưa.
     *
     * @param username tên đăng nhập cần kiểm tra
     * @return {@code true} nếu đã tồn tại, ngược lại {@code false}
     */
    boolean existsByUsername(String username);
}
