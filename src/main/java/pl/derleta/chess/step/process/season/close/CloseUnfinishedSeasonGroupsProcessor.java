package pl.derleta.chess.step.process.season.close;

import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.reference.StatusEntity;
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
import pl.derleta.chess.step.service.provider.season.UnfinishedSeasonGroupProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonPhaseGroupProcessUpdater;

import java.util.List;
import java.util.Map;


/**
 * Processor class responsible for managing and closing unfinished season phase groups.
 * This processor is invoked during the "CLOSE_SEASON" step to ensure that all unfinished
 * season phase groups are transitioned to a "closed" state. The processing involves
 * mapping provided season phase group data to database entities and updating their status.
 * <p>
 * The processor leverages the {@link AListProcessor} base class to handle the list of data
 * and focuses on processing data relevant to unfinished season groups. It uses the
 * {@link SeasonPhaseGroupMapper} to map domain objects to entities and updates the status
 * field of the entities with a "closed" status.
 * <p>
 * This class is annotated as a Spring Component and is tied to the {@link StepType#CLOSE_SEASON}
 * processing step via the {@link StepProcessorFor} annotation.
 * <p>
 * Primary behaviors include:
 * - Validating that the required data is present in the data map.
 * - Mapping {@link SeasonPhaseGroup} objects to {@link SeasonPhaseGroupEntity}.
 * - Setting the processed entities to a "closed" status.
 * - Ensuring that an empty list is handled appropriately, either by returning an empty output
 * or throwing an exception for invalid data configurations.
 * <p>
 * Dependencies:
 * - {@link SeasonPhaseGroupProcessUpdater}: For updating the processed data.
 * - {@link SeasonPhaseGroupMapper}: For mapping between domain and entity objects.
 */
@Component
@StepProcessorFor(StepType.CLOSE_SEASON)
public class CloseUnfinishedSeasonGroupsProcessor extends AListProcessor<SeasonPhaseGroupEntity> {

    private final SeasonPhaseGroupMapper mapper;

    public CloseUnfinishedSeasonGroupsProcessor(SeasonPhaseGroupProcessUpdater updater,
                                                SeasonPhaseGroupMapper mapper) {
        super(
                updater,
                List.of(UnfinishedSeasonGroupProcessProvider.class),
                ProcessorOrder.CLOSE_SEASON_CLOSE_UNFINISHED_GROUPS
        );
        this.mapper = mapper;
    }

    /**
     * Processes a list of {@link SeasonPhaseGroup} objects provided in the data map, maps them to
     * {@link SeasonPhaseGroupEntity}, and updates their status to a closed state. If the data map
     * does not contain the required data or the list is empty, an empty list is returned.
     *
     * @param dataMap   a map containing the data sources where the key is the class of the provider
     *                  and the value is the data. This must include a list of {@link SeasonPhaseGroup}
     *                  objects keyed by {@link UnfinishedSeasonGroupProcessProvider}.
     * @param resultMap a map containing the results of previously processed steps where the
     *                  key is the class of the step processor and the value is the result.
     *                  This map is not directly used in this method.
     * @return a list of {@link SeasonPhaseGroupEntity} instances with their status set to close.
     * @throws IllegalArgumentException if the required data is missing, not a list, or is empty.
     */
    @Override
    protected List<SeasonPhaseGroupEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        // Check if the provider exists in the map
        if (!dataMap.containsKey(UnfinishedSeasonGroupProcessProvider.class)) {
            throw new IllegalArgumentException("Data must contain List<%s>".formatted(SeasonPhaseGroup.class.getSimpleName()));
        }

        Object obj = dataMap.get(UnfinishedSeasonGroupProcessProvider.class);
        if (!(obj instanceof List<?>) || ((List<?>) obj).isEmpty()) {
            // Return an empty list when the list is empty
            return List.of();
        }

        List<SeasonPhaseGroup> items = getTypedList(dataMap, UnfinishedSeasonGroupProcessProvider.class, SeasonPhaseGroup.class);
        StatusEntity statusEntity = StatusFactory.CLOSED_ENTITY;
        List<SeasonPhaseGroupEntity> entities = items.stream()
                .map(mapper::toEntity)
                .toList();
        entities.forEach(entity -> entity.setStatus(statusEntity));
        return entities;
    }

}
