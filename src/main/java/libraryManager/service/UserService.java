package libraryManager.service;

import libraryManager.entity.User;
import libraryManager.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Lớp dịch vụ quản lý tài khoản người dùng ({@link User}).
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    /**
     * Khởi tạo {@link UserService} với {@link UserRepository}.
     *
     * @param userRepository repository thao tác bảng {@code users}
     */
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Tìm người dùng theo tên đăng nhập.
     *
     * @param username tên đăng nhập
     * @return {@link Optional} chứa {@link User} nếu tồn tại
     */
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Lấy danh sách toàn bộ tài khoản người dùng.
     *
     * @return danh sách {@link User}
     */
    public List<User> findAll() {
        return userRepository.findAll();
    }

    /**
     * Tìm người dùng theo ID.
     *
     * @param id mã định danh người dùng
     * @return {@link Optional} chứa {@link User} nếu tìm thấy
     */
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * Xóa người dùng theo ID.
     *
     * @param id mã định danh người dùng cần xóa
     */
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    /**
     * Kiểm tra tên đăng nhập đã tồn tại trong CSDL hay chưa.
     *
     * @param username tên đăng nhập cần kiểm tra
     * @return {@code true} nếu đã tồn tại, ngược lại {@code false}
     */
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * Tạo mới hoặc cập nhật thông tin người dùng.
     *
     * @param user đối tượng {@link User} cần lưu
     * @return người dùng đã được lưu trong CSDL
     */
    public User save(User user) {
        return userRepository.save(user);
    }
}
