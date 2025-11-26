package pl.derleta.chess.step.handler;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.reference.NextStep;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;
import pl.derleta.chess.repository.game.save.GameSaveAchievementRepository;
import pl.derleta.chess.repository.game.save.GameSaveRepository;
import pl.derleta.chess.repository.game.save.GameSaveStepRepository;
import pl.derleta.chess.service.game.save.GameSaveSeasonProvider;
import pl.derleta.chess.step.base.ProcessingContext;
import pl.derleta.chess.step.base.factory.NextStepFactory;
import pl.derleta.chess.step.base.handler.AbstractGameSaveStepHandler;
import pl.derleta.chess.step.base.registry.StepDataCollector;
import pl.derleta.chess.step.service.provider.game.ChessTitleCandidatesFromSeasonRankingProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveAchievementProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveSeasonProcessProvider;
import pl.derleta.chess.step.service.provider.model.SeasonAchievementsProcessProvider;
import pl.derleta.chess.step.service.provider.season.UnfinishedSeasonGameProcessProvider;
import pl.derleta.chess.step.service.provider.season.UnfinishedSeasonGroupProcessProvider;
import pl.derleta.chess.step.service.provider.season.UnfinishedSeasonPhaseProcessProvider;
import pl.derleta.chess.step.service.provider.season.UnfinishedSeasonTournamentProcessProvider;

import java.util.HashMap;
import java.util.List;


/**
 * Handler for processing the "Close Season" step in the game save workflow.
 * This handler is responsible for collecting data from various providers and
 * creating a processing context for the "Close Season" step.
 */
@Component
public class CloseSeasonHandler extends AbstractGameSaveStepHandler {

    @NonNull
    private final GameSaveSeasonProvider seasonProvider;

    /**
     * Constructs a new instance of the CloseSeasonHandler.
     *
     * @param gameSaveRepository            the repository for managing game save entities
     * @param gameSaveMapper                the mapper for converting game save entities to models
     * @param gameSaveStepRepository        the repository for managing game save steps
     * @param gameSaveAchievementRepository the repository for managing game save achievements
     * @param dataCollector                 the collector for gathering data required for processing
     * @param seasonProvider                the provider for retrieving game save season data
     */
    public CloseSeasonHandler(GameSaveRepository gameSaveRepository, GameSaveMapper gameSaveMapper,
                              GameSaveStepRepository gameSaveStepRepository, GameSaveAchievementRepository gameSaveAchievementRepository,
                              StepDataCollector dataCollector, @NonNull GameSaveSeasonProvider seasonProvider) {
        super(gameSaveRepository, gameSaveMapper, gameSaveStepRepository, gameSaveAchievementRepository, dataCollector);
        // Declare the data providers required for processing
        this.dataProviders = List.of(
                GameSaveSeasonProcessProvider.class,
                ChessTitleCandidatesFromSeasonRankingProcessProvider.class,
                GameSaveAchievementProcessProvider.class,
                SeasonAchievementsProcessProvider.class,
                UnfinishedSeasonTournamentProcessProvider.class,
                UnfinishedSeasonPhaseProcessProvider.class,
                UnfinishedSeasonGroupProcessProvider.class,
                UnfinishedSeasonGameProcessProvider.class
        );
        this.seasonProvider = seasonProvider;
    }

    /**
     * Returns the step associated with this handler.
     *
     * @return the {@link NextStep} representing the "Close Season" step
     */
    @Override
    public NextStep getStep() {
        return NextStepFactory.CLOSE_SEASON;
    }

    /**
     * Creates a processing context for the "Close Season" step.
     *
     * @param request the game save request containing the necessary data
     * @return the processing context for the "Close Season" step
     */
    @Override
    protected ProcessingContext createContext(GameSaveRequest request) {
        GameSaveSeason gameSaveSeason = seasonProvider.findLastByGameSaveId(request.getId());
        return ProcessingContext.builder()
                .gameSaveId(request.getId())
                .gameSaveStep(request.getGameSaveStep())
                .data(dataCollector.collectDataForCloseSeasonHandler(request, dataProviders, gameSaveSeason))
                .processFlags(new HashMap<>())
                .build();
    }

}
