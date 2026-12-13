package libraryManager.service;

import libraryManager.entity.SystemSetting;
import libraryManager.repository.SystemSettingRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Lớp dịch vụ quản lý tham số cấu hình nghiệp vụ động của hệ thống ({@link SystemSetting}).
 * <p>
 * Hỗ trợ đọc và chuyển đổi an toàn các cấu hình như mức tiền phạt mỗi ngày
 * và số ngày mượn mặc định, tự động sử dụng giá trị mặc định nếu chưa được cấu hình.
 */
@Service
public class SystemSettingService {

    private final SystemSettingRepository repo;

    /** Khóa cấu hình đơn giá tiền phạt mỗi ngày trễ hạn. */
    public static final String KEY_FINE_PER_DAY = "fine_per_day";

    /** Khóa cấu hình số ngày mượn mặc định. */
    public static final String KEY_DEFAULT_BORROW_DAYS = "default_borrow_days";

    /** Mức tiền phạt mặc định mỗi ngày trễ hạn (5.000 VNĐ). */
    public static final BigDecimal DEFAULT_FINE_PER_DAY = BigDecimal.valueOf(5000);

    /** Số ngày mượn mặc định nếu chưa cấu hình (14 ngày). */
    public static final int DEFAULT_BORROW_DAYS = 14;

    /**
     * Khởi tạo {@link SystemSettingService} với {@link SystemSettingRepository}.
     *
     * @param repo repository thao tác bảng {@code system_settings}
     */
    public SystemSettingService(SystemSettingRepository repo) {
        this.repo = repo;
    }

    /**
     * Đọc đơn giá tiền phạt mỗi ngày từ cấu hình; trả về {@link #DEFAULT_FINE_PER_DAY} nếu chưa thiết lập hoặc sai định dạng.
     *
     * @return mức tiền phạt trên mỗi ngày quá hạn (>= 0)
     */
    public BigDecimal getFinePerDay() {
        SystemSetting setting = findByKey(KEY_FINE_PER_DAY);
        if (setting == null || setting.getSettingValue() == null) {
            return DEFAULT_FINE_PER_DAY;
        }
        try {
            BigDecimal value = new BigDecimal(setting.getSettingValue().trim());
            return value.signum() < 0 ? DEFAULT_FINE_PER_DAY : value;
        } catch (NumberFormatException e) {
            return DEFAULT_FINE_PER_DAY;
        }
    }

    /**
     * Đọc số ngày mượn mặc định từ cấu hình; trả về {@link #DEFAULT_BORROW_DAYS} nếu chưa thiết lập hoặc không hợp lệ.
     *
     * @return số ngày cho mượn mặc định (> 0)
     */
    public int getDefaultBorrowDays() {
        SystemSetting setting = findByKey(KEY_DEFAULT_BORROW_DAYS);
        if (setting == null || setting.getSettingValue() == null) {
            return DEFAULT_BORROW_DAYS;
        }
        try {
            int days = Integer.parseInt(setting.getSettingValue().trim());
            return days > 0 ? days : DEFAULT_BORROW_DAYS;
        } catch (NumberFormatException e) {
            return DEFAULT_BORROW_DAYS;
        }
    }

    /**
     * Lấy danh sách toàn bộ cấu hình hệ thống.
     *
     * @return danh sách {@link SystemSetting}
     */
    public List<SystemSetting> listAll() {
        return repo.findAll();
    }

    /**
     * Tìm cấu hình theo ID.
     *
     * @param id mã định danh cấu hình
     * @return {@link Optional} chứa bản ghi cấu hình nếu tồn tại
     */
    public Optional<SystemSetting> findById(Long id) {
        return repo.findById(id);
    }

    /**
     * Tạo mới hoặc cập nhật một cấu hình hệ thống.
     *
     * @param setting đối tượng cấu hình cần lưu
     * @return cấu hình đã được lưu
     */
    public SystemSetting save(SystemSetting setting) {
        return repo.save(setting);
    }

    /**
     * Xóa cấu hình theo ID.
     *
     * @param id mã định danh cấu hình cần xóa
     */
    public void delete(Long id) {
        repo.deleteById(id);
    }

    /**
     * Tìm cấu hình theo tên khóa ({@code keyName}).
     *
     * @param key tên khóa cấu hình
     * @return đối tượng {@link SystemSetting} hoặc {@code null} nếu không tồn tại
     */
    public SystemSetting findByKey(String key) {
        return repo.findByKeyName(key).orElse(null);
    }
}
