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
import pl.derleta.chess.step.service.provider.model.MonthSeasonGroupPlayerProcessProvider;
import pl.derleta.chess.step.service.provider.reference.GameTypeProcessProvider;
import pl.derleta.chess.step.service.provider.reference.RulesProcessProvider;
import pl.derleta.chess.step.service.provider.season.MonthlyGroupProcessProvider;
import pl.derleta.chess.step.service.provider.season.MonthlyPhaseProcessProvider;
import pl.derleta.chess.step.service.provider.season.MonthlyTournamentProcessProvider;
import pl.derleta.chess.step.service.provider.template.TempCalendarEventProcessProvider;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class StartMonthHandlerTest {

    private StepDataCollector dataCollector;
    private GameSaveProvider gameSaveProvider;
    private StartMonthHandler handler;

    @BeforeEach
    void setUp() {
        GameSaveRepository gameSaveRepository = mock(GameSaveRepository.class);
        GameSaveMapper gameSaveMapper = mock(GameSaveMapper.class);
        GameSaveStepRepository gameSaveStepRepository = mock(GameSaveStepRepository.class);
        GameSaveAchievementRepository gameSaveAchievementRepository = mock(GameSaveAchievementRepository.class);
        dataCollector = mock(StepDataCollector.class);
        gameSaveProvider = mock(GameSaveProvider.class);
        handler = new StartMonthHandler(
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
        assertEquals(7, providers.size());
        assertTrue(providers.containsAll(List.of(
                RulesProcessProvider.class,
                GameTypeProcessProvider.class,
                TempCalendarEventProcessProvider.class,
                MonthSeasonGroupPlayerProcessProvider.class,
                MonthlyGroupProcessProvider.class,
                MonthlyPhaseProcessProvider.class,
                MonthlyTournamentProcessProvider.class
        )));
    }

    @Test
    void getStep_default_returnsStartMonth() {
        // Arrange
        // Act
        NextStep step = handler.getStep();
        // Assert
        assertEquals(NextStepFactory.START_MONTH, step);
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
        when(dataCollector.collectDataForStartMonthHandler(request, handler.getDataProviders(), gameSave)).thenReturn(collected);

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        assertNotNull(context);
        assertEquals(gameSaveId, context.getGameSaveId());
        assertEquals(gameSaveStep, context.getGameSaveStep());
        assertSame(collected, context.getData());
        assertNotNull(context.getProcessFlags());
        assertTrue(context.getProcessFlags().isEmpty());
    }

    @Test
    void createContext_invokesProviderAndCollector_expectedInteractions() {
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
        when(dataCollector.collectDataForStartMonthHandler(any(), any(), any())).thenReturn(Map.of());

        // Act
        handler.createContext(request);

        // Assert
        verify(gameSaveProvider, times(1)).findById(gameSaveRecordId);

        @SuppressWarnings( "unchecked")
        ArgumentCaptor<List<Class<? extends DataProvider>>> providersCaptor = ArgumentCaptor.forClass(List.class);
        verify(dataCollector).collectDataForStartMonthHandler(eq(request), providersCaptor.capture(), eq(gameSave));
        assertEquals(handler.getDataProviders(), providersCaptor.getValue());
    }

    @Test
    void createContext_emptyCollectorResult_processFlagsEmpty() {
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
        when(dataCollector.collectDataForStartMonthHandler(request, handler.getDataProviders(), gameSave)).thenReturn(Map.of());

        // Act
        ProcessingContext context = handler.createContext(request);

        // Assert
        assertTrue(context.getData().isEmpty());
        assertTrue(context.getProcessFlags().isEmpty());
    }

}
