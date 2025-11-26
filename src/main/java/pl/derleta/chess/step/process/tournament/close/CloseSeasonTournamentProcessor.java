package pl.derleta.chess.step.process.tournament.close;

import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.season.SeasonTournamentEntity;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.mapper.season.SeasonTournamentMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.factory.StatusFactory;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AItemProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.CurrentTournamentProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentProcessUpdater;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor for closing a season tournament.
 * This class is responsible for processing the closing of a season tournament
 * by updating its status and timestamp. It extends the AItemProcessor class
 * and is annotated as a Spring component.
 */
@Component
@StepProcessorFor(StepType.CLOSE_TOURNAMENT)
public class CloseSeasonTournamentProcessor extends AItemProcessor<SeasonTournamentEntity> {

    /**
     * Mapper for converting between SeasonTournament and SeasonTournamentEntity.
     */
    private final SeasonTournamentMapper mapper;

    /**
     * Constructs a CloseSeasonTournamentProcessor with the specified updater and mapper.
     *
     * @param updater the updater responsible for updating the tournament process
     * @param mapper  the mapper for converting between domain and entity objects
     */
    public CloseSeasonTournamentProcessor(SeasonTournamentProcessUpdater updater,
                                          SeasonTournamentMapper mapper) {
        super(
                updater,
                List.of(CurrentTournamentProcessProvider.class),
                ProcessorOrder.CLOSE_TOURNAMENT_CLOSE_TOURNAMENT
        );
        this.mapper = mapper;
    }

    /**
     * Processes the closing of a season tournament.
     * Retrieves the tournament data from the data map, ensures it is not null,
     * updates its status to "finished", sets the current timestamp, and converts
     * it to an entity.
     *
     * @param dataMap   a map containing data providers and their associated data
     * @param resultMap a map containing step processors and their results
     * @return the updated SeasonTournamentEntity
     * @throws NullPointerException if the tournament data is null
     */
    @Override
    protected SeasonTournamentEntity processItem(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var tournament = getTypedItem(dataMap, CurrentTournamentProcessProvider.class, SeasonTournament.class);
        Objects.requireNonNull(tournament, "SeasonTournament cannot be null");
        Timestamp now = new Timestamp(System.currentTimeMillis());
        var entity = mapper.toEntity(tournament);
        entity.setStatus(StatusFactory.FINISHED_ENTITY);
        entity.setUpdatedAt(now);
        return entity;
    }

}
