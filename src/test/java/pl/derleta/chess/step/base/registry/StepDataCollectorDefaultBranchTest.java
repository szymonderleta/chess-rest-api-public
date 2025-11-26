package pl.derleta.chess.step.base.registry;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class StepDataCollectorDefaultBranchTest {

    // simple test model data
    record TestData(String value) implements ModelData {
    }

    // unique dummy provider classes used as map keys
    static class DummyForCompleteEvent implements DataProvider {
        @Override
        public Class<? extends DataProvider> getProviderType() {
            return DummyForCompleteEvent.class;
        }

        @Override
        public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
            return null;
        }

        @Override
        public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
            return DataProvider.super.getDataForProcessor(gameSaveId, args);
        }
    }

    static class DummyForCloseTournament implements DataProvider {
        @Override
        public Class<? extends DataProvider> getProviderType() {
            return DummyForCloseTournament.class;
        }

        @Override
        public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
            return null;
        }
    }

    static class DummyForUpdatePhase implements DataProvider {
        @Override
        public Class<? extends DataProvider> getProviderType() {
            return DummyForUpdatePhase.class;
        }

        @Override
        public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
            return null;
        }
    }

    static class DummyForCloseMonth implements DataProvider {
        @Override
        public Class<? extends DataProvider> getProviderType() {
            return DummyForCloseMonth.class;
        }

        @Override
        public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
            return null;
        }
    }

    static class DummyForStartMonth implements DataProvider {
        @Override
        public Class<? extends DataProvider> getProviderType() {
            return DummyForStartMonth.class;
        }

        @Override
        public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
            return null;
        }
    }

    static class DummyForCreatePhases implements DataProvider {
        @Override
        public Class<? extends DataProvider> getProviderType() {
            return DummyForCreatePhases.class;
        }

        @Override
        public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
            return null;
        }
    }

    static class DummyForCloseSeason implements DataProvider {
        @Override
        public Class<? extends DataProvider> getProviderType() {
            return DummyForCloseSeason.class;
        }

        @Override
        public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
            return null;
        }
    }

    @Test
    void completeEvent_defaultBranch_invokesSimpleGet() {
        UUID requestId = UUID.randomUUID();
        GameSaveRequest request = GameSaveRequest.builder().id(requestId).build();

        DataProvider provider = mock(DataProvider.class);
        doReturn(DummyForCompleteEvent.class).when(provider).getProviderType();
        doReturn(new StepDataResult<>(new TestData("v1"))).when(provider).getDataForProcessor(eq(requestId));

        StepDataCollector collector = new StepDataCollector(List.of(provider));
        Map<Class<? extends DataProvider>, Object> out =
                collector.collectDataForCompleteEventHandler(request, List.of(DummyForCompleteEvent.class), new GameSave(null, null, null, null, null, null, null, null, null, null, null, null));

        assertTrue(out.containsKey(DummyForCompleteEvent.class));
        assertEquals("v1", ((TestData) out.get(DummyForCompleteEvent.class)).value());
        verify(provider, times(1)).getDataForProcessor(eq(requestId));
    }

    @Test
    void closeTournament_defaultBranch_invokesSimpleGet() {
        UUID requestId = UUID.randomUUID();
        GameSaveRequest request = GameSaveRequest.builder().id(requestId).build();

        DataProvider provider = mock(DataProvider.class);
        doReturn(DummyForCloseTournament.class).when(provider).getProviderType();
        doReturn(new StepDataResult<>(new TestData("v2"))).when(provider).getDataForProcessor(eq(requestId));

        StepDataCollector collector = new StepDataCollector(List.of(provider));
        Map<Class<? extends DataProvider>, Object> out =
                collector.collectDataForCloseTournamentHandler(request, List.of(DummyForCloseTournament.class), new GameSave(null, null, null, null, null, null, null, null, null, null, null, null));

        assertEquals("v2", ((TestData) out.get(DummyForCloseTournament.class)).value());
        verify(provider, times(1)).getDataForProcessor(eq(requestId));
    }

    @Test
    void updatePhase_defaultBranch_invokesSimpleGet() {
        UUID requestId = UUID.randomUUID();
        GameSaveRequest request = GameSaveRequest.builder().id(requestId).build();

        DataProvider provider = mock(DataProvider.class);
        doReturn(DummyForUpdatePhase.class).when(provider).getProviderType();
        doReturn(new StepDataResult<>(new TestData("v3"))).when(provider).getDataForProcessor(eq(requestId));

        StepDataCollector collector = new StepDataCollector(List.of(provider));
        Map<Class<? extends DataProvider>, Object> out =
                collector.collectDataForUpdatePhaseHandler(request, List.of(DummyForUpdatePhase.class), new GameSave(null, null, null, null, null, null, null, null, null, null, null, null));

        assertEquals("v3", ((TestData) out.get(DummyForUpdatePhase.class)).value());
        verify(provider, times(1)).getDataForProcessor(eq(requestId));
    }

    @Test
    void closeMonth_defaultBranch_invokesSimpleGet() {
        UUID requestId = UUID.randomUUID();
        GameSaveRequest request = GameSaveRequest.builder().id(requestId).build();

        DataProvider provider = mock(DataProvider.class);
        doReturn(DummyForCloseMonth.class).when(provider).getProviderType();
        doReturn(new StepDataResult<>(new TestData("v4"))).when(provider).getDataForProcessor(eq(requestId));

        StepDataCollector collector = new StepDataCollector(List.of(provider));
        Map<Class<? extends DataProvider>, Object> out =
                collector.collectDataForCloseMonthHandler(request, List.of(DummyForCloseMonth.class), new GameSave(null, null, null, null, null, null, null, null, null, null, null, null));

        assertEquals("v4", ((TestData) out.get(DummyForCloseMonth.class)).value());
        verify(provider, times(1)).getDataForProcessor(eq(requestId));
    }

    @Test
    void startMonth_defaultBranch_invokesSimpleGet() {
        UUID requestId = UUID.randomUUID();
        GameSaveRequest request = GameSaveRequest.builder().id(requestId).build();

        DataProvider provider = mock(DataProvider.class);
        doReturn(DummyForStartMonth.class).when(provider).getProviderType();
        doReturn(new StepDataResult<>(new TestData("v5"))).when(provider).getDataForProcessor(eq(requestId));

        StepDataCollector collector = new StepDataCollector(List.of(provider));
        Map<Class<? extends DataProvider>, Object> out =
                collector.collectDataForStartMonthHandler(request, List.of(DummyForStartMonth.class), new GameSave(null, null, null, null, null, null, null, null, null, null, null, null));

        assertEquals("v5", ((TestData) out.get(DummyForStartMonth.class)).value());
        verify(provider, times(1)).getDataForProcessor(eq(requestId));
    }

    @Test
    void createPhases_defaultBranch_invokesSimpleGet() {
        UUID requestId = UUID.randomUUID();
        GameSaveRequest request = GameSaveRequest.builder().id(requestId).build();
        GameSaveSeason season = new GameSaveSeason(UUID.randomUUID(), null, null, null, null, null, null, null);

        DataProvider provider = mock(DataProvider.class);
        doReturn(DummyForCreatePhases.class).when(provider).getProviderType();
        doReturn(new StepDataResult<>(new TestData("v6"))).when(provider).getDataForProcessor(eq(requestId));

        StepDataCollector collector = new StepDataCollector(List.of(provider));
        Map<Class<? extends DataProvider>, Object> out =
                collector.collectDataForCreatePhasesHandler(request, List.of(DummyForCreatePhases.class), season);

        assertEquals("v6", ((TestData) out.get(DummyForCreatePhases.class)).value());
        verify(provider, times(1)).getDataForProcessor(eq(requestId));
    }

    @Test
    void closeSeason_defaultBranch_invokesSimpleGet() {
        UUID requestId = UUID.randomUUID();
        GameSaveRequest request = GameSaveRequest.builder().id(requestId).build();
        GameSaveSeason season = new GameSaveSeason(UUID.randomUUID(), null, "S", null, 2025, null, null, null);

        DataProvider provider = mock(DataProvider.class);
        doReturn(DummyForCloseSeason.class).when(provider).getProviderType();
        doReturn(new StepDataResult<>(new TestData("v7"))).when(provider).getDataForProcessor(eq(requestId));

        StepDataCollector collector = new StepDataCollector(List.of(provider));
        Map<Class<? extends DataProvider>, Object> out =
                collector.collectDataForCloseSeasonHandler(request, List.of(DummyForCloseSeason.class), season);

        assertEquals("v7", ((TestData) out.get(DummyForCloseSeason.class)).value());
        verify(provider, times(1)).getDataForProcessor(eq(requestId));
    }

}
