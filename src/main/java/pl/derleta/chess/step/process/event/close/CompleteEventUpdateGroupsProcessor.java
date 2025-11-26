package pl.derleta.chess.step.process.event.close;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.mapper.season.SeasonGroupPlayerMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.EventGamesProcessProvider;
import pl.derleta.chess.step.service.provider.season.EventGroupPlayersProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonGroupPlayerProcessUpdater;
import pl.derleta.chess.util.tournament.GroupPlayerUtils;

import java.util.List;
import java.util.Map;


/**
 * Processor implementation for updating group players during the COMPLETE_EVENT step.
 * This class extends the AListProcessor to handle the processing of SeasonGroupPlayerEntity
 * objects based on the provided data and result maps.
 */
@Component
@StepProcessorFor(StepType.COMPLETE_EVENT)
public class CompleteEventUpdateGroupsProcessor extends AListProcessor<SeasonGroupPlayerEntity> {

    /**
     * Mapper for converting between SeasonGroupPlayer and SeasonGroupPlayerEntity objects.
     */
    private final SeasonGroupPlayerMapper mapper;

    /**
     * Constructs a new CompleteEventUpdateGroupsProcessor.
     *
     * @param dataUpdater The updater responsible for persisting group player data.
     * @param mapper      The mapper used to convert domain models to entities.
     */
    public CompleteEventUpdateGroupsProcessor(@NonNull SeasonGroupPlayerProcessUpdater dataUpdater,
                                              @NonNull SeasonGroupPlayerMapper mapper) {
        super(
                dataUpdater,
                List.of(EventGroupPlayersProcessProvider.class, EventGamesProcessProvider.class),
                ProcessorOrder.COMPLETE_EVENT_UPDATE_PLAYERS
        );
        this.mapper = mapper;
    }

    /**
     * Processes the list of group players based on the provided data and result maps.
     *
     * @param dataMap   A map containing data providers and their corresponding data.
     * @param resultMap A map containing step processors and their corresponding results.
     * @return A list of SeasonGroupPlayerEntity objects representing the updated group players.
     */
    @Override
    protected List<SeasonGroupPlayerEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var groupPlayers = getTypedList(dataMap, CompleteEventUpdateGamesProcessor.class, SeasonGroupPlayer.class);
        // Games are loaded from dataMap EventGamesProcessProvider.class, because CompleteEventUpdateGamesProcessor.class contains only pc vs. pc games
        var games = getTypedList(dataMap, EventGamesProcessProvider.class, Game.class);
        if (groupPlayers == null || games == null) return List.of();

        var result = GroupPlayerUtils.updateGroupPlayers(groupPlayers, games);
        return result.stream().map(mapper::toEntity).toList();
    }
}
