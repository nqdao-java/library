package libraryManager.service;

import libraryManager.entity.BookItem;
import libraryManager.entity.Fine;
import libraryManager.entity.Loan;
import libraryManager.repository.BookItemRepository;
import libraryManager.repository.LoanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Kiểm thử đơn vị (Unit Test) cho lớp {@link LoanService}.
 * <p>
 * Kiểm tra các kịch bản mượn sách hợp lệ, mượn sách không khả dụng,
 * trả sách đúng hạn và trả sách trễ hạn phát sinh phiếu phạt.
 */
@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookItemRepository bookItemRepository;

    @Mock
    private FineService fineService;

    @Mock
    private SystemSettingService settingService;

    @InjectMocks
    private LoanService loanService;

    @Test
    void borrowBook_success_updatesStatusAndCreatesLoan() {
        BookItem item = new BookItem();
        item.setId(1L);
        item.setStatus(BookItem.Status.AVAILABLE);

        when(bookItemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(settingService.getDefaultBorrowDays()).thenReturn(14);
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        Loan loan = loanService.borrowBook(1L, "Nguyen Van A", 0);

        assertEquals(BookItem.Status.BORROWED, item.getStatus());
        assertEquals("Nguyen Van A", loan.getBorrowerName());
        assertEquals(LocalDate.now(), loan.getBorrowDate());
        assertEquals(LocalDate.now().plusDays(14), loan.getDueDate());
        verify(bookItemRepository).save(item);
        verify(loanRepository).save(any(Loan.class));
    }

    @Test
    void borrowBook_whenNotAvailable_throwsIllegalStateException() {
        BookItem item = new BookItem();
        item.setId(2L);
        item.setStatus(BookItem.Status.LOST);

        when(bookItemRepository.findById(2L)).thenReturn(Optional.of(item));

        assertThrows(IllegalStateException.class, () -> loanService.borrowBook(2L, "Test", 14));
        verify(loanRepository, never()).save(any());
    }

    @Test
    void returnBook_overdue_createsFine() {
        BookItem item = new BookItem();
        item.setId(3L);
        item.setStatus(BookItem.Status.BORROWED);

        Loan loan = new Loan();
        loan.setId(10L);
        loan.setBookItem(item);
        loan.setBorrowDate(LocalDate.now().minusDays(20));
        loan.setDueDate(LocalDate.now().minusDays(3));

        Fine createdFine = new Fine();
        createdFine.setAmount(BigDecimal.valueOf(15000));
        createdFine.setOverdueDays(3);

        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));
        when(settingService.getFinePerDay()).thenReturn(BigDecimal.valueOf(5000));
        when(fineService.createFine(loan, 3, BigDecimal.valueOf(5000))).thenReturn(createdFine);

        LoanService.ReturnResult result = loanService.returnBook(10L);

        assertEquals(BookItem.Status.AVAILABLE, item.getStatus());
        assertNotNull(result.loan().getReturnDate());
        assertNotNull(result.fine());
        assertEquals(BigDecimal.valueOf(15000), result.fine().getAmount());
        verify(fineService).createFine(loan, 3, BigDecimal.valueOf(5000));
    }

    @Test
    void returnBook_onTime_doesNotCreateFine() {
        BookItem item = new BookItem();
        item.setId(4L);
        item.setStatus(BookItem.Status.BORROWED);

        Loan loan = new Loan();
        loan.setId(11L);
        loan.setBookItem(item);
        loan.setBorrowDate(LocalDate.now().minusDays(5));
        loan.setDueDate(LocalDate.now().plusDays(9));

        when(loanRepository.findById(11L)).thenReturn(Optional.of(loan));

        LoanService.ReturnResult result = loanService.returnBook(11L);

        assertEquals(BookItem.Status.AVAILABLE, item.getStatus());
        assertNull(result.fine());
        verifyNoInteractions(fineService);
    }
}
