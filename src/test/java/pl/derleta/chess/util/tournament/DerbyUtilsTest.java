package pl.derleta.chess.util.tournament;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.util.GameUtils;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class DerbyUtilsTest {

    @Test
    void createFirstPhaseGroupPlayers_enoughGroupsAndPairs_returnsAssignedPlayers() {
        // Arrange
        int phaseId = 1;
        SeasonPhaseGroup spg1 = SeasonTestFactory.createSeasonPhaseGroupWithParams(TournamentUtils.DERBY_ID, phaseId, 1);
        SeasonPhaseGroup spg2 = SeasonTestFactory.createSeasonPhaseGroupWithParams(TournamentUtils.DERBY_ID, phaseId, 2);
        SeasonPhaseGroup spg3 = SeasonTestFactory.createSeasonPhaseGroupWithParams(TournamentUtils.DERBY_ID, phaseId, 3);
        List<SeasonPhaseGroup> groups = List.of(spg1, spg2, spg3);
        List<SeasonGroupPlayer> players = mockPlayers(6);
        List<GameUtils.Pair> pairs = mockPairs();

        try (MockedStatic<GameUtils> mockedGameUtils = mockStatic(GameUtils.class);
             MockedStatic<GroupPlayerUtils> mockedGroupPlayerUtils = mockStatic(GroupPlayerUtils.class)) {

            mockedGameUtils.when(() -> GameUtils.createPlayerPairsWithSnakeSystem(players)).thenReturn(pairs);

            for (int i = 0; i < 3; i++) {
                int finalI = i;
                mockedGroupPlayerUtils.when(() -> GroupPlayerUtils.getSeasonGroupPlayers(groups.get(finalI), pairs.get(finalI).getList()))
                        .thenReturn(mockPlayers(2));
            }

            // Act
            List<SeasonGroupPlayer> result = DerbyUtils.createFirstPhaseGroupPlayers(groups, players);

            // Assert
            assertEquals(6, result.size(), "Should assign all players to groups");
        }
    }

    @Test
    void createFirstPhaseGroupPlayers_notEnoughGroups_throwsException() {
        // Arrange
        int phaseId = 1;
        SeasonPhaseGroup spg1 = SeasonTestFactory.createSeasonPhaseGroupWithParams(TournamentUtils.DERBY_ID, phaseId, 1);
        SeasonPhaseGroup spg2 = SeasonTestFactory.createSeasonPhaseGroupWithParams(TournamentUtils.DERBY_ID, phaseId, 2);
        List<SeasonPhaseGroup> groups = List.of(spg1, spg2);
        List<SeasonGroupPlayer> players = mockPlayers(6);
        List<GameUtils.Pair> pairs = mockPairs();

        try (MockedStatic<GameUtils> mockedGameUtils = mockStatic(GameUtils.class)) {
            mockedGameUtils.when(() -> GameUtils.createPlayerPairsWithSnakeSystem(players)).thenReturn(pairs);

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () ->
                            DerbyUtils.createFirstPhaseGroupPlayers(groups, players),
                    "Should throw exception when there are not enough groups"
            );
        }
    }

    @Test
    void createFirstPhaseGroupPlayers_noPairs_returnsEmptyList() {
        // Arrange
        int phaseId = 1;
        SeasonPhaseGroup spg1 = SeasonTestFactory.createSeasonPhaseGroupWithParams(TournamentUtils.DERBY_ID, phaseId, 1);
        SeasonPhaseGroup spg2 = SeasonTestFactory.createSeasonPhaseGroupWithParams(TournamentUtils.DERBY_ID, phaseId, 2);
        SeasonPhaseGroup spg3 = SeasonTestFactory.createSeasonPhaseGroupWithParams(TournamentUtils.DERBY_ID, phaseId, 3);
        List<SeasonPhaseGroup> groups = List.of(spg1, spg2, spg3);
        List<SeasonGroupPlayer> players = new ArrayList<>();

        try (MockedStatic<GameUtils> mockedGameUtils = mockStatic(GameUtils.class)) {
            mockedGameUtils.when(() -> GameUtils.createPlayerPairsWithSnakeSystem(players)).thenReturn(new ArrayList<>());

            // Act
            List<SeasonGroupPlayer> result = DerbyUtils.createFirstPhaseGroupPlayers(groups, players);

            // Assert
            assertTrue(result.isEmpty(), "Should return an empty list when no pairs are created");
        }
    }

    @Test
    void createFirstPhaseGroupPlayers_noGroups_returnsEmptyList() {
        // Arrange
        List<SeasonPhaseGroup> groups = new ArrayList<>();
        List<SeasonGroupPlayer> players = mockPlayers(6);

        try (MockedStatic<GameUtils> mockedGameUtils = mockStatic(GameUtils.class)) {
            List<GameUtils.Pair> pairs = new ArrayList<>();
            for (int i = 0; i < 3; i++) {
                GameUtils.Pair pair = mock(GameUtils.Pair.class);
                when(pair.getList()).thenReturn(mockPlayers(2));
                pairs.add(pair);
            }
            mockedGameUtils.when(() -> GameUtils.createPlayerPairsWithSnakeSystem(players)).thenReturn(pairs);

            // Act
            List<SeasonGroupPlayer> result = DerbyUtils.createFirstPhaseGroupPlayers(groups, players);

            // Assert
            assertTrue(result.isEmpty(), "Should return an empty list when no groups are available");
        }
    }

    // Helper methods for mocking
    private List<SeasonGroupPlayer> mockPlayers(int count) {
        List<SeasonGroupPlayer> players = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            players.add(mock(SeasonGroupPlayer.class));
        }
        return players;
    }

    private List<GameUtils.Pair> mockPairs() {
        List<GameUtils.Pair> pairs = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            GameUtils.Pair pair = mock(GameUtils.Pair.class);
            when(pair.getList()).thenReturn(mockPlayers(2));
            pairs.add(pair);
        }
        return pairs;
    }

}
