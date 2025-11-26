package pl.derleta.chess.step.process.phase.update;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.mapper.season.SeasonGroupPlayerMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.PreviousPhasePlayersProcessProvider;
import pl.derleta.chess.step.service.provider.template.PreviousTempTournamentPhaseProcessProvider;
import pl.derleta.chess.step.service.raw.season.RawSeasonGroupPlayerProcessUpdater;
import pl.derleta.chess.util.tournament.GroupPlayerUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor responsible for creating group players for the next phase of a tournament.
 * This processor extends the AListProcessor to handle a list of SeasonGroupPlayerEntity objects.
 * It retrieves data from the previous phase and current groups, processes it, and maps the result to entities.
 */
@Component
@StepProcessorFor(StepType.CREATE_PHASES)
public class UpdatePhaseCreateGroupPlayersProcessor extends AListProcessor<SeasonGroupPlayerEntity> {

    /**
     * Mapper for converting between SeasonGroupPlayer model and entity.
     */
    private final SeasonGroupPlayerMapper mapper;

    /**
     * Constructs the processor with the required dependencies.
     *
     * @param dataUpdater the updater responsible for processing raw data
     * @param mapper      the mapper for converting between model and entity
     */
    public UpdatePhaseCreateGroupPlayersProcessor(@NonNull RawSeasonGroupPlayerProcessUpdater dataUpdater,
                                                  @NonNull SeasonGroupPlayerMapper mapper) {
        super(
                dataUpdater,
                List.of(PreviousPhasePlayersProcessProvider.class, PreviousTempTournamentPhaseProcessProvider.class),
                List.of(UpdateSeasonPhaseGroupsProcessor.class),
                ProcessorOrder.UPDATE_PHASE_UPDATE_GROUP_PLAYERS
        );
        this.mapper = mapper;
    }

    /**
     * Processes the list of group players for the next phase.
     * Retrieves data from the previous phase and current groups, validates it, and builds the group players.
     *
     * @param dataMap   a map containing data provided by other processors
     * @param resultMap a map containing results from other processors
     * @return a list of SeasonGroupPlayerEntity objects representing the group players for the next phase
     * @throws NullPointerException if the previous group players or current groups are null
     */
    @Override
    protected List<SeasonGroupPlayerEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var previousGroupPlayers = getTypedList(dataMap, PreviousPhasePlayersProcessProvider.class, SeasonGroupPlayer.class);
        var currentGroups = getTypedList(resultMap, UpdateSeasonPhaseGroupsProcessor.class, SeasonPhaseGroup.class);
        var previousTempPhase = getTypedItem(dataMap, PreviousTempTournamentPhaseProcessProvider.class, TempTournamentPhase.class);
        Objects.requireNonNull(previousGroupPlayers, "SeasonGroupPlayer collection data cannot be null");
        Objects.requireNonNull(currentGroups, "SeasonPhaseGroup collection data cannot be null");
        var result = GroupPlayerUtils.buildGroupPlayersForNextGroup(currentGroups, previousGroupPlayers, previousTempPhase);
        return result.stream().map(mapper::toEntity).toList();
    }

}
