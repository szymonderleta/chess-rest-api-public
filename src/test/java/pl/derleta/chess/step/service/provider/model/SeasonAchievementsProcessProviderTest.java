package pl.derleta.chess.step.service.provider.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.*;
import pl.derleta.chess.domain.model.reference.Ranking;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.factory.PlayerTestFactory;
import pl.derleta.chess.service.game.GameProvider;
import pl.derleta.chess.service.game.save.*;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.domain.model.SeasonAchievementModel;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class SeasonAchievementsProcessProviderTest {

    @Test
    void getDataForProcessor_withoutArgs_shouldThrowUnsupportedOperationException() {
        // Arrange
        GameSaveAwardProvider awardProvider = mock(GameSaveAwardProvider.class);
        GameSaveMedalProvider medalProvider = mock(GameSaveMedalProvider.class);
        GameSaveRankingSeasonProvider rankingProvider = mock(GameSaveRankingSeasonProvider.class);
        GameSaveAchievementCounterProvider counterProvider = mock(GameSaveAchievementCounterProvider.class);
        GameSavePlayerProvider playerProvider = mock(GameSavePlayerProvider.class);
        GameProvider gameProvider = mock(GameProvider.class);
        SeasonAchievementsProcessProvider provider = new SeasonAchievementsProcessProvider(
                awardProvider, medalProvider, rankingProvider, counterProvider, playerProvider, gameProvider);
        UUID gameSaveId = UUID.randomUUID();

        // Act
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class,
                () -> provider.getDataForProcessor(gameSaveId));

        // Assert
        assertEquals("This method is not supported for this provider", ex.getMessage());
        verifyNoInteractions(awardProvider, medalProvider, rankingProvider, counterProvider, gameProvider);
    }

    @Test
    void getDataForProcessor_withSeason_buildsModelWithAllFetchedData() {
        // Arrange
        GameSaveAwardProvider awardProvider = mock(GameSaveAwardProvider.class);
        GameSaveMedalProvider medalProvider = mock(GameSaveMedalProvider.class);
        GameSaveRankingSeasonProvider rankingProvider = mock(GameSaveRankingSeasonProvider.class);
        GameSaveAchievementCounterProvider counterProvider = mock(GameSaveAchievementCounterProvider.class);
        GameSavePlayerProvider playerProvider = mock(GameSavePlayerProvider.class);
        GameSavePlayer gameSavePlayer = PlayerTestFactory.createGameSavePlayerCpu();
        when(playerProvider.findByGameSaveAndPlayerId(any(), any())).thenReturn(gameSavePlayer);
        GameProvider gameProvider = mock(GameProvider.class);
        SeasonAchievementsProcessProvider provider = new SeasonAchievementsProcessProvider(
                awardProvider, medalProvider, rankingProvider, counterProvider, playerProvider, gameProvider);

        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        int rankingId = 7;

        GameSave gameSave = new GameSave(gameSaveId, "name", gameSavePlayer.id(), null,
                new Status(1, "ACTIVE", null), null, null, null, null, null, null, null);
        GameSaveSeason season = new GameSaveSeason(seasonId, gameSave, "S1",
                new Status(1, "ACTIVE", null), 2025, new Ranking(rankingId, "R"), null, null);

        int distinctAwards = 4;
        List<GameSaveAward> awards = List.of(
                new GameSaveAward(UUID.randomUUID(), gameSaveId, seasonId, null, null, null, null, null, null)
        );
        List<GameSaveMedal> medals = List.of(
                new GameSaveMedal(UUID.randomUUID(), gameSaveId, seasonId, null, gameSavePlayer, null, 1, null, null)
        );
        GameSaveRankingSeason ranking = new GameSaveRankingSeason(UUID.randomUUID(), gameSaveId, rankingId,
                null, 3, 1, 1200, 2, 4, 0.66f, 10, 5, 0, null, null);
        GameSaveAchievementCounter mvpCounter = new GameSaveAchievementCounter(56, gameSaveId, 3.0, null, null);
        int gmGames = 2;
        int swissWins = 5;

        when(awardProvider.countDistinctAwardId(gameSaveId, gameSavePlayer.id())).thenReturn(distinctAwards);
        when(awardProvider.findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayer.id())).thenReturn(awards);
        when(medalProvider.findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayer.id())).thenReturn(medals);
        when(rankingProvider.findPlayerRankingByGameSaveIdAndRankingId(gameSaveId, rankingId, gameSavePlayer.id())).thenReturn(ranking);
        when(counterProvider.findByGameSaveIdAndAchievementId(eq(gameSaveId), anyInt())).thenReturn(mvpCounter);
        when(gameProvider.countGamesAgainstGrandMastersInSeason(gameSaveId, seasonId, gameSavePlayer.id())).thenReturn(gmGames);
        when(gameProvider.countSwissWinsInSeason(gameSaveId, seasonId, gameSavePlayer.id())).thenReturn(swissWins);

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId, season);

        // Assert
        assertNotNull(result);
        assertFalse(result.isList());
        SeasonAchievementModel model = (SeasonAchievementModel) result.getSingle();
        assertNotNull(model);
        assertEquals(distinctAwards, model.distinctPlayerAwards());
        assertEquals(awards, model.playerAwards());
        assertEquals(medals, model.playerMedals());
        assertEquals(ranking, model.seasonRanking());
        assertEquals(mvpCounter, model.mvpAchievementCounter());
        assertEquals(gmGames, model.gamesAgainstGrandMaster());
        assertEquals(swissWins, model.winsInSwissGames());

        verify(awardProvider).countDistinctAwardId(gameSaveId, gameSavePlayer.id());
        verify(awardProvider).findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayer.id());
        verify(medalProvider).findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayer.id());
        verify(rankingProvider).findPlayerRankingByGameSaveIdAndRankingId(gameSaveId, rankingId, gameSavePlayer.id());
        verify(counterProvider).findByGameSaveIdAndAchievementId(eq(gameSaveId), anyInt());
        verify(gameProvider).countGamesAgainstGrandMastersInSeason(gameSaveId, seasonId, gameSavePlayer.id());
        verify(gameProvider).countSwissWinsInSeason(gameSaveId, seasonId, gameSavePlayer.id());
        verifyNoMoreInteractions(awardProvider, medalProvider, rankingProvider, counterProvider, gameProvider);
    }

    @Test
    void getDataForProcessor_withSeason_handlesEmptyAndNulls() {
        // Arrange
        GameSaveAwardProvider awardProvider = mock(GameSaveAwardProvider.class);
        GameSaveMedalProvider medalProvider = mock(GameSaveMedalProvider.class);
        GameSaveRankingSeasonProvider rankingProvider = mock(GameSaveRankingSeasonProvider.class);
        GameSaveAchievementCounterProvider counterProvider = mock(GameSaveAchievementCounterProvider.class);
        GameSavePlayerProvider playerProvider = mock(GameSavePlayerProvider.class);
        GameSavePlayer gameSavePlayer = PlayerTestFactory.createGameSavePlayerCpu();
        when(playerProvider.findByGameSaveAndPlayerId(any(), any())).thenReturn(gameSavePlayer);
        GameProvider gameProvider = mock(GameProvider.class);
        SeasonAchievementsProcessProvider provider = new SeasonAchievementsProcessProvider(
                awardProvider, medalProvider, rankingProvider, counterProvider, playerProvider, gameProvider);

        UUID gameSaveId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        int rankingId = 11;

        GameSave gameSave = new GameSave(gameSaveId, "name", gameSavePlayerId, null,
                new Status(1, "ACTIVE", null), null, null, null, null, null, null, null);
        GameSaveSeason season = new GameSaveSeason(seasonId, gameSave, "S2",
                new Status(1, "ACTIVE", null), 2025, new Ranking(rankingId, "R"), null, null);

        when(awardProvider.countDistinctAwardId(gameSaveId, gameSavePlayerId)).thenReturn(0);
        when(awardProvider.findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId)).thenReturn(List.of());
        when(medalProvider.findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId)).thenReturn(List.of());
        when(rankingProvider.findPlayerRankingByGameSaveIdAndRankingId(gameSaveId, rankingId, gameSavePlayerId)).thenReturn(null);
        when(counterProvider.findByGameSaveIdAndAchievementId(eq(gameSaveId), anyInt())).thenReturn(null);
        when(gameProvider.countGamesAgainstGrandMastersInSeason(gameSaveId, seasonId, gameSavePlayerId)).thenReturn(0);
        when(gameProvider.countSwissWinsInSeason(gameSaveId, seasonId, gameSavePlayerId)).thenReturn(0);

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId, season);

        // Assert
        assertNotNull(result);
        assertFalse(result.isList());
        SeasonAchievementModel model = (SeasonAchievementModel) result.getSingle();
        assertNotNull(model);
        assertEquals(0, model.distinctPlayerAwards());
        assertNotNull(model.playerAwards());
        assertTrue(model.playerAwards().isEmpty());
        assertNotNull(model.playerMedals());
        assertTrue(model.playerMedals().isEmpty());
        assertNull(model.seasonRanking());
        assertNull(model.mvpAchievementCounter());
        assertEquals(0, model.gamesAgainstGrandMaster());
        assertEquals(0, model.winsInSwissGames());

        verify(awardProvider).countDistinctAwardId(gameSaveId, gameSavePlayerId);
        verify(awardProvider).findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId);
        verify(medalProvider).findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId);
        verify(rankingProvider).findPlayerRankingByGameSaveIdAndRankingId(gameSaveId, rankingId, gameSavePlayerId);
        verify(counterProvider).findByGameSaveIdAndAchievementId(eq(gameSaveId), anyInt());
        verify(gameProvider).countGamesAgainstGrandMastersInSeason(gameSaveId, seasonId, gameSavePlayerId);
        verify(gameProvider).countSwissWinsInSeason(gameSaveId, seasonId, gameSavePlayerId);
        verifyNoMoreInteractions(awardProvider, medalProvider, rankingProvider, counterProvider, gameProvider);
    }

}
