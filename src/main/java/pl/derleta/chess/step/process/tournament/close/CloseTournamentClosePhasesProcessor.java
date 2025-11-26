package pl.derleta.chess.step.process.tournament.close;

import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.mapper.season.SeasonTournamentPhaseMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.factory.StatusFactory;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.UnfinishedTournamentPhaseProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentPhaseProcessUpdater;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor for closing tournament phases. This class is responsible for processing
 * a list of unfinished tournament phases and updating their status to "closed".
 * It extends the {@code AListProcessor} class and is annotated as a Spring component
 * and a step processor for the {@code CLOSE_TOURNAMENT} step type.
 */
@Component
@StepProcessorFor(StepType.CLOSE_TOURNAMENT)
public class CloseTournamentClosePhasesProcessor extends AListProcessor<SeasonTournamentPhaseEntity> {

    /**
     * Mapper for converting between {@code SeasonTournamentPhase} models and entities.
     */
    private final SeasonTournamentPhaseMapper mapper;

    /**
     * Constructs a new instance of the processor with the specified updater and mapper.
     *
     * @param updater the updater responsible for applying changes to the tournament phases
     * @param mapper  the mapper for converting between models and entities
     */
    public CloseTournamentClosePhasesProcessor(SeasonTournamentPhaseProcessUpdater updater,
                                               SeasonTournamentPhaseMapper mapper) {
        super(
                updater,
                List.of(UnfinishedTournamentPhaseProcessProvider.class),
                ProcessorOrder.CLOSE_TOURNAMENT_CLOSE_PHASES
        );
        this.mapper = mapper;
    }

    /**
     * Processes a list of unfinished tournament phases, updating their status to "closed"
     * and setting the current timestamp as the update time.
     *
     * @param dataMap   a map containing data providers and their associated data
     * @param resultMap a map containing step processors and their results
     * @return a list of {@code SeasonTournamentPhaseEntity} objects with updated statuses
     * @throws NullPointerException if the list of games is {@code null}
     */
    @Override
    protected List<SeasonTournamentPhaseEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var games = getTypedList(dataMap, UnfinishedTournamentPhaseProcessProvider.class, SeasonTournamentPhase.class);
        Objects.requireNonNull(games, "Collection might be empty but cannot be null");
        Timestamp now = new Timestamp(System.currentTimeMillis());
        return games.stream()
                .map(mapper::toEntity)
                .peek(entity -> {
                    entity.setStatus(StatusFactory.CLOSED_ENTITY);
                    entity.setUpdatedAt(now);
                })
                .toList();
    }

}
