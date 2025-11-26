package pl.derleta.chess.step.process.season.create;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;
import pl.derleta.chess.domain.model.temp.TempCalendarEvent;
import pl.derleta.chess.domain.raw.GameSaveSeasonRaw;
import pl.derleta.chess.domain.raw.SeasonTournamentRaw;
import pl.derleta.chess.mapper.game.save.GameSaveStepMapper;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AListProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.template.TempCalendarEventProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveStepProcessUpdater;
import pl.derleta.chess.util.GameSaveStepUtils;

import java.util.List;
import java.util.Map;


/**
 * Processor for building game save steps during the "CREATE_SEASON" step.
 * This class extends the AListProcessor to handle the processing of game save step entities.
 */
@Component
@StepProcessorFor(StepType.CREATE_SEASON)
public class CreateSeasonBuildGameSaveStepsProcessor extends AListProcessor<GameSaveStepEntity> {

    /**
     * Mapper for converting between GameSaveStep models and entities.
     */
    private final GameSaveStepMapper mapper;

    /**
     * Constructs a new CreateSeasonBuildGameSaveStepsProcessor.
     *
     * @param updater the updater responsible for processing game save steps
     * @param mapper  the mapper for converting between models and entities
     */
    public CreateSeasonBuildGameSaveStepsProcessor(@NonNull GameSaveStepProcessUpdater updater,
                                                   @NonNull GameSaveStepMapper mapper) {
        super(
                updater,
                List.of(TempCalendarEventProcessProvider.class),
                List.of(CreateGameSeasonProcessor.class, CreateSeasonTournamentProcessor.class),
                ProcessorOrder.CREATE_SEASON_BUILD_GAME_SAVE_STEPS
        );
        this.mapper = mapper;
    }

    /**
     * Processes the input data and result maps to generate a list of GameSaveStepEntity objects.
     *
     * @param dataMap   a map containing data providers and their corresponding data
     * @param resultMap a map containing step processors and their corresponding results
     * @return a list of GameSaveStepEntity objects
     */
    @Override
    protected List<GameSaveStepEntity> processList(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        var tempCalendarEvents = getTypedList(dataMap, TempCalendarEventProcessProvider.class, TempCalendarEvent.class);
        var rawSeason = getTypedItem(resultMap, CreateGameSeasonProcessor.class, GameSaveSeasonRaw.class);
        var rawTournaments = getTypedList(resultMap, CreateSeasonTournamentProcessor.class, SeasonTournamentRaw.class);

        // Build the game, save steps using the utility method and map them to entities
        var result = GameSaveStepUtils.buildInCreateSeason(rawSeason, rawTournaments, tempCalendarEvents);
        return result.stream().map(mapper::toEntity).toList();
    }
}
