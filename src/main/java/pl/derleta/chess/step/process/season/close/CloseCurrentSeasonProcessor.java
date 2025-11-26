package pl.derleta.chess.step.process.season.close;

import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.save.GameSaveSeasonEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.factory.StatusFactory;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AItemProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveSeasonProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveSeasonProcessUpdater;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor implementation responsible for handling the closure of the current season
 * within a game save. This processor is executed as part of the `CLOSE_SEASON` step in the
 * workflow and operates by converting a {@link GameSaveSeason} into a {@link GameSaveSeasonEntity},
 * updating its status to "FINISHED", and saving the updated entity.
 * <p>
 * This class leverages the {@link AItemProcessor} for processing and saving
 * entities and is annotated as a Spring {@code @Component} for dependency injection.
 * The processor order and step type are defined to ensure accurate workflow execution.
 * <p>
 * Annotations:
 * - {@code @StepProcessorFor}: Specifies the step type (`StepType.CLOSE_SEASON`)
 * for which this processor is responsible.
 * - {@code @Component}: Marks this class as a Spring-managed bean.
 * <p>
 * Constructor Dependencies:
 * - {@link GameSaveSeasonProcessUpdater}: Handles updates for {@link GameSaveSeasonEntity}.
 * - {@link GameSaveSeasonMapper}: Supports mapping between {@link GameSaveSeason} and
 * {@link GameSaveSeasonEntity}.
 * <p>
 * Processing Behavior:
 * - Converts a {@link GameSaveSeason} retrieved from a data map into a {@link GameSaveSeasonEntity}.
 * - Updates the entity's status to "FINISHED" using the {@link StatusFactory}.
 * - Sets the current timestamp as the update time.
 * - Saves the updated entity via the base class functionality inherited from {@link AItemProcessor}.
 * <p>
 * Exceptions:
 * - Throws {@link NullPointerException} if the {@link GameSaveSeason} retrieved from the
 * data map is null.
 *
 * @see AItemProcessor
 * @see GameSaveSeason
 * @see GameSaveSeasonEntity
 * @see GameSaveSeasonMapper
 * @see StatusFactory
 * @see StepType
 */
@Component
@StepProcessorFor(StepType.CLOSE_SEASON)
public class CloseCurrentSeasonProcessor extends AItemProcessor<GameSaveSeasonEntity> {

    private final GameSaveSeasonMapper mapper;

    public CloseCurrentSeasonProcessor(GameSaveSeasonProcessUpdater updater,
                                       GameSaveSeasonMapper mapper) {
        super(
                updater,
                List.of(GameSaveSeasonProcessProvider.class),
                ProcessorOrder.CLOSE_SEASON_CLOSE_CURRENT_SEASON
        );
        this.mapper = mapper;
    }

    /**
     * Processes a {@link GameSaveSeason} item from the provided data map by converting it into
     * a {@link GameSaveSeasonEntity}, updating its status to "FINISHED" and setting the current
     * timestamp as the updated time.
     *
     * @param dataMap   a map of data providers to their respective objects. Used to retrieve the
     *                  {@link GameSaveSeason} instance to process. Must not be null.
     * @param resultMap a map of step processors to their respective objects. This map is not used
     *                  in the current implementation but may hold data required by other processors.
     * @return a {@link GameSaveSeasonEntity} created from the processed {@link GameSaveSeason},
     * with updated status and timestamp.
     * @throws NullPointerException if the {@link GameSaveSeason} item retrieved from the data map is null.
     */
    @Override
    protected GameSaveSeasonEntity processItem(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        GameSaveSeason item = getTypedItem(dataMap, GameSaveSeasonProcessProvider.class, GameSaveSeason.class);
        Objects.requireNonNull(item, "GameSaveSeason cannot be null");
        Timestamp now = new Timestamp(System.currentTimeMillis());

        GameSaveSeasonEntity entity = mapper.toEntity(item);
        entity.setStatus(StatusFactory.FINISHED_ENTITY);
        entity.setUpdatedAt(now);
        return entity;
    }

}
