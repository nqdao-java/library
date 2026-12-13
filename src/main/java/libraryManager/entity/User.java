package libraryManager.entity;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * Thực thể đại diện cho tài khoản người dùng trong hệ thống thư viện ({@code User}).
 * <p>
 * Ánh xạ tới bảng {@code users}, hỗ trợ 4 vai trò ({@link Role}) và kiểm soát
 * trạng thái hoạt động ({@link Status}) khi đăng nhập qua Spring Security.
 */
@Entity
@Table(name = "users")
public class User {

    /** Khóa chính tự tăng của người dùng. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tên đăng nhập duy nhất (mã sinh viên, giảng viên hoặc tên tài khoản quản trị). */
    @Column(nullable = false, unique = true)
    private String username;

    /** Mật khẩu đã được mã hóa bằng BCrypt. */
    @Column(nullable = false)
    private String password;

    /** Họ và tên đầy đủ của người dùng. */
    @Column(name = "full_name")
    private String fullName;

    /** Địa chỉ email duy nhất dùng để liên hệ. */
    @Column(unique = true)
    private String email;

    /** Vai trò phân quyền của người dùng trong hệ thống. */
    @Enumerated(EnumType.STRING)
    private Role role = Role.ADMIN;

    /** Trạng thái tài khoản ({@code ACTIVE} = hoạt động, {@code LOCKED} = bị khóa). */
    @Enumerated(EnumType.STRING)
    private Status status = Status.ACTIVE;

    /** Thời điểm khởi tạo tài khoản. */
    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    /** Các vai trò người dùng được hỗ trợ. */
    public enum Role { ADMIN, LIBRARIAN, STUDENT, LECTURER }

    /** Trạng thái hoạt động của tài khoản. */
    public enum Status { ACTIVE, LOCKED }

    public User() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
