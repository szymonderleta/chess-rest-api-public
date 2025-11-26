package pl.derleta.chess.step.process.phase.create;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.season.SeasonPhaseGroupEntity;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.model.view.VNationalityCount;
import pl.derleta.chess.mapper.season.SeasonPhaseGroupMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.view.VNationalityCountProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonPhaseGroupProcessUpdater;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor implementation for the CREATE_PHASES step. This processor is responsible
 * for constructing season phase groups based on tournament phase data and nationality counts.
 * <p>
 * The processor uses `SeasonPhaseGroupProcessUpdater` for persistence operations and
 * interacts with the processing pipeline to retrieve relevant data produced by earlier
 * processors, including nationality counts and tournament phases.
 * <p>
 * It relies on the `TournamentUtils#buildSeasonPhaseGroups` utility method to generate
 * the season phase groups and uses `SeasonPhaseGroupMapper` to map these groups
 * to the entity representation before saving to the database.
 * <p>
 * This processor executes in the context of a specific processing step order defined by
 * `ProcessorOrder.CREATE_PHASES_CREATE_GROUPS` and is composed after the completion of
 * processors for the creation of nationality counts and phases.
 * <p>
 * Annotations:
 * - `@Component` marks this class as a Spring-managed bean.
 * - `@StepProcessorFor` associates this processor with the `StepType.CREATE_PHASES` step.
 * <p>
 * Inherits:
 * - `AListProcessor` providing basic list processing capabilities tailored for
 * `SeasonPhaseGroupEntity`.
 */
@Component
@StepProcessorFor(StepType.CREATE_PHASES)
public class CreateSeasonGroupsProcessor extends AListProcessor<SeasonPhaseGroupEntity> {

    private final SeasonPhaseGroupMapper mapper;

    public CreateSeasonGroupsProcessor(@NonNull SeasonPhaseGroupProcessUpdater dataUpdater,
                                       @NonNull SeasonPhaseGroupMapper mapper) {
        super(
                dataUpdater,
                List.of(VNationalityCountProcessProvider.class),
                List.of(CreateSeasonPhasesProcessor.class),
                ProcessorOrder.CREATE_PHASES_CREATE_GROUPS
        );
        this.mapper = mapper;
    }

    /**
     * Processes the input data maps to generate a list of {@code SeasonPhaseGroupEntity} objects.
     * This method retrieves necessary data, including nationality counts and tournament phases,
     * constructs season phase groups, and maps them to their entity representations.
     *
     * @param dataMap   a map containing data from various {@code DataProvider} implementations.
     *                  The method expects specific keys and associated data:
     *                  - Key: {@code VNationalityCountProcessorProvider.class}, Value: a list of {@code VNationalityCount} objects.
     *                  - Key: {@code CreateSeasonPhasesProcessor.class}, Value: a list of {@code SeasonTournamentPhase} objects.
     * @param resultMap a map containing results from previous {@code StepProcessor} executions.
     *                  The method accesses this map to retrieve additional processing results if needed.
     * @return a list of {@code SeasonPhaseGroupEntity} instances representing the processed season phase groups.
     * The entities are populated based on the constructed season phase groups and mapped using the provided mapper.
     * @throws NullPointerException     if the list of {@code SeasonTournamentPhase} retrieved from the {@code dataMap} is null.
     * @throws IllegalArgumentException if the expected data in the {@code dataMap} is missing or of incorrect type.
     */
    @Override
    protected List<SeasonPhaseGroupEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        List<VNationalityCount> nationalityCounts = getTypedList(dataMap, VNationalityCountProcessProvider.class, VNationalityCount.class);
        List<SeasonTournamentPhase> phases = getTypedList(dataMap, CreateSeasonPhasesProcessor.class, SeasonTournamentPhase.class);
        Objects.requireNonNull(phases, "Season Tournament Phases list cannot be null");
        var result = TournamentUtils.buildSeasonPhaseGroups(phases, nationalityCounts);
        return result.stream().map(mapper::toEntity).toList();
    }

}
