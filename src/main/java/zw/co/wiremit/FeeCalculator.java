package zw.co.wiremit;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;

// Fee rules are kept in one class so they are easy to test and explain.
// IMPORTANT: confirm the percentage/minimum against the official practical brief.
@Component
public class FeeCalculator {
    private static final BigDecimal RATE = new BigDecimal("0.03");       // 3 percent
    private static final BigDecimal MINIMUM_FEE = new BigDecimal("2.00"); // minimum fee

    public BigDecimal calculate(BigDecimal amount) {
        // HALF_UP rounds money to two decimal places in the normal way.
        BigDecimal percentageFee = amount.multiply(RATE).setScale(2, RoundingMode.HALF_UP);
        // A small transfer still pays the minimum fee.
        return percentageFee.max(MINIMUM_FEE);
    }
}
