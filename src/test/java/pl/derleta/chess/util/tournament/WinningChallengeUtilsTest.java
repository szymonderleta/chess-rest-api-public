package pl.derleta.chess.util.tournament;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static pl.derleta.chess.util.tournament.WinningChallengeUtils.PLAYERS;


class WinningChallengeUtilsTest {

    @Test
    void createEntryPlayers_validInput_usesSortingAndLimit() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of(
                mockGroup(2), mockGroup(1)
        );
        List<GameSaveRankingSeason> rankingSeasons = List.of(
                mockRankingSeason(2, 102),
                mockRankingSeason(1, 101)
        );

        // Act
        var result = WinningChallengeUtils.createEntryPlayers(phaseGroups, rankingSeasons);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(p -> p.playerId() == 101L));
        assertTrue(result.stream().anyMatch(p -> p.playerId() == 102L));
    }

    @Test
    void createEntryPlayers_validInput_returnsSeededPlayers() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of(
                mockGroup(1), mockGroup(2), mockGroup(3), mockGroup(4)
        );
        List<GameSaveRankingSeason> rankingSeasons = List.of(
                mockRankingSeason(2, 102), mockRankingSeason(1, 101),
                mockRankingSeason(4, 104), mockRankingSeason(3, 103)
        );

        // Act
        List<SeasonGroupPlayer> result = callCreateEntryPlayers(phaseGroups, rankingSeasons);

        // Assert
        assertEquals(4, result.size());
        // Check correct seeding
        assertTrue(result.stream().anyMatch(p -> p.playerId() == 101L));
        assertTrue(result.stream().anyMatch(p -> p.playerId() == 102L));
        assertTrue(result.stream().anyMatch(p -> p.playerId() == 103L));
        assertTrue(result.stream().anyMatch(p -> p.playerId() == 104L));
    }

    @Test
    void createEntryPlayers_emptyPhaseGroups_returnsEmpty() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of();
        List<GameSaveRankingSeason> rankingSeasons = List.of(mockRankingSeason(1, 101));

        // Act
        List<SeasonGroupPlayer> result = callCreateEntryPlayers(phaseGroups, rankingSeasons);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createEntryPlayers_emptyRankingSeasons_returnsEmpty() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of(mockGroup(1), mockGroup(2));
        List<GameSaveRankingSeason> rankingSeasons = List.of();

        // Act
        List<SeasonGroupPlayer> result = callCreateEntryPlayers(phaseGroups, rankingSeasons);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createEntryPlayers_lessPlayersThanGroups_assignsOnlyAvailablePlayers() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of(mockGroup(1), mockGroup(2));
        List<GameSaveRankingSeason> rankingSeasons = List.of(mockRankingSeason(1, 101));

        // Act
        List<SeasonGroupPlayer> result = callCreateEntryPlayers(phaseGroups, rankingSeasons);

        // Assert
        assertEquals(1, result.size());
        assertEquals(101L, result.getFirst().playerId());
    }

    @Test
    void createEntryPlayers_morePlayersThanGroups_correctSeeding() {
        // Arrange
        // Create 256 groups, because PLAYERS=512, and groups=256
        List<SeasonPhaseGroup> phaseGroups = new ArrayList<>();
        for (int i = 1; i <= 256; i++) {
            phaseGroups.add(mockGroup(i));
        }
        List<GameSaveRankingSeason> rankingSeasons = List.of(
                mockRankingSeason(1, 201), mockRankingSeason(2, 202),
                mockRankingSeason(3, 203), mockRankingSeason(4, 204)
        );

        // Act
        List<SeasonGroupPlayer> result = callCreateEntryPlayers(phaseGroups, rankingSeasons);

        // Assert
        assertEquals(4, result.size());
        assertEquals(201L, result.get(0).playerId());
        assertEquals(202L, result.get(1).playerId());
        assertEquals(203L, result.get(2).playerId());
        assertEquals(204L, result.get(3).playerId());
    }

    // Helpers

    private SeasonPhaseGroup mockGroup(int id) {
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        when(group.groupId()).thenReturn(id);
        return group;
    }

    private GameSaveRankingSeason mockRankingSeason(int position, long playerId) {
        GameSaveRankingSeason ranking = mock(GameSaveRankingSeason.class);
        GameSavePlayer player = mock(GameSavePlayer.class);
        when(player.playerId()).thenReturn(playerId);
        when(ranking.gameSavePlayer()).thenReturn(player);
        when(ranking.position()).thenReturn(position);
        return ranking;
    }

    // Helper to call tested method
    private List<SeasonGroupPlayer> callCreateEntryPlayers(List<SeasonPhaseGroup> phaseGroups, List<GameSaveRankingSeason> rankingSeasons) {
        var sortedPhaseGroups = phaseGroups.stream()
                .sorted(Comparator.comparingInt(SeasonPhaseGroup::groupId));
        var sortedRankingSeasons = rankingSeasons.stream()
                .sorted(Comparator.comparingInt(GameSaveRankingSeason::position))
                .limit(PLAYERS);
        int groups = PLAYERS / 2;
        return new ArrayList<>(GroupPlayerUtils.createSeedingPlayersFromSortedLists(sortedPhaseGroups.toList(), sortedRankingSeasons.toList(), groups));
    }

}
