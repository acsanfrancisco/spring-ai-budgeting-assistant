package acsanfrancisco.budgeting.application.usecase.budget;

import acsanfrancisco.budgeting.application.exception.ResourceNotFoundException;
import acsanfrancisco.budgeting.application.output.MonthlyBudgetLimitStatusOutput;
import acsanfrancisco.budgeting.domain.budget.BudgetLimitId;
import acsanfrancisco.budgeting.domain.budget.BudgetLimitRepository;
import acsanfrancisco.budgeting.domain.budget.BudgetStatus;
import acsanfrancisco.budgeting.domain.report.MonthlyBudgetLimitStatus;
import acsanfrancisco.budgeting.domain.transaction.Category;
import acsanfrancisco.budgeting.domain.user.User;
import acsanfrancisco.budgeting.domain.user.UserId;
import acsanfrancisco.budgeting.domain.user.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class ListMonthlyBudgetLimitsUseCaseTest {

    @Mock
    BudgetLimitRepository budgetLimitRepository;

    @Mock
    UserRepository userRepository;

    @InjectMocks
    ListMonthlyBudgetLimitsUseCase listMonthlyBudgetLimitsUseCase;

    User user;
    UserId userId;
    YearMonth period;

    @BeforeEach
    void setUp() {
        user = new User("Test User", "user@example.com", "password");
        userId = user.getId();
        period = YearMonth.of(2026, 11);
    }

    @Test
    @DisplayName("Should list every limit of the month with its ID and status")
    void shouldListMonthlyBudgetLimitsWithIdsAndStatus() {
        BudgetLimitId groceriesId = new BudgetLimitId();
        BudgetLimitId pharmaId = new BudgetLimitId();
        Mockito.when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        Mockito.when(budgetLimitRepository.findBudgetLimitStatusesByPeriod(period, userId)).thenReturn(List.of(
                new MonthlyBudgetLimitStatus(groceriesId, Category.GROCERIES, new BigDecimal("500.00"), new BigDecimal("450.00")),
                new MonthlyBudgetLimitStatus(pharmaId, Category.PHARMA, new BigDecimal("200.00"), new BigDecimal("250.00"))));

        List<MonthlyBudgetLimitStatusOutput> output = listMonthlyBudgetLimitsUseCase.execute(period, userId);

        Assertions.assertEquals(2, output.size());
        Assertions.assertEquals(groceriesId.id(), output.getFirst().id());
        Assertions.assertEquals(Category.GROCERIES, output.getFirst().category());
        Assertions.assertEquals(BudgetStatus.NEAR_LIMIT, output.getFirst().status());
        Assertions.assertEquals(new BigDecimal("50.00"), output.getFirst().remaining());
        Assertions.assertEquals(pharmaId.id(), output.get(1).id());
        Assertions.assertEquals(BudgetStatus.EXCEEDED, output.get(1).status());
        Mockito.verify(budgetLimitRepository).findBudgetLimitStatusesByPeriod(period, userId);
    }

    @Test
    @DisplayName("Should return an empty list when the month has no limits")
    void shouldReturnEmptyListWhenMonthHasNoLimits() {
        Mockito.when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        Mockito.when(budgetLimitRepository.findBudgetLimitStatusesByPeriod(period, userId)).thenReturn(List.of());

        Assertions.assertTrue(listMonthlyBudgetLimitsUseCase.execute(period, userId).isEmpty());
    }

    @Test
    @DisplayName("Should throw not found when user does not exist")
    void shouldThrowNotFoundWhenUserDoesNotExist() {
        Mockito.when(userRepository.findById(userId)).thenReturn(Optional.empty());

        ResourceNotFoundException thrown = Assertions.assertThrows(ResourceNotFoundException.class,
                () -> listMonthlyBudgetLimitsUseCase.execute(period, userId));

        Assertions.assertEquals("User not found", thrown.getMessage());
        Mockito.verifyNoInteractions(budgetLimitRepository);
    }

    @Test
    @DisplayName("Should reject a null period")
    void shouldRejectNullPeriod() {
        Mockito.when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        Assertions.assertThrows(IllegalArgumentException.class, () -> listMonthlyBudgetLimitsUseCase.execute(null, userId));
        Mockito.verifyNoInteractions(budgetLimitRepository);
    }

}
