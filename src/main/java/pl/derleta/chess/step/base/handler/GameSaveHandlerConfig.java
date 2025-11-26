package pl.derleta.chess.step.base.handler;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pl.derleta.chess.domain.model.reference.NextStep;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * Configuration class for setting up the GameSaveHandler beans.
 * This class is responsible for creating a mapping of {@code NextStep} objects to
 * their corresponding {@code GameSaveStepHandler} implementations.
 */
@Configuration
public class GameSaveHandlerConfig {

    /**
     * Creates a mapping of {@code NextStep} objects to their corresponding
     * {@code GameSaveStepHandler} implementations. The mapping is generated
     * by processing a list of {@code GameSaveStepHandler} objects, using each
     * handler's {@code getStep()} method to determine the associated {@code NextStep}.
     *
     * @param handlers the list of {@code GameSaveStepHandler} implementations to process
     * @return a {@code Map} where the keys are {@code NextStep} instances and the values
     * are their associated {@code GameSaveStepHandler} implementations
     */
    @Bean
    public Map<NextStep, GameSaveStepHandler> gameSaveHandlers(List<GameSaveStepHandler> handlers) {
        return handlers.stream()
                .collect(Collectors.toMap(
                        GameSaveStepHandler::getStep,
                        Function.identity()
                ));
    }

}
