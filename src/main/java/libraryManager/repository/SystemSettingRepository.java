package libraryManager.repository;

import libraryManager.entity.SystemSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository JPA thao tác với bảng {@code system_settings} ({@link SystemSetting}).
 */
public interface SystemSettingRepository extends JpaRepository<SystemSetting, Long> {

    /**
     * Tìm cấu hình theo tên khóa ({@code keyName}).
     *
     * @param keyName tên khóa cấu hình
     * @return {@link Optional} chứa bản ghi cấu hình nếu tồn tại
     */
    Optional<SystemSetting> findByKeyName(String keyName);
}
