package acsanfrancisco.budgeting.infrastructure.persistence.projection;

import acsanfrancisco.budgeting.domain.transaction.Category;
import java.math.BigDecimal;
import java.util.UUID;

public interface MonthlyBudgetLimitStatusProjection {

    UUID getId();
    Category getCategory();
    BigDecimal getLimit();
    BigDecimal getSpent();
}
