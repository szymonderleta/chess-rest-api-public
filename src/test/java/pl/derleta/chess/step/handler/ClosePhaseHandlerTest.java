package pl.derleta.chess.step.handler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import pl.derleta.chess.domain.model.ModelData;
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
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.factory.NextStepFactory;
import pl.derleta.chess.step.base.registry.StepDataCollector;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.CurrentPhaseGroupsProcessProvider;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class ClosePhaseHandlerTest {

    private StepDataCollector dataCollector;
    private GameSaveProvider gameSaveProvider;
    private ClosePhaseHandler handler;

    @BeforeEach
    void setUp() {
        GameSaveRepository gameSaveRepository = mock(GameSaveRepository.class);
        GameSaveMapper gameSaveMapper = mock(GameSaveMapper.class);
        GameSaveStepRepository gameSaveStepRepository = mock(GameSaveStepRepository.class);
        GameSaveAchievementRepository gameSaveAchievementRepository = mock(GameSaveAchievementRepository.class);
        dataCollector = mock(StepDataCollector.class);
        gameSaveProvider = mock(GameSaveProvider.class);
        handler = new ClosePhaseHandler(
                gameSaveRepository,
                gameSaveMapper,
                gameSaveStepRepository,
                gameSaveAchievementRepository,
                dataCollector,
                gameSaveProvider
        );
    }

    @Test
    void constructor_providersConfigured_singleProvider() {
        // Arrange

        // Act
        List<Class<? extends DataProvider>> providers = handler.getDataProviders();

        // Assert
        assertEquals(1, providers.size());
        assertEquals(CurrentPhaseGroupsProcessProvider.class, providers.getFirst());
    }

    @Test
    void getStep_default_returnsClosePhase() {
        // Arrange

        // Act
        NextStep step = handler.getStep();

        // Assert
        assertEquals(NextStepFactory.CLOSE_PHASE, step);
    }

    @Test
    void createContext_validRequest_buildsProcessingContext() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID recordId = UUID.randomUUID();
        GameSaveStep gameSaveStep = mock(GameSaveStep.class);
        when(gameSaveStep.gameSaveId()).thenReturn(recordId);
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        when(request.getGameSaveStep()).thenReturn(gameSaveStep);
        GameSave gameSave = mock(GameSave.class);
        when(gameSaveProvider.findById(recordId)).thenReturn(gameSave);
        Map<Class<? extends DataProvider>, Object> collected = new HashMap<>();
        collected.put(CurrentPhaseGroupsProcessProvider.class, List.of("G1","G2"));
        when(dataCollector.collectDataForClosePhaseHandler(request, handler.getDataProviders(), gameSave))
                .thenReturn(collected);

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
        UUID recordId = UUID.randomUUID();
        GameSaveStep step = mock(GameSaveStep.class);
        when(step.gameSaveId()).thenReturn(recordId);
        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        when(request.getGameSaveStep()).thenReturn(step);
        GameSave gameSave = mock(GameSave.class);
        when(gameSaveProvider.findById(recordId)).thenReturn(gameSave);
        when(dataCollector.collectDataForClosePhaseHandler(any(), any(), any())).thenReturn(Map.of());

        // Act
        handler.createContext(request);

        // Assert
        verify(gameSaveProvider).findById(recordId);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Class<? extends DataProvider>>> captor = ArgumentCaptor.forClass(List.class);
        verify(dataCollector).collectDataForClosePhaseHandler(eq(request), captor.capture(), eq(gameSave));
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
        when(dataCollector.collectDataForClosePhaseHandler(request, handler.getDataProviders(), gameSave))
                .thenReturn(Map.of());

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        assertTrue(context.getData().isEmpty());
        assertTrue(context.getProcessFlags().isEmpty());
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
        when(dataCollector.collectDataForClosePhaseHandler(any(), any(), isNull()))
                .thenReturn(Map.of());

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        assertNotNull(context);
        verify(dataCollector).collectDataForClosePhaseHandler(eq(request), eq(handler.getDataProviders()), isNull());
    }

    @Test
    void createContext_collectorReturnsAdditionalEntries_allRetained() {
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
        collected.put(CurrentPhaseGroupsProcessProvider.class, "GROUPS");
        // Simulate unexpected extra entry returned by the collector
        class DummyProvider implements DataProvider {
            @Override
            public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
                return null;
            }
        }
        collected.put(DummyProvider.class, "EXTRA");
        when(dataCollector.collectDataForClosePhaseHandler(request, handler.getDataProviders(), gameSave))
                .thenReturn(collected);

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        assertEquals(2, context.getData().size());
        assertEquals("GROUPS", context.getData().get(CurrentPhaseGroupsProcessProvider.class));
        assertEquals("EXTRA", context.getData().get(DummyProvider.class));
    }

}
