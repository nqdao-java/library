package libraryManager.service;

import libraryManager.entity.BookItem;
import libraryManager.entity.Fine;
import libraryManager.entity.Loan;
import libraryManager.repository.BookItemRepository;
import libraryManager.repository.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Lớp dịch vụ xử lý nghiệp vụ vòng đời mượn và trả sách ({@link Loan}).
 * <p>
 * Đảm bảo tính toàn vẹn dữ liệu giữa bảng {@code loans}, {@code book_items} và {@code fines}
 * thông qua giao dịch cơ sở dữ liệu ({@link Transactional}).
 */
@Service
public class LoanService {

    /**
     * Đối tượng kết quả trả về khi hoàn tất thao tác trả sách, gồm phiếu mượn và khoản phạt (nếu có).
     *
     * @param loan phiếu mượn đã cập nhật ngày trả
     * @param fine phiếu phạt phát sinh do trễ hạn ({@code null} nếu trả đúng hạn)
     */
    public record ReturnResult(Loan loan, Fine fine) {}

    private final LoanRepository loanRepository;
    private final BookItemRepository bookItemRepository;
    private final FineService fineService;
    private final SystemSettingService settingService;

    /**
     * Khởi tạo {@link LoanService} với các repository và service phụ thuộc.
     *
     * @param loanRepository     repository thao tác bảng {@code loans}
     * @param bookItemRepository repository thao tác bảng {@code book_items}
     * @param fineService        dịch vụ xử lý tiền phạt
     * @param settingService     dịch vụ đọc cấu hình hệ thống
     */
    public LoanService(LoanRepository loanRepository,
                       BookItemRepository bookItemRepository,
                       FineService fineService,
                       SystemSettingService settingService) {
        this.loanRepository = loanRepository;
        this.bookItemRepository = bookItemRepository;
        this.fineService = fineService;
        this.settingService = settingService;
    }

    /**
     * Lấy danh sách các phiếu mượn đang mở (chưa trả sách).
     *
     * @return danh sách {@link Loan} có {@code returnDate == null}
     */
    public List<Loan> openLoans() {
        return loanRepository.findByReturnDateIsNull();
    }

    /**
     * Lập phiếu mượn mới cho một bản sao sách vật lý.
     * <p>
     * Quy trình trong transaction:
     * <ol>
     *   <li>Kiểm tra bản sao tồn tại và đang ở trạng thái {@code AVAILABLE}.</li>
     *   <li>Chuyển trạng thái bản sao sang {@code BORROWED}.</li>
     *   <li>Tạo bản ghi {@link Loan} với ngày mượn là hôm nay và hạn trả sau {@code borrowDays} ngày.</li>
     * </ol>
     *
     * @param bookItemId   mã định danh bản sao sách cần mượn
     * @param borrowerName tên hoặc mã định danh người mượn
     * @param days         số ngày cho mượn (nếu <= 0 sẽ lấy cấu hình mặc định của hệ thống)
     * @return phiếu mượn {@link Loan} vừa được lưu
     * @throws IllegalStateException nếu bản sao không ở trạng thái {@code AVAILABLE}
     */
    @Transactional
    public Loan borrowBook(Long bookItemId, String borrowerName, int days) {
        BookItem item = bookItemRepository.findById(bookItemId).orElseThrow();
        if (item.getStatus() != BookItem.Status.AVAILABLE) {
            throw new IllegalStateException("Book item is not available for borrowing (status: " + item.getStatus() + ")");
        }

        int borrowDays = days > 0 ? days : settingService.getDefaultBorrowDays();

        item.setStatus(BookItem.Status.BORROWED);
        bookItemRepository.save(item);

        Loan loan = new Loan();
        loan.setBookItem(item);
        loan.setBorrowerName(borrowerName);
        loan.setBorrowDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(borrowDays));
        return loanRepository.save(loan);
    }

    /**
     * Xử lý nghiệp vụ trả sách cho một phiếu mượn đang mở.
     * <p>
     * Nếu sách được trả trễ so với {@code dueDate}, hệ thống tự động tính số ngày quá hạn
     * và tạo phiếu phạt với đơn giá lấy từ {@link SystemSettingService#getFinePerDay()}.
     *
     * @param loanId mã định danh phiếu mượn cần trả
     * @return {@link ReturnResult} chứa phiếu mượn và phiếu phạt phát sinh (nếu có)
     */
    @Transactional
    public ReturnResult returnBook(Long loanId) {
        Loan loan = loanRepository.findById(loanId).orElseThrow();
        if (loan.getReturnDate() != null) {
            return new ReturnResult(loan, null);
        }

        // 1. Ghi nhận ngày trả thực tế và đưa bản sao sách về trạng thái sẵn sàng trên kệ
        loan.setReturnDate(LocalDate.now());
        BookItem item = loan.getBookItem();
        item.setStatus(BookItem.Status.AVAILABLE);
        bookItemRepository.save(item);
        loanRepository.save(loan);

        // 2. Kiểm tra trễ hạn và tạo khoản phạt tương ứng
        Fine fine = null;
        long overdue = loan.getOverdueDays();
        if (overdue > 0) {
            BigDecimal perDay = settingService.getFinePerDay();
            if (perDay.signum() > 0) {
                fine = fineService.createFine(loan, (int) overdue, perDay);
            }
        }
        return new ReturnResult(loan, fine);
    }
}
