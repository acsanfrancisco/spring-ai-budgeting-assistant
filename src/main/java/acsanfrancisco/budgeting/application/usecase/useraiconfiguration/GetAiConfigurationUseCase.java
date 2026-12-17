package acsanfrancisco.budgeting.application.usecase.useraiconfiguration;

import acsanfrancisco.budgeting.application.exception.ResourceNotFoundException;
import acsanfrancisco.budgeting.application.output.AiConfigurationOutput;
import acsanfrancisco.budgeting.domain.aiconfiguration.AiConfigurationRepository;
import acsanfrancisco.budgeting.domain.user.UserId;
import acsanfrancisco.budgeting.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reads the authenticated user's AI configuration without its API keys.
 * A user who never configured AI gets every field null, since a saved configuration always has a provider.
 */
@Service
@RequiredArgsConstructor
public class GetAiConfigurationUseCase {

    private final UserRepository userRepository;
    private final AiConfigurationRepository aiConfigurationRepository;

    @Transactional(readOnly = true)
    public AiConfigurationOutput execute(UserId userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return aiConfigurationRepository.findById(userId)
                .map(AiConfigurationOutput::from)
                .orElse(new AiConfigurationOutput(null, null, null, null));
    }
}
