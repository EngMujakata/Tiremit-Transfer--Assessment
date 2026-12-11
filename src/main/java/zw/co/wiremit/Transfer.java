package zw.co.wiremit;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// A transfer links one customer to one of that customer's recipients.
@Entity
@Table(name = "transfers")
public class Transfer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false)
    private Recipient recipient;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal fee;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransferStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected Transfer() { }

    public Transfer(Customer customer, Recipient recipient, BigDecimal amount,
                    BigDecimal fee, BigDecimal totalAmount) {
        this.customer = customer;
        this.recipient = recipient;
        this.amount = amount;
        this.fee = fee;
        this.totalAmount = totalAmount;
        this.status = TransferStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Customer getCustomer() { return customer; }
    public Recipient getRecipient() { return recipient; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getFee() { return fee; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public TransferStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Cancellation is only allowed by the service when status is PENDING.
    public void cancel() { this.status = TransferStatus.CANCELLED; }
}
