package zw.co.wiremit;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FeeCalculatorTest {
    private final FeeCalculator calculator = new FeeCalculator();

    @Test
    void appliesMinimumFeeToSmallTransfers() {
        assertEquals(new BigDecimal("2.00"), calculator.calculate(new BigDecimal("10.00")));
        assertEquals(new BigDecimal("2.00"), calculator.calculate(new BigDecimal("50.00")));
    }

    @Test
    void appliesThreePercentWhenItExceedsMinimum() {
        assertEquals(new BigDecimal("3.00"), calculator.calculate(new BigDecimal("100.00")));
        assertEquals(new BigDecimal("30.00"), calculator.calculate(new BigDecimal("1000.00")));
    }
}
