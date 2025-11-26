package pl.derleta.chess.step.base.handler;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import pl.derleta.chess.domain.entity.game.save.GameSaveEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;
import pl.derleta.chess.repository.game.save.GameSaveAchievementRepository;
import pl.derleta.chess.repository.game.save.GameSaveRepository;
import pl.derleta.chess.repository.game.save.GameSaveStepRepository;
import pl.derleta.chess.step.base.ProcessingContext;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.registry.StepDataCollector;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;


/**
 * Abstract base class for handling game save operations in a step-by-step process. This class
 * provides a framework for processing {@link GameSaveRequest} operations, including validation,
 * context creation, step execution, and saving the updated game state. Subclasses are responsible
 * for implementing the required abstract methods to define specific behaviors for requests and
 * context updates.
 * <p>
 * This class is implemented as part of a chain-of-processing approach to handle complex game-state
 * persistence workflows. It leverages step processors and a repository layer for game save data.
 * <p>
 * The class enforces non-null annotations to ensure required dependencies are properly injected,
 * and the workflow logic operates with the expected data context.
 */
@RequiredArgsConstructor
public abstract class AbstractGameSaveStepHandler implements GameSaveStepHandler {

    @NonNull
    protected final GameSaveRepository gameSaveRepository;

    @NonNull
    protected final GameSaveMapper gameSaveMapper;

    @NonNull
    final GameSaveStepRepository gameSaveStepRepository;

    @NonNull
    final GameSaveAchievementRepository gameSaveAchievementRepository;

    @NonNull
    protected final StepDataCollector dataCollector;

    /**
     * A list of classes implementing the {@link DataProvider} interface.
     * These providers are responsible for supplying the data required by step processors
     * during the game save handling workflow.
     * <p>
     * Each class must extend {@link DataProvider} and implement its methods to define
     * the specific type of data it provides and how that data is retrieved for processing.
     * The containing class uses the contents of this list to dynamically retrieve
     * and manage data for processing game save operations.
     */
    @Getter
    protected List<Class<? extends DataProvider>> dataProviders;

    /**
     * Handles the game save process by validating the request, creating a context,
     * executing a list of step processors, and saving the modified game state.
     *
     * @param request    the {@link GameSaveRequest} containing data about the game state to be processed; must not be null
     * @param processors the list of {@link StepProcessor} instances to execute sequentially; must not be null
     * @return the updated {@link GameSave} representing the persisted game state
     */
    @Override
    @Transactional
    public GameSave handle(GameSaveRequest request, List<StepProcessor> processors) {
        validateRequest(request);
        var context = createContext(request);
        executeProcessors(context, processors);
        return saveGameState(context);
    }

    /**
     * Validates the provided {@link GameSaveRequest} to ensure it adheres to the required constraints
     * and contains all necessary fields for further processing.
     *
     * @param request the {@link GameSaveRequest} to be validated; must not be null and should
     *                contain valid values for all required fields
     */
    protected void validateRequest(GameSaveRequest request) {
        if (request.getId() == null) {
            throw new InvalidQueryParameterException(NULL_GAME_SAVE_ID);
        }
    }

    /**
     * Creates and initializes a new instance of {@link ProcessingContext} based on the provided
     * {@link GameSaveRequest}. This method is used to set up the context for later
     * processing steps required in the game save workflow.
     *
     * @param request the {@link GameSaveRequest} containing the necessary data to build
     *                the processing context; must not be null
     * @return a new {@link ProcessingContext} instance with relevant data and flags initialized
     */
    protected ProcessingContext createContext(GameSaveRequest request) {
        return ProcessingContext.builder()
                .gameSaveId(request.getId())
                .gameSaveStep(request.getGameSaveStep())
                .data(dataCollector.collectData(request, dataProviders))
                .processFlags(new HashMap<>())
                .build();
    }

