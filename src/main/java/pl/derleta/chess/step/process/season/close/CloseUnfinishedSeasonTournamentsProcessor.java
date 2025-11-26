package pl.derleta.chess.step.process.season.close;

import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.reference.StatusEntity;
import pl.derleta.chess.domain.entity.season.SeasonTournamentEntity;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.mapper.season.SeasonTournamentMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.factory.StatusFactory;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.UnfinishedSeasonTournamentProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentProcessUpdater;

import java.util.List;
import java.util.Map;


/**
 * Processor responsible for closing unfinished season tournaments by updating their status to a closed state.
 *
 * <p>This class is a step processor designed to handle the CLOSE_SEASON step. It processes a list of
 * {@link SeasonTournament} objects retrieved from the data map, converts them into their respective
 * {@link SeasonTournamentEntity} representations, updates their status to indicate completion, and
 * returns the updated list.
 *
 * <p>The processor uses a {@link SeasonTournamentMapper} for transforming domain objects into entities
 * and ensures that only a valid and non-empty list of tournaments is processed. If the required provider
 * is not present or the associated data is invalid, it throws an {@link IllegalArgumentException}.
 *
 * <p>This processor extends the abstract {@link AListProcessor}, which provides core functionality for
 * processing and persisting lists of entities.
 * <p>
 * Annotations:
 * - {@link Component}: Marks this class as a Spring component.
 * - {@link StepProcessorFor}: Declares this processor to handle the {@link StepType#CLOSE_SEASON} step.
 * <p>
 * Dependencies:
 * - {@link SeasonTournamentMapper}: Responsible for mapping domain objects to database entities.
 * <p>
 * Constructor Parameters:
 * - {@link SeasonTournamentProcessUpdater}: Used for updating processed entities in the system.
 * - {@link SeasonTournamentMapper}: Provides mapping functionality.
 * <p>
 * Processing Logic:
 * - Expects a key in the data map corresponding to {@code UnfinishedSeasonTournamentProcessorProvider}.
 * - Ensures the associated value is a valid, non-empty list of {@link SeasonTournament} objects.
 * - Converts each {@link SeasonTournament} object into a {@link SeasonTournamentEntity}, updates its status
 * to the closed state using {@link StatusFactory#CLOSED_ENTITY}, and returns the updated list.
 * <p>
 * Errors:
 * - Throws {@link IllegalArgumentException} if the required data key is missing or if its value is invalid.
 * <p>
 * Returns:
 * - A list of {@link SeasonTournamentEntity} objects with their status updated to closed, or an empty list
 * if no valid data is provided.
 */
@Component
@StepProcessorFor(StepType.CLOSE_SEASON)
public class CloseUnfinishedSeasonTournamentsProcessor extends AListProcessor<SeasonTournamentEntity> {

    private final SeasonTournamentMapper mapper;

    public CloseUnfinishedSeasonTournamentsProcessor(SeasonTournamentProcessUpdater updater,
                                                     SeasonTournamentMapper mapper) {
        super(
                updater,
                List.of(UnfinishedSeasonTournamentProcessProvider.class),
                ProcessorOrder.CLOSE_SEASON_CLOSE_UNFINISHED_TOURNAMENTS
        );
        this.mapper = mapper;
    }

    /**
     * Processes a list of {@link SeasonTournament} objects retrieved from the provided data map,
     * converts them into {@link SeasonTournamentEntity}, updates their status to a closed state,
     * and returns the resulting list.
     *
     * @param dataMap   a map containing data providers as keys and their corresponding data
     *                  as values; must include a key associated with {@link UnfinishedSeasonTournamentProcessProvider}
     *                  containing a list of {@link SeasonTournament} objects.
     * @param resultMap a map containing step processors as keys and their results as values,
     *                  used for processing workflows; not directly used in this method.
     * @return a list of {@link SeasonTournamentEntity} objects with an updated closed status.
     * @throws IllegalArgumentException if the data map does not contain the required provider key,
     *                                  or the associated data is not a valid or non-empty list of {@link SeasonTournament}.
     */
    @Override
    protected List<SeasonTournamentEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        // Check if the provider exists in the map
        if (!dataMap.containsKey(UnfinishedSeasonTournamentProcessProvider.class)) {
            throw new IllegalArgumentException("Data must contain List<%s>".formatted(SeasonTournament.class.getSimpleName()));
        }

        Object obj = dataMap.get(UnfinishedSeasonTournamentProcessProvider.class);
        if (!(obj instanceof List<?>) || ((List<?>) obj).isEmpty()) {
            // Return an empty list when the list is empty
            return List.of();
        }

        List<SeasonTournament> items = getTypedList(dataMap, UnfinishedSeasonTournamentProcessProvider.class, SeasonTournament.class);
        StatusEntity statusEntity = StatusFactory.CLOSED_ENTITY;
        List<SeasonTournamentEntity> entities = items.stream()
                .map(mapper::toEntity)
                .toList();
        entities.forEach(entity -> entity.setStatus(statusEntity));
        return entities;
    }

}
