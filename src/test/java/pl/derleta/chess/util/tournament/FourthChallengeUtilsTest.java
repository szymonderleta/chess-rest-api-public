package pl.derleta.chess.util.tournament;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.factory.RankingTestFactory;
import pl.derleta.chess.factory.SeasonTestFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


class FourthChallengeUtilsTest {


    @Test
    void createEntryPlayers_validInput_returnsCorrectNumberOfPlayers() {
        // Arrange
        List<SeasonPhaseGroup> groups = new ArrayList<>();
        for (int i = 1; i <= 64; i++) {
            groups.add(
                    SeasonTestFactory.createSeasonPhaseGroupWithPhaseIntId(i));
        }
        List<GameSaveRankingSeason> ranking = new ArrayList<>();
        for (int i = 1; i <= 512; i++) {
            ranking.add(
                    RankingTestFactory.createGameSaveRankingSeason((long) i, 1, i % 64));
        }

        // Act
        Collection<SeasonGroupPlayer> result = FourthChallengeUtils.createEntryPlayers(groups, ranking);

        // Assert
        assertEquals(256, result.size());
    }

    @Test
    void createEntryPlayers_moreRankingThanPlayers_ignoresExtraRanking() {
        // Arrange
        List<SeasonPhaseGroup> groups = new ArrayList<>();
        for (int i = 1; i <= 64; i++) {
            groups.add(SeasonTestFactory.createSeasonPhaseGroupWithPhaseIntId(i));
        }
        List<GameSaveRankingSeason> ranking = new ArrayList<>();
        for (int i = 1; i <= 513; i++) {
            ranking.add(
                    RankingTestFactory.createGameSaveRankingSeason((long) i, 1, i % 64));
        }
        // Act
        Collection<SeasonGroupPlayer> result = FourthChallengeUtils.createEntryPlayers(groups, ranking);

        // Assert
        assertEquals(256, result.size());
    }

    @Test
    void createEntryPlayers_notEnoughRankingPlayers_throwsException() {
        // Arrange
        List<SeasonPhaseGroup> groups = new ArrayList<>();
        for (int i = 1; i <= 64; i++) {
            groups.add(SeasonTestFactory.createSeasonPhaseGroupWithPhaseIntId(i));
        }
        List<GameSaveRankingSeason> ranking = new ArrayList<>();
        for (int i = 1; i <= 200; i++) {
            ranking.add(
                    RankingTestFactory.createGameSaveRankingSeason((long) i, 1, i % 64));
        }

        // Act & Assert
        assertThrows(IndexOutOfBoundsException.class, () ->
                FourthChallengeUtils.createEntryPlayers(groups, ranking));
    }

    @Test
    void createEntryPlayers_groupsWithNonSequentialIds_correctSeeding() {
        // Arrange
        List<SeasonPhaseGroup> groups = Arrays.asList(
                SeasonTestFactory.createSeasonPhaseGroupWithPhaseIntId(10),
                SeasonTestFactory.createSeasonPhaseGroupWithPhaseIntId(20),
                SeasonTestFactory.createSeasonPhaseGroupWithPhaseIntId(30),
                SeasonTestFactory.createSeasonPhaseGroupWithPhaseIntId(40)
        );
        List<GameSaveRankingSeason> ranking = new ArrayList<>();
        for (int i = 1; i <= 512; i++) {
            ranking.add(
                    RankingTestFactory.createGameSaveRankingSeason((long) i, 1, i % 64));
        }

        // Act
        Collection<SeasonGroupPlayer> result = FourthChallengeUtils.createEntryPlayers(groups, ranking);

        // Assert
        assertEquals(16, result.size());
    }

    @Test
    void createEntryPlayers_emptyGroups_returnsEmptyList() {
        // Arrange
        List<SeasonPhaseGroup> groups = new ArrayList<>();
        List<GameSaveRankingSeason> ranking = new ArrayList<>();
        for (int i = 1; i <= 256; i++) {
            ranking.add(
                    RankingTestFactory.createGameSaveRankingSeason((long) i, 1, i % 64));
        }

        // Act
        Collection<SeasonGroupPlayer> result = FourthChallengeUtils.createEntryPlayers(groups, ranking);

        // Assert
        assertTrue(result.isEmpty());
    }

}
