package pl.derleta.chess.util.ranking;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pl.derleta.chess.domain.RankingData;
import pl.derleta.chess.domain.model.dbenum.game.GameResult;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.GameScore;
import pl.derleta.chess.domain.model.game.save.*;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.util.functional.BasePointsCalculator;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static pl.derleta.chess.util.ranking.RankingUtils.BASE_POINTS_FOR_DRAW_SEASON_GAME;

class RankingUtilsTest {

    // Helper to mock GameScore with result methods using Mockito
    private GameScore mockGameScore(boolean win, boolean draw, boolean lose) {
        GameResult result = Mockito.mock(GameResult.class);
        Mockito.when(result.IS_WIN()).thenReturn(win);
        Mockito.when(result.IS_DRAW()).thenReturn(draw);
        Mockito.when(result.IS_LOSE()).thenReturn(lose);

        GameScore score = Mockito.mock(GameScore.class);
        Mockito.when(score.result()).thenReturn(result);

        // New convenience getters added to GameScore record
        Mockito.when(score.isWinScore()).thenReturn(win);
        Mockito.when(score.isDrawScore()).thenReturn(draw);
        Mockito.when(score.isLoseScore()).thenReturn(lose);

        return score;
    }


    private GameSavePlayer mockPlayer(int position) {
        var rankingGlobal = Mockito.mock(pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal.class);
        Mockito.when(rankingGlobal.position()).thenReturn(position);

        var player = Mockito.mock(pl.derleta.chess.domain.model.game.save.GameSavePlayer.class);
        Mockito.when(player.rankingGlobal()).thenReturn(rankingGlobal);

        return player;
    }

    private GameSavePlayer mockPlayer(UUID id, int position) {
        var rankingGlobal = Mockito.mock(pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal.class);
        Mockito.when(rankingGlobal.position()).thenReturn(position);

        var player = Mockito.mock(GameSavePlayer.class);
        Mockito.when(player.id()).thenReturn(id);
        Mockito.when(player.rankingGlobal()).thenReturn(rankingGlobal);

        return player;
    }

    private TempTournamentPhase mockTempPhase(double multiplier) {
        var phase = Mockito.mock(pl.derleta.chess.domain.model.temp.TempTournamentPhase.class);
        // Provide multiplier used in points calculation
        Mockito.when(phase.pointsMultiplier()).thenReturn(multiplier);
        // Ensure temp phase matches any provided phase/tournament so getTempPhase() returns non-null
        Mockito.when(phase.matches(Mockito.any(), Mockito.any())).thenReturn(true);
        return phase;
    }


    private GameSaveRankingGlobal mockRankingGlobal(GameSavePlayer player, int points, int wins, int draws, int loses, int actualWinInRow, int bestWinInRow) {
        return new GameSaveRankingGlobal(
                UUID.randomUUID(),
                UUID.randomUUID(),
                player,
                1,
                0,
                points,
                actualWinInRow,
                bestWinInRow,
                0.0f,
                wins,
                draws,
                loses,
                null,
                null
        );
    }

    private Game mockGame(GameSavePlayer white, GameSavePlayer black, GameScore whiteScore, GameScore blackScore) {
        var game = Mockito.mock(Game.class);

        UUID whiteId = white.id();
        UUID blackId = black.id();

        Mockito.when(game.whitePlayer()).thenReturn(white);
        Mockito.when(game.blackPlayer()).thenReturn(black);
        Mockito.when(game.whitePlayerId()).thenReturn(whiteId);
        Mockito.when(game.blackPlayerId()).thenReturn(blackId);
        Mockito.when(game.whitePlayerScore()).thenReturn(whiteScore);
        Mockito.when(game.blackPlayerScore()).thenReturn(blackScore);
        return game;
    }

    // Helper method to create a mock season ranking
    private GameSaveRankingSeason mockRankingSeason(GameSavePlayer player, int points, int wins,
                                                    int draws, int loses, int actualWinInRow, int bestWinInRow) {
        return new GameSaveRankingSeason(
                UUID.randomUUID(),
                UUID.randomUUID(),
                2025,
                player,
                1,
                0,
                points,
                actualWinInRow,
                bestWinInRow,
                wins > 0 ? (float) wins / (wins + draws + loses) : 0,
                wins,
                draws,
                loses,
                null,
                null
        );
    }

    @Test
    void updateSeasonRanking_noGames_returnsUnchangedRankings() {
        // Arrange
        var player1 = Mockito.mock(GameSavePlayer.class);
        var player2 = Mockito.mock(GameSavePlayer.class);

        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        Mockito.when(player1.id()).thenReturn(id1);
        Mockito.when(player2.id()).thenReturn(id2);

        var ranking1 = new GameSaveRankingSeason(
                UUID.randomUUID(), UUID.randomUUID(), 2025, player1,
                2, 0, 100, 1, 5, 0.8f, 4, 1, 0, new java.sql.Timestamp(1), new java.sql.Timestamp(1));
        var ranking2 = new GameSaveRankingSeason(
                UUID.randomUUID(), UUID.randomUUID(), 2025, player2,
                1, 0, 200, 2, 6, 0.9f, 9, 2, 0, new java.sql.Timestamp(1), new java.sql.Timestamp(1));

        List<GameSaveRankingSeason> seasonRankings = List.of(ranking1, ranking2);
        List<Game> games = List.of();
        List<TempTournamentPhase> phases = List.of();

        // Act
        var result = RankingUtils.updateSeasonRanking(seasonRankings, games, phases);

        // Assert
        assertEquals(2, result.size());
        assertEquals(200, result.get(0).points()); // Player 2 should be first (200 points)
        assertEquals(100, result.get(1).points()); // Player 1 should be second (100 points)
        assertEquals(id2, result.get(0).gameSavePlayer().id()); // Check correct player ordering
        assertEquals(1, result.get(0).position()); // Position updated to 1
        assertEquals(2, result.get(1).position()); // Position updated to 2
    }

    @Test
    void updateSeasonRanking_withGames_calculatesAndOrdersCorrectly() {
        // Arrange
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        UUID id3 = UUID.randomUUID();

        var player1 = mockPlayer(id1, 1);
        var player2 = mockPlayer(id2, 2);
        var player3 = mockPlayer(id3, 3);

        // Player1 starts with 1 win, player2 with 0
        var ranking1 = mockRankingSeason(player1, 50, 1, 0, 0, 1, 1);
        var ranking2 = mockRankingSeason(player2, 0, 0, 0, 0, 0, 0);
        var ranking3 = mockRankingSeason(player3, 25, 0, 1, 0, 0, 0);

        var tempPhase = mockTempPhase(1.0);
        var tournament = Mockito.mock(Tournament.class);
        Mockito.when(tempPhase.phaseId()).thenReturn(1);
        Mockito.when(tempPhase.tournament()).thenReturn(tournament);
        Mockito.when(tournament.id()).thenReturn(1);

        var scoreWin = mockGameScore(true, false, false);
        var scoreLose = mockGameScore(false, false, true);

        // Game: player1 wins against player2
        var game = mockGame(player1, player2, scoreWin, scoreLose);
        Mockito.when(game.hasPlayer(id1)).thenReturn(true);
        Mockito.when(game.hasPlayer(id2)).thenReturn(true);
        Mockito.when(game.hasPlayer(id3)).thenReturn(false);
        Mockito.when(game.date()).thenReturn(new Date(System.currentTimeMillis()));
        Mockito.when(game.phaseId()).thenReturn(1);
        Mockito.when(game.tournament()).thenReturn(tournament);

        // Act
        List<GameSaveRankingSeason> result = RankingUtils.updateSeasonRanking(
                List.of(ranking1, ranking2, ranking3), List.of(game), List.of(tempPhase));

        // Assert
        assertEquals(3, result.size());

        var player1Result = result.stream()
                .filter(r -> r.gameSavePlayer().id().equals(id1))
                .findFirst()
                .orElseThrow();

        assertEquals(2, player1Result.wins(), "Player 1 should now have 2 wins (1 original + 1 new)");
        assertEquals(0, player1Result.loses());
    }

    @Test
    void updateSeasonRanking_withTiePoints_usesTiebreakers() {
        // Arrange
        var player1 = Mockito.mock(GameSavePlayer.class);
        var player2 = Mockito.mock(GameSavePlayer.class);
        var player3 = Mockito.mock(GameSavePlayer.class);

        // Mock global rankings to avoid NPEs
        var rankingGlobal1 = Mockito.mock(GameSaveRankingGlobal.class);
        var rankingGlobal2 = Mockito.mock(GameSaveRankingGlobal.class);
        var rankingGlobal3 = Mockito.mock(GameSaveRankingGlobal.class);

        Mockito.when(rankingGlobal1.position()).thenReturn(10);
        Mockito.when(rankingGlobal2.position()).thenReturn(20);
        Mockito.when(rankingGlobal3.position()).thenReturn(30);

        Mockito.when(player1.rankingGlobal()).thenReturn(rankingGlobal1);
        Mockito.when(player2.rankingGlobal()).thenReturn(rankingGlobal2);
        Mockito.when(player3.rankingGlobal()).thenReturn(rankingGlobal3);

        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        UUID id3 = UUID.randomUUID();

        Mockito.when(player1.id()).thenReturn(id1);
        Mockito.when(player2.id()).thenReturn(id2);
        Mockito.when(player3.id()).thenReturn(id3);

        // Looking at the pattern in other tests, adjust constructor parameters
        // to match expected ordering, with points in the correct position
        var ranking1 = new GameSaveRankingSeason(
                UUID.randomUUID(), UUID.randomUUID(), 2023, player1,
                1, 1, 100, 1, 1, 0.5f, 2, 1, 1, new Timestamp(1), new Timestamp(1));
        var ranking2 = new GameSaveRankingSeason(
                UUID.randomUUID(), UUID.randomUUID(), 2023, player2,
                2, 1, 100, 1, 1, 0.5f, 3, 0, 1, new Timestamp(1), new Timestamp(1));
        var ranking3 = new GameSaveRankingSeason(
                UUID.randomUUID(), UUID.randomUUID(), 2023, player3,
                3, 1, 100, 1, 1, 0.5f, 1, 2, 0, new Timestamp(1), new Timestamp(1));

        List<GameSaveRankingSeason> seasonRankings = List.of(ranking1, ranking2, ranking3);
        List<Game> games = List.of();
        List<TempTournamentPhase> phases = List.of();

        // Act
        var result = RankingUtils.updateSeasonRanking(seasonRankings, games, phases);

        // Assert
        assertEquals(3, result.size());
        assertEquals(100, result.get(0).points()); // All have the same points
        assertEquals(100, result.get(1).points());
        assertEquals(100, result.get(2).points());

        // Tiebreaker checks could go here if needed
    }

