package pl.derleta.chess.step.handler;

import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.model.reference.NextStep;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;
import pl.derleta.chess.repository.game.save.GameSaveAchievementRepository;
import pl.derleta.chess.repository.game.save.GameSaveRepository;
import pl.derleta.chess.repository.game.save.GameSaveStepRepository;
import pl.derleta.chess.step.base.factory.NextStepFactory;
import pl.derleta.chess.step.base.handler.AbstractGameSaveStepHandler;
import pl.derleta.chess.step.base.registry.StepDataCollector;
import pl.derleta.chess.step.service.provider.game.GameSaveAchievementCounterProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameSavePlayerProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveSeasonProcessProvider;
import pl.derleta.chess.step.service.provider.reference.TournamentProcessProvider;
import pl.derleta.chess.step.service.provider.template.TempCalendarEventProcessProvider;

import java.util.List;


/**
 * Handler for processing the "Create Season" step in the game save workflow.
 * This handler is responsible for collecting data from various providers and
 * creating a processing context for the "Create Season" step.
 */
@Component
public class CreateSeasonHandler extends AbstractGameSaveStepHandler {

    /**
     * Constructs a new instance of the CreateSeasonHandler.
     *
     * @param gameSaveRepository            the repository for managing game save entities
     * @param gameSaveMapper                the mapper for converting game save entities to models
     * @param gameSaveStepRepository        the repository for managing game save steps
     * @param gameSaveAchievementRepository the repository for managing game save achievements
     * @param dataCollector                 the collector for gathering data required for processing
     */
    public CreateSeasonHandler(GameSaveRepository gameSaveRepository, GameSaveMapper gameSaveMapper,
                               GameSaveStepRepository gameSaveStepRepository, GameSaveAchievementRepository gameSaveAchievementRepository,
                               StepDataCollector dataCollector) {
        super(gameSaveRepository, gameSaveMapper, gameSaveStepRepository, gameSaveAchievementRepository, dataCollector);
        // Declare the data providers required for processing
        this.dataProviders = List.of(
                GameSaveProcessProvider.class,
                GameSaveSeasonProcessProvider.class,
                TournamentProcessProvider.class,
                GameSavePlayerProcessProvider.class,
                GameSaveAchievementCounterProcessProvider.class,
                TempCalendarEventProcessProvider.class
        );
    }

    /**
     * Returns the step associated with this handler.
     *
     * @return the {@link NextStep} representing the "Create Season" step
     */
    @Override
    public NextStep getStep() {
        return NextStepFactory.CREATE_SEASON;
    }

}
