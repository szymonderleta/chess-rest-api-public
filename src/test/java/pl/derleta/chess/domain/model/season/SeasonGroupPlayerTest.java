package pl.derleta.chess.domain.model.season;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


class SeasonGroupPlayerTest {

    // Helper to quickly build a SeasonGroupPlayer with only relevant fields populated
    private SeasonGroupPlayer makePlayer(int phaseId, int groupId, int position) {
        SeasonTournamentPhase phase = new SeasonTournamentPhase(
                null, // id
                null, // name
                null, // gameSave
                null, // season
                null, // tournament
                phaseId, // phaseId
                null, // status
                null, // groupsCount
                null, // groupsSize
                null, // type
                null, // createdAt
                null  // updatedAt
        );
        SeasonPhaseGroup group = new SeasonPhaseGroup(
                null, // id
                null, // name
                phase, // phase
                groupId, // groupId
                null, // status
                null, // createdAt
                null  // updatedAt
        );
        return new SeasonGroupPlayer(
                UUID.randomUUID(), // id
                null, // gameSave
                null, // season
                null, // tournament
                phase, // phase
                group, // group
                null, // gameSavePlayer
                null, // playerId
                position, // position
                null, // points
                null, // wins
                null, // draws
                null, // loses
                null, // matches
                null, // pairId
                null, // createdAt
                null  // updatedAt
        );
    }

    @Test
    void getSeedScore_typicalValues_correctScore() {
        // Arrange
        SeasonGroupPlayer player = makePlayer(3, 2, 5);
        // Expected: (1000-3)*10000 + 2*100 + (1000-5)
        int expected = (1000 - 3) * 10000 + 2 * 100 + (1000 - 5);

        // Act
        int actual = player.getSeedScore();

        // Assert
        assertEquals(expected, actual);
    }

    @Test
    void getSeedScore_lowerPhaseBeatsHigherPhase_higherScoreForLowerPhase() {
        // Arrange
        SeasonGroupPlayer pPhase1 = makePlayer(1, 5, 500);
        SeasonGroupPlayer pPhase10 = makePlayer(10, 1, 1);

        // Act
        int s1 = pPhase1.getSeedScore();
        int s10 = pPhase10.getSeedScore();

        // Assert
        // Lower phaseId means larger phaseScore (since 1000 - phaseId), thus overall higher seed score
        assertTrue(s1 > s10, "Lower phaseId should result in higher seed score");
    }

    @Test
    void getSeedScore_samePhaseHigherGroupBeatsLowerGroup_higherScoreForHigherGroup() {
        // Arrange
        SeasonGroupPlayer g1 = makePlayer(5, 1, 500);
        SeasonGroupPlayer g3 = makePlayer(5, 3, 500);

        // Act
        int s1 = g1.getSeedScore();
        int s3 = g3.getSeedScore();

        // Assert
        // With the same phase, a group contributes groupId*100; higher groupId yields higher score even if position worse
        assertTrue(s3 > s1, "Higher groupId should result in higher seed score when phase is equal");
    }

    @Test
    void getSeedScore_samePhaseAndGroupBetterPositionBeatsWorsePosition_higherScoreForBetterPosition() {
        // Arrange
        SeasonGroupPlayer pos1 = makePlayer(7, 2, 1);
        SeasonGroupPlayer pos10 = makePlayer(7, 2, 10);

        // Act
        int s1 = pos1.getSeedScore();
        int s10 = pos10.getSeedScore();

        // Assert
        // Position contributes (1000 - position); lower position number is better -> higher contribution
        assertTrue(s1 > s10, "Lower position number should result in higher seed score when phase and group are equal");
    }

    @Test
    void getSeedScore_boundaryValues_correctHandlingAtLimits() {
        // Arrange
        SeasonGroupPlayer minPhaseBestPosition = makePlayer(1, 1, 1);      // Best reasonable values
        SeasonGroupPlayer maxPhaseZeroPosition = makePlayer(1000, 1, 1000); // Edge near base

        // Act
        int sBest = minPhaseBestPosition.getSeedScore();
        int sEdge = maxPhaseZeroPosition.getSeedScore();

        // Assert
        // Compare explicit formula results
        int expectedBest = (1000 - 1) * 10000 + 100 + (1000 - 1);
        int expectedEdge = 100;
        assertEquals(expectedBest, sBest);
        assertEquals(expectedEdge, sEdge);
        assertTrue(sBest > sEdge, "Best values should yield higher score than edge values with zeros");
    }

