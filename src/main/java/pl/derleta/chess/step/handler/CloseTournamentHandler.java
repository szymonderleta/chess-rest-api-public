package pl.derleta.chess.step.handler;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.reference.NextStep;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;
import pl.derleta.chess.repository.game.save.GameSaveAchievementRepository;
import pl.derleta.chess.repository.game.save.GameSaveRepository;
import pl.derleta.chess.repository.game.save.GameSaveStepRepository;
import pl.derleta.chess.service.game.save.GameSaveProvider;
import pl.derleta.chess.step.base.ProcessingContext;
import pl.derleta.chess.step.base.factory.NextStepFactory;
import pl.derleta.chess.step.base.handler.AbstractGameSaveStepHandler;
import pl.derleta.chess.step.base.registry.StepDataCollector;
import pl.derleta.chess.step.service.provider.game.*;
import pl.derleta.chess.step.service.provider.season.*;
import pl.derleta.chess.step.service.provider.template.TempTournamentPhaseProcessProvider;

import java.util.HashMap;
import java.util.List;


/**
 * Handler for processing the "Close Tournament" step in the game save workflow.
 * This handler is responsible for collecting data from various providers and
 * creating a processing context for the "Close Tournament" step.
 */
@Component
public class CloseTournamentHandler extends AbstractGameSaveStepHandler {

    @NonNull
    private final GameSaveProvider gameSaveProvider;

    /**
     * Constructs a new instance of the CloseTournamentHandler.
     *
     * @param gameSaveRepository            the repository for managing game save entities
     * @param gameSaveMapper                the mapper for converting game save entities to models
     * @param gameSaveStepRepository        the repository for managing game save steps
     * @param gameSaveAchievementRepository the repository for managing game save achievements
     * @param dataCollector                 the collector for gathering data required for processing
     * @param gameSaveProvider              the provider for retrieving game save data
     */
    public CloseTournamentHandler(GameSaveRepository gameSaveRepository, GameSaveMapper gameSaveMapper,
                                  GameSaveStepRepository gameSaveStepRepository, GameSaveAchievementRepository gameSaveAchievementRepository,
                                  StepDataCollector dataCollector, @NonNull GameSaveProvider gameSaveProvider) {
        super(gameSaveRepository, gameSaveMapper, gameSaveStepRepository, gameSaveAchievementRepository, dataCollector);
        // Declare the data providers required for processing
        this.dataProviders = List.of(
                TournamentMedalCandidatesProcessProvider.class,
                GameSaveAchievementProcessProvider.class, GameSavePlayerProcessProvider.class,
                GameSaveGoldTrophyProcessProvider.class, GameSavePreviousMedalsProcessProvider.class,
                TournamentWinGamesCounterProcessProvider.class,
                TournamentPlayerPositionProcessProvider.class, TournamentGameSaveTrophyProcessProvider.class,
                CurrentTournamentProcessProvider.class,
                UnfinishedTournamentGamesProcessProvider.class,
                UnfinishedTournamentGroupProcessProvider.class,
                UnfinishedTournamentPhaseProcessProvider.class,
                ChessTitleCandidatesFromTournamentProcessProvider.class,
                TempTournamentPhaseProcessProvider.class
        );
        this.gameSaveProvider = gameSaveProvider;
    }

    /**
     * Returns the step associated with this handler.
     *
     * @return the {@link NextStep} representing the "Close Tournament" step
     */
    @Override
    public NextStep getStep() {
        return NextStepFactory.CLOSE_TOURNAMENT;
    }

    /**
     * Creates a processing context for the "Close Tournament" step.
     *
     * @param request the game save request containing the necessary data
     * @return the processing context for the "Close Tournament" step
     */
    @Override
    protected ProcessingContext createContext(GameSaveRequest request) {
        GameSave gameSave = gameSaveProvider.findById(request.getGameSaveStep().gameSaveId());
        return ProcessingContext.builder()
                .gameSaveId(request.getId())
                .gameSaveStep(request.getGameSaveStep())
                .data(dataCollector.collectDataForCloseTournamentHandler(request, dataProviders, gameSave))
                .processFlags(new HashMap<>())
                .build();
    }

}
