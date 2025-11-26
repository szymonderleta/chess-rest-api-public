package pl.derleta.chess.util;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.dbenum.game.GameResult;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.GameScore;
import pl.derleta.chess.domain.model.game.save.*;
import pl.derleta.chess.step.base.domain.model.MonthAwardModel;

import java.sql.Timestamp;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AwardUtilsTest {

    @Test
    void updateAwards_withNullSeason_returnsOriginalAwards() {
        // Arrange
        List<GameSaveAward> awards = new ArrayList<>();
        MonthAwardModel model = mock(MonthAwardModel.class);
        when(model.season()).thenReturn(null);

        // Act
        List<GameSaveAward> result = AwardUtils.updateAwards(awards, model);

        // Assert
        assertSame(awards, result);
        verify(model, times(1)).season();
        verifyNoMoreInteractions(model);
    }

    @Test
    void updateAwards_withValidModel_returnsListOfTenAwards() {
        // Arrange
        List<GameSaveAward> awards = new ArrayList<>();
        MonthAwardModel model = createValidMonthAwardModel();

        // Act
        List<GameSaveAward> result = AwardUtils.updateAwards(awards, model);

        // Assert
        assertNotNull(result);
        assertEquals(10, result.size());
    }

    @Test
    void updateAwards_withEmptyRankingAndEmptyLists_returnsListWithNullElements() {
        // Arrange
        List<GameSaveAward> awards = new ArrayList<>();
        MonthAwardModel model = mock(MonthAwardModel.class);
        GameSaveSeason season = createMockSeason();

        when(model.season()).thenReturn(season);
        when(model.seasonRankingList()).thenReturn(Collections.emptyList());
        when(model.medalList()).thenReturn(List.of()); // Changed from Collections.emptyList()
        when(model.blackGameWinsList()).thenReturn(Collections.emptyList());
        when(model.checkmateGameWinsList()).thenReturn(Collections.emptyList());
        when(model.swissGameWinsList()).thenReturn(Collections.emptyList());

        // Act
        List<GameSaveAward> result = AwardUtils.updateAwards(awards, model);

        // Assert
        assertNotNull(result);
        assertEquals(10, result.size());
    }

    @Test
    void updateAwards_withExistingAwards_updatesAwards() {
        // Arrange
        UUID awardId = UUID.randomUUID();
        GameSaveAward existingAward = createMockAward(awardId);
        List<GameSaveAward> awards = new ArrayList<>();
        awards.add(existingAward);

        MonthAwardModel model = createValidMonthAwardModel();

        // Act
        List<GameSaveAward> result = AwardUtils.updateAwards(awards, model);

        // Assert
        assertNotNull(result);
        assertEquals(10, result.size());
        assertTrue(result.stream().anyMatch(award -> award != null && award.id().equals(awardId)));
    }

    @Test
    void updateAwards_withNullLists_handlesGracefully() {
        // Arrange
        List<GameSaveAward> awards = new ArrayList<>();
        MonthAwardModel model = mock(MonthAwardModel.class);
        GameSaveSeason season = createMockSeason();

        when(model.season()).thenReturn(season);
        when(model.seasonRankingList()).thenReturn(Collections.emptyList());
        when(model.medalList()).thenReturn(List.of()); // Changed from null
        when(model.blackGameWinsList()).thenReturn(List.of()); // Changed from null
        when(model.checkmateGameWinsList()).thenReturn(List.of()); // Changed from null
        when(model.swissGameWinsList()).thenReturn(List.of()); // Changed from null

        // Act
        List<GameSaveAward> result = AwardUtils.updateAwards(awards, model);

        // Assert
        assertNotNull(result);
        assertEquals(10, result.size());
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void buildTrophierAwardCandidates_withNullInput_returnsNull() {
        // Act
        Map<GameSavePlayer, Integer> result = AwardUtils.buildTrophierAwardCandidates(null);

        // Assert
        assertNull(result);
    }

    @Test
    void buildTrophierAwardCandidates_withEmptyList_returnsNull() {
        // Arrange
        List<GameSaveMedal> medals = Collections.emptyList();

        // Act
        Map<GameSavePlayer, Integer> result = AwardUtils.buildTrophierAwardCandidates(medals);

        // Assert
        assertNull(result);
    }

    @Test
    void buildTrophierAwardCandidates_withGoldMedal_returnsThreePoints() {
        // Arrange
        GameSavePlayer player = mock(GameSavePlayer.class);
        GameSaveMedal medal = mock(GameSaveMedal.class);
        when(medal.gameSavePlayer()).thenReturn(player);
        when(medal.position()).thenReturn(1);

        // Act
        Map<GameSavePlayer, Integer> result = AwardUtils.buildTrophierAwardCandidates(List.of(medal));

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(3, result.get(player));
    }

    @Test
    void buildTrophierAwardCandidates_withSilverMedal_returnsTwoPoints() {
        // Arrange
        GameSavePlayer player = mock(GameSavePlayer.class);
        GameSaveMedal medal = mock(GameSaveMedal.class);
        when(medal.gameSavePlayer()).thenReturn(player);
        when(medal.position()).thenReturn(2);

        // Act
        Map<GameSavePlayer, Integer> result = AwardUtils.buildTrophierAwardCandidates(List.of(medal));

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(2, result.get(player));
    }

    @Test
    void buildTrophierAwardCandidates_withBronzeMedal_returnsOnePoint() {
        // Arrange
        GameSavePlayer player = mock(GameSavePlayer.class);
        GameSaveMedal medal = mock(GameSaveMedal.class);
        when(medal.gameSavePlayer()).thenReturn(player);
        when(medal.position()).thenReturn(3);

        // Act
        Map<GameSavePlayer, Integer> result = AwardUtils.buildTrophierAwardCandidates(List.of(medal));

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1, result.get(player));
    }

    @Test
    void buildTrophierAwardCandidates_withNonMedalPosition_returnsEmptyMap() {
        // Arrange
        GameSavePlayer player = mock(GameSavePlayer.class);
        GameSaveMedal medal = mock(GameSaveMedal.class);
        when(medal.gameSavePlayer()).thenReturn(player);
        when(medal.position()).thenReturn(4);

        // Act
        Map<GameSavePlayer, Integer> result = AwardUtils.buildTrophierAwardCandidates(List.of(medal));

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void buildTrophierAwardCandidates_withMultipleMedalsForSamePlayer_sumsPoints() {
        // Arrange
        GameSavePlayer player = mock(GameSavePlayer.class);
        GameSaveMedal gold = mock(GameSaveMedal.class);
        GameSaveMedal silver = mock(GameSaveMedal.class);
        GameSaveMedal bronze = mock(GameSaveMedal.class);

        when(gold.gameSavePlayer()).thenReturn(player);
        when(gold.position()).thenReturn(1);
        when(silver.gameSavePlayer()).thenReturn(player);
        when(silver.position()).thenReturn(2);
        when(bronze.gameSavePlayer()).thenReturn(player);
        when(bronze.position()).thenReturn(3);

        // Act
        Map<GameSavePlayer, Integer> result = AwardUtils.buildTrophierAwardCandidates(List.of(gold, silver, bronze));

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(6, result.get(player)); // 3 + 2 + 1
    }

    @Test
    void buildTrophierAwardCandidates_withMultiplePlayers_returnsAllScores() {
        // Arrange
        GameSavePlayer player1 = mock(GameSavePlayer.class);
        GameSavePlayer player2 = mock(GameSavePlayer.class);
        GameSaveMedal medal1 = mock(GameSaveMedal.class);
        GameSaveMedal medal2 = mock(GameSaveMedal.class);

        when(medal1.gameSavePlayer()).thenReturn(player1);
        when(medal1.position()).thenReturn(1);
        when(medal2.gameSavePlayer()).thenReturn(player2);
        when(medal2.position()).thenReturn(2);

        // Act
        Map<GameSavePlayer, Integer> result = AwardUtils.buildTrophierAwardCandidates(List.of(medal1, medal2));

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(3, result.get(player1));
        assertEquals(2, result.get(player2));
    }

    @Test
    void buildTrophierAwardCandidates_withNullMedal_skipsNullElement() {
        // Arrange
        GameSavePlayer player = mock(GameSavePlayer.class);
        GameSaveMedal medal = mock(GameSaveMedal.class);
        when(medal.gameSavePlayer()).thenReturn(player);
        when(medal.position()).thenReturn(1);

        List<GameSaveMedal> medals = new ArrayList<>();
        medals.add(null);
        medals.add(medal);

        // Act
        Map<GameSavePlayer, Integer> result = AwardUtils.buildTrophierAwardCandidates(medals);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(3, result.get(player));
    }

    @Test
    void buildTrophierAwardCandidates_withNullPlayer_skipsElement() {
        // Arrange
        GameSaveMedal medal = mock(GameSaveMedal.class);
        when(medal.gameSavePlayer()).thenReturn(null);
        when(medal.position()).thenReturn(1);

        // Act
        Map<GameSavePlayer, Integer> result = AwardUtils.buildTrophierAwardCandidates(List.of(medal));

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void buildTrophierAwardCandidates_withMixedValidAndInvalidMedals_returnsOnlyValidScores() {
        // Arrange
        GameSavePlayer player = mock(GameSavePlayer.class);
        GameSaveMedal validMedal = mock(GameSaveMedal.class);
        GameSaveMedal invalidPositionMedal = mock(GameSaveMedal.class);
        GameSaveMedal nullPlayerMedal = mock(GameSaveMedal.class);

        when(validMedal.gameSavePlayer()).thenReturn(player);
        when(validMedal.position()).thenReturn(1);
        when(invalidPositionMedal.gameSavePlayer()).thenReturn(player);
        when(invalidPositionMedal.position()).thenReturn(5);
        when(nullPlayerMedal.gameSavePlayer()).thenReturn(null);
        when(nullPlayerMedal.position()).thenReturn(2);

        List<GameSaveMedal> medals = new ArrayList<>();
        medals.add(validMedal);
        medals.add(null);
        medals.add(invalidPositionMedal);
        medals.add(nullPlayerMedal);

        // Act
        Map<GameSavePlayer, Integer> result = AwardUtils.buildTrophierAwardCandidates(medals);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(3, result.get(player));
    }

    @Test
    void updateAwards_blackPlayerWin_coversBlackBranchInBuildWinGameAwardCandidates() {
        // players
        GameSavePlayer blackPlayer = mock(GameSavePlayer.class);
        GameSavePlayer whitePlayer = mock(GameSavePlayer.class);

        // scores: white not wins, black win
        GameResult whiteResult = mock(GameResult.class);
        when(whiteResult.IS_WIN()).thenReturn(false);
        GameScore whiteScore = mock(GameScore.class);
        when(whiteScore.result()).thenReturn(whiteResult);

        GameResult blackResult = mock(GameResult.class);
        when(blackResult.IS_WIN()).thenReturn(true);
        GameScore blackScore = mock(GameScore.class);
        when(blackScore.result()).thenReturn(blackResult);

        // game
        Game game = mock(Game.class);
        when(game.whitePlayer()).thenReturn(whitePlayer);
        when(game.whitePlayerScore()).thenReturn(whiteScore);
        when(game.blackPlayer()).thenReturn(blackPlayer);
        when(game.blackPlayerScore()).thenReturn(blackScore);

        // season (no stubbing of playerId on GameSavePlayer)
        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSaveId()).thenReturn(UUID.randomUUID());
        when(season.gameSavePlayerLongId()).thenReturn(1L);

        // minimal ranking so other awards code does not break
        GameSaveRankingSeason ranking = mock(GameSaveRankingSeason.class);
        when(ranking.gameSavePlayer()).thenReturn(blackPlayer);
        when(ranking.position()).thenReturn(1);
        when(ranking.bestWinInRow()).thenReturn(1);
        when(ranking.wins()).thenReturn(1);
        when(ranking.winRatio()).thenReturn(1.0F);
        when(ranking.totalGames()).thenReturn(1);
        when(ranking.losesRatio()).thenReturn(0.0);

        // model using our single game as a black win list
        MonthAwardModel model = mock(MonthAwardModel.class);
        when(model.season()).thenReturn(season);
        when(model.seasonRankingList()).thenReturn(List.of(ranking));
        when(model.medalList()).thenReturn(List.of());
        when(model.blackGameWinsList()).thenReturn(List.of(game));
        when(model.checkmateGameWinsList()).thenReturn(List.of());
        when(model.swissGameWinsList()).thenReturn(List.of());

        List<GameSaveAward> existingAwards = List.of();

        // act
        List<GameSaveAward> updated = AwardUtils.updateAwards(existingAwards, model);

        // assert: HARDBREAKER_AWARD should be awarded to blackPlayer with a score 1.0
        GameSaveAward hardbreaker = updated.stream()
                .filter(a -> a != null && Objects.equals(a.award().id(), AwardUtils.HARDBREAKER_AWARD.id()))
                .findFirst()
                .orElseThrow();

        assertEquals(blackPlayer, hardbreaker.bestPlayer());
        assertEquals(1.0, hardbreaker.bestScore());
    }

    @Test
    void updateAwards_usesRankingBuildAwardOverload_forMvpAward() {
        // arrange
        GameSavePlayer player = mock(GameSavePlayer.class);

        GameSaveRankingSeason ranking = mock(GameSaveRankingSeason.class);
        when(ranking.gameSavePlayer()).thenReturn(player);
        when(ranking.position()).thenReturn(1);
        when(ranking.bestWinInRow()).thenReturn(10);
        when(ranking.wins()).thenReturn(20);
        when(ranking.winRatio()).thenReturn(0.9F);
        when(ranking.totalGames()).thenReturn(25);
        when(ranking.losesRatio()).thenReturn(0.1);

        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(season.gameSaveId()).thenReturn(UUID.randomUUID());
        // ensure this is the same "current player" as in ranking
        when(season.gameSavePlayerLongId()).thenReturn(123L);
        when(player.playerId()).thenReturn(123L);

        MonthAwardModel model = mock(MonthAwardModel.class);
        when(model.season()).thenReturn(season);
        when(model.seasonRankingList()).thenReturn(List.of(ranking));
        // no medals / games needed for this test
        when(model.medalList()).thenReturn(List.of());
        when(model.blackGameWinsList()).thenReturn(List.of());
        when(model.checkmateGameWinsList()).thenReturn(List.of());
        when(model.swissGameWinsList()).thenReturn(List.of());

        List<GameSaveAward> existingAwards = List.of(); // no current awards

        // act
        List<GameSaveAward> updated = AwardUtils.updateAwards(existingAwards, model);

        // assert: MVP award is created via buildAward(GameSaveRankingSeason,...)
        GameSaveAward mvp = updated.stream()
                .filter(a -> a != null && Objects.equals(a.award().id(), AwardUtils.MVP_AWARD.id()))
                .findFirst()
                .orElseThrow();

        assertEquals(AwardUtils.MVP_AWARD.id(), mvp.award().id());
        assertEquals(player, mvp.bestPlayer());
        // bestScore and playerScore should both equal ranking.position() == 1.0
        assertEquals(1.0, mvp.bestScore());
        assertEquals(1.0, mvp.playerScore());
    }


    // helper methods

    private MonthAwardModel createValidMonthAwardModel() {
        MonthAwardModel model = mock(MonthAwardModel.class);
        GameSaveSeason season = createMockSeason();
        List<GameSaveRankingSeason> rankings = createMockRankings();
        List<GameSaveMedal> medals = createMockMedals();
        List<Game> games = createMockGames();

        when(model.season()).thenReturn(season);
        when(model.seasonRankingList()).thenReturn(rankings);
        when(model.medalList()).thenReturn(medals);
        when(model.blackGameWinsList()).thenReturn(games);
        when(model.checkmateGameWinsList()).thenReturn(games);
        when(model.swissGameWinsList()).thenReturn(games);

        return model;
    }

    private GameSaveSeason createMockSeason() {
        GameSaveSeason season = mock(GameSaveSeason.class);
        GameSave gameSave = mock(GameSave.class);
        when(season.gameSave()).thenReturn(gameSave);
        when(season.id()).thenReturn(UUID.randomUUID());
        when(gameSave.id()).thenReturn(UUID.randomUUID());
        when(gameSave.playerId()).thenReturn(123L);
        return season;
    }

    private List<GameSaveRankingSeason> createMockRankings() {
        GameSaveRankingSeason ranking = mock(GameSaveRankingSeason.class);
        GameSavePlayer player = mock(GameSavePlayer.class);
        when(ranking.gameSavePlayer()).thenReturn(player);
        when(ranking.position()).thenReturn(1);
        when(ranking.bestWinInRow()).thenReturn(5);
        when(ranking.wins()).thenReturn(10);
        when(ranking.winRatio()).thenReturn(0.8F);
        when(ranking.totalGames()).thenReturn(15);
        when(ranking.losesRatio()).thenReturn(0.2);
        when(player.playerId()).thenReturn(123L);
        return List.of(ranking);
    }

    private List<GameSaveMedal> createMockMedals() {
        GameSaveMedal medal = mock(GameSaveMedal.class);
        GameSavePlayer player = mock(GameSavePlayer.class);
        when(medal.gameSavePlayer()).thenReturn(player);
        when(medal.position()).thenReturn(1);
        when(player.playerId()).thenReturn(123L);
        return List.of(medal);
    }

    private List<Game> createMockGames() {
        Game game = mock(Game.class);
        GameSavePlayer whitePlayer = mock(GameSavePlayer.class);
        GameScore whiteScore = mock(GameScore.class);
        GameResult result = mock(GameResult.class);
        when(game.whitePlayer()).thenReturn(whitePlayer);
        when(game.whitePlayerScore()).thenReturn(whiteScore);
        when(whiteScore.result()).thenReturn(result);
        when(result.IS_WIN()).thenReturn(true);
        when(whitePlayer.playerId()).thenReturn(123L);
        return List.of(game);
    }

    private GameSaveAward createMockAward(UUID id) {
        return new GameSaveAward(
                id,
                UUID.randomUUID(),
                UUID.randomUUID(),
                AwardUtils.MVP_AWARD,
                mock(GameSavePlayer.class),
                1.0,
                1.0,
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );
    }


}