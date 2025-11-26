// language: java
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
import pl.derleta.chess.step.service.provider.season.EventGroupPlayersProcessProvider;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CompleteEventHandlerTest {

    private StepDataCollector dataCollector;
    private GameSaveProvider gameSaveProvider;
    private CompleteEventHandler handler;

    @BeforeEach
    void setUp() {
        GameSaveRepository gameSaveRepository = mock(GameSaveRepository.class);
        GameSaveMapper gameSaveMapper = mock(GameSaveMapper.class);
        GameSaveStepRepository gameSaveStepRepository = mock(GameSaveStepRepository.class);
        GameSaveAchievementRepository gameSaveAchievementRepository = mock(GameSaveAchievementRepository.class);
        dataCollector = mock(StepDataCollector.class);
        gameSaveProvider = mock(GameSaveProvider.class);
        handler = new CompleteEventHandler(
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
        assertEquals(8, providers.size());
        assertTrue(providers.containsAll(List.of(
                EventGroupPlayersProcessProvider.class,
                EventGamesProcessProvider.class,
                GameSaveAchievementProcessProvider.class,
                GameSavePlayerProcessProvider.class,
                EventPlayerGamesProcessProvider.class,
                GameSaveAchievementCounterProcessProvider.class,
                GameScoreTypesProcessProvider.class,
                GameResultsProcessProvider.class
        )));
    }

    @Test
    void getStep_default_returnsCompleteEvent() {
        // Arrange

        // Act
        NextStep step = handler.getStep();

        // Assert
        assertEquals(NextStepFactory.COMPLETE_EVENT, step);
    }

    @Test
    void createContext_validRequest_buildsProcessingContext() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSaveRecordId = UUID.randomUUID();
        GameSaveStep gameSaveStep = mock(GameSaveStep.class);
        when(gameSaveStep.gameSaveId()).thenReturn(gameSaveRecordId);
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        when(request.getGameSaveStep()).thenReturn(gameSaveStep);
        GameSave gameSave = mock(GameSave.class);
        when(gameSaveProvider.findById(gameSaveRecordId)).thenReturn(gameSave);
        Map<Class<? extends DataProvider>, Object> collected = new HashMap<>();
        collected.put(GameSavePlayerProcessProvider.class, "PLAYERS");
        when(dataCollector.collectDataForCompleteEventHandler(request, handler.getDataProviders(), gameSave))
                .thenReturn(collected);

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        assertNotNull(context);
        assertEquals(gameSaveId, context.getGameSaveId());
        assertEquals(gameSaveStep, context.getGameSaveStep());
        assertEquals(collected, context.getData());
        assertNotNull(context.getProcessFlags());
        assertTrue(context.getProcessFlags().isEmpty());
    }

    @Test
    @SuppressWarnings("unchecked")
    void createContext_invokesDependencies_expectedInteractions() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSaveRecordId = UUID.randomUUID();
        GameSaveStep step = mock(GameSaveStep.class);
        when(step.gameSaveId()).thenReturn(gameSaveRecordId);
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        when(request.getGameSaveStep()).thenReturn(step);
        GameSave gameSave = mock(GameSave.class);
        when(gameSaveProvider.findById(gameSaveRecordId)).thenReturn(gameSave);
        when(dataCollector.collectDataForCompleteEventHandler(any(), any(), any()))
                .thenReturn(Map.of());

        // Act
        handler.createContext(request);

        // Assert
        verify(gameSaveProvider, times(1)).findById(gameSaveRecordId);
        ArgumentCaptor<List<Class<? extends DataProvider>>> providersCaptor = ArgumentCaptor.forClass(List.class);
        verify(dataCollector).collectDataForCompleteEventHandler(eq(request), providersCaptor.capture(), eq(gameSave));
        assertEquals(handler.getDataProviders(), providersCaptor.getValue());
    }

    @Test
    void createContext_emptyCollectorResult_processFlagsEmpty() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSaveRecordId = UUID.randomUUID();
        GameSaveStep step = mock(GameSaveStep.class);
        when(step.gameSaveId()).thenReturn(gameSaveRecordId);
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        when(request.getGameSaveStep()).thenReturn(step);
        GameSave gameSave = mock(GameSave.class);
        when(gameSaveProvider.findById(gameSaveRecordId)).thenReturn(gameSave);
        when(dataCollector.collectDataForCompleteEventHandler(request, handler.getDataProviders(), gameSave))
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
        UUID gameSaveRecordId = UUID.randomUUID();
        GameSaveStep step = mock(GameSaveStep.class);
        when(step.gameSaveId()).thenReturn(gameSaveRecordId);
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        when(request.getGameSaveStep()).thenReturn(step);
        GameSave gameSave = mock(GameSave.class);
        when(gameSaveProvider.findById(gameSaveRecordId)).thenReturn(gameSave);
        Map<Class<? extends DataProvider>, Object> collected = new HashMap<>();
        collected.put(EventGamesProcessProvider.class, List.of("G1", "G2"));
        collected.put(GameResultsProcessProvider.class, "RESULTS");
        when(dataCollector.collectDataForCompleteEventHandler(request, handler.getDataProviders(), gameSave))
                .thenReturn(collected);

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        assertEquals(2, context.getData().size());
        assertEquals(List.of("G1", "G2"), context.getData().get(EventGamesProcessProvider.class));
        assertEquals("RESULTS", context.getData().get(GameResultsProcessProvider.class));
    }
}
