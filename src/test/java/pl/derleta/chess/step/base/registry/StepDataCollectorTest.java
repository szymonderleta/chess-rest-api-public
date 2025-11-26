package pl.derleta.chess.step.base.registry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.reference.Ranking;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.*;
import pl.derleta.chess.step.service.provider.season.*;
import pl.derleta.chess.step.service.provider.model.SeasonAchievementsProcessProvider;
import pl.derleta.chess.step.service.provider.template.CurrentPhaseTempCalendarEventProcessProvider;
import pl.derleta.chess.step.service.provider.game.ChessTitleCandidatesFromSeasonRankingProcessProvider;
import pl.derleta.chess.step.service.provider.season.TournamentPlayerPositionProcessProvider;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class StepDataCollectorTest {

    // Simple helper DTO used by tests for generic providers
    static class DummyProvider implements DataProvider {
        @Override
        public StepDataResult<? extends pl.derleta.chess.domain.model.ModelData> getDataForProcessor(UUID gameSaveId) {
            return null;
        }
    }

    // Simple ModelData implementation used in assertions
    record TestData(String value) implements ModelData {}

    private UUID requestId;
    private GameSaveRequest request;

    @BeforeEach
    void setUp() {
        // Arrange (common): prepare a request id for routing verification
        requestId = UUID.randomUUID();
        request = GameSaveRequest.builder().id(requestId).build();
    }

    @Test
    @DisplayName("collectData_whenProviderPresent_returnsExtractedData")
    void collectData_whenProviderPresent_returnsExtractedData() {
        // Arrange
        DataProvider provider = mock(DataProvider.class, withSettings().name("GenericProvider"));
        doReturn(DataProvider.class).when(provider).getProviderType();
        doReturn(new StepDataResult<>(new TestData("singleValue"))).when(provider).getDataForProcessor(requestId);

        StepDataCollector collector = new StepDataCollector(List.of(provider));

        // Act
        Map<Class<? extends DataProvider>, Object> out = collector.collectData(request, List.of(DataProvider.class));

        // Assert
        assertNotNull(out);
        assertEquals(1, out.size());
        assertInstanceOf(TestData.class, out.get(DataProvider.class));
        assertEquals("singleValue", ((TestData) out.get(DataProvider.class)).value());
        verify(provider, times(1)).getDataForProcessor(requestId);
    }

    @Test
    @DisplayName("collectData_whenResultIsList_returnsList")
    void collectData_whenResultIsList_returnsList() {
        // Arrange
        MonthlyGroupProcessProvider provider = mock(MonthlyGroupProcessProvider.class);
        doReturn(MonthlyGroupProcessProvider.class).when(provider).getProviderType();
        doReturn(new StepDataResult<>(List.of(new TestData("a"), new TestData("b")))).when(provider).getDataForProcessor(requestId);

        StepDataCollector collector = new StepDataCollector(List.of(provider));

        // Act
        Map<Class<? extends DataProvider>, Object> out = collector.collectData(request, List.of(MonthlyGroupProcessProvider.class));

        // Assert
        assertTrue(out.containsKey(MonthlyGroupProcessProvider.class));
        assertInstanceOf(List.class, out.get(MonthlyGroupProcessProvider.class));
        List<?> list = (List<?>) out.get(MonthlyGroupProcessProvider.class);
        assertEquals(2, list.size());
        assertInstanceOf(TestData.class, list.getFirst());
    }

    @Test
    @DisplayName("collectData_whenResultIsNull_returnsNull")
    void collectData_whenResultIsNull_returnsNull() {
        // Arrange
        SeasonTournamentProcessProvider provider = mock(SeasonTournamentProcessProvider.class);
        doReturn(SeasonTournamentProcessProvider.class).when(provider).getProviderType();
        doReturn(null).when(provider).getDataForProcessor(requestId);

        StepDataCollector collector = new StepDataCollector(List.of(provider));

        // Act
        Map<Class<? extends DataProvider>, Object> out = collector.collectData(request, List.of(SeasonTournamentProcessProvider.class));

        // Assert
        assertTrue(out.containsKey(SeasonTournamentProcessProvider.class));
        assertNull(out.get(SeasonTournamentProcessProvider.class));
    }

    @Test
    @DisplayName("collectDataForCloseSeasonHandler_unfinishedAndRankingAndAchievements_routedWithProperArgs")
    void collectDataForCloseSeasonHandler_unfinishedAndRankingAndAchievements_routedWithProperArgs() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        Ranking ranking = new Ranking(7, "ranking");
        GameSaveSeason gameSaveSeason = new GameSaveSeason(seasonId, null, "S", null, 2025, ranking, null, null);

        UnfinishedSeasonGameProcessProvider unfinishedGame = mock(UnfinishedSeasonGameProcessProvider.class);
        doReturn(UnfinishedSeasonGameProcessProvider.class).when(unfinishedGame).getProviderType();
        doReturn(new StepDataResult<>(new TestData("ug"))).when(unfinishedGame).getDataForProcessor(any(), any());

        ChessTitleCandidatesFromSeasonRankingProcessProvider rankingProv = mock(ChessTitleCandidatesFromSeasonRankingProcessProvider.class);
        doReturn(ChessTitleCandidatesFromSeasonRankingProcessProvider.class).when(rankingProv).getProviderType();
        doReturn(new StepDataResult<>(new TestData("rk"))).when(rankingProv).getDataForProcessor(any(), any());

        SeasonAchievementsProcessProvider achievements = mock(SeasonAchievementsProcessProvider.class);
        doReturn(SeasonAchievementsProcessProvider.class).when(achievements).getProviderType();
        doReturn(new StepDataResult<>(new TestData("ach"))).when(achievements).getDataForProcessor(any(), any());

        StepDataCollector collector = new StepDataCollector(List.of(unfinishedGame, rankingProv, achievements));

        // Act
        Map<Class<? extends DataProvider>, Object> out = collector.collectDataForCloseSeasonHandler(
                request,
                List.of(
                        UnfinishedSeasonGameProcessProvider.class,
                        ChessTitleCandidatesFromSeasonRankingProcessProvider.class,
                        SeasonAchievementsProcessProvider.class
                ),
                gameSaveSeason
        );

        // Assert
        assertEquals("ug", ((TestData) out.get(UnfinishedSeasonGameProcessProvider.class)).value());
        assertEquals("rk", ((TestData) out.get(ChessTitleCandidatesFromSeasonRankingProcessProvider.class)).value());
        assertEquals("ach", ((TestData) out.get(SeasonAchievementsProcessProvider.class)).value());

        // Verify exact args routed
        ArgumentCaptor<Object[]> captor = ArgumentCaptor.forClass(Object[].class);
        verify(unfinishedGame).getDataForProcessor(eq(requestId), captor.capture());
        assertEquals(seasonId, captor.getValue()[0]);

        ArgumentCaptor<Object[]> captor2 = ArgumentCaptor.forClass(Object[].class);
        verify(rankingProv).getDataForProcessor(eq(requestId), captor2.capture());
        assertEquals(ranking.id(), captor2.getValue()[0]);

        ArgumentCaptor<Object[]> captor3 = ArgumentCaptor.forClass(Object[].class);
        verify(achievements).getDataForProcessor(eq(requestId), captor3.capture());
        assertSame(gameSaveSeason, captor3.getValue()[0]);
    }

    @Test
    @DisplayName("collectDataForCreatePhasesHandler_seasonTournamentProvider_usesSeasonId")
    void collectDataForCreatePhasesHandler_seasonTournamentProvider_usesSeasonId() {
        // Arrange
        UUID seasonId = UUID.randomUUID();
        GameSaveSeason gameSaveSeason = new GameSaveSeason(seasonId, null, null, null, null, null, null, null);

        SeasonTournamentProcessProvider provider = mock(SeasonTournamentProcessProvider.class);
        doReturn(SeasonTournamentProcessProvider.class).when(provider).getProviderType();
        doReturn(new StepDataResult<>(new TestData("ok"))).when(provider).getDataForProcessor(any(), any());

        StepDataCollector collector = new StepDataCollector(List.of(provider));

        // Act
        Map<Class<? extends DataProvider>, Object> out = collector.collectDataForCreatePhasesHandler(
                request,
                List.of(SeasonTournamentProcessProvider.class),
                gameSaveSeason
        );

        // Assert
        assertEquals("ok", ((TestData) out.get(SeasonTournamentProcessProvider.class)).value());
        ArgumentCaptor<Object[]> captor = ArgumentCaptor.forClass(Object[].class);
        verify(provider).getDataForProcessor(eq(requestId), captor.capture());
        assertEquals(seasonId, captor.getValue()[0]);
    }

    @Test
    @DisplayName("collectDataForStartMonthHandler_monthlyGroupProvider_passesGameSave")
    void collectDataForStartMonthHandler_monthlyGroupProvider_passesGameSave() {
        // Arrange
        GameSave gameSave = new GameSave(null, null, null, null, null, null, null, null, null, null, null, null);
        MonthlyGroupProcessProvider provider = mock(MonthlyGroupProcessProvider.class);
        doReturn(MonthlyGroupProcessProvider.class).when(provider).getProviderType();
        doReturn(new StepDataResult<>(List.of(new TestData("ok")))).when(provider).getDataForProcessor(any(), any());

        StepDataCollector collector = new StepDataCollector(List.of(provider));

        // Act
        Map<Class<? extends DataProvider>, Object> out = collector.collectDataForStartMonthHandler(
                request,
                List.of(MonthlyGroupProcessProvider.class),
                gameSave
        );

        // Assert
        assertInstanceOf(List.class, out.get(MonthlyGroupProcessProvider.class));
        ArgumentCaptor<Object[]> captor = ArgumentCaptor.forClass(Object[].class);
        verify(provider).getDataForProcessor(eq(requestId), captor.capture());
        assertSame(gameSave, captor.getValue()[0]);
    }

    @Test
    @DisplayName("collectDataForCloseMonthHandler_monthlyAndAwards_passesGameSave")
    void collectDataForCloseMonthHandler_monthlyAndAwards_passesGameSave() {
        // Arrange
        GameSave gameSave = new GameSave(null, null, null, null, null, null, null, null, null, null, null, null);

        MonthlyGamesProcessProvider monthly = mock(MonthlyGamesProcessProvider.class);
        doReturn(MonthlyGamesProcessProvider.class).when(monthly).getProviderType();
        doReturn(new StepDataResult<>(new TestData("m"))).when(monthly).getDataForProcessor(any(), any());

        AwardTrophyScoresProcessProvider awards = mock(AwardTrophyScoresProcessProvider.class);
        doReturn(AwardTrophyScoresProcessProvider.class).when(awards).getProviderType();
        doReturn(new StepDataResult<>(new TestData("a"))).when(awards).getDataForProcessor(any(), any());

        StepDataCollector collector = new StepDataCollector(List.of(monthly, awards));

        // Act
        Map<Class<? extends DataProvider>, Object> out = collector.collectDataForCloseMonthHandler(
                request,
                List.of(MonthlyGamesProcessProvider.class, AwardTrophyScoresProcessProvider.class),
                gameSave
        );

        // Assert
        assertEquals("m", ((TestData) out.get(MonthlyGamesProcessProvider.class)).value());
        assertEquals("a", ((TestData) out.get(AwardTrophyScoresProcessProvider.class)).value());
        verify(monthly).getDataForProcessor(eq(requestId), any());
        verify(awards).getDataForProcessor(eq(requestId), any());
    }

    @Test
    @DisplayName("collectDataForClosePhaseHandler_genericProvider_passesGameSave")
    void collectDataForClosePhaseHandler_genericProvider_passesGameSave() {
        // Arrange
        GameSave gameSave = new GameSave(null, null, null, null, null, null, null, null, null, null, null, null);
        DummyProvider provider = mock(DummyProvider.class);
        doReturn(DummyProvider.class).when(provider).getProviderType();
        doReturn(new StepDataResult<>(new TestData("t"))).when(provider).getDataForProcessor(any(), any());

        StepDataCollector collector = new StepDataCollector(List.of(provider));

        // Act
        Map<Class<? extends DataProvider>, Object> out = collector.collectDataForClosePhaseHandler(
                request,
                List.of(DummyProvider.class),
                gameSave
        );

        // Assert
        assertEquals("t", ((TestData) out.get(DummyProvider.class)).value());
        ArgumentCaptor<Object[]> captor = ArgumentCaptor.forClass(Object[].class);
        verify(provider).getDataForProcessor(eq(requestId), captor.capture());
        assertSame(gameSave, captor.getValue()[0]);
    }

    @Test
    @DisplayName("collectDataForUpdatePhaseHandler_currentPhaseCalendarProvider_passesGameSave")
    void collectDataForUpdatePhaseHandler_currentPhaseCalendarProvider_passesGameSave() {
        // Arrange
        GameSave gameSave = new GameSave(null, null, null, null, null, null, null, null, null, null, null, null);
        CurrentPhaseTempCalendarEventProcessProvider provider = mock(CurrentPhaseTempCalendarEventProcessProvider.class);
        doReturn(CurrentPhaseTempCalendarEventProcessProvider.class).when(provider).getProviderType();
        doReturn(new StepDataResult<>(new TestData("ok"))).when(provider).getDataForProcessor(any(), any());

        StepDataCollector collector = new StepDataCollector(List.of(provider));

        // Act
        Map<Class<? extends DataProvider>, Object> out = collector.collectDataForUpdatePhaseHandler(
                request,
                List.of(CurrentPhaseTempCalendarEventProcessProvider.class),
                gameSave
        );

        // Assert
        assertEquals("ok", ((TestData) out.get(CurrentPhaseTempCalendarEventProcessProvider.class)).value());
        verify(provider).getDataForProcessor(eq(requestId), any());
    }

    @Test
    @DisplayName("collectDataForCloseTournamentHandler_playerPositionProvider_passesGameSave")
    void collectDataForCloseTournamentHandler_playerPositionProvider_passesGameSave() {
        // Arrange
        GameSave gameSave = new GameSave(null, null, null, null, null, null, null, null, null, null, null, null);
        TournamentPlayerPositionProcessProvider provider = mock(TournamentPlayerPositionProcessProvider.class);
        doReturn(TournamentPlayerPositionProcessProvider.class).when(provider).getProviderType();
        doReturn(new StepDataResult<>(new TestData("99"))).when(provider).getDataForProcessor(any(), any());

        StepDataCollector collector = new StepDataCollector(List.of(provider));

        // Act
        Map<Class<? extends DataProvider>, Object> out = collector.collectDataForCloseTournamentHandler(
                request,
                List.of(TournamentPlayerPositionProcessProvider.class),
                gameSave
        );

        // Assert
        assertEquals("99", ((TestData) out.get(TournamentPlayerPositionProcessProvider.class)).value());
        verify(provider).getDataForProcessor(eq(requestId), any());
    }

    @Test
    @DisplayName("collectDataForCompleteEventHandler_eventProviders_passGameSave")
    void collectDataForCompleteEventHandler_eventProviders_passGameSave() {
        // Arrange
        GameSave gameSave = new GameSave(null, null, null, null, null, null, null, null, null, null, null, null);

        EventPlayerGamesProcessProvider p1 = mock(EventPlayerGamesProcessProvider.class);
        doReturn(EventPlayerGamesProcessProvider.class).when(p1).getProviderType();
        doReturn(new StepDataResult<>(new TestData("p1"))).when(p1).getDataForProcessor(any(), any());

        EventGamesProcessProvider p2 = mock(EventGamesProcessProvider.class);
        doReturn(EventGamesProcessProvider.class).when(p2).getProviderType();
        doReturn(new StepDataResult<>(new TestData("p2"))).when(p2).getDataForProcessor(any(), any());

        EventGroupPlayersProcessProvider p3 = mock(EventGroupPlayersProcessProvider.class);
        doReturn(EventGroupPlayersProcessProvider.class).when(p3).getProviderType();
        doReturn(new StepDataResult<>(new TestData("p3"))).when(p3).getDataForProcessor(any(), any());

        StepDataCollector collector = new StepDataCollector(List.of(p1, p2, p3));

        // Act
        Map<Class<? extends DataProvider>, Object> out = collector.collectDataForCompleteEventHandler(
                request,
                List.of(
                        EventPlayerGamesProcessProvider.class,
                        EventGamesProcessProvider.class,
                        EventGroupPlayersProcessProvider.class
                ),
                gameSave
        );

        // Assert
        assertEquals("p1", ((TestData) out.get(EventPlayerGamesProcessProvider.class)).value());
        assertEquals("p2", ((TestData) out.get(EventGamesProcessProvider.class)).value());
        assertEquals("p3", ((TestData) out.get(EventGroupPlayersProcessProvider.class)).value());
        verify(p1).getDataForProcessor(eq(requestId), any());
        verify(p2).getDataForProcessor(eq(requestId), any());
        verify(p3).getDataForProcessor(eq(requestId), any());
    }
}
