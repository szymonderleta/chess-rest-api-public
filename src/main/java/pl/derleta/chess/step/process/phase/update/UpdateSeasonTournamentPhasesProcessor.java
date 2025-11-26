package pl.derleta.chess.step.process.phase.update;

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
import pl.derleta.chess.step.service.provider.season.UpdatePhaseProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentPhaseProcessUpdater;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * A processor responsible for handling the creation of tournament phases for a season.
 * This class extends {@code AItemProcessor} to process and update items of type
 * {@code SeasonTournamentPhaseEntity}.
 * <p>
 * The main purpose of this processor is to update the status of a
 * {@code SeasonTournamentPhase} object to "in progress" and convert it into
 * a {@code SeasonTournamentPhaseEntity} for further processing in the pipeline.
 * <p>
 * This processor is annotated with {@code StepProcessorFor} to indicate that it
 * is associated with the {@code CREATE_PHASES} step type.
 * <p>
 * Dependencies:
 * - {@link SeasonTournamentPhaseMapper}: Responsible for mapping a
 * {@code SeasonTournamentPhase} object to a {@code SeasonTournamentPhaseEntity}.
 * - {@link SeasonTournamentPhaseProcessUpdater}: Handles the saving of updated data.
 * <p>
 * This processor uses the following:
 * - Input data provided by {@code UpdatePhaseProcessorProvider}.
 * - Processing order specified by {@code ProcessorOrder.UPDATE_PHASE_UPDATE_PHASE}.
 */
@Component
@StepProcessorFor(StepType.CREATE_PHASES)
public class UpdateSeasonTournamentPhasesProcessor extends AItemProcessor<SeasonTournamentPhaseEntity> {

    private final SeasonTournamentPhaseMapper mapper;

    public UpdateSeasonTournamentPhasesProcessor(@NonNull SeasonTournamentPhaseProcessUpdater dataUpdater,
                                                 @NonNull SeasonTournamentPhaseMapper mapper) {
        super(
                dataUpdater,
                List.of(UpdatePhaseProcessProvider.class),
                ProcessorOrder.UPDATE_PHASE_UPDATE_PHASE
        );
        this.mapper = mapper;
    }


    /**
     * Processes an item by updating the status of a {@link SeasonTournamentPhase} object to "in progress"
     * and mapping it to a {@link SeasonTournamentPhaseEntity} entity.
     *
     * @param dataMap   a map containing data providers, where the key is a subclass of {@link DataProvider}
     *                  and the value is the corresponding data object. Must not be null.
     * @param resultMap a map containing the results from previous step processors, where the key is a subclass
     *                  of {@link StepProcessor} and the value represents the result data. Must not be null.
     * @return a {@link SeasonTournamentPhaseEntity} representing the updated phase with "in progress" status.
     * @throws NullPointerException if the phase retrieved from the data map is null.
     */
    @Override
    protected SeasonTournamentPhaseEntity processItem(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var phase = getTypedItem(dataMap, UpdatePhaseProcessProvider.class, SeasonTournamentPhase.class);
        Objects.requireNonNull(phase, "SeasonTournamentPhase cannot be null");
        var result = phase.withInProgressStatus();
        return mapper.toEntity(result);
    }

}
