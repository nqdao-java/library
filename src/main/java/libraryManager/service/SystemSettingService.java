package libraryManager.service;
import libraryManager.entity.SystemSetting;
import libraryManager.repository.SystemSettingRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SystemSettingService {

    private final SystemSettingRepository repo;

    public static final String KEY_FINE_PER_DAY = "fine_per_day";
    public static final BigDecimal DEFAULT_FINE_PER_DAY = BigDecimal.valueOf(5000);

    public BigDecimal getFinePerDay() {
        SystemSetting s = findByKey(KEY_FINE_PER_DAY);
        if (s == null || s.getSettingValue() == null) return DEFAULT_FINE_PER_DAY;
        try {
            BigDecimal v = new BigDecimal(s.getSettingValue().trim());
            return v.signum() < 0 ? DEFAULT_FINE_PER_DAY : v;
        } catch (NumberFormatException e) {
            return DEFAULT_FINE_PER_DAY;
        }
    }

    public SystemSettingService(SystemSettingRepository repo) { this.repo = repo; }

    public List<SystemSetting> listAll() { return repo.findAll(); }

    public SystemSetting save(SystemSetting s) { return repo.save(s); }

    public void delete(Long id) { repo.deleteById(id); }

    public SystemSetting findByKey(String key) { return repo.findByKeyName(key).orElse(null); }
}
