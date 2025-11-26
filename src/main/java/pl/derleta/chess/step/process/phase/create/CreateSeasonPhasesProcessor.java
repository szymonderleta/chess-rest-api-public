package pl.derleta.chess.step.process.phase.create;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.mapper.season.SeasonTournamentPhaseMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.SeasonTournamentProcessProvider;
import pl.derleta.chess.step.service.provider.template.TempTournamentPhaseProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentPhaseProcessUpdater;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;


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
@StepProcessorFor(StepType.CREATE_PHASES)
public class CreateSeasonPhasesProcessor extends AListProcessor<SeasonTournamentPhaseEntity> {

    private final SeasonTournamentPhaseMapper mapper;

    public CreateSeasonPhasesProcessor(@NonNull SeasonTournamentPhaseProcessUpdater dataUpdater,
                                       @NonNull SeasonTournamentPhaseMapper mapper) {
        super(
                dataUpdater,
                List.of(SeasonTournamentProcessProvider.class, TempTournamentPhaseProcessProvider.class),
                ProcessorOrder.CREATE_PHASES_CREATE_PHASES
        );
        this.mapper = mapper;
    }

    /**
     * Processes a list of season tournaments and their associated temporary tournament phase data
     * to generate a list of season tournament phase entities.
     *
     * @param dataMap   a map containing data providers and their respective data. It is expected to contain
     *                  data for {@code SeasonTournamentProcessProvider} and {@code TempTournamentPhaseProcessProvider}.
     * @param resultMap a map containing step processors and their corresponding results.
     * @return a list of {@code SeasonTournamentPhaseEntity} objects, built and mapped from the given season
     * tournaments and temporary tournament phase data.
     * @throws NullPointerException if the list of season tournaments retrieved from the {@code dataMap} is null.
     */
    @Override
    protected List<SeasonTournamentPhaseEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        List<SeasonTournament> tournaments = getTypedList(dataMap, SeasonTournamentProcessProvider.class, SeasonTournament.class);
        var templateData = getTypedList(dataMap, TempTournamentPhaseProcessProvider.class, TempTournamentPhase.class);
        Objects.requireNonNull(tournaments, "Season Tournaments list cannot be null");
        var result = TournamentUtils.buildSeasonTournamentPhases(tournaments, templateData);
        return result.stream().map(mapper::toEntity).toList();
    }

}