    @Test
    void getSeedScore_largeValues_doNotOverflowWithinIntRange() {
        // Arrange
        // Use very small phaseId to maximize phaseScore and ensure no overflow in formula
        SeasonGroupPlayer extreme = makePlayer(0, 20000, 0);

        // Act
        int score = extreme.getSeedScore();

        // Assert
        // Just ensure method executes and returns a calculable int; phase part dominates and remains in int range
        assertTrue(score > 0);
    }

    @Test
    void getPlayerDisplayName_valid_returnsDisplayName() {
        // Arrange
        // Use BYE_PLAYER, which is a known non-null GameSavePlayer fixture
        SeasonGroupPlayer player = new SeasonGroupPlayer(
                UUID.randomUUID(),
                null, // gameSave
                null, // season
                null, // tournament
                null, // phase
                null, // group
                GameSavePlayer.BYE_PLAYER, // gameSavePlayer
                null, null, null, null, null, null, null, null, null, null
        );

        // Act
        String result = player.getPlayerDisplayName();

        // Assert
        assertNotNull(result);
        assertEquals(GameSavePlayer.BYE_PLAYER.displayName(), result);
    }

    @Test
    void getPlayerDisplayName_nullGameSavePlayer_throwsIllegalArgumentException() {
        // Arrange
        SeasonGroupPlayer player = makePlayer(1, 1, 1);

        // Act / Assert
        assertThrows(IllegalArgumentException.class, player::getPlayerDisplayName);
    }

    @Test
    void phaseId_valid_returnsId() {
        // Arrange
        SeasonGroupPlayer player = makePlayer(7, 2, 3);

        // Act
        Integer result = player.phaseId();

        // Assert
        assertEquals(7, result);
    }

    @Test
    void phaseId_nullPhase_throwsNullPointerException() {
        // Arrange
        SeasonGroupPlayer base = makePlayer(2, 2, 2);
        SeasonGroupPlayer player = new SeasonGroupPlayer(
                base.id(), base.gameSave(), base.season(), base.tournament(),
                null, // phase null
                base.group(), base.gameSavePlayer(), base.playerId(), base.position(),
                base.points(), base.wins(), base.draws(), base.loses(), base.matches(),
                base.pairId(), base.createdAt(), base.updatedAt()
        );

        // Act / Assert
        assertThrows(NullPointerException.class, player::phaseId);
    }

    @Test
    void groupId_valid_returnsId() {
        // Arrange
        SeasonGroupPlayer player = makePlayer(3, 5, 10);

        // Act
        Integer result = player.groupId();

        // Assert
        assertEquals(5, result);
    }

    @Test
    void groupId_nullGroup_throwsNullPointerException() {
        // Arrange
        SeasonGroupPlayer base = makePlayer(4, 4, 4);
        SeasonGroupPlayer player = new SeasonGroupPlayer(
                base.id(), base.gameSave(), base.season(), base.tournament(),
                base.phase(), // phase present
                null, // group null
                base.gameSavePlayer(), base.playerId(), base.position(),
                base.points(), base.wins(), base.draws(), base.loses(), base.matches(),
                base.pairId(), base.createdAt(), base.updatedAt()
        );

        // Act / Assert
        assertThrows(NullPointerException.class, player::groupId);
    }

    @Test
    void gameSaveId_nullGameSave_throwsNullPointerException() {
        // Arrange
        SeasonGroupPlayer player = makePlayer(1, 1, 1); // gameSave is null in helper

        // Act / Assert
        assertThrows(NullPointerException.class, player::gameSaveId);
    }

    @Test
    void seasonId_nullSeason_throwsNullPointerException() {
        // Arrange
        SeasonGroupPlayer player = makePlayer(1, 1, 1); // season is null in helper

        // Act / Assert
        assertThrows(NullPointerException.class, player::seasonId);
    }

    @Test
    void nationalityRegionId_nullGameSavePlayer_throwsNullPointerException() {
        // Arrange
        SeasonGroupPlayer player = makePlayer(1, 1, 1); // gameSavePlayer is null

        // Act / Assert
        assertThrows(NullPointerException.class, player::nationalityRegionId);
    }

    @Test
    void playerLongId_nullGameSavePlayer_throwsNullPointerException() {
        // Arrange
        SeasonGroupPlayer player = makePlayer(1, 1, 1); // gameSavePlayer is null

        // Act / Assert
        assertThrows(NullPointerException.class, player::playerLongId);
    }

}
