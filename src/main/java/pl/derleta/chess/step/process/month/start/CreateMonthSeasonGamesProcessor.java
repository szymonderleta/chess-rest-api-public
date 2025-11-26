package pl.derleta.chess.step.process.month.start;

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
import pl.derleta.chess.step.service.provider.template.TempCalendarEventProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameProcessUpdater;
import pl.derleta.chess.util.GameUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * Processor responsible for creating game entities for a given month and season based on
 * input data and results from previous processing steps. This class integrates multiple
 * data providers and mappers to construct and persist a list of game entities.
 * <p>
 * Designed to be executed within a specific processing pipeline step defined by the
 * {@code StepType.START_MONTH} annotation.
 * <p>
 * Extends the {@code AListProcessor<GameEntity>} to handle list-based processing logic
 * specific to this step.
 * <p>
 * Dependencies:
 * - {@link TempCalendarEventProcessProvider}: Provides temporary calendar event data.
 * - {@link RulesProcessProvider}: Supplies game rules data.
 * - {@link GameTypeProcessProvider}: Supplies game type data.
 * - {@link CreateMonthSeasonPlayersProcessor}: Processes and provides group player data
 * for the season.
 * <p>
 * Responsibilities:
 * - Collect input data from data providers and results from prior steps.
 * - Validate the integrity of data before processing.
 * - Generate a list of {@code GameEntity} objects using the {@code GameUtils.buildMonthlyGames} method.
 * - Map the resulting list into an entity form using the {@code GameMapper}.
 * - Return processed data for further saving and context updating in the application workflow.
 * <p>
 * Annotations:
 * - {@code @Component}: Registers this processor as a Spring-managed bean.
 * - {@code @StepProcessorFor(StepType.START_MONTH)}: Indicates the processing step this processor
 * is associated with.
 */
@Component
@StepProcessorFor(StepType.START_MONTH)
public class CreateMonthSeasonGamesProcessor extends AListProcessor<GameEntity> {

    private final GameMapper mapper;

    public CreateMonthSeasonGamesProcessor(@NonNull GameProcessUpdater dataUpdater,
                                           @NonNull GameMapper mapper) {
        super(
                dataUpdater,
                List.of(RulesProcessProvider.class, GameTypeProcessProvider.class, TempCalendarEventProcessProvider.class),
                List.of(CreateMonthSeasonPlayersProcessor.class),
                ProcessorOrder.START_MONTH_CREATE_GAMES
        );
        this.mapper = mapper;
    }

    /**
     * Processes data maps to generate a list of game entities by using various data providers
     * and mapped results through step processors. The method validates the input data and converts
     * the resulting game data into entity format.
     *
     * @param dataMap   a map containing data provided by classes implementing the {@code DataProvider} interface.
     *                  The keys represent the types of data providers, and the values are the associated data objects.
     *                  Must not be null.
     * @param resultMap a map containing intermediate results from classes implementing the {@code StepProcessor} interface.
     *                  The keys represent the types of step processors, and the values are the processed results.
     *                  Must not be null.
     * @return a list of {@code GameEntity} objects created based on provided data and processing results.
     * This list represents the final output of the processing logic.
     * @throws NullPointerException if any required data in the input maps is missing or null.
     */
    @Override
    protected List<GameEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var tempCalendar = getTypedList(dataMap, TempCalendarEventProcessProvider.class, TempCalendarEvent.class);
        var rules = getTypedList(dataMap, RulesProcessProvider.class, Rules.class);
        var gameTypes = getTypedList(dataMap, GameTypeProcessProvider.class, GameType.class);
        var groupPlayers = getTypedList(resultMap, CreateMonthSeasonPlayersProcessor.class, SeasonGroupPlayer.class);

        Objects.requireNonNull(rules, "Rules collection data cannot be null");
        Objects.requireNonNull(gameTypes, "GameType collection data cannot be null");
        Objects.requireNonNull(tempCalendar, "TempCalendarEvent data cannot be null");
        Objects.requireNonNull(groupPlayers, "SeasonGroupPlayer list data cannot be null");

        var result = GameUtils.buildMonthlyGames(groupPlayers, gameTypes, rules, tempCalendar);
        return result.stream().map(mapper::toEntity).toList();
    }

}