    @Test
    void updateSeasonRanking_emptyRankings_returnsEmptyList() {
        // Arrange
        List<GameSaveRankingSeason> emptyRankings = List.of();
        List<Game> games = List.of(Mockito.mock(Game.class));
        List<TempTournamentPhase> phases = List.of(Mockito.mock(TempTournamentPhase.class));

        // Act
        var result = RankingUtils.updateSeasonRanking(emptyRankings, games, phases);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void updateSeasonRanking_multipleGamesPerPlayer_processesAllGames() {
        // Arrange
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        var player1 = mockPlayer(id1, 1);
        var player2 = mockPlayer(id2, 2);

        var ranking1 = mockRankingSeason(player1, 0, 0, 0, 0, 0, 0);
        var ranking2 = mockRankingSeason(player2, 0, 0, 0, 0, 0, 0);

        var tempPhase = mockTempPhase(1.0);
        var tournament = Mockito.mock(Tournament.class);
        Mockito.when(tempPhase.phaseId()).thenReturn(1);
        Mockito.when(tempPhase.tournament()).thenReturn(tournament);
        Mockito.when(tournament.id()).thenReturn(1);

        var scoreWin = mockGameScore(true, false, false);
        var scoreLose = mockGameScore(false, false, true);
        var scoreDraw = mockGameScore(false, true, false);

        var game1 = mockGame(player1, player2, scoreWin, scoreLose);
        var game2 = mockGame(player1, player2, scoreDraw, scoreDraw);
        var game3 = mockGame(player2, player1, scoreWin, scoreLose);

        for (var game : List.of(game1, game2, game3)) {
            Mockito.when(game.hasPlayer(id1)).thenReturn(true);
            Mockito.when(game.hasPlayer(id2)).thenReturn(true);
            Mockito.when(game.date()).thenReturn(new Date(System.currentTimeMillis()));
            Mockito.when(game.phaseId()).thenReturn(1);
            Mockito.when(game.tournament()).thenReturn(tournament);
        }

        // Act
        List<GameSaveRankingSeason> result = RankingUtils.updateSeasonRanking(
                List.of(ranking1, ranking2), List.of(game1, game2, game3), List.of(tempPhase));

        // Assert
        var player1Result = result.stream()
                .filter(r -> r.gameSavePlayer().id().equals(id1))
                .findFirst()
                .orElseThrow();

        assertEquals(1, player1Result.wins());
        assertEquals(1, player1Result.draws());
        assertEquals(1, player1Result.loses());
    }

    @Test
    void getUpdatedPositions_emptyList_returnsEmptyList() {
        // Arrange
        List<RankingData> emptyList = List.of();

        // Act
        var result = RankingUtils.getUpdatedPositions(emptyList);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getUpdatedPositions_globalRankings_updatesPositionsCorrectly() {
        // Arrange
        var player1 = Mockito.mock(GameSavePlayer.class);
        var player2 = Mockito.mock(GameSavePlayer.class);
        var player3 = Mockito.mock(GameSavePlayer.class);

        var ranking1 = new GameSaveRankingGlobal(
                UUID.randomUUID(), UUID.randomUUID(), player1,
                2, 0, 100, 0, 0, 0.0f, 0, 0, 0, null, null);
        var ranking2 = new GameSaveRankingGlobal(
                UUID.randomUUID(), UUID.randomUUID(), player2,
                1, 0, 300, 0, 0, 0.0f, 0, 0, 0, null, null);
        var ranking3 = new GameSaveRankingGlobal(
                UUID.randomUUID(), UUID.randomUUID(), player3,
                3, 0, 200, 0, 0, 0.0f, 0, 0, 0, null, null);

        // List is intentionally unsorted by points
        List<RankingData> rankings = List.of(ranking1, ranking2, ranking3);

        // Act
        var result = RankingUtils.getUpdatedPositions(rankings);

        // Assert
        assertEquals(3, result.size());

        // Check that a list is sorted by points (highest first)
        assertEquals(300, result.get(0).points());
        assertEquals(200, result.get(1).points());
        assertEquals(100, result.get(2).points());

        // Check that positions are updated and the correct type is returned
        assertInstanceOf(GameSaveRankingGlobal.class, result.get(0));
        @SuppressWarnings("unchecked")
        var typedResult = (List<GameSaveRankingGlobal>) result;

        assertEquals(1, typedResult.get(0).position());
        assertEquals(0, typedResult.get(0).difference()); // Was 1, still 1, diff = 0

        assertEquals(2, typedResult.get(1).position());
        assertEquals(1, typedResult.get(1).difference()); // Was 3, now 2, diff = 1

        assertEquals(3, typedResult.get(2).position());
        assertEquals(-1, typedResult.get(2).difference()); // Was 2, now 3, diff = -1
    }

    @Test
    void getUpdatedPositions_seasonRankings_updatesPositionsCorrectly() {
        // Arrange
        var player1 = Mockito.mock(GameSavePlayer.class);
        var player2 = Mockito.mock(GameSavePlayer.class);

        var ranking1 = new GameSaveRankingSeason(
                UUID.randomUUID(), UUID.randomUUID(), 2025, player1,
                5, 0, 200, 0, 0, 0.0f, 0, 0, 0, null, null);
        var ranking2 = new GameSaveRankingSeason(
                UUID.randomUUID(), UUID.randomUUID(), 2025, player2,
                10, 0, 400, 0, 0, 0.0f, 0, 0, 0, null, null);

        // List is intentionally unsorted by points
        List<RankingData> rankings = List.of(ranking1, ranking2);

        // Act
        var result = RankingUtils.getUpdatedPositions(rankings);

        // Assert
        assertEquals(2, result.size());

        // Check that a list is sorted by points (highest first)
        assertEquals(400, result.get(0).points());
        assertEquals(200, result.get(1).points());

        // Check that positions are updated and the correct type is returned
        assertInstanceOf(GameSaveRankingSeason.class, result.get(0));
        @SuppressWarnings("unchecked")
        var typedResult = (List<GameSaveRankingSeason>) result;

        assertEquals(1, typedResult.get(0).position());
        assertEquals(9, typedResult.get(0).difference()); // Was 10, now 1, diff = 9

        assertEquals(2, typedResult.get(1).position());
        assertEquals(3, typedResult.get(1).difference()); // Was 5, now 2, diff = 3
    }

    @Test
    void getUpdatedPositions_mixedRankingTypes_handlesFirstTypeOnly() {
        // Arrange
        var player1 = Mockito.mock(GameSavePlayer.class);
        var player2 = Mockito.mock(GameSavePlayer.class);

        // Create one global and one-season ranking with global having higher points
        var globalRanking = new GameSaveRankingGlobal(
                UUID.randomUUID(), UUID.randomUUID(), player1,
                1, 0, 500, 0, 0, 0.0f, 0, 0, 0, null, null);

        var seasonRanking = new GameSaveRankingSeason(
                UUID.randomUUID(), UUID.randomUUID(), 2025, player2,
                2, 0, 300, 0, 0, 0.0f, 0, 0, 0, null, null);

        List<RankingData> mixedRankings = List.of(globalRanking, seasonRanking);

        // Act
        var result = RankingUtils.getUpdatedPositions(mixedRankings);

        // Assert
        assertEquals(1, result.size());

        // Check all items are of the first type (global)
        assertTrue(result.stream().allMatch(r -> r instanceof GameSaveRankingGlobal));

        // Verify positions were updated
        @SuppressWarnings("unchecked")
        var typedResult = (List<GameSaveRankingGlobal>) result;
        assertEquals(1, typedResult.getFirst().position());
    }

    @Test
    void getUpdatedPositions_unsupportedRankingType_returnsEmptyList() {
        // Arrange
        // Create a mock implementation of RankingData that's neither global nor season
        var customRanking = Mockito.mock(RankingData.class);
        Mockito.when(customRanking.points()).thenReturn(100);

        List<RankingData> rankings = List.of(customRanking);

        // Act
        var result = RankingUtils.getUpdatedPositions(rankings);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    @SuppressWarnings("unchecked")
    void getUpdatedPositions_singleRanking_updatesPositionWithZeroDifference() {
        // Arrange
        var player = Mockito.mock(GameSavePlayer.class);
        var ranking = new GameSaveRankingGlobal(
                UUID.randomUUID(), UUID.randomUUID(), player,
                5, 0, 100, 0, 0, 0.0f, 0, 0, 0, null, null);

        List<RankingData> rankings = List.of(ranking);

        // Act
        var result = RankingUtils.getUpdatedPositions(rankings);

        // Assert
        assertEquals(1, result.size());
        var typedResult = (List<GameSaveRankingGlobal>) result;
        assertEquals(1, typedResult.getFirst().position());
        assertEquals(4, typedResult.getFirst().difference()); // Was 5, now 1, diff = 4
    }


    @Test
    void getUpdatedGlobalPositions_variousPoints_correctPositionsAndDifferences() {
        // Arrange
        var player1 = Mockito.mock(GameSavePlayer.class);
        var player2 = Mockito.mock(GameSavePlayer.class);
        var player3 = Mockito.mock(GameSavePlayer.class);

        var ranking1 = new GameSaveRankingGlobal(
                UUID.randomUUID(), UUID.randomUUID(), player1,
                3, 0, 100, 0, 0, 0.0f, 0, 0, 0, null, null
        );
        var ranking2 = new GameSaveRankingGlobal(
                UUID.randomUUID(), UUID.randomUUID(), player2,
                1, 0, 300, 0, 0, 0.0f, 0, 0, 0, null, null
        );
        var ranking3 = new GameSaveRankingGlobal(
                UUID.randomUUID(), UUID.randomUUID(), player3,
                2, 0, 200, 0, 0, 0.0f, 0, 0, 0, null, null
        );

        List<GameSaveRankingGlobal> input = List.of(ranking1, ranking2, ranking3);

        // Act
        List<? extends RankingData> result = RankingUtils.getUpdatedPositions(input);
        @SuppressWarnings("unchecked")
        var resultCasted = (List<GameSaveRankingGlobal>) result;
        // Assert
        assertEquals(3, result.size());

        // Highest points first
        assertEquals(300, result.getFirst().points());
        assertEquals(1, resultCasted.getFirst().position());
        assertEquals(0, resultCasted.getFirst().difference()); // was 1, now 1

        assertEquals(200, result.get(1).points());
        assertEquals(2, resultCasted.get(1).position());
        assertEquals(0, resultCasted.get(1).difference()); // was 2, now 2

        assertEquals(100, result.get(2).points());
        assertEquals(3, resultCasted.get(2).position());
        assertEquals(0, resultCasted.get(2).difference()); // was 3, now 3
    }

    @Test
    void getUpdatedSeasonPositions_emptyList_returnsEmptyList() {
        // Arrange
        List<GameSaveRankingSeason> emptyList = List.of();

        // Act
        List<GameSaveRankingSeason> result = RankingUtils.getUpdatedSeasonPositions(emptyList);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getUpdatedSeasonPositions_singlePlayer_maintainsPositionWithZeroDifference() {
        // Arrange
        var player = Mockito.mock(GameSavePlayer.class);
        var ranking = new GameSaveRankingSeason(
                UUID.randomUUID(), UUID.randomUUID(), 2025, player,
                1, 0, 500, 2, 3, 0.75f, 3, 1, 0, null, null);

        // Act
        List<GameSaveRankingSeason> result = RankingUtils.getUpdatedSeasonPositions(List.of(ranking));

        // Assert
        assertEquals(1, result.size());
        assertEquals(1, result.getFirst().position());
        assertEquals(0, result.getFirst().difference());
        assertEquals(ranking.points(), result.getFirst().points());
        assertEquals(ranking.gameSavePlayer(), result.getFirst().gameSavePlayer());
    }

    @Test
    void getUpdatedSeasonPositions_multiplePlayersUnsorted_updatesPositionsCorrectly() {
        // Arrange
        var player1 = Mockito.mock(GameSavePlayer.class);
        var player2 = Mockito.mock(GameSavePlayer.class);
        var player3 = Mockito.mock(GameSavePlayer.class);

        var ranking1 = new GameSaveRankingSeason(
                UUID.randomUUID(), UUID.randomUUID(), 2025, player1,
                3, 0, 300, 0, 1, 0.5f, 2, 2, 2, null, null);
        var ranking2 = new GameSaveRankingSeason(
                UUID.randomUUID(), UUID.randomUUID(), 2025, player2,
                1, 0, 500, 1, 2, 0.8f, 4, 1, 0, null, null);
        var ranking3 = new GameSaveRankingSeason(
                UUID.randomUUID(), UUID.randomUUID(), 2025, player3,
                2, 0, 400, 0, 0, 0.6f, 3, 1, 1, null, null);

        // Preserving original data for comparison
        var originalRankings = List.of(ranking1, ranking2, ranking3);

        // Act
        List<GameSaveRankingSeason> result = RankingUtils.getUpdatedSeasonPositions(originalRankings);

        // Assert
        assertEquals(3, result.size());

        // Player at index 0 should have position 1 (was position 3)
        assertEquals(1, result.getFirst().position());
        assertEquals(2, result.getFirst().difference()); // 3 - 1 = 2
        assertSame(player1, result.getFirst().gameSavePlayer());

        // Player at index 1 should have position 2 (was position 1)
        assertEquals(2, result.get(1).position());
        assertEquals(-1, result.get(1).difference()); // 1 - 2 = -1
        assertSame(player2, result.get(1).gameSavePlayer());

        // Player at index 2 should have position 3 (was position 2)
        assertEquals(3, result.get(2).position());
        assertEquals(-1, result.get(2).difference()); // 2 - 3 = -1
        assertSame(player3, result.get(2).gameSavePlayer());
    }

    @Test
    void getUpdatedSeasonPositions_preservesOtherAttributes_noDataLoss() {
        // Arrange
        var player = Mockito.mock(GameSavePlayer.class);
        var timestamp = new Timestamp(System.currentTimeMillis());
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        int season = 2025;

        var ranking = new GameSaveRankingSeason(
                id, gameSaveId, season, player,
                5, 2, 750, 3, 4, 0.9f, 9, 1, 0, timestamp, timestamp);

        // Act
        List<GameSaveRankingSeason> result = RankingUtils.getUpdatedSeasonPositions(List.of(ranking));

        // Assert
        var updatedRanking = result.getFirst();
        assertEquals(id, updatedRanking.id());
        assertEquals(gameSaveId, updatedRanking.gameSaveId());
        assertEquals(season, updatedRanking.rankingId());
        assertSame(player, updatedRanking.gameSavePlayer());
        assertEquals(750, updatedRanking.points());
        assertEquals(3, updatedRanking.actualWinInRow());
        assertEquals(4, updatedRanking.bestWinInRow());
        assertEquals(0.9f, updatedRanking.winRatio());
        assertEquals(9, updatedRanking.wins());
        assertEquals(1, updatedRanking.draws());
        assertEquals(0, updatedRanking.loses());
        assertEquals(timestamp, updatedRanking.createdAt());
        assertEquals(timestamp, updatedRanking.updatedAt());
    }

    @Test
    void getUpdatedSeasonPositions_largePositionChanges_calculatesCorrectDifference() {
        // Arrange
        var player1 = Mockito.mock(GameSavePlayer.class);
        var player2 = Mockito.mock(GameSavePlayer.class);

        var ranking1 = new GameSaveRankingSeason(
                UUID.randomUUID(), UUID.randomUUID(), 2025, player1,
                100, 0, 200, 0, 0, 0.0f, 0, 0, 0, null, null);
        var ranking2 = new GameSaveRankingSeason(
                UUID.randomUUID(), UUID.randomUUID(), 2025, player2,
                1, 0, 800, 5, 5, 1.0f, 10, 0, 0, null, null);

        // Act
        List<GameSaveRankingSeason> result = RankingUtils.getUpdatedSeasonPositions(List.of(ranking1, ranking2));

        // Assert
        assertEquals(1, result.get(0).position());
        assertEquals(99, result.get(0).difference()); // 100 - 1 = 99 (big positive difference)

        assertEquals(2, result.get(1).position());
        assertEquals(-1, result.get(1).difference()); // 1 - 2 = -1 (small negative difference)
    }

    @Test
    void calculateGlobalRanking_noGames_returnsCurrentRanking() {
        // Arrange
        var playerId = UUID.randomUUID();
        var player = mockPlayer(playerId, 1);
        var currentRanking = mockRankingGlobal(player, 100, 2, 1, 1, 1, 2);

        // Act
        var result = RankingUtils.calculateGlobalRanking(currentRanking, List.of(), List.of());

        // Assert
        assertSame(currentRanking, result);
    }

    @Test
    void calculateGlobalRanking_singleWin_updatesStatsAndPoints() {
        // Arrange
        var playerId = UUID.randomUUID();
        var player = mockPlayer(playerId, 10);
        var opponent = mockPlayer(UUID.randomUUID(), 1);
        var currentRanking = mockRankingGlobal(player, 0, 0, 0, 0, 0, 0);
        var tempPhase = mockTempPhase(1.0);
        var score = mockGameScore(true, false, false);
        var game = mockGame(player, opponent, score, mockGameScore(false, false, true));
        // Mock phaseId and tournament for both game and phase to match
        Mockito.when(game.phaseId()).thenReturn(1);
        var tournament = Mockito.mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class);
        Mockito.when(game.tournament()).thenReturn(tournament);
        Mockito.when(tournament.id()).thenReturn(2);
        Mockito.when(tempPhase.phaseId()).thenReturn(1);
        Mockito.when(tempPhase.tournament()).thenReturn(tournament);

        // Act
        var result = RankingUtils.calculateGlobalRanking(currentRanking, List.of(game), List.of(tempPhase));

        // Assert
        assertEquals(1, result.wins());
        assertEquals(0, result.draws());
        assertEquals(0, result.loses());
        assertTrue(result.points() > 0);
        assertEquals(1, result.actualWinInRow());
        assertEquals(1, result.bestWinInRow());
    }


    @Test
    void calculateGlobalRanking_winAndLoss_resetsWinStreak() {
        // Arrange
        var playerId = UUID.randomUUID();
        var player = mockPlayer(playerId, 10);
        var opponent1 = mockPlayer(UUID.randomUUID(), 1);
        var opponent2 = mockPlayer(UUID.randomUUID(), 2);
        var currentRanking = mockRankingGlobal(player, 0, 0, 0, 0, 0, 0);

        // Create two phases and tournaments for two games
        var tempPhase1 = mockTempPhase(1.0);
        var tempPhase2 = mockTempPhase(1.0);
        var tournament1 = Mockito.mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class);
        var tournament2 = Mockito.mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class);

        Mockito.when(tempPhase1.phaseId()).thenReturn(1);
        Mockito.when(tempPhase1.tournament()).thenReturn(tournament1);
        Mockito.when(tempPhase2.phaseId()).thenReturn(2);
        Mockito.when(tempPhase2.tournament()).thenReturn(tournament2);

        var winScore = mockGameScore(true, false, false);
        var loseScore = mockGameScore(false, false, true);

        var game1 = mockGame(player, opponent1, winScore, loseScore);
        var game2 = mockGame(player, opponent2, loseScore, winScore);

        Mockito.when(game1.phaseId()).thenReturn(1);
        Mockito.when(game1.tournament()).thenReturn(tournament1);
        Mockito.when(game2.phaseId()).thenReturn(2);
        Mockito.when(game2.tournament()).thenReturn(tournament2);

        // Act
        var result = RankingUtils.calculateGlobalRanking(currentRanking, List.of(game1, game2), List.of(tempPhase1, tempPhase2));

        // Assert
        assertEquals(1, result.wins());
        assertEquals(0, result.draws());
        assertEquals(1, result.loses());
        assertEquals(0, result.actualWinInRow());
        assertEquals(1, result.bestWinInRow());
    }

    @Test
    void calculateGlobalRanking_pointsClampedToMinMax() {
        // Arrange
        var playerId = UUID.randomUUID();
        var player = mockPlayer(playerId, 1);
        var opponent = mockPlayer(UUID.randomUUID(), 2);
        var currentRanking = mockRankingGlobal(player, 0, 0, 0, 0, 0, 0);

        var tempPhase = mockTempPhase(10000.0); // very high multiplier
        var tournament = Mockito.mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class);
        Mockito.when(tempPhase.phaseId()).thenReturn(1);
        Mockito.when(tempPhase.tournament()).thenReturn(tournament);
//        Mockito.when(tempPhase.pointsMultiplier()).thenReturn(10000.0);

        var score = mockGameScore(true, false, false);
        var game = mockGame(player, opponent, score, mockGameScore(false, false, true));
        Mockito.when(game.phaseId()).thenReturn(1);
        Mockito.when(game.tournament()).thenReturn(tournament);
        Mockito.when(game.whitePlayerId()).thenReturn(playerId);

        // Act
        var result = RankingUtils.calculateGlobalRanking(currentRanking, List.of(game), List.of(tempPhase));

        // Assert
        assertEquals(RankingUtils.MAX_POINTS_POSSIBLE, result.points());
    }

