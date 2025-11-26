package pl.derleta.chess.step.process.phase.close;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.mapper.season.SeasonTournamentPhaseMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AItemProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.CurrentPhaseGroupsProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentPhaseProcessUpdater;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.Map;


/**
 * Processor responsible for handling the "CLOSE_PHASE" step in the tournament phase processing.
 * This processor maps a `SeasonTournamentPhase` model to its corresponding entity after closing the phase.
 */
@Component
@StepProcessorFor(StepType.CLOSE_PHASE)
public class ClosePhaseProcessor extends AItemProcessor<SeasonTournamentPhaseEntity> {

    private final SeasonTournamentPhaseMapper mapper;

    /**
     * Constructs a new instance of the `ClosePhaseProcessor`.
     *
     * @param dataUpdater the updater responsible for updating the tournament phase process data
     * @param mapper the mapper used to convert between `SeasonTournamentPhase` and `SeasonTournamentPhaseEntity`
     */
    public ClosePhaseProcessor(@NonNull SeasonTournamentPhaseProcessUpdater dataUpdater,
                               @NonNull SeasonTournamentPhaseMapper mapper) {
        super(
                dataUpdater,
                List.of(CurrentPhaseGroupsProcessProvider.class),
                ProcessorOrder.CLOSE_PHASE_CLOSE_PHASE
        );
        this.mapper = mapper;
    }

    /**
     * Processes a single item by closing the current tournament phase and mapping the result to an entity.
     *
     * @param dataMap a map containing data providers and their corresponding data
     * @param resultMap a map containing step processors and their corresponding results
     * @return the processed `SeasonTournamentPhaseEntity` or `null` if the phase is not found
     */
    @Override
    protected SeasonTournamentPhaseEntity processItem(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var phase = getTypedItem(dataMap, CurrentPhaseGroupsProcessProvider.class, SeasonTournamentPhase.class);
        if (phase == null) return null;
        var result = TournamentUtils.closeSeasonTournamentPhase(phase);
        return mapper.toEntity(result);
    }

}
