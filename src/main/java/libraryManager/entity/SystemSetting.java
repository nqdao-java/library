package libraryManager.entity;

import jakarta.persistence.*;

/**
 * Thực thể lưu trữ cặp cấu hình tham số nghiệp vụ động của hệ thống ({@code SystemSetting}).
 * <p>
 * Ánh xạ tới bảng {@code system_settings}, cho phép quản trị viên tùy chỉnh
 * các quy tắc như mức phạt mỗi ngày ({@code fine_per_day}), giới hạn mượn ({@code MAX_BOOKS_STUDENT}), v.v.
 */
@Entity
@Table(name = "system_settings")
public class SystemSetting {

    /** Khóa chính tự tăng của bản ghi cấu hình. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Tên khóa cấu hình duy nhất (ví dụ: {@code fine_per_day}, {@code MAX_BOOKS_STUDENT}). */
    @Column(nullable = false, unique = true)
    private String keyName;

    /** Giá trị cấu hình tương ứng dưới dạng chuỗi. */
    @Column(name = "setting_value", nullable = false)
    private String settingValue;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getKeyName() { return keyName; }
    public void setKeyName(String keyName) { this.keyName = keyName; }
    public String getSettingValue() { return settingValue; }
    public void setSettingValue(String settingValue) { this.settingValue = settingValue; }
}
