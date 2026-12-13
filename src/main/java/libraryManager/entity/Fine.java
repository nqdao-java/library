package libraryManager.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Thực thể đại diện cho phiếu phạt trễ hạn ({@code Fine}).
 * <p>
 * Ánh xạ tới bảng {@code fines}. Phiếu phạt được tạo tự động khi độc giả trả sách
 * quá ngày hẹn trả ({@code dueDate}) trên {@link Loan}.
 */
@Entity
@Table(name = "fines")
public class Fine {

    /** Khóa chính tự tăng của phiếu phạt. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Phiếu mượn phát sinh khoản phạt này. */
    @ManyToOne
    @JoinColumn(name = "loan_id")
    private Loan loan;

    /** Tổng số tiền phạt phải thanh toán. */
    private BigDecimal amount;

    /** Trạng thái thanh toán ({@code true} = đã đóng, {@code false} = chưa đóng). */
    private boolean paid = false;

    /** Thời điểm khởi tạo phiếu phạt. */
    private LocalDateTime createdAt;

    /** Thời điểm xác nhận thanh toán tiền phạt. */
    private LocalDateTime paidAt;

    /** Số ngày quá hạn được ghi nhận. */
    private Integer overdueDays = 0;

    /** Tự động gán thời gian tạo trước khi lưu mới bản ghi vào CSDL. */
    @PrePersist
    public void prePersist() { createdAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Loan getLoan() { return loan; }
    public void setLoan(Loan loan) { this.loan = loan; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }
    public Integer getOverdueDays() { return overdueDays; }
    public void setOverdueDays(Integer overdueDays) { this.overdueDays = overdueDays; }
}
