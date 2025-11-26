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
import pl.derleta.chess.step.service.provider.template.TempTournamentPhaseProcessProvider;

import java.util.HashMap;
import java.util.List;


/**
 * Handler for processing the "Close Month" step in the game save workflow.
 * This handler is responsible for collecting data from various providers and
 * creating a processing context for the "Close Month" step.
 */
@Component
public class CloseMonthHandler extends AbstractGameSaveStepHandler {

    @NonNull
    private final GameSaveProvider gameSaveProvider;

    /**
     * Constructs a new instance of the CloseMonthHandler.
     *
     * @param gameSaveRepository            the repository for managing game save entities
     * @param gameSaveMapper                the mapper for converting game save entities to models
     * @param gameSaveStepRepository        the repository for managing game save steps
     * @param gameSaveAchievementRepository the repository for managing game save achievements
     * @param dataCollector                 the collector for gathering data required for processing
     * @param gameSaveProvider              the provider for retrieving game save data
     */
    public CloseMonthHandler(GameSaveRepository gameSaveRepository, GameSaveMapper gameSaveMapper,
                             GameSaveStepRepository gameSaveStepRepository, GameSaveAchievementRepository gameSaveAchievementRepository,
                             StepDataCollector dataCollector, @NonNull GameSaveProvider gameSaveProvider) {
        super(gameSaveRepository, gameSaveMapper, gameSaveStepRepository, gameSaveAchievementRepository, dataCollector);
        // Declare the data providers required for processing
        this.dataProviders = List.of(
                MonthlyGamesProcessProvider.class,
                GameSaveRankingSeasonProcessProvider.class,
                TempTournamentPhaseProcessProvider.class,
                GameSaveRankingGlobalProcessProvider.class,
                GameSaveAchievementProcessProvider.class,
                GameSaveProcessProvider.class,
                MonthlyPlayerGamesProcessProvider.class,
                AwardTrophyScoresProcessProvider.class,
                AwardBlackWinsGamesProcessProvider.class,
                AwardCheckmateWinsGamesProcessProvider.class,
                AwardSwissWinsGamesProcessProvider.class,
                SeasonGameSaveAwardProcessProvider.class,
                GameSaveSeasonProcessProvider.class,
                GameSaveAchievementCounterProcessProvider.class
        );
        this.gameSaveProvider = gameSaveProvider;
    }

    /**
     * Returns the step associated with this handler.
     *
     * @return the {@link NextStep} representing the "Close Month" step
     */
    @Override
    public NextStep getStep() {
        return NextStepFactory.CLOSE_MONTH;
    }

    /**
     * Creates a processing context for the "Close Month" step.
     *
     * @param request the game save request containing the necessary data
     * @return the processing context for the "Close Month" step
     */
    @Override
    protected ProcessingContext createContext(GameSaveRequest request) {
        GameSave gameSave = gameSaveProvider.findById(request.getGameSaveStep().gameSaveId());
        return ProcessingContext.builder()
                .gameSaveId(request.getId())
                .gameSaveStep(request.getGameSaveStep())
                .data(dataCollector.collectDataForCloseMonthHandler(request, dataProviders, gameSave))
                .processFlags(new HashMap<>())
                .build();
    }

}
