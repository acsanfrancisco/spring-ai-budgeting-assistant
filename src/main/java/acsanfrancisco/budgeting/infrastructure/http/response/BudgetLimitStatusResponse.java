package acsanfrancisco.budgeting.infrastructure.http.response;

import acsanfrancisco.budgeting.application.output.MonthlyBudgetLimitStatusOutput;
import acsanfrancisco.budgeting.domain.budget.BudgetStatus;
import acsanfrancisco.budgeting.domain.transaction.Category;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;

public record BudgetLimitStatusResponse(UUID id, Category category, @JsonFormat(pattern = "MM/yyyy") YearMonth period, BudgetStatus status, BigDecimal limit, BigDecimal spent, BigDecimal remaining, BigDecimal percentage) {
    public static BudgetLimitStatusResponse from(YearMonth period, MonthlyBudgetLimitStatusOutput monthlyBudgetLimitStatusOutput) {
        return new BudgetLimitStatusResponse(
                monthlyBudgetLimitStatusOutput.id(),
                monthlyBudgetLimitStatusOutput.category(),
                period,
                monthlyBudgetLimitStatusOutput.status(),
                monthlyBudgetLimitStatusOutput.limit(),
                monthlyBudgetLimitStatusOutput.spent(),
                monthlyBudgetLimitStatusOutput.remaining(),
                monthlyBudgetLimitStatusOutput.percentage());
    }
}
