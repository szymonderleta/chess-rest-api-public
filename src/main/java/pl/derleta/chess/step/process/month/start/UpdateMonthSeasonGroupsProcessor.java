package pl.derleta.chess.step.process.month.start;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.season.SeasonPhaseGroupEntity;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.mapper.season.SeasonPhaseGroupMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.MonthlyGroupProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonPhaseGroupProcessUpdater;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.Map;


/**
 * Processor responsible for updating season phase groups at the start of a new calendar month.
 * This class is a specific implementation of {@code AListProcessor} and is linked to the
 * {@code START_MONTH} {@link StepType}.
 * <p>
 * The processor uses the provided {@link SeasonPhaseGroupProcessUpdater} to handle persistence
 * of processed data and {@link SeasonPhaseGroupMapper} to perform entity mapping operations.
 * <p>
 * The primary operation involves:
 * - Retrieving a list of {@link SeasonPhaseGroup} objects from the provided data map.
 * - Filtering and updating these objects as "in-progress" season phase groups.
 * - Mapping the processed data into {@link SeasonPhaseGroupEntity} and returning them for persistence.
 * <p>
 * This class is annotated with {@code @Component} for Spring framework controlled instantiation
 * and {@code @StepProcessorFor(StepType.START_MONTH)} to register this processor for the
 * corresponding step type within the processing pipeline.
 */
@Component
@StepProcessorFor(StepType.START_MONTH)
public class UpdateMonthSeasonGroupsProcessor extends AListProcessor<SeasonPhaseGroupEntity> {

    private final SeasonPhaseGroupMapper mapper;

    public UpdateMonthSeasonGroupsProcessor(@NonNull SeasonPhaseGroupProcessUpdater dataUpdater,
                                            @NonNull SeasonPhaseGroupMapper mapper) {
        super(
                dataUpdater,
                List.of(MonthlyGroupProcessProvider.class),
                ProcessorOrder.START_MONTH_UPDATE_GROUPS
        );
        this.mapper = mapper;
    }

    /**
     * Processes a list of season phase groups, filters them as "in-progress" season phase groups,
     * and maps the processed data into entities.
     *
     * @param dataMap   the map containing data provided by {@link DataProvider} implementations,
     *                  used to retrieve {@link SeasonPhaseGroup} objects.
     * @param resultMap the map containing results of previous step processors, if needed for processing.
     * @return a
     */
    @Override
    protected List<SeasonPhaseGroupEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var phases = getTypedList(dataMap, MonthlyGroupProcessProvider.class, SeasonPhaseGroup.class);
        if (phases == null || phases.isEmpty()) return List.of();
        var result = TournamentUtils.setInProgressSeasonPhaseGroups(phases);
        return result.stream().map(mapper::toEntity).toList();
    }

}
