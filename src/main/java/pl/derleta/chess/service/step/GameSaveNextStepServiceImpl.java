package pl.derleta.chess.service.step;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.reference.NextStep;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.exceptions.InvalidRequestObjectException;
import pl.derleta.chess.step.base.handler.GameSaveStepHandler;
import pl.derleta.chess.step.base.registry.StepProcessorRegistry;
import pl.derleta.chess.util.ParameterValidator;

import java.util.Map;
import java.util.Optional;

import static pl.derleta.chess.exceptions.InvalidRequestObjectException.NULL_GAME_SAVE_REQUEST;


/**
 * Service implementation for processing the next step in a game save workflow.
 * This class uses a map of handlers and a step processor registry to determine
 * the appropriate handler and processors for the given step.
 */
@Service
@RequiredArgsConstructor
public class GameSaveNextStepServiceImpl implements GameSaveNextStepService {

    /**
     * A map of handlers for processing specific next steps.
     * The key is the NextStep enum, and the value is the corresponding handler.
     */
    private final Map<NextStep, GameSaveStepHandler> handlers;

    /**
     * Registry for retrieving processors associated with specific steps.
     */
    private final StepProcessorRegistry processorRegistry;

    /**
     * Processes the next step in the game save workflow.
     * Validates the request object, resolves the appropriate handler for the next step,
     * retrieves the processors for the step, and delegates the handling to the resolved handler.
     *
     * @param request the game save request containing the next step information
     * @return the resulting GameSave object after processing the next step
     * @throws InvalidRequestObjectException if the request object is invalid or the next step is not recognized
     */
    @Transactional
    @Override
    public GameSave processNextStep(GameSaveRequest request) {
        ParameterValidator.validateRequestObject(request, NULL_GAME_SAVE_REQUEST);
        var handler = resolveHandler(request.getGameSaveStep().nextStep());
        var processors = processorRegistry.getProcessorsForStep(request.getGameSaveStep().nextStep());
        return handler.handle(request, processors);
    }

    /**
     * Resolves the appropriate handler for the given next step.
     * If no handler is found for the step, an exception is thrown.
     *
     * @param step the next step to resolve the handler for
     * @return the resolved GameSaveStepHandler
     * @throws InvalidRequestObjectException if no handler is found for the given step
     */
    private GameSaveStepHandler resolveHandler(NextStep step) {
        return Optional.ofNullable(handlers.get(step))
                .orElseThrow(() -> new InvalidRequestObjectException("Invalid GameSave Next Step: %s".formatted(step)));
    }

}
