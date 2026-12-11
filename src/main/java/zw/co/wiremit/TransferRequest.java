package zw.co.wiremit;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

// A record is a compact immutable request object populated from incoming JSON.
public record TransferRequest(
        @NotNull Long customerId,
        @NotNull Long recipientId,
        @NotNull @DecimalMin("10.00") @DecimalMax("1000.00") BigDecimal amount
) { }
