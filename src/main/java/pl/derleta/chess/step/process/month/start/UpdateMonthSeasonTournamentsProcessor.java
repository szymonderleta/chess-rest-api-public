package pl.derleta.chess.step.process.month.start;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.season.SeasonTournamentEntity;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.mapper.season.SeasonTournamentMapper;
import pl.derleta.chess.mapper.season.SeasonTournamentPhaseMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.MonthlyTournamentProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentProcessUpdater;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.Map;


/**
 * Processor implementation responsible for handling the start of a new calendar month
 * by updating season tournament phases. It fetches, processes, and saves the relevant
 * season tournament phase data for the month.
 * <p>
 * This class extends the {@link AListProcessor} abstract base class to leverage its framework
 * for handling lists of data objects. It is specifically tailored to process
 * {@link SeasonTournamentPhaseEntity} objects through the processing pipeline.
 * <p>
 * The processor is annotated with {@link StepProcessorFor} to associate it with the
 * {@link StepType#START_MONTH} step type and is registered as a Spring component via the
 * {@link Component} annotation.
 * <p>
 * The processing logic in this class includes:
 * - Retrieving relevant season tournament data from the provided data maps.
 * - Filtering and updating the state of in-progress season tournament phases.
 * - Transforming the processed phases into entity objects using the {@link SeasonTournamentPhaseMapper}.
 * <p>
 * Constructor Details:
 * - {@code SeasonTournamentPhaseProcessUpdater} is used to handle save operations for processed data.
 * - {@code SeasonTournamentPhaseMapper} is used to map domain objects to their entity counterparts.
 * <p>
 * The execution order of this processor in the pipeline is determined by
 * {@link ProcessorOrder#START_MONTH_UPDATE_TOURNAMENTS}.
 */
@Component
@StepProcessorFor(StepType.START_MONTH)
public class UpdateMonthSeasonTournamentsProcessor extends AListProcessor<SeasonTournamentEntity> {

    private final SeasonTournamentMapper mapper;

    public UpdateMonthSeasonTournamentsProcessor(@NonNull SeasonTournamentProcessUpdater dataUpdater,
                                                 @NonNull SeasonTournamentMapper mapper) {
        super(
                dataUpdater,
                List.of(MonthlyTournamentProcessProvider.class),
                ProcessorOrder.START_MONTH_UPDATE_TOURNAMENTS
        );
        this.mapper = mapper;
    }

    /**
     * Processes a list of season tournament phases by retrieving data from the given maps,
     * filtering for in-progress phases, and transforming them into entity objects.
     *
     * @param dataMap   a map containing data provided by various {@code DataProvider} implementations, where
     *                  the key is the class of the {@code DataProvider} and the value is the associated data.
     * @param resultMap a map containing results from previously executed {@code StepProcessor} implementations,
     *                  where the key is the class of the {@code StepProcessor} and the value is the associated result data.
     * @return a {@code List} of {@code SeasonTournamentPhaseEntity} objects after processing,
     * or an empty list if no valid phases are found.
     */
    @Override
    protected List<SeasonTournamentEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var phases = getTypedList(dataMap, MonthlyTournamentProcessProvider.class, SeasonTournament.class);
        if (phases == null || phases.isEmpty()) return List.of();
        var result = TournamentUtils.setInProgressSeasonTournaments(phases);
        return result.stream().map(mapper::toEntity).toList();
    }

}
