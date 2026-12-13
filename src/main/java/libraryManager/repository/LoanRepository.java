package libraryManager.repository;

import libraryManager.entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository JPA thao tác với bảng {@code loans} ({@link Loan}).
 */
public interface LoanRepository extends JpaRepository<Loan, Long> {

    /**
     * Lấy danh sách các phiếu mượn đang mở (chưa có ngày trả thực tế {@code returnDate}).
     *
     * @return danh sách phiếu mượn đang hoạt động
     */
    List<Loan> findByReturnDateIsNull();
}
