package pl.derleta.chess.step.process.season.close;

import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.reference.StatusEntity;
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
import pl.derleta.chess.step.service.provider.season.UnfinishedSeasonPhaseProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentPhaseProcessUpdater;

import java.util.List;
import java.util.Map;


/**
 * Processor responsible for closing unfinished tournament phases during the closure of a season.
 * This class is annotated with {@code @Component} to indicate that it is a Spring component
 * and with {@code @StepProcessorFor(StepType.CLOSE_SEASON)} to specify its association with the
 * CLOSE_SEASON step type.
 * <p>
 * It extends the {@link AListProcessor} abstract class, leveraging the base functionality
 * of list processing while providing specific implementations for handling {@link SeasonTournamentPhaseEntity}.
 * <p>
 * Key responsibilities include:
 * - Retrieving unfinished season tournament phases from the input data map.
 * - Converting the unfinished phases into entities and assigning them the "closed" status.
 * - Returning the processed list of entities.
 * <p>
 * Dependencies:
 * - {@link SeasonTournamentPhaseMapper} for transforming domain objects into entities.
 * - {@link SeasonTournamentPhaseProcessUpdater} for saving processed entities.
 */
@Component
@StepProcessorFor(StepType.CLOSE_SEASON)
public class CloseUnfinishedSeasonPhasesProcessor extends AListProcessor<SeasonTournamentPhaseEntity> {

    private final SeasonTournamentPhaseMapper mapper;

    public CloseUnfinishedSeasonPhasesProcessor(SeasonTournamentPhaseProcessUpdater updater,
                                                SeasonTournamentPhaseMapper mapper) {
        super(
                updater,
                List.of(UnfinishedSeasonPhaseProcessProvider.class),
                ProcessorOrder.CLOSE_SEASON_CLOSE_UNFINISHED_PHASES
        );
        this.mapper = mapper;
    }

    /**
     * Processes a list of {@link SeasonTournamentPhase} instances by converting them into entities,
     * assigning a closed status to each, and then returning the processed list.
     *
     * @param dataMap   a map containing data providers as keys and their corresponding data as values.
     *                  It must include a key of type {@link UnfinishedSeasonPhaseProcessProvider}
     *                  with a value which is a non-empty list of {@link SeasonTournamentPhase} objects.
     * @param resultMap a map containing step processors as keys and their respective result data as values.
     *                  This method does not use the result map.
     * @return a list of {@link SeasonTournamentPhaseEntity} instances with their status set to "closed".
     * Returns an empty list if the input list is empty.
     * @throws IllegalArgumentException if the data map does not contain a valid list of
     *                                  {@link SeasonTournamentPhase} objects under the expected key.
     */
    @Override
    protected List<SeasonTournamentPhaseEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        // Check if the provider exists in the map
        if (!dataMap.containsKey(UnfinishedSeasonPhaseProcessProvider.class)) {
            throw new IllegalArgumentException("Data must contain List<%s>".formatted(SeasonTournamentPhase.class.getSimpleName()));
        }

        Object obj = dataMap.get(UnfinishedSeasonPhaseProcessProvider.class);
        if (!(obj instanceof List<?>) || ((List<?>) obj).isEmpty()) {
            // Return an empty list when the list is empty
            return List.of();
        }

        List<SeasonTournamentPhase> items = getTypedList(dataMap, UnfinishedSeasonPhaseProcessProvider.class, SeasonTournamentPhase.class);
        StatusEntity statusEntity = StatusFactory.CLOSED_ENTITY;
        List<SeasonTournamentPhaseEntity> entities = items.stream()
                .map(mapper::toEntity)
                .toList();
        entities.forEach(entity -> entity.setStatus(statusEntity));
        return entities;
    }

}
