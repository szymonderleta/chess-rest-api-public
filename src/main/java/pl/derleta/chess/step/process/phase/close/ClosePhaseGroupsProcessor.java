package pl.derleta.chess.step.process.phase.close;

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
import pl.derleta.chess.step.service.provider.season.CurrentPhaseGroupsProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonPhaseGroupProcessUpdater;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.Map;


/**
 * Processor responsible for handling the "CLOSE_PHASE" step in the phase group processing.
 * This processor maps a list of `SeasonPhaseGroup` models to their corresponding entities after closing the phase groups.
 */
@Component
@StepProcessorFor(StepType.CLOSE_PHASE)
public class ClosePhaseGroupsProcessor extends AListProcessor<SeasonPhaseGroupEntity> {

    private final SeasonPhaseGroupMapper mapper;

    /**
     * Constructs a new instance of the `ClosePhaseGroupsProcessor`.
     *
     * @param dataUpdater the updater responsible for updating the phase group process data
     * @param mapper      the mapper used to convert between `SeasonPhaseGroup` and `SeasonPhaseGroupEntity`
     */
    public ClosePhaseGroupsProcessor(@NonNull SeasonPhaseGroupProcessUpdater dataUpdater,
                                     @NonNull SeasonPhaseGroupMapper mapper) {
        super(
                dataUpdater,
                List.of(CurrentPhaseGroupsProcessProvider.class),
                ProcessorOrder.CLOSE_PHASE_CLOSE_GROUPS
        );
        this.mapper = mapper;
    }

    /**
     * Processes a list of phase groups by closing them and mapping the results to entities.
     *
     * @param dataMap   a map containing data providers and their corresponding data
     * @param resultMap a map containing step processors and their corresponding results
     * @return a list of processed `SeasonPhaseGroupEntity` objects or an empty list if no groups are found
     */
    @Override
    protected List<SeasonPhaseGroupEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var groups = getTypedList(dataMap, CurrentPhaseGroupsProcessProvider.class, SeasonPhaseGroup.class);
        if (groups == null || groups.isEmpty()) return List.of();
        var result = TournamentUtils.closePhaseGroups(groups);
        return result.stream().map(mapper::toEntity).toList();
    }

}
