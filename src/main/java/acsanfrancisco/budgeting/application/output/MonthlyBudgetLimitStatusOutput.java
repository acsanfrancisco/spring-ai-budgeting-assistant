package acsanfrancisco.budgeting.application.output;

import acsanfrancisco.budgeting.domain.budget.BudgetStatus;
import acsanfrancisco.budgeting.domain.report.MonthlyBudgetLimitStatus;
import acsanfrancisco.budgeting.domain.transaction.Category;
import java.math.BigDecimal;
import java.util.UUID;

public record MonthlyBudgetLimitStatusOutput(UUID id, Category category, BudgetStatus status, BigDecimal limit, BigDecimal spent, BigDecimal remaining, BigDecimal percentage) {
    public static MonthlyBudgetLimitStatusOutput from(MonthlyBudgetLimitStatus monthlyBudgetLimitStatus) {
        return new MonthlyBudgetLimitStatusOutput(
                monthlyBudgetLimitStatus.id() == null ? null : monthlyBudgetLimitStatus.id().id(),
                monthlyBudgetLimitStatus.category(),
                monthlyBudgetLimitStatus.status(),
                monthlyBudgetLimitStatus.limitAmount(),
                monthlyBudgetLimitStatus.spent(),
                monthlyBudgetLimitStatus.remaining(),
                monthlyBudgetLimitStatus.percentage());
    }
}
