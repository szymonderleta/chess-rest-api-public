package pl.derleta.chess.step.process.month.start;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.mapper.season.SeasonTournamentPhaseMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.MonthlyPhaseProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentPhaseProcessUpdater;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.Map;


/**
 * A processor responsible for creating season tournament phases by processing the data
 * associated with season tournaments and their corresponding temporary tournament phases.
 * This class is annotated to act as a step processor for the step type {@code CREATE_PHASES}.
 * It operates within the application's processing pipeline for tournament seasons.
 * <p>
 * The processor utilizes mapped data from {@code SeasonTournamentProcessProvider} and
 * {@code TempTournamentPhaseProcessProvider} to generate a list of {@code SeasonTournamentPhaseEntity}.
 * The data processing pipeline involves data retrieval, transformation, and persistence.
 * <p>
 * The specific processing logic is implemented in the overridden {@code processList} method.
 * <p>
 * Responsibilities:
 * - Retrieve season tournaments and temporary tournament phases from the provided data map.
 * - Transform the retrieved data into a list of season tournament phase entities.
 * - Persist the entities using the associated data updater.
 * <p>
 * An associated mapper of type {@code SeasonTournamentPhaseMapper} is used to transform
 * the processed data into the entity objects.
 */
@Component
@StepProcessorFor(StepType.START_MONTH)
public class UpdateMonthSeasonPhasesProcessor extends AListProcessor<SeasonTournamentPhaseEntity> {

    private final SeasonTournamentPhaseMapper mapper;

    public UpdateMonthSeasonPhasesProcessor(@NonNull SeasonTournamentPhaseProcessUpdater dataUpdater,
                                            @NonNull SeasonTournamentPhaseMapper mapper) {
        super(
                dataUpdater,
                List.of(MonthlyPhaseProcessProvider.class),
                ProcessorOrder.START_MONTH_UPDATE_PHASES
        );
        this.mapper = mapper;
    }

    /**
     * Processes a list of {@code SeasonTournamentPhaseEntity} objects by retrieving, filtering,
     * and mapping data from the given {@code dataMap} and transforms it into a processed list.
     * This method uses data provided by implementations of {@link DataProvider}
     * and outputs transformed results.
     *
     * @param dataMap a map where keys represent classes implementing {@link DataProvider},
     *                and values represent corresponding data objects. Used to retrieve
     *                the necessary data for processing.
     * @param resultMap a map where keys represent classes implementing {@link StepProcessor},
     *                  and values represent intermediary results from other processing steps.
     *                  This may be used for additional context or dependencies during processing.
     * @return a list of {@code SeasonTournamentPhaseEntity} objects that are derived
     *         from the given data map. Returns an empty list if no relevant data is found
     *         or if the input data cannot be processed.
     */
    @Override
    protected List<SeasonTournamentPhaseEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var phases = getTypedList(dataMap, MonthlyPhaseProcessProvider.class, SeasonTournamentPhase.class);
        if (phases == null || phases.isEmpty()) return List.of();
        var result = TournamentUtils.setInProgressSeasonTournamentPhases(phases);
        return result.stream().map(mapper::toEntity).toList();
    }

}
