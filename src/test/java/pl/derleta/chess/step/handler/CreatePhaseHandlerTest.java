package pl.derleta.chess.step.handler;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.reference.NextStep;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.factory.GameSaveStepTestFactory;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;
import pl.derleta.chess.repository.game.save.GameSaveAchievementRepository;
import pl.derleta.chess.repository.game.save.GameSaveRepository;
import pl.derleta.chess.repository.game.save.GameSaveStepRepository;
import pl.derleta.chess.service.game.save.GameSaveSeasonProvider;
import pl.derleta.chess.step.base.ProcessingContext;
import pl.derleta.chess.step.base.factory.NextStepFactory;
import pl.derleta.chess.step.base.registry.StepDataCollector;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.view.VNationalityCountProcessProvider;

import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.*;

class CreatePhaseHandlerTest {

    private StepDataCollector dataCollector;
    private GameSaveSeasonProvider seasonProvider;
    private CreatePhaseHandler handler;

    @BeforeEach
    void setUp() {
        GameSaveRepository gameSaveRepository = mock(GameSaveRepository.class);
        GameSaveMapper gameSaveMapper = mock(GameSaveMapper.class);
        GameSaveStepRepository gameSaveStepRepository = mock(GameSaveStepRepository.class);
        GameSaveAchievementRepository gameSaveAchievementRepository = mock(GameSaveAchievementRepository.class);
        dataCollector = mock(StepDataCollector.class);
        seasonProvider = mock(GameSaveSeasonProvider.class);
        handler = new CreatePhaseHandler(
                gameSaveRepository,
                gameSaveMapper,
                gameSaveStepRepository,
                gameSaveAchievementRepository,
                dataCollector,
                seasonProvider
        );
    }

    @Test
    void constructor_providersConfigured_expectedList() {
        // Arrange
        // Act
        int size = handler.getDataProviders().size();
        boolean containsAll = handler.getDataProviders().containsAll(
                java.util.List.of(
                        pl.derleta.chess.step.service.provider.season.SeasonTournamentProcessProvider.class,
                        pl.derleta.chess.step.service.provider.template.TempTournamentPhaseProcessProvider.class,
                        VNationalityCountProcessProvider.class,
                        pl.derleta.chess.step.service.provider.model.PreSeasonGroupPlayerProcessProvider.class,
                        pl.derleta.chess.step.service.provider.reference.RulesProcessProvider.class,
                        pl.derleta.chess.step.service.provider.reference.GameTypeProcessProvider.class,
                        pl.derleta.chess.step.service.provider.template.TempCalendarEventProcessProvider.class
                )
        );
        // Assert
        Assertions.assertEquals(7, size);
        Assertions.assertTrue(containsAll);
    }

    @Test
    void getStep_default_returnsCreatePhases() {
        // Arrange
        // Act
        NextStep step = handler.getStep();
        // Assert
        Assertions.assertEquals(NextStepFactory.CREATE_PHASES, step);
    }

    @Test
    void createContext_validRequest_buildsProcessingContext() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        GameSaveStep gameSaveStep = GameSaveStepTestFactory.createModel();
        when(request.getGameSaveStep()).thenReturn(gameSaveStep);
        GameSaveSeason season = SeasonTestFactory.createGameSaveSeason();
        when(seasonProvider.findLastByGameSaveId(gameSaveId)).thenReturn(season);
        Map<Class<? extends DataProvider>, Object> collected = new java.util.HashMap<>();
        when(dataCollector.collectDataForCreatePhasesHandler(request, handler.getDataProviders(), season))
                .thenReturn(collected);

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        Assertions.assertNotNull(context);
        Assertions.assertEquals(gameSaveId, context.getGameSaveId());
        Assertions.assertEquals(gameSaveStep, context.getGameSaveStep());
        Assertions.assertEquals(collected, context.getData());
        Assertions.assertNotNull(context.getProcessFlags());
        Assertions.assertTrue(context.getProcessFlags().isEmpty());
    }

    @Test
    void createContext_invokesSeasonProvider_once() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        GameSaveStep gameSaveStep = GameSaveStepTestFactory.createModel();
        when(request.getGameSaveStep()).thenReturn(gameSaveStep);
        GameSaveSeason season = SeasonTestFactory.createGameSaveSeason();
        when(seasonProvider.findLastByGameSaveId(gameSaveId)).thenReturn(season);
        when(dataCollector.collectDataForCreatePhasesHandler(any(), any(), any()))
                .thenReturn(Map.of());

        // Act
        handler.createContext(request);

        // Assert
        verify(seasonProvider, times(1)).findLastByGameSaveId(gameSaveId);
        ArgumentCaptor<GameSaveSeason> seasonCaptor = ArgumentCaptor.forClass(GameSaveSeason.class);
        verify(dataCollector).collectDataForCreatePhasesHandler(eq(request), eq(handler.getDataProviders()), seasonCaptor.capture());
        Assertions.assertEquals(season, seasonCaptor.getValue());
    }

    @Test
    void createContext_emptyCollectorResult_processFlagsEmpty() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        GameSaveStep gameSaveStep = GameSaveStepTestFactory.createModel();
        when(request.getGameSaveStep()).thenReturn(gameSaveStep);
        GameSaveSeason season = SeasonTestFactory.createGameSaveSeason();
        when(seasonProvider.findLastByGameSaveId(gameSaveId)).thenReturn(season);
        when(dataCollector.collectDataForCreatePhasesHandler(request, handler.getDataProviders(), season))
                .thenReturn(Map.of());

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        Assertions.assertTrue(context.getData().isEmpty());
        Assertions.assertTrue(context.getProcessFlags().isEmpty());
    }
}