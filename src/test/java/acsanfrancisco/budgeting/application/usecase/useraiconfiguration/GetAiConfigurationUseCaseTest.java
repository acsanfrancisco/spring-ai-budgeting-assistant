package acsanfrancisco.budgeting.application.usecase.useraiconfiguration;

import acsanfrancisco.budgeting.application.exception.ResourceNotFoundException;
import acsanfrancisco.budgeting.application.output.AiConfigurationOutput;
import acsanfrancisco.budgeting.domain.aiconfiguration.AiConfigurationRepository;
import acsanfrancisco.budgeting.domain.aiconfiguration.ChatProvider;
import acsanfrancisco.budgeting.domain.aiconfiguration.TranscriptionProvider;
import acsanfrancisco.budgeting.domain.aiconfiguration.UserAiConfiguration;
import acsanfrancisco.budgeting.domain.user.User;
import acsanfrancisco.budgeting.domain.user.UserId;
import acsanfrancisco.budgeting.domain.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetAiConfigurationUseCaseTest {

    @Mock UserRepository users;
    @Mock AiConfigurationRepository configurations;
    @InjectMocks GetAiConfigurationUseCase useCase;

    private User user;
    private UserId userId;

    @BeforeEach
    void setUp() {
        user = new User("Test User", "user@example.com", "encoded-password");
        userId = user.getId();
    }

    @Test
    @DisplayName("Should return the saved providers and models")
    void shouldReturnSavedConfiguration() {
        when(users.findById(userId)).thenReturn(Optional.of(user));
        when(configurations.findById(userId)).thenReturn(Optional.of(new UserAiConfiguration(userId,
                ChatProvider.OPENAI, "gpt-4.1-mini", "encrypted-chat-key",
                TranscriptionProvider.OPENAI, "whisper-1", "encrypted-transcription-key")));

        AiConfigurationOutput output = useCase.execute(userId);

        assertThat(output).isEqualTo(new AiConfigurationOutput(
                ChatProvider.OPENAI, "gpt-4.1-mini", TranscriptionProvider.OPENAI, "whisper-1"));
    }

    @Test
    @DisplayName("Should return only chat when transcription is not configured")
    void shouldReturnChatOnlyConfiguration() {
        when(users.findById(userId)).thenReturn(Optional.of(user));
        when(configurations.findById(userId)).thenReturn(Optional.of(new UserAiConfiguration(userId,
                ChatProvider.ANTHROPIC, "claude-model", "encrypted-chat-key", null, null, null)));

        AiConfigurationOutput output = useCase.execute(userId);

        assertThat(output).isEqualTo(new AiConfigurationOutput(ChatProvider.ANTHROPIC, "claude-model", null, null));
    }

    @Test
    @DisplayName("Should return every field null when the user has no AI configuration")
    void shouldReturnNullFieldsWhenNotConfigured() {
        when(users.findById(userId)).thenReturn(Optional.of(user));
        when(configurations.findById(userId)).thenReturn(Optional.empty());

        assertThat(useCase.execute(userId)).isEqualTo(new AiConfigurationOutput(null, null, null, null));
    }

    @Test
    @DisplayName("Should throw not found when the user does not exist")
    void shouldThrowNotFoundWhenUserDoesNotExist() {
        when(users.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(userId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("User not found");
        verifyNoInteractions(configurations);
    }
}
