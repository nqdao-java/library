package libraryManager.service;

import libraryManager.entity.SystemSetting;
import libraryManager.repository.SystemSettingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

/**
 * Kiểm thử đơn vị (Unit Test) cho {@link SystemSettingService}.
 */
@ExtendWith(MockitoExtension.class)
class SystemSettingServiceTest {

    @Mock
    private SystemSettingRepository repository;

    @InjectMocks
    private SystemSettingService service;

    @Test
    void getFinePerDay_returnsConfiguredValueWhenValid() {
        SystemSetting setting = new SystemSetting();
        setting.setKeyName(SystemSettingService.KEY_FINE_PER_DAY);
        setting.setSettingValue("2000");

        when(repository.findByKeyName(SystemSettingService.KEY_FINE_PER_DAY)).thenReturn(Optional.of(setting));

        assertEquals(BigDecimal.valueOf(2000), service.getFinePerDay());
    }

    @Test
    void getFinePerDay_returnsDefaultWhenInvalidOrMissing() {
        SystemSetting setting = new SystemSetting();
        setting.setKeyName(SystemSettingService.KEY_FINE_PER_DAY);
        setting.setSettingValue("invalid-number");

        when(repository.findByKeyName(SystemSettingService.KEY_FINE_PER_DAY)).thenReturn(Optional.of(setting));

        assertEquals(SystemSettingService.DEFAULT_FINE_PER_DAY, service.getFinePerDay());
    }

    @Test
    void getDefaultBorrowDays_returnsDefaultWhenMissing() {
        when(repository.findByKeyName(SystemSettingService.KEY_DEFAULT_BORROW_DAYS)).thenReturn(Optional.empty());

        assertEquals(SystemSettingService.DEFAULT_BORROW_DAYS, service.getDefaultBorrowDays());
    }
}
