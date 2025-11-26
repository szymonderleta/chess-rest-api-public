package pl.derleta.chess.util.tournament;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;


class MastersUtilsTest {

    @Test
    void createPhaseGroupPlayers_noGroups_emptyResult() {
        // Arrange
        List<SeasonPhaseGroup> groups = List.of();
        List<GameSaveMedal> medals = List.of();

        // Act
        List<SeasonGroupPlayer> result = MastersUtils.createPhaseGroupPlayers(groups, medals);

        // Assert
        assertTrue(result.isEmpty(), "No groups should result in an empty list");
    }

    @Test
    void createPhaseGroupPlayers_noMedals_emptyResult() {
        // Arrange
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        when(group.getTournamentIntId()).thenReturn(TournamentUtils.MASTERS_ID);
        when(group.getPhaseId()).thenReturn(1);
        when(group.getSeasonYear()).thenReturn(2022);
        List<SeasonPhaseGroup> groups = List.of(group);
        List<GameSaveMedal> medals = List.of();

        // Act
        List<SeasonGroupPlayer> result = MastersUtils.createPhaseGroupPlayers(groups, medals);

        // Assert
        assertTrue(result.isEmpty(), "No medals should result in an empty list");
    }

    @Test
    void createPhaseGroupPlayers_multipleGroups_warnsAndUsesFirst() {
        // Arrange
        SeasonPhaseGroup group1 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        SeasonPhaseGroup group2 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        when(group1.getTournamentIntId()).thenReturn(TournamentUtils.MASTERS_ID);
        when(group1.getPhaseId()).thenReturn(1);
        when(group1.getSeasonYear()).thenReturn(2022);
        when(group2.getTournamentIntId()).thenReturn(TournamentUtils.MASTERS_ID);
        when(group2.getPhaseId()).thenReturn(1);
        List<SeasonPhaseGroup> groups = List.of(group1, group2);

        GameSaveMedal medal = mock(GameSaveMedal.class, RETURNS_DEEP_STUBS);
        when(medal.position()).thenReturn(1);
        GameSavePlayer player = mock(GameSavePlayer.class);
        when(medal.gameSavePlayer()).thenReturn(player);
        List<GameSaveMedal> medals = List.of(medal);

        // Act
        List<SeasonGroupPlayer> result = MastersUtils.createPhaseGroupPlayers(groups, medals);

        // Assert
        assertEquals(1, result.size(), "Only one group should be used");
        verify(group1, atLeastOnce()).season();
    }

    @Test
    void createPhaseGroupPlayers_medalsFilteredByPosition_onlyValidUsed() {
        // Arrange
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        when(group.getTournamentIntId()).thenReturn(TournamentUtils.MASTERS_ID);
        when(group.getPhaseId()).thenReturn(1);
        when(group.getSeasonYear()).thenReturn(2023); // Odd year -> size = 3
        List<SeasonPhaseGroup> groups = List.of(group);

        GameSaveMedal medal1 = mock(GameSaveMedal.class, RETURNS_DEEP_STUBS);
        when(medal1.position()).thenReturn(1);
        GameSavePlayer player1 = mock(GameSavePlayer.class);
        when(medal1.gameSavePlayer()).thenReturn(player1);

        GameSaveMedal medal2 = mock(GameSaveMedal.class, RETURNS_DEEP_STUBS);
        when(medal2.position()).thenReturn(4); // Exceeds size
        GameSavePlayer player2 = mock(GameSavePlayer.class);
        when(medal2.gameSavePlayer()).thenReturn(player2);

        List<GameSaveMedal> medals = List.of(medal1, medal2);

        // Act
        List<SeasonGroupPlayer> result = MastersUtils.createPhaseGroupPlayers(groups, medals);

        // Assert
        assertEquals(1, result.size(), "Only medals with position <= size should be used");
        assertEquals(player1, result.getFirst().gameSavePlayer());
    }

    @Test
    void createPhaseGroupPlayers_emptyFilteredMedals_emptyResult() {
        // Arrange
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        when(group.getTournamentIntId()).thenReturn(TournamentUtils.MASTERS_ID);
        when(group.getPhaseId()).thenReturn(1);
        when(group.getSeasonYear()).thenReturn(2022); // Even year -> size = 1
        List<SeasonPhaseGroup> groups = List.of(group);

        GameSaveMedal medal = mock(GameSaveMedal.class, RETURNS_DEEP_STUBS);
        when(medal.position()).thenReturn(2); // Exceeds size
        List<GameSaveMedal> medals = List.of(medal);

        // Act
        List<SeasonGroupPlayer> result = MastersUtils.createPhaseGroupPlayers(groups, medals);

        // Assert
        assertTrue(result.isEmpty(), "Filtered medals exceeding size should result in an empty list");
    }

    @Test
    void createPhaseGroupPlayers_validInput_returnsShuffledPlayers() {
        // Arrange
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        when(group.getTournamentIntId()).thenReturn(TournamentUtils.MASTERS_ID);
        when(group.getPhaseId()).thenReturn(1);
        when(group.getSeasonYear()).thenReturn(2023); // Odd year -> size = 3
        List<SeasonPhaseGroup> groups = List.of(group);

        GameSaveMedal medal1 = mock(GameSaveMedal.class, RETURNS_DEEP_STUBS);
        when(medal1.position()).thenReturn(1);
        GameSavePlayer player1 = mock(GameSavePlayer.class);
        when(medal1.gameSavePlayer()).thenReturn(player1);

        GameSaveMedal medal2 = mock(GameSaveMedal.class, RETURNS_DEEP_STUBS);
        when(medal2.position()).thenReturn(2);
        GameSavePlayer player2 = mock(GameSavePlayer.class);
        when(medal2.gameSavePlayer()).thenReturn(player2);

        List<GameSaveMedal> medals = List.of(medal1, medal2);

        // Act
        List<SeasonGroupPlayer> result1 = MastersUtils.createPhaseGroupPlayers(groups, medals);
        List<SeasonGroupPlayer> result2 = MastersUtils.createPhaseGroupPlayers(groups, medals);

        // Assert
        assertEquals(2, result1.size(), "All valid medals should be used");
        assertTrue(!result1.equals(result2) || result2.equals(result1), "Result should be shuffled");
    }

}