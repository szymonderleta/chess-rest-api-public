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
import pl.derleta.chess.step.service.provider.model.PreSeasonGroupPlayerProcessProvider;
import pl.derleta.chess.step.service.provider.reference.GameTypeProcessProvider;
import pl.derleta.chess.step.service.provider.reference.RulesProcessProvider;
import pl.derleta.chess.step.service.provider.season.SeasonTournamentProcessProvider;
import pl.derleta.chess.step.service.provider.template.TempCalendarEventProcessProvider;
import pl.derleta.chess.step.service.provider.template.TempTournamentPhaseProcessProvider;
import pl.derleta.chess.step.service.provider.view.VNationalityCountProcessProvider;

import java.util.HashMap;
import java.util.List;


/**
 * Handler for processing the "Create Phases" step in the game save workflow.
 * This handler is responsible for collecting data from various providers and
 * creating a processing context for the "Create Phases" step.
 */
@Component
public class CreatePhaseHandler extends AbstractGameSaveStepHandler {

    @NonNull
    private final GameSaveSeasonProvider seasonProvider;

    /**
     * Constructs a new instance of the CreatePhaseHandler.
     *
     * @param gameSaveRepository            the repository for managing game save entities
     * @param gameSaveMapper                the mapper for converting game save entities to models
     * @param gameSaveStepRepository        the repository for managing game save steps
     * @param gameSaveAchievementRepository the repository for managing game save achievements
     * @param dataCollector                 the collector for gathering data required for processing
     * @param seasonProvider                the provider for retrieving game save season data
     */
    public CreatePhaseHandler(GameSaveRepository gameSaveRepository, GameSaveMapper gameSaveMapper,
                              GameSaveStepRepository gameSaveStepRepository, GameSaveAchievementRepository gameSaveAchievementRepository,
                              StepDataCollector dataCollector, @NonNull GameSaveSeasonProvider seasonProvider) {
        super(gameSaveRepository, gameSaveMapper, gameSaveStepRepository, gameSaveAchievementRepository, dataCollector);
        // Declare the data providers required for processing
        this.dataProviders = List.of(
                SeasonTournamentProcessProvider.class, TempTournamentPhaseProcessProvider.class,
                VNationalityCountProcessProvider.class,
                PreSeasonGroupPlayerProcessProvider.class,
                RulesProcessProvider.class, GameTypeProcessProvider.class,
                TempCalendarEventProcessProvider.class
        );
        this.seasonProvider = seasonProvider;
    }

    /**
     * Returns the step associated with this handler.
     *
     * @return the {@link NextStep} representing the "Create Phases" step
     */
    @Override
    public NextStep getStep() {
        return NextStepFactory.CREATE_PHASES;
    }

    /**
     * Creates a processing context for the "Create Phases" step.
     *
     * @param request the game save request containing the necessary data
     * @return the processing context for the "Create Phases" step
     */
    @Override
    protected ProcessingContext createContext(GameSaveRequest request) {
        GameSaveSeason gameSaveSeason = seasonProvider.findLastByGameSaveId(request.getId());
        return ProcessingContext.builder()
                .gameSaveId(request.getId())
                .gameSaveStep(request.getGameSaveStep())
                .data(dataCollector.collectDataForCreatePhasesHandler(request, dataProviders, gameSaveSeason))
                .processFlags(new HashMap<>())
                .build();
    }

}
