package pl.derleta.chess.step.process.phase.update;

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
import pl.derleta.chess.step.service.provider.season.UpdatePhaseGroupsProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonPhaseGroupProcessUpdater;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.Map;


/**
 * Processor responsible for handling the update of season phase groups during the
 * application's processing pipeline. This class specifically processes data during
 * the step defined by {@code StepType.START_MONTH}.
 * <p>
 * The processor retrieves a list of {@code SeasonPhaseGroup} objects from the result
 * map, modifies their state to "in progress," maps them to {@code SeasonPhaseGroupEntity}
 * objects, and returns the transformed data for further processing or persistence.
 * <p>
 * Extends {@link AListProcessor} for processing lists of {@code SeasonPhaseGroupEntity}
 * objects.
 * <p>
 * Annotations:
 * - {@code @Component} marks this processor as a Spring component that can be injected
 * and managed by the Spring container.
 * - {@code @StepProcessorFor(StepType.START_MONTH)} associates this processor with the
 * {@code StepType.START_MONTH} type, registering it in the application's pipeline.
 * <p>
 * Dependencies:
 * - {@code SeasonPhaseGroupProcessUpdater}: Responsible for managing the update operations.
 * - {@code SeasonPhaseGroupMapper}: Handles the mapping of domain objects to entity objects.
 */
@Component
@StepProcessorFor(StepType.START_MONTH)
public class UpdateSeasonPhaseGroupsProcessor extends AListProcessor<SeasonPhaseGroupEntity> {

    private final SeasonPhaseGroupMapper mapper;

    public UpdateSeasonPhaseGroupsProcessor(@NonNull SeasonPhaseGroupProcessUpdater dataUpdater,
                                            @NonNull SeasonPhaseGroupMapper mapper) {
        super(
                dataUpdater,
                List.of(UpdatePhaseGroupsProcessProvider.class),
                ProcessorOrder.UPDATE_PHASE_UPDATE_GROUPS
        );
        this.mapper = mapper;
    }

    /**
     * Processes a list of season phase groups and converts them into entities. The input list
     * is retrieved from the result map, and phase groups are marked as "in progress" before
     * mapping them to entity objects.
     *
     * @param dataMap   a map of data providers containing data for processing. This parameter is
     *                  ignored in the current implementation.
     * @param resultMap a map of step processors containing intermediate results used for processing.
     *                  This map is expected to provide a list of {@code SeasonPhaseGroup} objects
     *                  under the key {@code UpdatePhaseGroupsProcessorProvider.class}.
     * @return a list of {@code SeasonPhaseGroupEntity} objects resulting from the processing. Returns
     * an empty list if no valid data is found in the input.
     */
    @Override
    protected List<SeasonPhaseGroupEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var groups = getTypedList(resultMap, UpdatePhaseGroupsProcessProvider.class, SeasonPhaseGroup.class);
        if (groups == null || groups.isEmpty()) return List.of();
        var result = TournamentUtils.setInProgressSeasonPhaseGroups(groups);
        return result.stream().map(mapper::toEntity).toList();
    }

}
