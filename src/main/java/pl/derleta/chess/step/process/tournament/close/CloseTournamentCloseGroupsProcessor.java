package pl.derleta.chess.step.process.tournament.close;

import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.season.SeasonPhaseGroupEntity;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.mapper.season.SeasonPhaseGroupMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.factory.StatusFactory;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.UnfinishedTournamentGroupProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonPhaseGroupProcessUpdater;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor for closing tournament groups. This class is responsible for processing
 * a list of unfinished tournament groups and updating their status to "closed".
 * It extends the {@code AListProcessor} class and is annotated as a Spring component
 * and a step processor for the {@code CLOSE_TOURNAMENT} step type.
 */
@Component
@StepProcessorFor(StepType.CLOSE_TOURNAMENT)
public class CloseTournamentCloseGroupsProcessor extends AListProcessor<SeasonPhaseGroupEntity> {

    /**
     * Mapper for converting between {@code SeasonPhaseGroup} models and entities.
     */
    private final SeasonPhaseGroupMapper mapper;

    /**
     * Constructs a new instance of the processor with the specified updater and mapper.
     *
     * @param updater the updater responsible for applying changes to the tournament groups
     * @param mapper  the mapper for converting between models and entities
     */
    public CloseTournamentCloseGroupsProcessor(SeasonPhaseGroupProcessUpdater updater,
                                               SeasonPhaseGroupMapper mapper) {
        super(
                updater,
                List.of(UnfinishedTournamentGroupProcessProvider.class),
                ProcessorOrder.CLOSE_TOURNAMENT_CLOSE_GROUPS
        );
        this.mapper = mapper;
    }

    /**
     * Processes a list of unfinished tournament groups, updating their status to "closed"
     * and setting the current timestamp as the update time.
     *
     * @param dataMap   a map containing data providers and their associated data
     * @param resultMap a map containing step processors and their results
     * @return a list of {@code SeasonPhaseGroupEntity} objects with updated statuses
     * @throws NullPointerException if the list of games is {@code null}
     */
    @Override
    protected List<SeasonPhaseGroupEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var games = getTypedList(dataMap, UnfinishedTournamentGroupProcessProvider.class, SeasonPhaseGroup.class);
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
