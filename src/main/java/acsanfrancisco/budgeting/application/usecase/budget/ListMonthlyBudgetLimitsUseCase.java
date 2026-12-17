package acsanfrancisco.budgeting.application.usecase.budget;

import acsanfrancisco.budgeting.application.exception.ResourceNotFoundException;
import acsanfrancisco.budgeting.application.output.MonthlyBudgetLimitStatusOutput;
import acsanfrancisco.budgeting.domain.budget.BudgetLimitRepository;
import acsanfrancisco.budgeting.domain.user.UserId;
import acsanfrancisco.budgeting.domain.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.YearMonth;
import java.util.List;

@Service
public class ListMonthlyBudgetLimitsUseCase {

    private final BudgetLimitRepository budgetLimitRepository;

    private final UserRepository userRepository;

    public ListMonthlyBudgetLimitsUseCase(BudgetLimitRepository budgetLimitRepository, UserRepository userRepository) {
        this.budgetLimitRepository = budgetLimitRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<MonthlyBudgetLimitStatusOutput> execute(YearMonth period, UserId userId) {
        userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (period == null) {
            throw new IllegalArgumentException("Must inform period");
        }
        return budgetLimitRepository.findBudgetLimitStatusesByPeriod(period, userId).stream()
                .map(MonthlyBudgetLimitStatusOutput::from)
                .toList();
    }

}
