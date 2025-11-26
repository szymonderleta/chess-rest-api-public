package pl.derleta.chess.step.process.month.start;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.mapper.season.SeasonGroupPlayerMapper;
import pl.derleta.chess.step.base.domain.model.MonthSeasonGroupPlayerModel;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.model.MonthSeasonGroupPlayerProcessProvider;
import pl.derleta.chess.step.service.raw.season.RawSeasonGroupPlayerProcessUpdater;
import pl.derleta.chess.util.tournament.GroupPlayerUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor class responsible for creating phase-specific group players for a given month within a season.
 * This class extends from {@code AListProcessor} to handle list-based processing for entities of type
 * {@code SeasonGroupPlayerEntity}.
 * <p>
 * The processor is annotated with {@code @StepProcessorFor} to indicate it handles the {@code CREATE_PHASES}
 * step within the processing pipeline. It leverages a mapper for entity transformation and defines processing
 * logic to bridge data from upstream processors to the desired domain model entities.
 * <p>
 * Key Responsibilities:
 * - Retrieves input data from upstream providers and prior processors using designated keys.
 * - Validates and transforms the input data into entities of type {@code SeasonGroupPlayerEntity}.
 * - Maps the transformed data into entities using a given mapper.
 * - Processes the list of transformed entities for further steps or persistence.
 * <p>
 * The processor's position and execution order within the pipeline are determined by its associated
 * {@code ProcessorOrder}.
 */
@Component
@StepProcessorFor(StepType.START_MONTH)
public class CreateMonthSeasonPlayersProcessor extends AListProcessor<SeasonGroupPlayerEntity> {

    private final SeasonGroupPlayerMapper mapper;

    public CreateMonthSeasonPlayersProcessor(@NonNull RawSeasonGroupPlayerProcessUpdater dataUpdater,
                                             @NonNull SeasonGroupPlayerMapper mapper) {
        super(
                dataUpdater,
                List.of(MonthSeasonGroupPlayerProcessProvider.class),
                List.of(UpdateMonthSeasonGroupsProcessor.class),
                ProcessorOrder.CREATE_PHASES_CREATE_GROUP_PLAYERS
        );
        this.mapper = mapper;
    }

    /**
     * Processes a list by transforming data from the input maps into entities.
     * This method retrieves specific data from the provided data maps, validates it,
     * and performs the necessary transformations and mappings to produce a list of {@code SeasonGroupPlayerEntity}.
     *
     * @param dataMap   a map containing data provided by instances of {@code DataProvider}, keyed by their class type. Must not be null.
     * @param resultMap a map containing results from previous processors, keyed by their processor class type. Must not be null.
     * @return a list of transformed {@code SeasonGroupPlayerEntity} objects derived from the provided data.
     * @throws NullPointerException if required, data is missing in the provided maps.
     */
    @Override
    protected List<SeasonGroupPlayerEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var monthGroupPlayerData = getTypedItem(dataMap, MonthSeasonGroupPlayerProcessProvider.class, MonthSeasonGroupPlayerModel.class);
        var groups = getTypedList(resultMap, UpdateMonthSeasonGroupsProcessor.class, SeasonPhaseGroup.class);
        Objects.requireNonNull(monthGroupPlayerData, "MonthSeasonGroupPlayerModel data cannot be null");
        Objects.requireNonNull(groups, "SeasonPhaseGroup collection data cannot be null");
        var result = GroupPlayerUtils.buildMonthSeasonPhaseGroups(monthGroupPlayerData, groups);
        return result.stream().map(mapper::toEntity).toList();
    }

}
