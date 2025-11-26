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
import pl.derleta.chess.step.service.provider.game.*;
import pl.derleta.chess.step.service.provider.template.TempTournamentPhaseProcessProvider;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CloseMonthHandlerTest {

    private StepDataCollector dataCollector;
    private GameSaveProvider gameSaveProvider;
    private CloseMonthHandler handler;

    @BeforeEach
    void setUp() {
        GameSaveRepository gameSaveRepository = mock(GameSaveRepository.class);
        GameSaveMapper gameSaveMapper = mock(GameSaveMapper.class);
        GameSaveStepRepository gameSaveStepRepository = mock(GameSaveStepRepository.class);
        GameSaveAchievementRepository gameSaveAchievementRepository = mock(GameSaveAchievementRepository.class);
        dataCollector = mock(StepDataCollector.class);
        gameSaveProvider = mock(GameSaveProvider.class);
        handler = new CloseMonthHandler(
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
        )));
    }

    @Test
    void getStep_default_returnsCloseMonth() {
        // Arrange

        // Act
        NextStep step = handler.getStep();

        // Assert
        assertEquals(NextStepFactory.CLOSE_MONTH, step);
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
        collected.put(MonthlyGamesProcessProvider.class, List.of("G1","G2"));
        when(dataCollector.collectDataForCloseMonthHandler(request, handler.getDataProviders(), gameSave))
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
        when(dataCollector.collectDataForCloseMonthHandler(any(), any(), any())).thenReturn(Map.of());

        // Act
        handler.createContext(request);

        // Assert
        verify(gameSaveProvider).findById(recordId);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Class<? extends DataProvider>>> captor = ArgumentCaptor.forClass(List.class);
        verify(dataCollector).collectDataForCloseMonthHandler(eq(request), captor.capture(), eq(gameSave));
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
        when(dataCollector.collectDataForCloseMonthHandler(request, handler.getDataProviders(), gameSave))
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
        collected.put(MonthlyPlayerGamesProcessProvider.class, "PLAYER_GAMES");
        collected.put(GameSaveRankingGlobalProcessProvider.class, "GLOBAL_RANK");
        when(dataCollector.collectDataForCloseMonthHandler(request, handler.getDataProviders(), gameSave))
                .thenReturn(collected);

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        assertEquals(2, context.getData().size());
        assertEquals("PLAYER_GAMES", context.getData().get(MonthlyPlayerGamesProcessProvider.class));
        assertEquals("GLOBAL_RANK", context.getData().get(GameSaveRankingGlobalProcessProvider.class));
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
        when(dataCollector.collectDataForCloseMonthHandler(any(), any(), isNull()))
                .thenReturn(Map.of());

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        assertNotNull(context);
        verify(dataCollector).collectDataForCloseMonthHandler(eq(request), eq(handler.getDataProviders()), isNull());
    }

    @Test
    void createContext_collectorReturnsUnexpectedProvider_extraRetained() {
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
        collected.put(GameSaveProcessProvider.class, "SAVE");
        class DummyProvider implements DataProvider {
            @Override
            public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
                return null;
            }
        }
        collected.put(DummyProvider.class, "EXTRA");
        when(dataCollector.collectDataForCloseMonthHandler(request, handler.getDataProviders(), gameSave))
                .thenReturn(collected);

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        assertEquals("SAVE", context.getData().get(GameSaveProcessProvider.class));
        assertEquals("EXTRA", context.getData().get(DummyProvider.class));
    }

}
