package pl.derleta.chess.util.tournament;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.reference.Trophy;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static pl.derleta.chess.util.tournament.TournamentUtils.*;


class MedalUtilsTest {

    @Test
    void findMedalists_majorMethodEmptyCandidates_returnsEmptyList() {
        // Arrange
        List<SeasonGroupPlayer> candidates = List.of();

        // Act
        List<GameSaveMedal> medals = MedalUtils.findMedalists(candidates);

        // Assert
        assertTrue(medals.isEmpty());
    }

    @Test
    void findMedalists_leagueSinglePhase_returnsMedalistsFromSinglePhase() {
        // Arrange
        SeasonGroupPlayer gold = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(gold.tournamentId()).thenReturn(LEAGUE_ID);
        when(gold.phase().phaseId()).thenReturn(1);
        when(gold.position()).thenReturn(1);

        SeasonGroupPlayer silver = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(silver.tournamentId()).thenReturn(LEAGUE_ID);
        when(silver.phase().phaseId()).thenReturn(1);
        when(silver.position()).thenReturn(2);

        List<SeasonGroupPlayer> candidates = List.of(gold, silver);

        // Act
        List<GameSaveMedal> medals = MedalUtils.findMedalists(candidates);

        // Assert
        assertEquals(2, medals.size());
        assertTrue(medals.stream().anyMatch(m -> m.position() == 1));
        assertTrue(medals.stream().anyMatch(m -> m.position() == 2));
    }

    @Test
    void findMedalists_derbyMultiplePhases_returnsTopThreeMedals() {
        // Arrange
        SeasonGroupPlayer p1 = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(p1.tournamentId()).thenReturn(DERBY_ID);
        when(p1.phaseId()).thenReturn(8);
        when(p1.groupId()).thenReturn(1);
        when(p1.position()).thenReturn(1);

        SeasonGroupPlayer p2 = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(p2.tournamentId()).thenReturn(DERBY_ID);
        when(p2.phaseId()).thenReturn(7);
        when(p2.groupId()).thenReturn(2);
        when(p2.position()).thenReturn(2);

        SeasonGroupPlayer p3 = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(p3.tournament().tournament().id()).thenReturn(DERBY_ID);
        when(p3.phaseId()).thenReturn(8);
        when(p3.groupId()).thenReturn(1);
        when(p3.position()).thenReturn(3);

        List<SeasonGroupPlayer> candidates = List.of(p1, p2, p3);

        // Act
        List<GameSaveMedal> medals = MedalUtils.findMedalists(candidates);

        // Assert
        assertEquals(3, medals.size());
        assertEquals(1, medals.get(0).position());
        assertEquals(2, medals.get(1).position());
        assertEquals(3, medals.get(2).position());
    }

    @Test
    void findMedalists_unknownTournament_returnsEmptyList() {
        // Arrange
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(player.tournament().tournament().id()).thenReturn(-1); // Unknown tournament
        List<SeasonGroupPlayer> candidates = List.of(player);

        // Act
        List<GameSaveMedal> medals = MedalUtils.findMedalists(candidates);

        // Assert
        assertTrue(medals.isEmpty());
    }

    @Test
    void findMedalistsInSinglePhase_variousPositions_returnsOnlyMedalists() {
        // Arrange
        Trophy trophy = mock(Trophy.class);
        SeasonGroupPlayer gold = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        SeasonGroupPlayer silver = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        SeasonGroupPlayer bronze = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        SeasonGroupPlayer nonMedalist = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);

        when(gold.phase().phaseId()).thenReturn(1);
        when(gold.position()).thenReturn(1);
        when(silver.phase().phaseId()).thenReturn(1);
        when(silver.position()).thenReturn(2);
        when(bronze.phase().phaseId()).thenReturn(1);
        when(bronze.position()).thenReturn(3);
        when(nonMedalist.phase().phaseId()).thenReturn(1);
        when(nonMedalist.position()).thenReturn(4);

        List<SeasonGroupPlayer> candidates = List.of(gold, silver, bronze, nonMedalist);

        // Act
        List<GameSaveMedal> medals = MedalUtils.findMedalistsInSinglePhase(candidates, 1, trophy);

