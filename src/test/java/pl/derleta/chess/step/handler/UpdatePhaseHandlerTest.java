package pl.derleta.chess.step.handler;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;
import pl.derleta.chess.repository.game.save.GameSaveAchievementRepository;
import pl.derleta.chess.repository.game.save.GameSaveRepository;
import pl.derleta.chess.repository.game.save.GameSaveStepRepository;
import pl.derleta.chess.service.game.save.GameSaveProvider;
import pl.derleta.chess.step.base.ProcessingContext;
import pl.derleta.chess.step.base.registry.StepDataCollector;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.reference.GameTypeProcessProvider;
import pl.derleta.chess.step.service.provider.reference.RulesProcessProvider;
import pl.derleta.chess.step.service.provider.season.OnlyForProgressivePreviousPhasePlayersProcessProvider;
import pl.derleta.chess.step.service.provider.season.PreviousPhasePlayersProcessProvider;
import pl.derleta.chess.step.service.provider.season.UpdatePhaseGroupsProcessProvider;
import pl.derleta.chess.step.service.provider.season.UpdatePhaseProcessProvider;
import pl.derleta.chess.step.service.provider.template.CurrentPhaseTempCalendarEventProcessProvider;
import pl.derleta.chess.step.service.provider.template.PreviousTempTournamentPhaseProcessProvider;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class UpdatePhaseHandlerTest {

    @Test
    void createContext_validRequest_buildsProcessingContext() {
        GameSaveRepository gameSaveRepository = mock(GameSaveRepository.class);
        GameSaveMapper gameSaveMapper = mock(GameSaveMapper.class);
        GameSaveStepRepository gameSaveStepRepository = mock(GameSaveStepRepository.class);
        GameSaveAchievementRepository gameSaveAchievementRepository = mock(GameSaveAchievementRepository.class);
        StepDataCollector dataCollector = mock(StepDataCollector.class);
        GameSaveProvider gameSaveProvider = mock(GameSaveProvider.class);

        UpdatePhaseHandler handler = new UpdatePhaseHandler(
                gameSaveRepository,
                gameSaveMapper,
                gameSaveStepRepository,
                gameSaveAchievementRepository,
                dataCollector,
                gameSaveProvider
        );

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
        collected.put(UpdatePhaseProcessProvider.class, "VALUE");
        when(dataCollector.collectDataForUpdatePhaseHandler(request, handler.getDataProviders(), gameSave))
                .thenReturn(collected);

        ProcessingContext ctx = handler.createContext(request);

        assertNotNull(ctx);
        assertEquals(gameSaveId, ctx.getGameSaveId());
        assertEquals(gameSaveStep, ctx.getGameSaveStep());
        assertEquals(collected, ctx.getData());
        assertNotNull(ctx.getProcessFlags());
        assertTrue(ctx.getProcessFlags().isEmpty());

        verify(gameSaveProvider).findById(gameSaveRecordId);
        verify(dataCollector).collectDataForUpdatePhaseHandler(request, handler.getDataProviders(), gameSave);
    }

    @Test
    void createContext_invokesCollectorWithAllProviders() {
        GameSaveRepository gameSaveRepository = mock(GameSaveRepository.class);
        GameSaveMapper gameSaveMapper = mock(GameSaveMapper.class);
        GameSaveStepRepository gameSaveStepRepository = mock(GameSaveStepRepository.class);
        GameSaveAchievementRepository gameSaveAchievementRepository = mock(GameSaveAchievementRepository.class);
        StepDataCollector dataCollector = mock(StepDataCollector.class);
        GameSaveProvider gameSaveProvider = mock(GameSaveProvider.class);

        UpdatePhaseHandler handler = new UpdatePhaseHandler(
                gameSaveRepository,
                gameSaveMapper,
                gameSaveStepRepository,
                gameSaveAchievementRepository,
                dataCollector,
                gameSaveProvider
        );

        UUID gameSaveId = UUID.randomUUID();
        UUID gameSaveRecordId = UUID.randomUUID();

        GameSaveStep step = mock(GameSaveStep.class);
        when(step.gameSaveId()).thenReturn(gameSaveRecordId);

        GameSaveRequest request = mock(GameSaveRequest.class);
        when(request.getId()).thenReturn(gameSaveId);
        when(request.getGameSaveStep()).thenReturn(step);

        GameSave gameSave = mock(GameSave.class);
        when(gameSaveProvider.findById(gameSaveRecordId)).thenReturn(gameSave);
        when(dataCollector.collectDataForUpdatePhaseHandler(any(), any(), any())).thenReturn(Map.of());

        handler.createContext(request);

        @SuppressWarnings( "unchecked")
        ArgumentCaptor<List<Class<? extends DataProvider>>> providersCaptor = ArgumentCaptor.forClass(List.class);
        verify(dataCollector).collectDataForUpdatePhaseHandler(eq(request), providersCaptor.capture(), eq(gameSave));

        List<Class<? extends DataProvider>> providers = providersCaptor.getValue();
        assertTrue(providers.contains(UpdatePhaseProcessProvider.class));
        assertTrue(providers.contains(UpdatePhaseGroupsProcessProvider.class));
        assertTrue(providers.contains(GameTypeProcessProvider.class));
        assertTrue(providers.contains(RulesProcessProvider.class));
        assertTrue(providers.contains(CurrentPhaseTempCalendarEventProcessProvider.class));
        assertTrue(providers.contains(OnlyForProgressivePreviousPhasePlayersProcessProvider.class));
        assertTrue(providers.contains(PreviousPhasePlayersProcessProvider.class));
        assertTrue(providers.contains(PreviousTempTournamentPhaseProcessProvider.class));
        assertEquals(8, providers.size());
    }

}
