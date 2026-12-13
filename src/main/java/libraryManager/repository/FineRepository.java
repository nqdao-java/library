package libraryManager.repository;

import libraryManager.entity.Fine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository JPA thao tác với bảng {@code fines} ({@link Fine}).
 */
public interface FineRepository extends JpaRepository<Fine, Long> {

    /**
     * Lấy danh sách tất cả các phiếu phạt chưa thanh toán ({@code paid = false}).
     *
     * @return danh sách phiếu phạt chưa thu
     */
    List<Fine> findByPaidFalse();
}
