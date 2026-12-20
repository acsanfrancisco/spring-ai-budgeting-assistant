package acsanfrancisco.budgeting.infrastructure.http.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record UpdateBudgetLimitRequest(
        @NotNull(message = "Amount must be informed")
        @Positive(message = "Amount must be positive")
        BigDecimal limitAmount) {
}
