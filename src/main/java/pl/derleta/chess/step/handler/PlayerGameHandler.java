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

import java.util.List;


/**
 * Handler for processing the "Player Game" step in the game save workflow.
 * This handler is responsible for managing the data providers and creating
 * the processing context for the "Player Game" step.
 */
@Component
public class PlayerGameHandler extends AbstractGameSaveStepHandler {

    /**
     * Constructs a new instance of the PlayerGameHandler.
     *
     * @param gameSaveRepository            the repository for managing game save entities
     * @param gameSaveMapper                the mapper for converting game save entities to models
     * @param gameSaveStepRepository        the repository for managing game save steps
     * @param gameSaveAchievementRepository the repository for managing game save achievements
     * @param dataCollector                 the collector for gathering data required for processing
     */
    public PlayerGameHandler(GameSaveRepository gameSaveRepository, GameSaveMapper gameSaveMapper,
                             GameSaveStepRepository gameSaveStepRepository, GameSaveAchievementRepository gameSaveAchievementRepository,
                             StepDataCollector dataCollector) {
        super(gameSaveRepository, gameSaveMapper, gameSaveStepRepository, gameSaveAchievementRepository, dataCollector);
        // Declare the data providers required for processing
        this.dataProviders = List.of();
    }

    /**
     * Returns the step associated with this handler.
     *
     * @return the {@link NextStep} representing the "Player Game" step
     */
    @Override
    public NextStep getStep() {
        return NextStepFactory.PLAYER_GAME;
    }

}