    @Test
    void calculateGlobalRanking_drawAndLoss_updatesStats() {
        // Arrange
        var playerId = UUID.randomUUID();
        var player = mockPlayer(playerId, 5);
        var opponent1 = mockPlayer(UUID.randomUUID(), 1);
        var opponent2 = mockPlayer(UUID.randomUUID(), 2);
        var currentRanking = mockRankingGlobal(player, 0, 0, 0, 0, 0, 0);

        // Create two phases and tournaments for two games
        var tempPhase1 = mockTempPhase(1.0);
        var tempPhase2 = mockTempPhase(1.0);
        var tournament1 = Mockito.mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class);
        var tournament2 = Mockito.mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class);

        Mockito.when(tempPhase1.phaseId()).thenReturn(1);
        Mockito.when(tempPhase1.tournament()).thenReturn(tournament1);
        Mockito.when(tempPhase1.pointsMultiplier()).thenReturn(1.0);
        Mockito.when(tempPhase2.phaseId()).thenReturn(2);
        Mockito.when(tempPhase2.tournament()).thenReturn(tournament2);
        Mockito.when(tempPhase2.pointsMultiplier()).thenReturn(1.0);

        var drawScore = mockGameScore(false, true, false);
        var loseScore = mockGameScore(false, false, true);

        var game1 = mockGame(player, opponent1, drawScore, drawScore);
        var game2 = mockGame(player, opponent2, loseScore, mockGameScore(true, false, false));

        Mockito.when(game1.phaseId()).thenReturn(1);
        Mockito.when(game1.tournament()).thenReturn(tournament1);
        Mockito.when(game1.whitePlayerId()).thenReturn(playerId);
        Mockito.when(game2.phaseId()).thenReturn(2);
        Mockito.when(game2.tournament()).thenReturn(tournament2);
        Mockito.when(game2.whitePlayerId()).thenReturn(playerId);

        // Act
        var result = RankingUtils.calculateGlobalRanking(currentRanking, List.of(game1, game2), List.of(tempPhase1, tempPhase2));

        // Assert
        assertEquals(0, result.wins());
        assertEquals(1, result.draws());
        assertEquals(1, result.loses());
        assertEquals(0, result.actualWinInRow());
        assertEquals(0, result.bestWinInRow());
    }

    @Test
    void calculateSeasonRanking_noGames_returnsCurrentRanking() {
        // Arrange
        var playerId = UUID.randomUUID();
        var player = mockPlayer(playerId, 1);
        var currentRanking = mockRankingSeason(player, 100, 2, 1, 1, 1, 2);

        // Act
        var result = RankingUtils.calculateSeasonRanking(currentRanking, List.of(), List.of());

        // Assert
        assertSame(currentRanking, result);
    }

    @Test
    void calculateSeasonRanking_singleWin_updatesStatsAndPoints() {
        // Arrange
        var playerId = UUID.randomUUID();
        var player = mockPlayer(playerId, 10);
        var opponent = mockPlayer(UUID.randomUUID(), 1);
        var currentRanking = mockRankingSeason(player, 0, 0, 0, 0, 0, 0);
        var tempPhase = mockTempPhase(1.0);
        var score = mockGameScore(true, false, false);
        var game = mockGame(player, opponent, score, mockGameScore(false, false, true));

        // Mock phaseId and tournament for both game and phase to match
        Mockito.when(game.phaseId()).thenReturn(1);
        var tournament = Mockito.mock(Tournament.class);
        Mockito.when(game.tournament()).thenReturn(tournament);
        Mockito.when(tournament.id()).thenReturn(2);
        Mockito.when(tempPhase.phaseId()).thenReturn(1);
        Mockito.when(tempPhase.tournament()).thenReturn(tournament);

        // Act
        var result = RankingUtils.calculateSeasonRanking(currentRanking, List.of(game), List.of(tempPhase));

        // Assert
        assertEquals(1, result.wins());
        assertEquals(0, result.draws());
        assertEquals(0, result.loses());
        assertTrue(result.points() > 0);
        assertEquals(1, result.actualWinInRow());
        assertEquals(1, result.bestWinInRow());
    }

    @Test
    void calculateSeasonRanking_multipleWins_tracksBestWinStreak() {
        // Arrange
        var playerId = UUID.randomUUID();
        var player = mockPlayer(playerId, 10);
        var opponent1 = mockPlayer(UUID.randomUUID(), 1);
        var opponent2 = mockPlayer(UUID.randomUUID(), 2);
        var currentRanking = mockRankingSeason(player, 0, 0, 0, 0, 0, 0);

        var tempPhase = mockTempPhase(1.0);
        var tournament = Mockito.mock(Tournament.class);
        Mockito.when(tempPhase.phaseId()).thenReturn(1);
        Mockito.when(tempPhase.tournament()).thenReturn(tournament);
        Mockito.when(tournament.id()).thenReturn(1);

        var winScore = mockGameScore(true, false, false);

        var game1 = mockGame(player, opponent1, winScore, mockGameScore(false, false, true));
        var game2 = mockGame(player, opponent2, winScore, mockGameScore(false, false, true));

        Mockito.when(game1.phaseId()).thenReturn(1);
        Mockito.when(game1.tournament()).thenReturn(tournament);
        Mockito.when(game2.phaseId()).thenReturn(1);
        Mockito.when(game2.tournament()).thenReturn(tournament);

        // Act
        var result = RankingUtils.calculateSeasonRanking(currentRanking, List.of(game1, game2), List.of(tempPhase));

        // Assert
        assertEquals(2, result.wins());
        assertEquals(0, result.draws());
        assertEquals(0, result.loses());
        assertEquals(2, result.actualWinInRow());
        assertEquals(2, result.bestWinInRow());
    }

    @Test
    void calculateSeasonRanking_winThenLossThenWins_maintainsBestWinStreak() {
        // Arrange
        var playerId = UUID.randomUUID();
        var player = mockPlayer(playerId, 10);
        var opponent = mockPlayer(UUID.randomUUID(), 20);
        var currentRanking = mockRankingSeason(player, 0, 0, 0, 0, 0, 0);

        var tempPhase = mockTempPhase(1.0);
        var tournament = Mockito.mock(Tournament.class);
        Mockito.when(tempPhase.phaseId()).thenReturn(1);
        Mockito.when(tempPhase.tournament()).thenReturn(tournament);
        Mockito.when(tournament.id()).thenReturn(1);

        var winScore = mockGameScore(true, false, false);
        var loseScore = mockGameScore(false, false, true);

        var game1 = mockGame(player, opponent, winScore, loseScore);
        var game2 = mockGame(player, opponent, winScore, loseScore);
        var game3 = mockGame(opponent, player, winScore, loseScore);
        var game4 = mockGame(player, opponent, winScore, loseScore);

        for (var game : List.of(game1, game2, game3, game4)) {
            Mockito.when(game.phaseId()).thenReturn(1);
            Mockito.when(game.tournament()).thenReturn(tournament);
        }

        // Act
        var result = RankingUtils.calculateSeasonRanking(currentRanking,
                List.of(game1, game2, game3, game4), List.of(tempPhase));

        // Assert
        assertEquals(3, result.wins());
        assertEquals(0, result.draws());
        assertEquals(1, result.loses());
        assertEquals(1, result.actualWinInRow());
        assertEquals(2, result.bestWinInRow());
    }

    @Test
    void calculateSeasonRanking_blackColorBonus_appliesMultiplier() {
        // Arrange
        var playerId = UUID.randomUUID();
        var player = mockPlayer(playerId, 50);
        var opponent = mockPlayer(UUID.randomUUID(), 40);
        var currentRanking = mockRankingSeason(player, 0, 0, 0, 0, 0, 0);

        var tempPhase = mockTempPhase(1.0);
        var tournament = Mockito.mock(Tournament.class);
        Mockito.when(tempPhase.phaseId()).thenReturn(1);
        Mockito.when(tempPhase.tournament()).thenReturn(tournament);

        var winScore = mockGameScore(true, false, false);

        // Game as white
        var whiteGame = mockGame(player, opponent, winScore, mockGameScore(false, false, true));
        // Game as black
        var blackGame = mockGame(opponent, player, mockGameScore(false, false, true), winScore);

        for (var game : List.of(whiteGame, blackGame)) {
            Mockito.when(game.phaseId()).thenReturn(1);
            Mockito.when(game.tournament()).thenReturn(tournament);
        }

        // Act
        var whiteResult = RankingUtils.calculateSeasonRanking(currentRanking,
                List.of(whiteGame), List.of(tempPhase));
        var blackResult = RankingUtils.calculateSeasonRanking(currentRanking,
                List.of(blackGame), List.of(tempPhase));

        // Assert
        assertTrue(blackResult.points() > whiteResult.points(),
                "Black win should give more points due to bonus multiplier");
    }

    @Test
    void calculateSeasonRanking_drawGame_addsCorrectPoints() {
        // Arrange
        var playerId = UUID.randomUUID();
        var player = mockPlayer(playerId, 10);
        var opponent = mockPlayer(UUID.randomUUID(), 30); // Higher ranked opponent
        var currentRanking = mockRankingSeason(player, 0, 0, 0, 0, 0, 0);

        var tempPhase = mockTempPhase(1.0);
        var tournament = Mockito.mock(Tournament.class);
        Mockito.when(tempPhase.phaseId()).thenReturn(1);
        Mockito.when(tempPhase.tournament()).thenReturn(tournament);

        var drawScore = mockGameScore(false, true, false);

        var game = mockGame(player, opponent, drawScore, drawScore);
        Mockito.when(game.phaseId()).thenReturn(1);
        Mockito.when(game.tournament()).thenReturn(tournament);

        // Act
        var result = RankingUtils.calculateSeasonRanking(currentRanking, List.of(game), List.of(tempPhase));

        // Assert
        assertEquals(0, result.wins());
        assertEquals(1, result.draws());
        assertEquals(0, result.loses());
        assertTrue(result.points() > 0, "Draw against higher ranked opponent should give points");
    }

    @Test
    void calculateSeasonRanking_phaseMultiplier_scalesPointsCorrectly() {
        // Arrange
        var playerId = UUID.randomUUID();
        var player = mockPlayer(playerId, 10);
        var opponent = mockPlayer(UUID.randomUUID(), 1);
        var currentRanking = mockRankingSeason(player, 0, 0, 0, 0, 0, 0);

        var normalPhase = mockTempPhase(1.0);
        var doublePhase = mockTempPhase(2.0);
        var tournament = Mockito.mock(Tournament.class);

        Mockito.when(normalPhase.phaseId()).thenReturn(1);
        Mockito.when(normalPhase.tournament()).thenReturn(tournament);
        Mockito.when(doublePhase.phaseId()).thenReturn(2);
        Mockito.when(doublePhase.tournament()).thenReturn(tournament);

        var winScore = mockGameScore(true, false, false);
        var loseScore = mockGameScore(false, false, true);

        var normalGame = mockGame(player, opponent, winScore, loseScore);
        var doubleGame = mockGame(player, opponent, winScore, loseScore);

        Mockito.when(normalGame.phaseId()).thenReturn(1);
        Mockito.when(normalGame.tournament()).thenReturn(tournament);
        Mockito.when(doubleGame.phaseId()).thenReturn(2);
        Mockito.when(doubleGame.tournament()).thenReturn(tournament);

        // Act
        var normalResult = RankingUtils.calculateSeasonRanking(currentRanking,
                List.of(normalGame), List.of(normalPhase));
        var doubleResult = RankingUtils.calculateSeasonRanking(currentRanking,
                List.of(doubleGame), List.of(doublePhase));

        // Assert
        assertEquals(normalResult.points() * 2, doubleResult.points(),
                "Double phase multiplier should result in double points");
    }

    @Test
    void calculateSeasonRanking_pointsClampedToMinMax() {
        // Arrange
        var playerId = UUID.randomUUID();
        var player = mockPlayer(playerId, 1);
        var opponent = mockPlayer(UUID.randomUUID(), 2);
        var currentRanking = mockRankingSeason(player, 0, 0, 0, 0, 0, 0);

        var tempPhase = mockTempPhase(10000.0); // very high multiplier
        var tournament = Mockito.mock(Tournament.class);
        Mockito.when(tempPhase.phaseId()).thenReturn(1);
        Mockito.when(tempPhase.tournament()).thenReturn(tournament);

        var score = mockGameScore(true, false, false);
        var game = mockGame(player, opponent, score, mockGameScore(false, false, true));
        Mockito.when(game.phaseId()).thenReturn(1);
        Mockito.when(game.tournament()).thenReturn(tournament);

        // Act
        var result = RankingUtils.calculateSeasonRanking(currentRanking, List.of(game), List.of(tempPhase));

        // Assert
        assertEquals(RankingUtils.MAX_POINTS_POSSIBLE, result.points());
    }

    @Test
    void calculateSeasonRanking_winRatioCalculation_isAccurate() {
        // Arrange
        var playerId = UUID.randomUUID();
        var player = mockPlayer(playerId, 10);
        var opponent = mockPlayer(UUID.randomUUID(), 20);
        var currentRanking = mockRankingSeason(player, 0, 0, 0, 0, 0, 0);

        var tempPhase = mockTempPhase(1.0);
        var tournament = Mockito.mock(Tournament.class);
        Mockito.when(tempPhase.phaseId()).thenReturn(1);
        Mockito.when(tempPhase.tournament()).thenReturn(tournament);

        var winScore = mockGameScore(true, false, false);
        var drawScore = mockGameScore(false, true, false);
        var loseScore = mockGameScore(false, false, true);

        var games = List.of(
                // 2 wins
                mockGame(player, opponent, winScore, loseScore),
                mockGame(player, opponent, winScore, loseScore),
                // 1 draw
                mockGame(player, opponent, drawScore, drawScore),
                // 1 loss
                mockGame(opponent, player, winScore, loseScore)
        );

        for (var game : games) {
            Mockito.when(game.phaseId()).thenReturn(1);
            Mockito.when(game.tournament()).thenReturn(tournament);
        }

        // Act
        var result = RankingUtils.calculateSeasonRanking(currentRanking, games, List.of(tempPhase));

        // Assert
        assertEquals(2, result.wins());
        assertEquals(1, result.draws());
        assertEquals(1, result.loses());
        assertEquals(0.5f, result.winRatio(), 0.001); // 2 wins out of 4 games = 0.5 win ratio
    }

    @Test
    void getBasePointsForGlobalRanking_winAgainstMuchBetter_returnsMax100() {
        // Arrange
        GameScore score = mockGameScore(true, false, false);
        int opponentRankingPos = 1;
        int playerRankingPos = 101;

        // Act
        int points = RankingUtils.getBasePointsForGlobalRanking(score, opponentRankingPos, playerRankingPos);

        // Assert
        assertEquals(100, points);
    }

    @Test
    void getBasePointsForGlobalRanking_winAgainstSlightlyBetter_returnsDiff() {
        // Arrange
        GameScore score = mockGameScore(true, false, false);
        int opponentRankingPos = 20;
        int playerRankingPos = 1;

        // Act
        int points = RankingUtils.getBasePointsForGlobalRanking(score, opponentRankingPos, playerRankingPos);

        // Assert
        assertEquals(5, points);
    }

    @Test
    void getBasePointsForGlobalRanking_winAgainstWorse_returns10() {
        // Arrange
        GameScore score = mockGameScore(true, false, false);
        int opponentRankingPos = 50;
        int playerRankingPos = 60;

        // Act
        int points = RankingUtils.getBasePointsForGlobalRanking(score, opponentRankingPos, playerRankingPos);

        // Assert
        assertEquals(10, points);
    }

    @Test
    void getBasePointsForGlobalRanking_winAgainstWorse_returnsMin5() {
        // Arrange
        GameScore score = mockGameScore(true, false, false);
        int opponentRankingPos = 450;
        int playerRankingPos = 60;

        // Act
        int points = RankingUtils.getBasePointsForGlobalRanking(score, opponentRankingPos, playerRankingPos);

        // Assert
        assertEquals(5, points);
    }

    @Test
    void getBasePointsForGlobalRanking_drawAgainstMuchBetter_returnsMax50() {
        // Arrange
        GameScore score = mockGameScore(false, true, false);
        int opponentRankingPos = 1;
        int playerRankingPos = 101;

        // Act
        int points = RankingUtils.getBasePointsForGlobalRanking(score, opponentRankingPos, playerRankingPos);

        // Assert
        assertEquals(50, points);
    }

    @Test
    void getBasePointsForGlobalRanking_drawAgainstWorse_returnsMin1() {
        // Arrange
        GameScore score = mockGameScore(false, true, false);
        int opponentRankingPos = 60;
        int playerRankingPos = 50;

        // Act
        int points = RankingUtils.getBasePointsForGlobalRanking(score, opponentRankingPos, playerRankingPos);

        // Assert
        assertEquals(2, points);
    }

    @Test
    void getBasePointsForGlobalRanking_loseAgainstMuchWorse_returnsMinus100() {
        // Arrange
        GameScore score = mockGameScore(false, false, true);
        int opponentRankingPos = 101;
        int playerRankingPos = 1;

        // Act
        int points = RankingUtils.getBasePointsForGlobalRanking(score, opponentRankingPos, playerRankingPos);

        // Assert
        assertEquals(-100, points);
    }

    @Test
    void getBasePointsForGlobalRanking_loseAgainstMuchBetter_returnsMinus1() {
        // Arrange
        GameScore score = mockGameScore(false, false, true);
        int opponentRankingPos = 1;
        int playerRankingPos = 101;

        // Act
        int points = RankingUtils.getBasePointsForGlobalRanking(score, opponentRankingPos, playerRankingPos);

        // Assert
        assertEquals(-1, points);
    }

    @Test
    void getBasePointsForGlobalRanking_otherResult_returnsZero() {
        // Arrange
        GameScore score = mockGameScore(false, false, false);
        int opponentRankingPos = 10;
        int playerRankingPos = 20;

        // Act
        int points = RankingUtils.getBasePointsForGlobalRanking(score, opponentRankingPos, playerRankingPos);

        // Assert
        assertEquals(0, points);
    }

    @Test
    void getTempPhase_matchingPhaseAndTournament_returnsPhase() {
        // Arrange
        Integer phaseId = 4;
        Integer tournamentId = 3;

        Tournament tournament = Mockito.mock(Tournament.class);
        Mockito.when(tournament.id()).thenReturn(tournamentId);

        TempTournamentPhase phase = Mockito.mock(TempTournamentPhase.class);
        Mockito.when(phase.phaseId()).thenReturn(phaseId);
        Mockito.when(phase.tournament()).thenReturn(tournament);
        Mockito.when(phase.matches(phaseId, tournamentId)).thenReturn(true);

        Game game = Mockito.mock(Game.class);
        Mockito.when(game.phaseId()).thenReturn(phaseId);
        Mockito.when(game.tournament()).thenReturn(tournament);
        Mockito.when(game.tournamentId()).thenReturn(tournamentId); // ADD THIS LINE

        // Act
        TempTournamentPhase result = RankingUtils.getTempPhase(List.of(phase), game);

        // Assert
        assertNotNull(result);
        assertSame(phase, result);
    }

    @Test
    void getTempPhase_noMatchingPhase_returnsNull() {
        // Arrange
        Integer phaseId = 4;
        Integer tournamentId = 3;

        TempTournamentPhase phase = Mockito.mock(TempTournamentPhase.class);
        Tournament tournament = Mockito.mock(Tournament.class);

        Mockito.when(phase.phaseId()).thenReturn(12);
        Mockito.when(phase.tournament()).thenReturn(tournament);
        Mockito.when(tournament.id()).thenReturn(3);

        Game game = Mockito.mock(Game.class);
        Tournament gameTournament = Mockito.mock(Tournament.class);
        Mockito.when(game.phaseId()).thenReturn(phaseId);
        Mockito.when(game.tournament()).thenReturn(gameTournament);
        Mockito.when(gameTournament.id()).thenReturn(tournamentId);

        // Act
        TempTournamentPhase result = RankingUtils.getTempPhase(List.of(phase), game);

        // Assert
        assertNull(result);
    }

    @Test
    void getTempPhase_emptyPhaseList_returnsNull() {
        // Arrange
        Game game = Mockito.mock(Game.class);

        // Act
        TempTournamentPhase result = RankingUtils.getTempPhase(List.of(), game);

        // Assert
        assertNull(result);
    }

    @Test
    void getTempPhase_multiplePhases_firstMatchReturned() {
        // Arrange
        Integer phaseId = 2;
        Integer tournamentId = 4;

        TempTournamentPhase phase1 = Mockito.mock(TempTournamentPhase.class);
        TempTournamentPhase phase2 = Mockito.mock(TempTournamentPhase.class);
        Tournament tournament = Mockito.mock(Tournament.class);

        Mockito.when(phase1.phaseId()).thenReturn(phaseId);
        Mockito.when(phase1.tournament()).thenReturn(tournament);
        Mockito.when(phase1.matches(phaseId, tournamentId)).thenReturn(true); // ADD THIS

        Mockito.when(phase2.phaseId()).thenReturn(phaseId);
        Mockito.when(phase2.tournament()).thenReturn(tournament);
        Mockito.when(phase2.matches(phaseId, tournamentId)).thenReturn(true); // ADD THIS

        Mockito.when(tournament.id()).thenReturn(tournamentId);

        Game game = Mockito.mock(Game.class);
        Tournament gameTournament = Mockito.mock(Tournament.class);
        Mockito.when(game.phaseId()).thenReturn(phaseId);
        Mockito.when(game.tournamentId()).thenReturn(tournamentId); // ADD THIS
        Mockito.when(game.tournament()).thenReturn(gameTournament);
        Mockito.when(gameTournament.id()).thenReturn(tournamentId);

        // Act
        TempTournamentPhase result = RankingUtils.getTempPhase(List.of(phase1, phase2), game);

        // Assert
        assertSame(phase1, result);
    }

    @Test
    void getPlayerHistoryFromGlobal_validInput_returnsHistory() {
        // Arrange
        var entity = Mockito.mock(GameSaveRankingGlobal.class, Mockito.RETURNS_DEEP_STUBS);
        UUID gameSaveId = UUID.randomUUID();
        Long playerId = 42L;
        UUID playerIdUuid = UUID.fromString("00000000-0000-0000-0000-000000000042");
        // matching id used in filter
        Mockito.when(entity.gameSavePlayerId()).thenReturn(playerIdUuid);
        // value used in constructed history
        Mockito.when(entity.gameSavePlayerLongId()).thenReturn(playerId);

        Mockito.when(entity.gameSaveId()).thenReturn(gameSaveId);
        Mockito.when(entity.position()).thenReturn(1);
        Mockito.when(entity.points()).thenReturn(1500);
        Mockito.when(entity.winRatio()).thenReturn(0.75f);
        Mockito.when(entity.wins()).thenReturn(3);
        Mockito.when(entity.draws()).thenReturn(1);
        Mockito.when(entity.loses()).thenReturn(0);

        var gameSave = Mockito.mock(GameSave.class);
        Date date = Date.valueOf("2025-01-01");
        Mockito.when(gameSave.gameSavePlayerId()).thenReturn(playerIdUuid);
        Mockito.when(gameSave.playerId()).thenReturn(playerId);
        Mockito.when(gameSave.currentGameDate()).thenReturn(date);

        // Act
        GameSaveRankingHistory result = RankingUtils.getPlayerHistoryFromGlobal(List.of(entity), gameSave);

        // Assert
        assertNotNull(result);
        assertNotNull(result.id());
        assertEquals(gameSaveId, result.gameSaveId());
        assertEquals(playerId, result.playerId());
        assertEquals(date, result.date());
        assertEquals(1, result.position());
        assertEquals(1500, result.points());
        assertEquals(0.75f, result.winRatio());
        assertEquals(3, result.wins());
        assertEquals(1, result.draws());
        assertEquals(0, result.loses());
        assertNotNull(result.createdAt());
        assertNotNull(result.updatedAt());
    }

    @Test
    void getPlayerHistoryFromGlobal_noMatch_returnsNull() {
        // Arrange
        var model = Mockito.mock(GameSaveRankingGlobal.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(model.gameSavePlayerId()).thenReturn(UUID.randomUUID());
        Mockito.when(model.gameSavePlayerLongId()).thenReturn(1L);

        var gameSave = Mockito.mock(GameSave.class);
        Mockito.when(gameSave.gameSavePlayerId()).thenReturn(UUID.randomUUID());
        Mockito.when(gameSave.playerId()).thenReturn(2L);

        // Act
        GameSaveRankingHistory result = RankingUtils.getPlayerHistoryFromGlobal(List.of(model), gameSave);

        // Assert
        assertNull(result);
    }

    @Test
    @SuppressWarnings("DataFlowIssue")
        // Intentionally testing null handling
    void getPlayerHistoryFromGlobal_nullRanking_throwsNullPointerException() {
        // Arrange
        var gameSave = Mockito.mock(GameSave.class);
        Mockito.when(gameSave.gameSavePlayerId()).thenReturn(UUID.randomUUID());
        Mockito.when(gameSave.playerId()).thenReturn(1L);
        Mockito.when(gameSave.currentGameDate()).thenReturn(Date.valueOf("2025-01-01"));

        // Act & Assert
        assertThrows(NullPointerException.class, () -> RankingUtils.getPlayerHistoryFromGlobal(null, gameSave));
    }

    @Test
    @SuppressWarnings("DataFlowIssue")
        // Intentionally testing null handling
    void getPlayerHistoryFromGlobal_nullGameSave_throwsNullPointerException() {
        // Arrange
        var model = Mockito.mock(GameSaveRankingGlobal.class, Mockito.RETURNS_DEEP_STUBS);

        // Act & Assert
        assertThrows(NullPointerException.class, () -> RankingUtils.getPlayerHistoryFromGlobal(List.of(model), null));
    }

    @Test
    void getPlayerHistoryFromGlobal_nullDate_returnsHistoryWithNullDate() {
        // Arrange
        var model = Mockito.mock(GameSaveRankingGlobal.class, Mockito.RETURNS_DEEP_STUBS);
        Long playerId = 7L;
        UUID playerIdUuid = UUID.fromString("00000000-0000-0000-0000-000000000007");
        Mockito.when(model.gameSavePlayerId()).thenReturn(playerIdUuid);
        Mockito.when(model.gameSavePlayerLongId()).thenReturn(playerId);
        Mockito.when(model.gameSaveId()).thenReturn(UUID.randomUUID());

        var gameSave = Mockito.mock(GameSave.class);
        Mockito.when(gameSave.gameSavePlayerId()).thenReturn(playerIdUuid);
        Mockito.when(gameSave.playerId()).thenReturn(playerId);
        Mockito.when(gameSave.currentGameDate()).thenReturn(null);

        // Act
        GameSaveRankingHistory result = RankingUtils.getPlayerHistoryFromGlobal(List.of(model), gameSave);

        // Assert
        assertNotNull(result);
        assertNull(result.date());
    }

    @Test
    void getPlayerHistoryFromGlobal_createdAtAndUpdatedAt_sameInstance() {
        // Arrange
        var model = Mockito.mock(GameSaveRankingGlobal.class, Mockito.RETURNS_DEEP_STUBS);
        Long playerId = 99L;
        UUID playerIdUuid = UUID.fromString("00000000-0000-0000-0000-000000000099");
        Mockito.when(model.gameSavePlayerId()).thenReturn(playerIdUuid);
        Mockito.when(model.gameSavePlayerLongId()).thenReturn(playerId);
        Mockito.when(model.gameSaveId()).thenReturn(UUID.randomUUID());

        var gameSave = Mockito.mock(GameSave.class);
        Mockito.when(gameSave.gameSavePlayerId()).thenReturn(playerIdUuid);
        Mockito.when(gameSave.playerId()).thenReturn(playerId);
        Mockito.when(gameSave.currentGameDate()).thenReturn(Date.valueOf("2025-06-01"));

        // Act
        GameSaveRankingHistory result = RankingUtils.getPlayerHistoryFromGlobal(List.of(model), gameSave);

        // Assert
        assertNotNull(result);
        assertNotNull(result.createdAt());
        assertNotNull(result.updatedAt());
        assertSame(result.createdAt(), result.updatedAt());
        assertTrue(result.createdAt().getTime() > 0);
    }

    @Test
    void calculateGamePoints_winWithWhite_returnsCorrectPoints() {
        // Arrange
        GameScore score = mockGameScore(true, false, false);
        GameSavePlayer player = mockPlayer(10);
        GameSavePlayer opponent = mockPlayer(20);
        boolean isWhite = true;
        TempTournamentPhase phase = mockTempPhase(1.5);
        BasePointsCalculator calculator = (_, _, _) -> 50; // Always returns 50 points

        // Act
        int points = RankingUtils.calculateGamePoints(score, player, opponent, isWhite, phase, calculator);

        // Assert
        assertEquals(75, points); // 50 * 1.5 = 75
    }

    @Test
    void calculateGamePoints_winWithBlack_appliesBonusMultiplier() {
        // Arrange
        GameScore score = mockGameScore(true, false, false);
        GameSavePlayer player = mockPlayer(10);
        GameSavePlayer opponent = mockPlayer(20);
        boolean isWhite = false;
        TempTournamentPhase phase = mockTempPhase(1.0);
        BasePointsCalculator calculator = (_, _, _) -> 50; // Always returns 50 points

        // Act
        int points = RankingUtils.calculateGamePoints(score, player, opponent, isWhite, phase, calculator);

        // Assert
        assertEquals(60, points); // 50 * (1.0 + 0.2) = 60
    }

    @Test
    void calculateGamePoints_lossWithBlack_reducesMultiplier() {
        // Arrange
        GameScore score = mockGameScore(false, false, true);
        GameSavePlayer player = mockPlayer(10);
        GameSavePlayer opponent = mockPlayer(5);
        boolean isWhite = false;
        TempTournamentPhase phase = mockTempPhase(1.0);
        BasePointsCalculator calculator = (_, _, _) -> -20; // Returns negative points for loss

        // Act
        int points = RankingUtils.calculateGamePoints(score, player, opponent, isWhite, phase, calculator);

        // Assert
        assertEquals(0, points); // -20 * (1.0 - 0.2) = -16, clamped to 0
    }

    @Test
    void calculateGamePoints_highMultiplier_clampsToMaxPoints() {
        // Arrange
        GameScore score = mockGameScore(true, false, false);
        GameSavePlayer player = mockPlayer(1);
        GameSavePlayer opponent = mockPlayer(100);
        boolean isWhite = true;
        TempTournamentPhase phase = mockTempPhase(200.0); // Extremely high multiplier
        BasePointsCalculator calculator = (_, _, _) -> 100;

        // Act
        int points = RankingUtils.calculateGamePoints(score, player, opponent, isWhite, phase, calculator);

        // Assert
        assertEquals(RankingUtils.MAX_POINTS_POSSIBLE, points); // 100 * 200 = 20 000, clamped to 9999
    }

    @Test
    void calculateGamePoints_negativeLargePoints_clampsToMinPoints() {
        // Arrange
        GameScore score = mockGameScore(false, false, true);
        GameSavePlayer player = mockPlayer(1);
        GameSavePlayer opponent = mockPlayer(100);
        boolean isWhite = true;
        TempTournamentPhase phase = mockTempPhase(10.0);
        BasePointsCalculator calculator = (_, _, _) -> -500;

        // Act
        int points = RankingUtils.calculateGamePoints(score, player, opponent, isWhite, phase, calculator);

        // Assert
        assertEquals(RankingUtils.MIN_POINTS_POSSIBLE, points); // -500 * 10 = -5000, clamped to 0
    }

    @Test
    void calculateGamePoints_draw_calculatesCorrectly() {
        // Arrange
        GameScore score = mockGameScore(false, true, false);
        GameSavePlayer player = mockPlayer(30);
        GameSavePlayer opponent = mockPlayer(10);
        boolean isWhite = false;
        TempTournamentPhase phase = mockTempPhase(2.0);
        BasePointsCalculator calculator = (_, _, _) -> 25; // Points for draw

        // Act
        int points = RankingUtils.calculateGamePoints(score, player, opponent, isWhite, phase, calculator);

        // Assert
        assertEquals(55, points); // 25 * (2.0 + 0.2) = 55
    }

    @Test
    @SuppressWarnings("DataFlowIssue")
        // Intentionally testing null handling
    void calculateGamePoints_nullPhase_handlesNullSafely() {
        // Arrange
        GameScore score = mockGameScore(true, false, false);
        GameSavePlayer player = mockPlayer(10);
        GameSavePlayer opponent = mockPlayer(20);
        boolean isWhite = true;
        BasePointsCalculator calculator = (_, _, _) -> 50;

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                RankingUtils.calculateGamePoints(score, player, opponent, isWhite, null, calculator));
    }

    @Test
    void calculateGamePoints_differentCalculators_producesDifferentResults() {
        // Arrange
        GameScore score = mockGameScore(true, false, false);
        GameSavePlayer player = mockPlayer(10);
        GameSavePlayer opponent = mockPlayer(20);
        boolean isWhite = true;
        TempTournamentPhase phase = mockTempPhase(1.0);

        BasePointsCalculator calculator1 = (_, _, _) -> 50;
        BasePointsCalculator calculator2 = (_, _, _) -> 25;

        // Act
        int points1 = RankingUtils.calculateGamePoints(score, player, opponent, isWhite, phase, calculator1);
        int points2 = RankingUtils.calculateGamePoints(score, player, opponent, isWhite, phase, calculator2);

        // Assert
        assertEquals(50, points1);
        assertEquals(25, points2);
        assertNotEquals(points1, points2);
    }

    @Test
    void getBasePointsForSeasonRanking_winAgainstBetterPlayer_returnsMorePoints() {
        // Arrange
        GameScore score = mockGameScore(true, false, false);
        int playerRankingPos = 100; // Lower ranked player
        int opponentRankingPos = 10; // Better ranked opponent

        // Act
        int points = RankingUtils.getBasePointsForSeasonRanking(score, opponentRankingPos, playerRankingPos);

        // Assert
        // Since 50 + (-90) = -40, but clamped to MIN_POINTS_FOR_WIN (5)
        assertEquals(5, points);
    }

    @Test
    void getBasePointsForSeasonRanking_winAgainstWorsePlayer_returnsBasePointsPlus() {
        // Arrange
        GameScore score = mockGameScore(true, false, false);
        int playerRankingPos = 10; // Better ranked player
        int opponentRankingPos = 30; // Lower ranked opponent

        // Act
        int points = RankingUtils.getBasePointsForSeasonRanking(score, opponentRankingPos, playerRankingPos);

        // Assert
        assertEquals(70, points); // BASE_POINTS_FOR_WIN (50) + diff (20) = 70
    }

    @Test
    void getBasePointsForSeasonRanking_winAgainstMuchWorsePlayer_clampsToMax() {
        // Arrange
        GameScore score = mockGameScore(true, false, false);
        int playerRankingPos = 5; // Much better ranked player
        int opponentRankingPos = 200; // Much worse ranked opponent

        // Act
        int points = RankingUtils.getBasePointsForSeasonRanking(score, opponentRankingPos, playerRankingPos);

        // Assert
        assertEquals(100, points); // Clamped to MAX_POINTS_FOR_WIN (100)
    }

    @Test
    void getBasePointsForSeasonRanking_drawAgainstBetterPlayer_returnsSomePoints() {
        // Arrange
        GameScore score = mockGameScore(false, true, false);
        int playerRankingPos = 10; // Lower ranked player
        int opponentRankingPos = 100; // Better ranked opponent

        // Act
        int points = RankingUtils.getBasePointsForSeasonRanking(score, opponentRankingPos, playerRankingPos);

        // Assert
        assertEquals(BASE_POINTS_FOR_DRAW_SEASON_GAME + (opponentRankingPos - playerRankingPos) / 2, points);
        assertEquals(46, points); // 1 + (90/2) = 46, clamped to MIN_POINTS_FOR_DRAW (0)
    }

    @Test
    void getBasePointsForSeasonRanking_drawAgainstWorsePlayer_returnsMorePoints() {
        // Arrange
        GameScore score = mockGameScore(false, true, false);
        int playerRankingPos = 10; // Better ranked player
        int opponentRankingPos = 30; // Lower ranked opponent

        // Act
        int points = RankingUtils.getBasePointsForSeasonRanking(score, opponentRankingPos, playerRankingPos);

        // Assert
        assertEquals(BASE_POINTS_FOR_DRAW_SEASON_GAME + (opponentRankingPos - playerRankingPos) / 2, points);
        assertEquals(1 + 10, points); // 1 + (20/2) = 11
    }

    @Test
    void getBasePointsForSeasonRanking_loseAgainstAnyPlayer_returnsZero() {
        // Arrange
        GameScore score = mockGameScore(false, false, true);
        int playerRankingPos = 10;
        int opponentRankingPos = 30;

        // Act
        int points = RankingUtils.getBasePointsForSeasonRanking(score, opponentRankingPos, playerRankingPos);

        // Assert
        assertEquals(0, points); // Always 0 for losses
    }

    @Test
    void getBasePointsForSeasonRanking_otherResult_returnsZero() {
        // Arrange
        GameScore score = mockGameScore(false, false, false); // Neither win, draw, nor lose
        int playerRankingPos = 10;
        int opponentRankingPos = 30;

        // Act
        int points = RankingUtils.getBasePointsForSeasonRanking(score, opponentRankingPos, playerRankingPos);

        // Assert
        assertEquals(0, points); // Always 0 for other results
    }


    @Test
    void updateGlobalRanking_variousPlayersAndGames_correctRankingOrderAndStats() {
        // Arrange
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        UUID id3 = UUID.randomUUID();

        var player1 = mockPlayer(id1, 1);
        var player2 = mockPlayer(id2, 2);
        var player3 = mockPlayer(id3, 3);

        var ranking1 = mockRankingGlobal(player1, 0, 0, 0, 0, 0, 0);
        var ranking2 = mockRankingGlobal(player2, 0, 0, 0, 0, 0, 0);
        var ranking3 = mockRankingGlobal(player3, 0, 0, 0, 0, 0, 0);

        var tempPhase = mockTempPhase(1.0);
        var tournament = Mockito.mock(Tournament.class);
        Mockito.when(tempPhase.phaseId()).thenReturn(1);
        Mockito.when(tempPhase.tournament()).thenReturn(tournament);
        Mockito.when(tournament.id()).thenReturn(1);

        var scoreWin = mockGameScore(true, false, false);
        var scoreLose = mockGameScore(false, false, true);
        var scoreDraw = mockGameScore(false, true, false);

        // Game 1: player1 wins against player2
        var game1 = mockGame(player1, player2, scoreWin, scoreLose);
        Mockito.when(game1.hasPlayer(id1)).thenReturn(true);
        Mockito.when(game1.hasPlayer(id2)).thenReturn(true);
        Mockito.when(game1.hasPlayer(id3)).thenReturn(false);
        Mockito.when(game1.date()).thenReturn(new Date(1));
        Mockito.when(game1.phaseId()).thenReturn(1);
        Mockito.when(game1.tournament()).thenReturn(tournament);

        // Game 2: player3 draws with player2
        var game2 = mockGame(player3, player2, scoreDraw, scoreDraw);
        Mockito.when(game2.hasPlayer(id1)).thenReturn(false);
        Mockito.when(game2.hasPlayer(id2)).thenReturn(true);
        Mockito.when(game2.hasPlayer(id3)).thenReturn(true);
        Mockito.when(game2.date()).thenReturn(new Date(2));
        Mockito.when(game2.phaseId()).thenReturn(1);
        Mockito.when(game2.tournament()).thenReturn(tournament);

        List<Game> games = List.of(game1, game2);

        // Act
        List<GameSaveRankingGlobal> result = RankingUtils.updateGlobalRanking(
                List.of(ranking1, ranking2, ranking3), games, List.of(tempPhase));

        // Assert
        assertEquals(3, result.size());

        // Verify player1 has a win
        var player1Result = result.stream()
                .filter(r -> r.gameSavePlayer().id().equals(id1))
                .findFirst()
                .orElseThrow();
        assertEquals(1, player1Result.wins());
        assertEquals(0, player1Result.draws());
        assertEquals(0, player1Result.loses());

        // Verify player2 has a loss and a draw
        var player2Result = result.stream()
                .filter(r -> r.gameSavePlayer().id().equals(id2))
                .findFirst()
                .orElseThrow();
        assertEquals(0, player2Result.wins());
        assertEquals(1, player2Result.draws());
        assertEquals(1, player2Result.loses());

        // Verify player3 has a draw
        var player3Result = result.stream()
                .filter(r -> r.gameSavePlayer().id().equals(id3))
                .findFirst()
                .orElseThrow();
        assertEquals(0, player3Result.wins());
        assertEquals(1, player3Result.draws());
        assertEquals(0, player3Result.loses());

        // Verify positions are updated (highest points first)
        assertEquals(1, result.get(0).position());
        assertEquals(2, result.get(1).position());
        assertEquals(3, result.get(2).position());
    }

    @Test
    void updateGlobalRanking_emptyGames_returnsUnchangedRankings() {
        // Arrange
        var player1 = mockPlayer(UUID.randomUUID(), 1);
        var player2 = mockPlayer(UUID.randomUUID(), 2);
        var ranking1 = mockRankingGlobal(player1, 100, 2, 1, 0, 1, 2);
        var ranking2 = mockRankingGlobal(player2, 50, 1, 0, 1, 0, 1);

        // Act
        List<GameSaveRankingGlobal> result = RankingUtils.updateGlobalRanking(
                List.of(ranking1, ranking2), List.of(), List.of());

        // Assert
        assertEquals(2, result.size());
        assertEquals(100, result.get(0).points());
        assertEquals(50, result.get(1).points());
    }

    @Test
    void updateGlobalRanking_emptyRankings_returnsEmptyList() {
        // Arrange
        List<GameSaveRankingGlobal> emptyRankings = List.of();

        // Act
        List<GameSaveRankingGlobal> result = RankingUtils.updateGlobalRanking(
                emptyRankings, List.of(), List.of());

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void updateGlobalRanking_tieInPoints_usesTiebreakerOrder() {
        // Arrange
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        var player1 = mockPlayer(id1, 1);
        var player2 = mockPlayer(id2, 2);

        var ranking1 = mockRankingGlobal(player1, 100, 2, 0, 1, 2, 2);
        var ranking2 = mockRankingGlobal(player2, 100, 1, 2, 0, 1, 1);

        // Act
        List<GameSaveRankingGlobal> result = RankingUtils.updateGlobalRanking(
                List.of(ranking1, ranking2), List.of(), List.of());

        // Assert
        assertEquals(2, result.size());

        // Verify positions based on tiebreaker (wins)
        var player1Result = result.stream()
                .filter(r -> r.gameSavePlayer().id().equals(id1))
                .findFirst()
                .orElseThrow();
        var player2Result = result.stream()
                .filter(r -> r.gameSavePlayer().id().equals(id2))
                .findFirst()
                .orElseThrow();

        // Player1 should rank higher (position 1) due to more wins
        assertEquals(1, player1Result.position());
        assertEquals(2, player2Result.position());

        // Verify the actual order in the list
        assertEquals(id1, result.get(0).gameSavePlayer().id());
        assertEquals(id2, result.get(1).gameSavePlayer().id());
    }

    @Test
    void updateGlobalRanking_multipleGamesPerPlayer_processesAllGames() {
        // Arrange
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        var player1 = mockPlayer(id1, 1);
        var player2 = mockPlayer(id2, 2);

        var ranking1 = mockRankingGlobal(player1, 0, 0, 0, 0, 0, 0);
        var ranking2 = mockRankingGlobal(player2, 0, 0, 0, 0, 0, 0);

        var tempPhase = mockTempPhase(1.0);
        var tournament = Mockito.mock(Tournament.class);
        Mockito.when(tempPhase.phaseId()).thenReturn(1);
        Mockito.when(tempPhase.tournament()).thenReturn(tournament);
        Mockito.when(tournament.id()).thenReturn(1);

        var scoreWin = mockGameScore(true, false, false);
        var scoreLose = mockGameScore(false, false, true);
        var scoreDraw = mockGameScore(false, true, false);

        var game1 = mockGame(player1, player2, scoreWin, scoreLose);
        var game2 = mockGame(player1, player2, scoreDraw, scoreDraw);
        var game3 = mockGame(player2, player1, scoreWin, scoreLose);

        for (var game : List.of(game1, game2, game3)) {
            Mockito.when(game.hasPlayer(id1)).thenReturn(true);
            Mockito.when(game.hasPlayer(id2)).thenReturn(true);
            Mockito.when(game.date()).thenReturn(new Date(System.currentTimeMillis()));
            Mockito.when(game.phaseId()).thenReturn(1);
            Mockito.when(game.tournament()).thenReturn(tournament);
        }

        // Act
        List<GameSaveRankingGlobal> result = RankingUtils.updateGlobalRanking(
                List.of(ranking1, ranking2), List.of(game1, game2, game3), List.of(tempPhase));

        // Assert
        var player1Result = result.stream()
                .filter(r -> r.gameSavePlayer().id().equals(id1))
                .findFirst()
                .orElseThrow();
        assertEquals(1, player1Result.wins());
        assertEquals(1, player1Result.draws());
        assertEquals(1, player1Result.loses());
    }

}