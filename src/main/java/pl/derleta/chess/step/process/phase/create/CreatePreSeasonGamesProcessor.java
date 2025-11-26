package pl.derleta.chess.step.process.phase.create;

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
 * Processor responsible for creating pre-season game entities based on gathered
 * seasonal data, such as rules, game types, group players, and optional calendar events.
 * This class handles the transformation of domain-specific data into game entities
 * which are then persisted by the associated {@code DataUpdater}.
 * <p>
 * Annotated with {@code StepProcessorFor} to indicate it handles the "CREATE_PHASES"
 * step type within the application's step processing pipeline. This ensures the processor
 * is executed in sequence for creating pre-season game data.
 * <p>
 * Extends {@code AListProcessor<GameEntity>} to define specific logic for processing
 * a list of game data objects tied to pre-season activities.
 * <p>
 * Constructor initializes the processor with:
 * - A {@code GameProcessUpdater} responsible for saving processed game data.
 * - A list of {@code DataProvider} types required for processing.
 * - A list of {@code StepProcessor} classes with results used in processing.
 * - A specific {@code ProcessorOrder} indicating the order of this processor in the pipeline.
 * <p>
 * The processing method validates the required input data,
 * builds game entities based on pre-season data,
 * and maps the domain objects to entities via the injected {@code GameMapper}.
 * <p>
 * Usage of this class assumes non-null inputs from previous steps or data providers.
 */
@Component
@StepProcessorFor(StepType.CREATE_PHASES)
public class CreatePreSeasonGamesProcessor extends AListProcessor<GameEntity> {

    private final GameMapper mapper;

    public CreatePreSeasonGamesProcessor(@NonNull GameProcessUpdater dataUpdater,
                                         @NonNull GameMapper mapper) {
        super(
                dataUpdater,
                List.of(RulesProcessProvider.class, GameTypeProcessProvider.class, TempCalendarEventProcessProvider.class),
                List.of(CreatePreSeasonGroupPlayersProcessor.class),
                ProcessorOrder.CREATE_PHASES_CREATE_GAMES
        );
        this.mapper = mapper;
    }

    /**
     * Processes data from the provided maps and generates a list of {@code GameEntity} objects.
     * The method retrieves specific typed lists from the input maps, validates their presence,
     * processes the data to create games, and maps the results to entities.
     *
     * @param dataMap   a map with data providers as keys and their corresponding data as values.
     *                  This map must include:
     *                  - {@code TempCalendarEventProcessProvider} for temporary calendar events.
     *                  - {@code RulesProcessProvider} for game rules data.
     *                  - {@code GameTypeProcessProvider} for game type data.
     * @param resultMap a map with step processors as keys and their corresponding results as values.
     *                  This map must include:
     *                  - {@code CreatePreSeasonGroupPlayersProcessor} for season group player information.
     * @return a list of {@code GameEntity} objects created based on the processed input data.
     * @throws NullPointerException if any required data is missing from the provided maps.
     */
    @Override
    protected List<GameEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var tempCalendar = getTypedList(dataMap, TempCalendarEventProcessProvider.class, TempCalendarEvent.class);
        var rules = getTypedList(dataMap, RulesProcessProvider.class, Rules.class);
        var gameTypes = getTypedList(dataMap, GameTypeProcessProvider.class, GameType.class);
        var groupPlayers = getTypedList(resultMap, CreatePreSeasonGroupPlayersProcessor.class, SeasonGroupPlayer.class);

        Objects.requireNonNull(rules, "Rules collection data cannot be null");
        Objects.requireNonNull(gameTypes, "GameType collection data cannot be null");
        Objects.requireNonNull(groupPlayers, "SeasonGroupPlayer collection data cannot be null");

        var result = GameUtils.buildGamesFromData(groupPlayers, gameTypes, rules, tempCalendar);
        return result.stream().map(mapper::toEntity).toList();
    }

}
