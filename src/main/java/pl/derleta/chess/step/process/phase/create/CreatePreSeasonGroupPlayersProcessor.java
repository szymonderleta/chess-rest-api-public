package pl.derleta.chess.step.process.phase.create;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.mapper.season.SeasonGroupPlayerMapper;
import pl.derleta.chess.step.base.domain.model.PreviousSeasonGroupPlayerModel;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.model.PreSeasonGroupPlayerProcessProvider;
import pl.derleta.chess.step.service.raw.season.RawSeasonGroupPlayerProcessUpdater;
import pl.derleta.chess.util.tournament.GroupPlayerUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor responsible for creating pre-season group players and mapping them to their corresponding
 * database entities. This class implements the logic for processing data related to pre-season group
 * players and their associations with phases in tournaments or leagues.
 * <p>
 * This processor is registered for execution during the specific step type {@code CREATE_PHASES}.
 * <p>
 * The processing involves:
 * - Extracting data provided by {@code PreSeasonGroupPlayerProcessProvider}.
 * - Integrating results from {@code CreateSeasonPhasesProcessor}.
 * - Generating and mapping entities of type {@code SeasonGroupPlayerEntity}.
 * <p>
 * The processor uses a mapper for transforming the processed objects to their database-compatible
 * representations and delegates persistence operations to an associated {@code DataUpdater}.
 * <p>
 * Annotations:
 * - {@code @Component}: Registers this class as a Spring-managed component.
 * - {@code @StepProcessorFor(StepType.CREATE_PHASES)}: Associates the processor with the "Create Phases" step type.
 */
@Component
@StepProcessorFor(StepType.CREATE_PHASES)
public class CreatePreSeasonGroupPlayersProcessor extends AListProcessor<SeasonGroupPlayerEntity> {

    private final SeasonGroupPlayerMapper mapper;

    public CreatePreSeasonGroupPlayersProcessor(@NonNull RawSeasonGroupPlayerProcessUpdater dataUpdater,
                                                @NonNull SeasonGroupPlayerMapper mapper) {
        super(
                dataUpdater,
                List.of(PreSeasonGroupPlayerProcessProvider.class),
                List.of(CreateSeasonGroupsProcessor.class),
                ProcessorOrder.CREATE_PHASES_CREATE_GROUP_PLAYERS
        );
        this.mapper = mapper;
    }

    /**
     * Processes a list of {@code SeasonGroupPlayerEntity} based on data retrieved from provided maps.
     * This method combines pre-season group player data and season phase groups to construct
     * a list of entities, which are then mapped to their database representations.
     *
     * @param dataMap   a map containing data providers and their respective data objects. Expected to include
     *                  {@code PreSeasonGroupPlayerProcessProvider} as a key mapped to {@code PreviousSeasonGroupPlayerModel}.
     * @param resultMap a map containing step processors and their resulting data objects. Expected to include
     *                  {@code CreateSeasonPhasesProcessor} as a key mapped to a list of {@code SeasonPhaseGroup}.
     * @return a list of {@code SeasonGroupPlayerEntity} objects representing processed pre-season group player data.
     * @throws NullPointerException if any required data object is missing in the provided maps.
     */
    @Override
    protected List<SeasonGroupPlayerEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var preseasonGroupPlayerData = getTypedItem(dataMap, PreSeasonGroupPlayerProcessProvider.class, PreviousSeasonGroupPlayerModel.class);
        var groups = getTypedList(resultMap, CreateSeasonPhasesProcessor.class, SeasonPhaseGroup.class);
        Objects.requireNonNull(preseasonGroupPlayerData, "PreSeasonGroupPlayerModel data cannot be null");
        Objects.requireNonNull(groups, "SeasonPhaseGroup collection data cannot be null");
        var result = GroupPlayerUtils.buildPreSeasonPhaseGroups(preseasonGroupPlayerData, groups);
        return result.stream().map(mapper::toEntity).toList();
    }

}
