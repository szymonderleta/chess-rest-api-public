package pl.derleta.chess.step.handler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.reference.NextStep;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;
import pl.derleta.chess.repository.game.save.GameSaveAchievementRepository;
import pl.derleta.chess.repository.game.save.GameSaveRepository;
import pl.derleta.chess.repository.game.save.GameSaveStepRepository;
import pl.derleta.chess.service.game.save.GameSaveProvider;
import pl.derleta.chess.step.base.ProcessingContext;
import pl.derleta.chess.step.base.factory.NextStepFactory;
import pl.derleta.chess.step.base.registry.StepDataCollector;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.*;
import pl.derleta.chess.step.service.provider.season.*;
import pl.derleta.chess.step.service.provider.template.TempTournamentPhaseProcessProvider;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CloseTournamentHandlerTest {

    private StepDataCollector dataCollector;
    private GameSaveProvider gameSaveProvider;
    private CloseTournamentHandler handler;

    @BeforeEach
    void setUp() {
        GameSaveRepository gameSaveRepository = mock(GameSaveRepository.class);
        GameSaveMapper gameSaveMapper = mock(GameSaveMapper.class);
        GameSaveStepRepository gameSaveStepRepository = mock(GameSaveStepRepository.class);
        GameSaveAchievementRepository gameSaveAchievementRepository = mock(GameSaveAchievementRepository.class);
        dataCollector = mock(StepDataCollector.class);
        gameSaveProvider = mock(GameSaveProvider.class);
        handler = new CloseTournamentHandler(
                gameSaveRepository,
                gameSaveMapper,
                gameSaveStepRepository,
                gameSaveAchievementRepository,
                dataCollector,
                gameSaveProvider
        );
    }

    @Test
    void constructor_providersConfigured_expectedList() {
        // Arrange

        // Act
        List<Class<? extends DataProvider>> providers = handler.getDataProviders();

        // Assert
        assertEquals(14, providers.size());
        assertTrue(providers.containsAll(List.of(
                TournamentMedalCandidatesProcessProvider.class,
                GameSaveAchievementProcessProvider.class,
                GameSavePlayerProcessProvider.class,
                GameSaveGoldTrophyProcessProvider.class,
                GameSavePreviousMedalsProcessProvider.class,
                TournamentWinGamesCounterProcessProvider.class,
                TournamentPlayerPositionProcessProvider.class,
                TournamentGameSaveTrophyProcessProvider.class,
                CurrentTournamentProcessProvider.class,
                UnfinishedTournamentGamesProcessProvider.class,
                UnfinishedTournamentGroupProcessProvider.class,
                UnfinishedTournamentPhaseProcessProvider.class,
                ChessTitleCandidatesFromTournamentProcessProvider.class,
                TempTournamentPhaseProcessProvider.class
        )));
    }

    @Test
    void getStep_default_returnsCloseTournament() {
        // Arrange

        // Act
        NextStep step = handler.getStep();

        // Assert
        assertEquals(NextStepFactory.CLOSE_TOURNAMENT, step);
    }

    @Test
    void createContext_validRequest_buildsProcessingContext() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID recordId = UUID.randomUUID();
        GameSaveStep step = mock(GameSaveStep.class);
        when(step.gameSaveId()).thenReturn(recordId);
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        when(request.getGameSaveStep()).thenReturn(step);
        GameSave gameSave = mock(GameSave.class);
        when(gameSaveProvider.findById(recordId)).thenReturn(gameSave);
        Map<Class<? extends DataProvider>, Object> collected = new HashMap<>();
        collected.put(GameSavePlayerProcessProvider.class, "PLAYERS");
        when(dataCollector.collectDataForCloseTournamentHandler(request, handler.getDataProviders(), gameSave))
                .thenReturn(collected);

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        assertNotNull(context);
        assertEquals(gameSaveId, context.getGameSaveId());
        assertEquals(step, context.getGameSaveStep());
        assertEquals(collected, context.getData());
        assertTrue(context.getProcessFlags().isEmpty());
    }

    @Test
    void createContext_invokesDependencies_expectedInteractions() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID recordId = UUID.randomUUID();
        GameSaveStep step = mock(GameSaveStep.class);
        when(step.gameSaveId()).thenReturn(recordId);
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        when(request.getGameSaveStep()).thenReturn(step);
        GameSave gameSave = mock(GameSave.class);
        when(gameSaveProvider.findById(recordId)).thenReturn(gameSave);
        when(dataCollector.collectDataForCloseTournamentHandler(any(), any(), any())).thenReturn(Map.of());

        // Act
        handler.createContext(request);

        // Assert
        verify(gameSaveProvider).findById(recordId);
        @SuppressWarnings( "unchecked")
        ArgumentCaptor<List<Class<? extends DataProvider>>> captor = ArgumentCaptor.forClass(List.class);
        verify(dataCollector).collectDataForCloseTournamentHandler(eq(request), captor.capture(), eq(gameSave));
        assertEquals(handler.getDataProviders(), captor.getValue());
    }

    @Test
    void createContext_emptyCollectorResult_processFlagsEmpty() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID recordId = UUID.randomUUID();
        GameSaveStep step = mock(GameSaveStep.class);
        when(step.gameSaveId()).thenReturn(recordId);
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        when(request.getGameSaveStep()).thenReturn(step);
        GameSave gameSave = mock(GameSave.class);
        when(gameSaveProvider.findById(recordId)).thenReturn(gameSave);
        when(dataCollector.collectDataForCloseTournamentHandler(request, handler.getDataProviders(), gameSave))
                .thenReturn(Map.of());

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
        UUID recordId = UUID.randomUUID();
        GameSaveStep step = mock(GameSaveStep.class);
        when(step.gameSaveId()).thenReturn(recordId);
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        when(request.getGameSaveStep()).thenReturn(step);
        GameSave gameSave = mock(GameSave.class);
        when(gameSaveProvider.findById(recordId)).thenReturn(gameSave);
        Map<Class<? extends DataProvider>, Object> collected = new HashMap<>();
        collected.put(TournamentPlayerPositionProcessProvider.class, List.of("P1", "P2"));
        collected.put(ChessTitleCandidatesFromTournamentProcessProvider.class, "CANDIDATES");
        when(dataCollector.collectDataForCloseTournamentHandler(request, handler.getDataProviders(), gameSave))
                .thenReturn(collected);

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        assertEquals(2, context.getData().size());
        assertEquals(List.of("P1", "P2"), context.getData().get(TournamentPlayerPositionProcessProvider.class));
        assertEquals("CANDIDATES", context.getData().get(ChessTitleCandidatesFromTournamentProcessProvider.class));
    }

    @Test
    void createContext_gameSaveProviderReturnsNull_collectorCalledWithNullGameSave() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID recordId = UUID.randomUUID();
        GameSaveStep step = mock(GameSaveStep.class);
        when(step.gameSaveId()).thenReturn(recordId);
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        when(request.getGameSaveStep()).thenReturn(step);
        when(gameSaveProvider.findById(recordId)).thenReturn(null);
        when(dataCollector.collectDataForCloseTournamentHandler(any(), any(), isNull())).thenReturn(Map.of());

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        assertNotNull(context);
        verify(dataCollector).collectDataForCloseTournamentHandler(eq(request), eq(handler.getDataProviders()), isNull());
    }
}
