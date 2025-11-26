package pl.derleta.chess.step.process.event.close;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementCounterEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementCounterMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveAchievementCounterProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveAchievementProcessUpdater;
import pl.derleta.chess.util.AchievementCountersUtils;

import java.util.List;
import java.util.Map;


/**
 * Processor for resetting achievement counters during the completion of an event.
 * This class extends `AListProcessor` to handle a list of `GameSaveAchievementCounterEntity` objects.
 *
 * <p>It is annotated with `@Component` to mark it as a Spring-managed bean and
 * `@StepProcessorFor` to associate it with the `COMPLETE_EVENT` step type.</p>
 *
 * <p>The processor uses the `GameSaveAchievementProcessUpdater` for data updates and the
 * `GameSaveAchievementCounterMapper` for mapping between models and entities.</p>
 */
@Component
@StepProcessorFor(StepType.COMPLETE_EVENT)
public class CompleteEventResetAchievementCountersProcessor extends AListProcessor<GameSaveAchievementCounterEntity> {

    private final GameSaveAchievementCounterMapper mapper;

    /**
     * Constructs the processor with the required dependencies.
     *
     * @param dataUpdater The updater responsible for processing and updating achievement data.
     * @param mapper      The mapper used to convert between `GameSaveAchievementCounter` and `GameSaveAchievementCounterEntity`.
     */
    public CompleteEventResetAchievementCountersProcessor(@NonNull GameSaveAchievementProcessUpdater dataUpdater,
                                                          @NonNull GameSaveAchievementCounterMapper mapper) {
        super(
                dataUpdater,
                List.of(GameSaveAchievementCounterProcessProvider.class),
                ProcessorOrder.COMPLETE_EVENT_RESET_ACHIEVEMENT_COUNTERS
        );
        this.mapper = mapper;
    }

    /**
     * Processes the list of achievement counters to reset their values during the completion of an event.
     *
     * @param dataMap   A map containing data providers and their corresponding data.
     * @param resultMap A map containing step processors and their results.
     * @return A list of updated `GameSaveAchievementCounterEntity` objects.
     */
    @Override
    protected List<GameSaveAchievementCounterEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        // Retrieve the list of achievement counters from the data map
        var counters = getTypedList(dataMap, GameSaveAchievementCounterProcessProvider.class, GameSaveAchievementCounter.class);

        // If no counters are found, return an empty list
        if (counters == null || counters.isEmpty()) return List.of();

        // Reset the counters and map the results to entities
        var result = AchievementCountersUtils.resetEventCounters(counters);
        return result.stream().map(mapper::toEntity).toList();
    }
}
