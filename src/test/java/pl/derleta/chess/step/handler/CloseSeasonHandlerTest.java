package pl.derleta.chess.step.handler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.reference.NextStep;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;
import pl.derleta.chess.repository.game.save.GameSaveAchievementRepository;
import pl.derleta.chess.repository.game.save.GameSaveRepository;
import pl.derleta.chess.repository.game.save.GameSaveStepRepository;
import pl.derleta.chess.service.game.save.GameSaveSeasonProvider;
import pl.derleta.chess.step.base.ProcessingContext;
import pl.derleta.chess.step.base.factory.NextStepFactory;
import pl.derleta.chess.step.base.registry.StepDataCollector;
import pl.derleta.chess.step.base.service.provider.DataProvider;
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
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CloseSeasonHandlerTest {

    private StepDataCollector dataCollector;
    private GameSaveSeasonProvider seasonProvider;
    private CloseSeasonHandler handler;

    @BeforeEach
    void setUp() {
        GameSaveRepository gameSaveRepository = mock(GameSaveRepository.class);
        GameSaveMapper gameSaveMapper = mock(GameSaveMapper.class);
        GameSaveStepRepository gameSaveStepRepository = mock(GameSaveStepRepository.class);
        GameSaveAchievementRepository gameSaveAchievementRepository = mock(GameSaveAchievementRepository.class);
        dataCollector = mock(StepDataCollector.class);
        seasonProvider = mock(GameSaveSeasonProvider.class);
        handler = new CloseSeasonHandler(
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
        List<Class<? extends DataProvider>> providers = handler.getDataProviders();

        // Assert
        assertEquals(8, providers.size());
        assertTrue(providers.containsAll(List.of(
                GameSaveSeasonProcessProvider.class,
                ChessTitleCandidatesFromSeasonRankingProcessProvider.class,
                GameSaveAchievementProcessProvider.class,
                SeasonAchievementsProcessProvider.class,
                UnfinishedSeasonTournamentProcessProvider.class,
                UnfinishedSeasonPhaseProcessProvider.class,
                UnfinishedSeasonGroupProcessProvider.class,
                UnfinishedSeasonGameProcessProvider.class
        )));
    }

    @Test
    void getStep_default_returnsCloseSeason() {
        // Arrange

        // Act
        NextStep step = handler.getStep();

        // Assert
        assertEquals(NextStepFactory.CLOSE_SEASON, step);
    }

    @Test
    void createContext_validRequest_buildsProcessingContext() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveStep gameSaveStep = mock(GameSaveStep.class);
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        when(request.getGameSaveStep()).thenReturn(gameSaveStep);
        GameSaveSeason season = mock(GameSaveSeason.class);
        when(seasonProvider.findLastByGameSaveId(gameSaveId)).thenReturn(season);
        Map<Class<? extends DataProvider>, Object> collected = new HashMap<>();
        collected.put(GameSaveSeasonProcessProvider.class, "SEASON");
        when(dataCollector.collectDataForCloseSeasonHandler(request, handler.getDataProviders(), season)).thenReturn(collected);

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        assertNotNull(context);
        assertEquals(gameSaveId, context.getGameSaveId());
        assertEquals(gameSaveStep, context.getGameSaveStep());
        assertEquals(collected, context.getData());
        assertTrue(context.getProcessFlags().isEmpty());
    }

    @Test
    void createContext_invokesDependencies_expectedInteractions() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveStep step = mock(GameSaveStep.class);
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        when(request.getGameSaveStep()).thenReturn(step);
        GameSaveSeason season = mock(GameSaveSeason.class);
        when(seasonProvider.findLastByGameSaveId(gameSaveId)).thenReturn(season);
        when(dataCollector.collectDataForCloseSeasonHandler(any(), any(), any())).thenReturn(Map.of());

        // Act
        handler.createContext(request);

        // Assert
        verify(seasonProvider).findLastByGameSaveId(gameSaveId);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Class<? extends DataProvider>>> captor = ArgumentCaptor.forClass(List.class);
        verify(dataCollector).collectDataForCloseSeasonHandler(eq(request), captor.capture(), eq(season));
        assertEquals(handler.getDataProviders(), captor.getValue());
    }

    @Test
    void createContext_emptyCollectorResult_processFlagsEmpty() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveStep step = mock(GameSaveStep.class);
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        when(request.getGameSaveStep()).thenReturn(step);
        GameSaveSeason season = mock(GameSaveSeason.class);
        when(seasonProvider.findLastByGameSaveId(gameSaveId)).thenReturn(season);
        when(dataCollector.collectDataForCloseSeasonHandler(request, handler.getDataProviders(), season)).thenReturn(Map.of());

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        assertTrue(context.getData().isEmpty());
        assertTrue(context.getProcessFlags().isEmpty());
    }

    @Test
    void createContext_multipleDataEntries_allRetained() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveStep step = mock(GameSaveStep.class);
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        when(request.getGameSaveStep()).thenReturn(step);
        GameSaveSeason season = mock(GameSaveSeason.class);
        when(seasonProvider.findLastByGameSaveId(gameSaveId)).thenReturn(season);
        Map<Class<? extends DataProvider>, Object> collected = new HashMap<>();
        collected.put(SeasonAchievementsProcessProvider.class, List.of("A1", "A2"));
        collected.put(UnfinishedSeasonGameProcessProvider.class, "UNFINISHED_GAMES");
        when(dataCollector.collectDataForCloseSeasonHandler(request, handler.getDataProviders(), season)).thenReturn(collected);

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        assertEquals(2, context.getData().size());
        assertEquals(List.of("A1", "A2"), context.getData().get(SeasonAchievementsProcessProvider.class));
        assertEquals("UNFINISHED_GAMES", context.getData().get(UnfinishedSeasonGameProcessProvider.class));
    }

    @Test
    void createContext_seasonProviderReturnsNull_collectorCalledWithNullSeason() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveStep step = mock(GameSaveStep.class);
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        when(request.getGameSaveStep()).thenReturn(step);
        when(seasonProvider.findLastByGameSaveId(gameSaveId)).thenReturn(null);
        when(dataCollector.collectDataForCloseSeasonHandler(any(), any(), isNull())).thenReturn(Map.of());

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        assertNotNull(context);
        verify(dataCollector).collectDataForCloseSeasonHandler(eq(request), eq(handler.getDataProviders()), isNull());
    }
}