    /**
     * Executes a list of step processors on the given processing context. Each processor in the list
     * is invoked sequentially to perform its specific processing tasks on the context.
     *
     * @param context    the ProcessingContext containing data and workflow flags for the current
     *                   processing operation; must not be null
     * @param processors the list of StepProcessor instances to be executed in order; must not be null
     *                   and should typically contain the step processors required for handling the
     *                   respective game save operation
     */
    private void executeProcessors(ProcessingContext context, List<StepProcessor> processors) {
        processors.forEach(processor -> processor.process(context));
    }

    /**
     * Saves the current state of the game based on the provided processing context.
     * This method fetches an existing GameSaveEntity by its ID, updates its state
     * using data from the processing context, and subsequently persists it. Finally,
     * it maps the updated entity to the domain model before returning it.
     *
     * @param context the ProcessingContext containing details about the current processing workflow,
     *                including the game save ID and relevant data; must not be null
     * @return the updated GameSave domain model representing the persisted game state
     * @throws EntityNotFoundException if no GameSaveEntity is found for the specified game save ID
     */
    protected GameSave saveGameState(ProcessingContext context) {
        var entity = gameSaveRepository.findById(context.getGameSaveId())
                .orElseThrow(() -> new EntityNotFoundException("Game save not found"));
        var now = new Timestamp(System.currentTimeMillis());
        var stepEntity = entity.getGameSaveStep();
        completeCurrentStep(stepEntity, now);
        var nextStep = getNextStep(stepEntity);
        var savedEntity = updateAndSaveGameSaveEntity(entity, nextStep, now);
        return gameSaveMapper.toModel(savedEntity);
    }


    /**
     * Marks the current step as completed and updates its timestamp.
     *
     * @param stepEntity the current {@link GameSaveStepEntity} to be marked as completed; must not be null
     * @param now        the current timestamp to set as the updated time; must not be null
     */
    private void completeCurrentStep(GameSaveStepEntity stepEntity, Timestamp now) {
        stepEntity.setCompleted(true);
        stepEntity.setUpdatedAt(now);
        gameSaveStepRepository.save(stepEntity);
    }

    /**
     * Retrieves the next step in the game save process based on the current step's details.
     *
     * @param stepEntity the current {@link GameSaveStepEntity} whose next step is to be retrieved; must not be null
     * @return the next {@link GameSaveStepEntity} in the sequence
     * @throws EntityNotFoundException if no next step is found
     */
    private GameSaveStepEntity getNextStep(GameSaveStepEntity stepEntity) {
        return gameSaveStepRepository.findNext(
                stepEntity.getGameSaveId(),
                stepEntity.getDate(),
                stepEntity.getPriority(),
                stepEntity.getOrder()
        ).orElseThrow(() -> new EntityNotFoundException("Next step not found"));
    }

    /**
     * Updates the game save entity with the next step, recalculates achievement progress,
     * and persists the updated entity.
     *
     * @param gameSaveEntity the {@link GameSaveEntity} to be updated; must not be null
     * @param nextStep       the next {@link GameSaveStepEntity} to set in the game save; must not be null
     * @param now            the current timestamp to set as the updated time; must not be null
     * @return the updated and persisted {@link GameSaveEntity}
     */
    private GameSaveEntity updateAndSaveGameSaveEntity(GameSaveEntity gameSaveEntity, GameSaveStepEntity nextStep, Timestamp now) {
        gameSaveEntity.setGameSaveStep(nextStep);
        var localDate = nextStep.getDate().toLocalDate();
        gameSaveEntity.setCurrentGameDate(nextStep.getDate());
        gameSaveEntity.setCurrentGameYear(localDate.getYear());
        gameSaveEntity.setCurrentGameMonth(localDate.getMonthValue());
        var achievementProgress = gameSaveAchievementRepository.findProgressByGameSaveId(gameSaveEntity.getId());
        gameSaveEntity.setAchievementProgress(achievementProgress.getCalculatedProgress().floatValue());
        gameSaveEntity.setUpdatedAt(now);
        return gameSaveRepository.save(gameSaveEntity);
    }

}
