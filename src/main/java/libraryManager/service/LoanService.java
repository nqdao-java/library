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

@Service
public class LoanService {

    /** Kết quả trả sách: đơn mượn + khoản phạt (null nếu trả đúng hạn). */
    public record ReturnResult(Loan loan, Fine fine) {}

    private final LoanRepository loanRepository;
    private final BookItemRepository bookItemRepository;
    private final FineService fineService;
    private final SystemSettingService settingService;

    public LoanService(LoanRepository loanRepository, BookItemRepository bookItemRepository, FineService fineService, SystemSettingService settingService) {
        this.loanRepository = loanRepository;
        this.bookItemRepository = bookItemRepository;
        this.fineService = fineService;
        this.settingService = settingService;
    }

    public List<Loan> openLoans() {
        return loanRepository.findByReturnDateIsNull();
    }

    @Transactional
    public Loan borrowBook(Long bookItemId, String borrowerName, int days) {
        BookItem item = bookItemRepository.findById(bookItemId).orElseThrow();
        if (item.getStatus() != null && item.getStatus().name().equals("BORROWED")) {
            throw new IllegalStateException("Book item already borrowed");
        }
        item.setStatus(BookItem.Status.BORROWED);
        bookItemRepository.save(item);

        Loan loan = new Loan();
        loan.setBookItem(item);
        loan.setBorrowerName(borrowerName);
        loan.setBorrowDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(days));
        return loanRepository.save(loan);
    }
    /** Trả sách; nếu trễ hạn sẽ tự tạo khoản phạt = số ngày trễ x tiền phạt/ngày. */
    @Transactional
    public ReturnResult returnBook(Long loanId) {
        Loan loan = loanRepository.findById(loanId).orElseThrow();
        if (loan.getReturnDate() != null) return new ReturnResult(loan, null); // đã trả rồi

        // 1. Ghi nhận ngày trả, trả sách về kệ
        loan.setReturnDate(LocalDate.now());
        BookItem item = loan.getBookItem();
        item.setStatus(BookItem.Status.AVAILABLE);
        bookItemRepository.save(item);
        loanRepository.save(loan);

        // 2. Trễ hạn -> tạo khoản phạt
        Fine fine = null;
        long overdue = loan.getOverdueDays();          // = returnDate - dueDate (nếu > 0)
        if (overdue > 0) {
            BigDecimal perDay = settingService.getFinePerDay();
            if (perDay.signum() > 0) {
                fine = fineService.createFine(loan, (int) overdue, perDay);
            }
        }
        return new ReturnResult(loan, fine);
    }
}
