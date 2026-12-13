package libraryManager.service;

import libraryManager.entity.Fine;
import libraryManager.entity.Loan;
import libraryManager.repository.FineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Lớp dịch vụ xử lý nghiệp vụ tính, tạo và thanh toán phiếu phạt trễ hạn ({@link Fine}).
 */
@Service
public class FineService {

    private final FineRepository fineRepository;

    /**
     * Khởi tạo {@link FineService} với {@link FineRepository}.
     *
     * @param fineRepository repository thao tác bảng {@code fines}
     */
    public FineService(FineRepository fineRepository) {
        this.fineRepository = fineRepository;
    }

    /**
     * Lấy danh sách toàn bộ phiếu phạt (cả đã thanh toán và chưa thanh toán).
     *
     * @return danh sách tất cả {@link Fine}
     */
    public List<Fine> listAll() {
        return fineRepository.findAll();
    }

    /**
     * Lấy danh sách các phiếu phạt chưa thanh toán.
     *
     * @return danh sách {@link Fine} có {@code paid = false}
     */
    public List<Fine> openFines() {
        return fineRepository.findByPaidFalse();
    }

    /**
     * Tạo mới phiếu phạt từ thông tin phiếu mượn quá hạn.
     * <p>
     * Công thức tính: {@code amount = perDay * overdueDays}.
     *
     * @param loan        phiếu mượn liên quan
     * @param overdueDays số ngày quá hạn
     * @param perDay      đơn giá phạt mỗi ngày
     * @return bản ghi {@link Fine} đã lưu trong CSDL
     */
    @Transactional
    public Fine createFine(Loan loan, int overdueDays, BigDecimal perDay) {
        BigDecimal amount = perDay.multiply(BigDecimal.valueOf(overdueDays));
        Fine fine = new Fine();
        fine.setLoan(loan);
        fine.setOverdueDays(overdueDays);
        fine.setAmount(amount);
        fine.setPaid(false);
        return fineRepository.save(fine);
    }

    /**
     * Xác nhận thanh toán một phiếu phạt theo ID và ghi nhận thời gian thanh toán.
     *
     * @param id mã định danh phiếu phạt
     * @throws java.util.NoSuchElementException nếu không tìm thấy phiếu phạt
     */
    @Transactional
    public void payFine(Long id) {
        Fine fine = fineRepository.findById(id).orElseThrow();
        fine.setPaid(true);
        fine.setPaidAt(LocalDateTime.now());
        fineRepository.save(fine);
    }
}
