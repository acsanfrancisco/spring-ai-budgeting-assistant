package acsanfrancisco.budgeting.application.usecase.user;

import acsanfrancisco.budgeting.application.exception.ResourceNotFoundException;
import acsanfrancisco.budgeting.application.output.UserOutput;
import acsanfrancisco.budgeting.domain.user.User;
import acsanfrancisco.budgeting.domain.user.UserId;
import acsanfrancisco.budgeting.domain.user.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class GetCurrentUserUseCaseTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks
    GetCurrentUserUseCase useCase;

    @Test
    @DisplayName("Should return the ID, full name and email of the user")
    void shouldReturnCurrentUser() {
        User user = new User("First Test User", "first@example.com", "encoded-password");
        Mockito.when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        UserOutput output = useCase.execute(user.getId());

        Assertions.assertEquals(new UserOutput(user.getId().id(), "First Test User", "first@example.com"), output);
    }

    @Test
    @DisplayName("Should throw not found when the user no longer exists")
    void shouldThrowNotFoundWhenUserDoesNotExist() {
        UserId userId = new UserId();
        Mockito.when(userRepository.findById(userId)).thenReturn(Optional.empty());

        ResourceNotFoundException thrown = Assertions.assertThrows(ResourceNotFoundException.class,
                () -> useCase.execute(userId));

        Assertions.assertEquals("User not found", thrown.getMessage());
    }
}
