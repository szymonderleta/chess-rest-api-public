package pl.derleta.chess.step.process.phase.update;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.model.reference.GameType;
import pl.derleta.chess.domain.model.reference.Rules;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.temp.TempCalendarEvent;
import pl.derleta.chess.mapper.game.GameMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.reference.GameTypeProcessProvider;
import pl.derleta.chess.step.service.provider.reference.RulesProcessProvider;
import pl.derleta.chess.step.service.provider.season.OnlyForProgressivePreviousPhasePlayersProcessProvider;
import pl.derleta.chess.step.service.provider.template.CurrentPhaseTempCalendarEventProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameProcessUpdater;
import pl.derleta.chess.util.GameUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor responsible for creating games during the update phase of a tournament.
 * This processor is triggered for the START_MONTH step type and processes data
 * to generate a list of `GameEntity` objects.
 */
@Component
@StepProcessorFor(StepType.START_MONTH)
public class UpdatePhaseCreateGamesProcessor extends AListProcessor<GameEntity> {

    private final GameMapper mapper;

    public UpdatePhaseCreateGamesProcessor(@NonNull GameProcessUpdater dataUpdater,
                                           @NonNull GameMapper mapper) {
        super(
                dataUpdater,
                List.of(GameTypeProcessProvider.class, RulesProcessProvider.class,
                        CurrentPhaseTempCalendarEventProcessProvider.class, OnlyForProgressivePreviousPhasePlayersProcessProvider.class),
                List.of(UpdatePhaseCreateGroupPlayersProcessor.class),
                ProcessorOrder.UPDATE_PHASE_CREATE_GAMES
        );
        this.mapper = mapper;
    }

    /**
     * Processes the provided data maps to generate a list of `GameEntity` objects.
     *
     * @param dataMap   a map containing data providers and their corresponding data.
     * @param resultMap a map containing step processors and their corresponding results.
     * @return a list of `GameEntity` objects created based on the provided data.
     * @throws NullPointerException if any required data (game types, rules, calendar events, or group players) is null.
     */
    @Override
    protected List<GameEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {

        var gameTypes = getTypedList(dataMap, GameTypeProcessProvider.class, GameType.class);
        var rules = getTypedList(dataMap, RulesProcessProvider.class, Rules.class);
        var tempCalendar = getTypedList(dataMap, CurrentPhaseTempCalendarEventProcessProvider.class, TempCalendarEvent.class);
        var groupPlayers = getTypedList(resultMap, UpdatePhaseCreateGroupPlayersProcessor.class, SeasonGroupPlayer.class);
        var previousProgressivePlayers = getTypedList(resultMap, OnlyForProgressivePreviousPhasePlayersProcessProvider.class, SeasonGroupPlayer.class);

        Objects.requireNonNull(gameTypes, "GameType collection data cannot be null");
        Objects.requireNonNull(rules, "Rules collection data cannot be null");
        Objects.requireNonNull(tempCalendar, "TempCalendarEvent data cannot be null");
        Objects.requireNonNull(groupPlayers, "SeasonGroupPlayer list data cannot be null");

        var result = GameUtils.buildPhaseGames(groupPlayers, gameTypes, rules, tempCalendar, previousProgressivePlayers);
        return result.stream().map(mapper::toEntity).toList();
    }

}