        // Assert
        assertEquals(3, medals.size());
        assertTrue(medals.stream().anyMatch(m -> m.position() == 1));
        assertTrue(medals.stream().anyMatch(m -> m.position() == 2));
        assertTrue(medals.stream().anyMatch(m -> m.position() == 3));
    }

    @Test
    void findMedalistsInSinglePhase_noMedalPositions_returnsEmptyList() {
        // Arrange
        Trophy trophy = mock(Trophy.class);
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(player.phase().phaseId()).thenReturn(1);
        when(player.position()).thenReturn(5);

        List<SeasonGroupPlayer> candidates = List.of(player);

        // Act
        List<GameSaveMedal> medals = MedalUtils.findMedalistsInSinglePhase(candidates, 1, trophy);

        // Assert
        assertTrue(medals.isEmpty());
    }

    @Test
    void findMedalistsInSinglePhase_emptyCandidates_returnsEmptyList() {
        // Arrange
        Trophy trophy = mock(Trophy.class);
        List<SeasonGroupPlayer> candidates = List.of();

        // Act
        List<GameSaveMedal> medals = MedalUtils.findMedalistsInSinglePhase(candidates, 1, trophy);

        // Assert
        assertTrue(medals.isEmpty());
    }

    @Test
    void findMedalistsInSinglePhase_phaseIdNotPresent_returnsEmptyList() {
        // Arrange
        Trophy trophy = mock(Trophy.class);
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(player.phase().phaseId()).thenReturn(2);
        when(player.position()).thenReturn(1);

        List<SeasonGroupPlayer> candidates = List.of(player);

        // Act
        List<GameSaveMedal> medals = MedalUtils.findMedalistsInSinglePhase(candidates, 1, trophy);

        // Assert
        assertTrue(medals.isEmpty());
    }

    @Test
    void findMedalists_multiplePhasesAndGroups_returnsTopThreeMedals() {
        // Arrange
        Trophy trophy = mock(Trophy.class);
        SeasonGroupPlayer player1 = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        SeasonGroupPlayer player2 = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        SeasonGroupPlayer player3 = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        SeasonGroupPlayer player4 = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);

        when(player1.phaseId()).thenReturn(2);
        when(player1.groupId()).thenReturn(1);
        when(player1.position()).thenReturn(1);

        when(player2.phaseId()).thenReturn(2);
        when(player2.groupId()).thenReturn(1);
        when(player2.position()).thenReturn(2);

        when(player3.phaseId()).thenReturn(1);
        when(player3.groupId()).thenReturn(2);
        when(player3.position()).thenReturn(1);

        when(player4.phaseId()).thenReturn(1);
        when(player4.groupId()).thenReturn(2);
        when(player4.position()).thenReturn(2);

        List<SeasonGroupPlayer> candidates = List.of(player1, player2, player3, player4);
        List<Integer> phases = List.of(1, 2);

        // Act
        List<GameSaveMedal> medals = MedalUtils.findMedalists(candidates, phases, trophy);

        // Assert
        assertEquals(3, medals.size());
        assertEquals(1, medals.get(0).position());
        assertEquals(2, medals.get(1).position());
        assertEquals(3, medals.get(2).position());
    }

    @Test
    void findMedalists_emptyCandidates_returnsEmptyList() {
        // Arrange
        Trophy trophy = mock(Trophy.class);
        List<SeasonGroupPlayer> candidates = List.of();
        List<Integer> phases = List.of(1, 2);

        // Act
        List<GameSaveMedal> medals = MedalUtils.findMedalists(candidates, phases, trophy);

        // Assert
        assertTrue(medals.isEmpty());
    }

    @Test
    void findMedalists_noEligiblePlayers_returnsMedalForAnyCandidate() {
        // Arrange
        Trophy trophy = mock(Trophy.class);
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(player.phaseId()).thenReturn(1);
        when(player.groupId()).thenReturn(1);
        when(player.position()).thenReturn(5); // Not a medal position
        List<SeasonGroupPlayer> candidates = List.of(player);
        List<Integer> phases = List.of(1);

        // Act
        List<GameSaveMedal> medals = MedalUtils.findMedalists(candidates, phases, trophy);

        // Assert
        assertEquals(1, medals.size());
        assertEquals(1, medals.getFirst().position());
    }

    @Test
    void findMedalists_duplicatePhases_groupsHandledCorrectly() {
        // Arrange
        Trophy trophy = mock(Trophy.class);
        SeasonGroupPlayer player1 = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        SeasonGroupPlayer player2 = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);

        when(player1.phaseId()).thenReturn(1);
        when(player1.groupId()).thenReturn(1);
        when(player1.position()).thenReturn(1);

        when(player2.phaseId()).thenReturn(1);
        when(player2.groupId()).thenReturn(2);
        when(player2.position()).thenReturn(2);

        List<SeasonGroupPlayer> candidates = List.of(player1, player2);
        List<Integer> phases = List.of(1, 1);

        // Act
        List<GameSaveMedal> medals = MedalUtils.findMedalists(candidates, phases, trophy);

        // Assert
        assertEquals(3, medals.size());
        assertEquals(1, medals.get(0).position());
        assertEquals(2, medals.get(1).position());
        assertEquals(3, medals.get(2).position());
    }

    @Test
    void findMedalists_nullPhaseId_throwsException() {
        // Arrange
        Trophy trophy = mock(Trophy.class);
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(player.phaseId()).thenReturn(null);
        when(player.groupId()).thenReturn(1);
        when(player.position()).thenReturn(1);
        List<SeasonGroupPlayer> candidates = List.of(player);
        List<Integer> phases = List.of(1);

        // Act & Assert
        assertThrows(NullPointerException.class, () -> MedalUtils.findMedalists(candidates, phases, trophy));
    }

    @Test
    void findMedalistsForEachPhase_multiplePhasesAndMedalPositions_returnsCorrectMedals() {
        // Arrange
        Trophy trophy = mock(Trophy.class);
        SeasonGroupPlayer goldPlayer = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        SeasonGroupPlayer silverPlayer = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        SeasonGroupPlayer bronzePlayer = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        SeasonGroupPlayer nonMedalist = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);

        when(goldPlayer.phase().phaseId()).thenReturn(2);
        when(goldPlayer.position()).thenReturn(1);
        when(silverPlayer.phase().phaseId()).thenReturn(2);
        when(silverPlayer.position()).thenReturn(2);
        when(bronzePlayer.phase().phaseId()).thenReturn(1);
        when(bronzePlayer.position()).thenReturn(3);
        when(nonMedalist.phase().phaseId()).thenReturn(1);
        when(nonMedalist.position()).thenReturn(4);

        List<SeasonGroupPlayer> candidates = List.of(goldPlayer, silverPlayer, bronzePlayer, nonMedalist);

        // Act
        List<GameSaveMedal> medals = MedalUtils.findMedalistsForEachPhase(candidates, trophy);

        // Assert
        assertEquals(3, medals.size());
        assertTrue(medals.stream().anyMatch(m -> m.position() == 1));
        assertTrue(medals.stream().anyMatch(m -> m.position() == 2));
        assertTrue(medals.stream().anyMatch(m -> m.position() == 3));
    }

    @Test
    void findMedalistsForEachPhase_emptyCandidates_returnsEmptyList() {
        // Arrange
        Trophy trophy = mock(Trophy.class);
        List<SeasonGroupPlayer> candidates = List.of();

        // Act
        List<GameSaveMedal> medals = MedalUtils.findMedalistsForEachPhase(candidates, trophy);

        // Assert
        assertTrue(medals.isEmpty());
    }

    @Test
    void findMedalistsForEachPhase_noMedalPositions_returnsEmptyList() {
        // Arrange
        Trophy trophy = mock(Trophy.class);
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(player.phase().phaseId()).thenReturn(1);
        when(player.position()).thenReturn(5); // Not a medal position
        List<SeasonGroupPlayer> candidates = List.of(player);

        // Act
        List<GameSaveMedal> medals = MedalUtils.findMedalistsForEachPhase(candidates, trophy);

        // Assert
        assertTrue(medals.isEmpty());
    }

    @Test
    void findMedalistsForEachPhase_nullPhaseId_throwsException() {
        // Arrange
        Trophy trophy = mock(Trophy.class);
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(player.phase().phaseId()).thenReturn(null);
        when(player.position()).thenReturn(1);
        List<SeasonGroupPlayer> candidates = List.of(player);

        // Act & Assert
        assertThrows(NullPointerException.class, () -> MedalUtils.findMedalistsForEachPhase(candidates, trophy));
    }

    @Test
    void getCandidatesGroupedByPhaseDesc_phasesDescendingOrder_returnsCorrectlyGroupedMap() {
        // Arrange
        SeasonGroupPlayer player1 = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(player1.phase().phaseId()).thenReturn(3);
        SeasonGroupPlayer player2 = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(player2.phase().phaseId()).thenReturn(1);
        SeasonGroupPlayer player3 = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(player3.phase().phaseId()).thenReturn(2);
        List<SeasonGroupPlayer> candidates = List.of(player1, player2, player3);

        // Act
        Map<Integer, List<SeasonGroupPlayer>> result = MedalUtils.getCandidatesGroupedByPhaseDesc(candidates);

        // Assert
        assertEquals(3, result.size());
        assertEquals(List.of(player1), result.get(3));
        assertEquals(List.of(player3), result.get(2));
        assertEquals(List.of(player2), result.get(1));
    }

    @Test
    void getCandidatesGroupedByPhaseDesc_emptyList_returnsEmptyMap() {
        // Arrange
        List<SeasonGroupPlayer> candidates = List.of();

        // Act
        Map<Integer, List<SeasonGroupPlayer>> result = MedalUtils.getCandidatesGroupedByPhaseDesc(candidates);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getCandidatesGroupedByPhaseDesc_multiplePlayersSamePhase_groupsTogether() {
        // Arrange
        SeasonGroupPlayer player1 = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(player1.phase().phaseId()).thenReturn(2);
        SeasonGroupPlayer player2 = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(player2.phase().phaseId()).thenReturn(2);
        SeasonGroupPlayer player3 = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(player3.phase().phaseId()).thenReturn(1);
        List<SeasonGroupPlayer> candidates = List.of(player1, player2, player3);

        // Act
        Map<Integer, List<SeasonGroupPlayer>> result = MedalUtils.getCandidatesGroupedByPhaseDesc(candidates);

        // Assert
        assertEquals(2, result.size());
        assertEquals(List.of(player1, player2), result.get(2));
        assertEquals(List.of(player3), result.get(1));
    }

    @Test
    void getCandidatesGroupedByPhaseDesc_duplicatePlayersInDifferentPhases_groupsSeparately() {
        // Arrange
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        SeasonGroupPlayer playerCopy = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(player.phase().phaseId()).thenReturn(1);
        when(playerCopy.phase().phaseId()).thenReturn(2);
        List<SeasonGroupPlayer> candidates = List.of(player, playerCopy);

        // Act
        Map<Integer, List<SeasonGroupPlayer>> result = MedalUtils.getCandidatesGroupedByPhaseDesc(candidates);

        // Assert
        assertEquals(2, result.size());
        assertEquals(List.of(player), result.get(1));
        assertEquals(List.of(playerCopy), result.get(2));
    }

    @Test
    void getCandidatesGroupedByPhaseDesc_nullPhaseId_throwsException() {
        // Arrange
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(player.phase().phaseId()).thenReturn(null);
        List<SeasonGroupPlayer> candidates = List.of(player);

        // Act & Assert
        assertThrows(NullPointerException.class, () -> MedalUtils.getCandidatesGroupedByPhaseDesc(candidates));
    }

    @Test
    void findMedalists_swissWorldDelegatesToFindMedalistsForEachPhase() {
        // Arrange
        SeasonGroupPlayer gold = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(gold.tournamentId()).thenReturn(SWISS_WORLD_ID);
        when(gold.phase().phaseId()).thenReturn(1);
        when(gold.position()).thenReturn(1);

        SeasonGroupPlayer silver = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(silver.tournamentId()).thenReturn(SWISS_WORLD_ID);
        when(silver.phase().phaseId()).thenReturn(1);
        when(silver.position()).thenReturn(2);

        SeasonGroupPlayer bronze = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(bronze.tournamentId()).thenReturn(SWISS_WORLD_ID);
        when(bronze.phase().phaseId()).thenReturn(1);
        when(bronze.position()).thenReturn(3);

        List<SeasonGroupPlayer> candidates = List.of(gold, silver, bronze);

        // Act
        List<GameSaveMedal> medals = MedalUtils.findMedalists(candidates);

        // Assert
        assertEquals(3, medals.size());
        assertTrue(medals.stream().anyMatch(m -> m.position() == 1));
        assertTrue(medals.stream().anyMatch(m -> m.position() == 2));
        assertTrue(medals.stream().anyMatch(m -> m.position() == 3));
    }

}
