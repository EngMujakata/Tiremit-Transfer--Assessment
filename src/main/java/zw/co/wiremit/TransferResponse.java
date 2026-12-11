package zw.co.wiremit;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// This response exposes only the fields the API client needs.
public record TransferResponse(
        Long id, Long customerId, String customerName,
        Long recipientId, String recipientName,
        BigDecimal amount, BigDecimal fee, BigDecimal totalAmount,
        TransferStatus status, LocalDateTime createdAt
) {
    public static TransferResponse from(Transfer transfer) {
        return new TransferResponse(
                transfer.getId(),
                transfer.getCustomer().getId(),
                transfer.getCustomer().getFullName(),
                transfer.getRecipient().getId(),
                transfer.getRecipient().getFullName(),
                transfer.getAmount(),
                transfer.getFee(),
                transfer.getTotalAmount(),
                transfer.getStatus(),
                transfer.getCreatedAt()
        );
    }
}
