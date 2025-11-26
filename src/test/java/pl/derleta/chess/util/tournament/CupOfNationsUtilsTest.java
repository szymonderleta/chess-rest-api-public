package pl.derleta.chess.util.tournament;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.step.base.domain.model.MonthSeasonGroupPlayerModel;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;


class CupOfNationsUtilsTest {

    @Test
    void createFirstPhaseGroupPlayers_EmptyGroups_ReturnsEmptyList() {
        // Arrange
        var monthSeasonGroupPlayerModel = mock(MonthSeasonGroupPlayerModel.class);
        var rankingSeasons = List.of(mock(GameSaveRankingSeason.class));
        when(monthSeasonGroupPlayerModel.rankingSeasons()).thenReturn(rankingSeasons);
        List<SeasonPhaseGroup> groups = List.of();

        // Act
        List<SeasonGroupPlayer> result = CupOfNationsUtils.createFirstPhaseGroupPlayers(monthSeasonGroupPlayerModel.rankingSeasons(), groups);

        // Assert
        assertTrue(result.isEmpty(), "Result should be empty when no groups provided");
    }

    @Test
    void createFirstPhaseGroupPlayers_EmptyPlayers_ReturnsEmptyList() {
        // Arrange
        var monthSeasonGroupPlayerModel = mock(MonthSeasonGroupPlayerModel.class);
        when(monthSeasonGroupPlayerModel.rankingSeasons()).thenReturn(List.of());

        SeasonPhaseGroup group = mockCupOfNationsGroup();
        List<SeasonPhaseGroup> groups = List.of(group);

        // Act
        List<SeasonGroupPlayer> result = CupOfNationsUtils.createFirstPhaseGroupPlayers(monthSeasonGroupPlayerModel.rankingSeasons(), groups);

        // Assert
        assertTrue(result.isEmpty(), "Result should be empty when no players provided");
    }

    @Test
    void createFirstPhaseGroupPlayers_NoMatchingGroups_ReturnsEmptyList() {
        // Arrange
        var monthSeasonGroupPlayerModel = mock(MonthSeasonGroupPlayerModel.class);
        var rankingSeasons = List.of(mock(GameSaveRankingSeason.class));
        when(monthSeasonGroupPlayerModel.rankingSeasons()).thenReturn(rankingSeasons);

        // Group with wrong tournament ID
        SeasonPhaseGroup nonMatchingGroup = mockSeasonPhaseGroup(9999, 1);
        List<SeasonPhaseGroup> groups = List.of(nonMatchingGroup);

        // Act
        List<SeasonGroupPlayer> result = CupOfNationsUtils.createFirstPhaseGroupPlayers(monthSeasonGroupPlayerModel.rankingSeasons(), groups);

        // Assert
        assertTrue(result.isEmpty(), "Result should be empty when no matching groups found");
    }

    @Test
    void createFirstPhaseGroupPlayers_WrongPhaseId_ReturnsEmptyList() {
        // Arrange
        var monthSeasonGroupPlayerModel = mock(MonthSeasonGroupPlayerModel.class);
        var rankingSeasons = List.of(mock(GameSaveRankingSeason.class));
        when(monthSeasonGroupPlayerModel.rankingSeasons()).thenReturn(rankingSeasons);

        // Group with correct tournament ID but wrong phase ID
        SeasonPhaseGroup wrongPhaseGroup = mockSeasonPhaseGroup(TournamentUtils.CUP_OF_NATIONS_ID, 2);
        List<SeasonPhaseGroup> groups = List.of(wrongPhaseGroup);

        // Act
        List<SeasonGroupPlayer> result = CupOfNationsUtils.createFirstPhaseGroupPlayers(monthSeasonGroupPlayerModel.rankingSeasons(), groups);

        // Assert
        assertTrue(result.isEmpty(), "Result should be empty when no groups with correct phase ID found");
    }

    @Test
    void createFirstPhaseGroupPlayers_EqualDistribution_DistributesPlayersEvenly() {
        // Arrange
        var monthSeasonGroupPlayerModel = mock(MonthSeasonGroupPlayerModel.class);
        List<GameSaveRankingSeason> players = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            players.add(mock(GameSaveRankingSeason.class));
        }
        when(monthSeasonGroupPlayerModel.rankingSeasons()).thenReturn(players);

        // Create 4 matching groups
        List<SeasonPhaseGroup> groups = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            groups.add(mockCupOfNationsGroup());
        }

        // Mock group player creation
        try (var mockedStatic = mockStatic(GroupPlayerUtils.class)) {
            mockedStatic.when(() -> GroupPlayerUtils.createGroupPlayersFromRankingSeason(any(), anyList()))
                    .thenAnswer(invocation -> {
                        List<GameSaveRankingSeason> sublist = invocation.getArgument(1);
                        List<SeasonGroupPlayer> groupPlayers = new ArrayList<>();
                        for (GameSaveRankingSeason _ : sublist) {
                            groupPlayers.add(mock(SeasonGroupPlayer.class));
                        }
                        return groupPlayers;
                    });

            // Act
            List<SeasonGroupPlayer> result = CupOfNationsUtils.createFirstPhaseGroupPlayers(monthSeasonGroupPlayerModel.rankingSeasons(), groups);

            // Assert
            assertEquals(12, result.size(), "All players should be assigned");
            mockedStatic.verify(() -> GroupPlayerUtils.createGroupPlayersFromRankingSeason(any(), anyList()), times(4));
        }
    }

    @Test
    void createFirstPhaseGroupPlayers_UnevenDistribution_DistributesWithExtraPlayersToFirstGroups() {
        // Arrange
        var monthSeasonGroupPlayerModel = mock(MonthSeasonGroupPlayerModel.class);
        List<GameSaveRankingSeason> players = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            players.add(mock(GameSaveRankingSeason.class));
        }
        when(monthSeasonGroupPlayerModel.rankingSeasons()).thenReturn(players);

        // Create 3 matching groups
        List<SeasonPhaseGroup> groups = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            groups.add(mockCupOfNationsGroup());
        }

        // Mock group player creation
        try (var mockedStatic = mockStatic(GroupPlayerUtils.class)) {
            mockedStatic.when(() -> GroupPlayerUtils.createGroupPlayersFromRankingSeason(any(), anyList()))
                    .thenAnswer(invocation -> {
                        List<GameSaveRankingSeason> sublist = invocation.getArgument(1);
                        List<SeasonGroupPlayer> groupPlayers = new ArrayList<>();
                        for (GameSaveRankingSeason _ : sublist) {
                            groupPlayers.add(mock(SeasonGroupPlayer.class));
                        }
                        return groupPlayers;
                    });

            // Act
            List<SeasonGroupPlayer> result = CupOfNationsUtils.createFirstPhaseGroupPlayers(monthSeasonGroupPlayerModel.rankingSeasons(), groups);

            // Assert - Check distribution: should be 4+3+3
            assertEquals(10, result.size(), "All players should be assigned");
            mockedStatic.verify(() -> GroupPlayerUtils.createGroupPlayersFromRankingSeason(any(), anyList()), times(3));
        }
    }

    @Test
    void createFirstPhaseGroupPlayers_MorePlayersThanLimit_LimitsToMaxPlayers() {
        // Arrange
        var monthSeasonGroupPlayerModel = mock(MonthSeasonGroupPlayerModel.class);
        List<GameSaveRankingSeason> players = new ArrayList<>();
        // Create more players than the CUP_OF_NATIONS_PLAYERS limit
        for (int i = 0; i < TournamentUtils.CUP_OF_NATIONS_PLAYERS + 10; i++) {
            players.add(mock(GameSaveRankingSeason.class));
        }
        when(monthSeasonGroupPlayerModel.rankingSeasons()).thenReturn(players);

        // Create matching groups
        List<SeasonPhaseGroup> groups = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            groups.add(mockCupOfNationsGroup());
        }

        try (var mockedStatic = mockStatic(GroupPlayerUtils.class)) {
            // Mock the static method
            mockedStatic.when(() -> GroupPlayerUtils.createGroupPlayersFromRankingSeason(any(), anyList()))
                    .thenReturn(List.of(mock(SeasonGroupPlayer.class)));

            // Act
            CupOfNationsUtils.createFirstPhaseGroupPlayers(monthSeasonGroupPlayerModel.rankingSeasons(), groups);

            // Assert
            mockedStatic.verify(() -> GroupPlayerUtils.createGroupPlayersFromRankingSeason(any(), anyList()), times(4));
        }
    }

    @Test
    void createFirstPhaseGroupPlayers_SingleGroup_AllPlayersInOneGroup() {
        // Arrange
        var monthSeasonGroupPlayerModel = mock(MonthSeasonGroupPlayerModel.class);
        List<GameSaveRankingSeason> players = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            players.add(mock(GameSaveRankingSeason.class));
        }
        when(monthSeasonGroupPlayerModel.rankingSeasons()).thenReturn(players);

        // Single group
        List<SeasonPhaseGroup> groups = List.of(mockCupOfNationsGroup());

        // Mock group player creation
        try (var mockedStatic = mockStatic(GroupPlayerUtils.class)) {
            mockedStatic.when(() -> GroupPlayerUtils.createGroupPlayersFromRankingSeason(any(), anyList()))
                    .thenAnswer(invocation -> {
                        List<GameSaveRankingSeason> sublist = invocation.getArgument(1);
                        List<SeasonGroupPlayer> groupPlayers = new ArrayList<>();
                        for (GameSaveRankingSeason _ : sublist) {
                            groupPlayers.add(mock(SeasonGroupPlayer.class));
                        }
                        return groupPlayers;
                    });

            // Act
            List<SeasonGroupPlayer> result = CupOfNationsUtils.createFirstPhaseGroupPlayers(monthSeasonGroupPlayerModel.rankingSeasons(), groups);

            // Assert
            assertEquals(8, result.size(), "All players should be assigned to the single group");
            mockedStatic.verify(() -> GroupPlayerUtils.createGroupPlayersFromRankingSeason(eq(groups.getFirst()), anyList()), times(1));
        }
    }

    @Test
    void createFirstPhaseGroupPlayers_MixedGroups_OnlyUsesMatchingGroups() {
        // Arrange
        var monthSeasonGroupPlayerModel = mock(MonthSeasonGroupPlayerModel.class);
        List<GameSaveRankingSeason> players = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            players.add(mock(GameSaveRankingSeason.class));
        }
        when(monthSeasonGroupPlayerModel.rankingSeasons()).thenReturn(players);

        // Mix of valid and invalid groups
        List<SeasonPhaseGroup> groups = List.of(
                mockCupOfNationsGroup(),           // valid
                mockSeasonPhaseGroup(9999, 1),      // wrong tournament
                mockSeasonPhaseGroup(TournamentUtils.CUP_OF_NATIONS_ID, 2)  // wrong phase
        );

        // Mock group player creation
        try (var mockedStatic = mockStatic(GroupPlayerUtils.class)) {
            mockedStatic.when(() -> GroupPlayerUtils.createGroupPlayersFromRankingSeason(any(), anyList()))
                    .thenReturn(List.of(mock(SeasonGroupPlayer.class)));

            // Act
            CupOfNationsUtils.createFirstPhaseGroupPlayers(monthSeasonGroupPlayerModel.rankingSeasons(), groups);

            // Assert - should only use the first group
            mockedStatic.verify(() -> GroupPlayerUtils.createGroupPlayersFromRankingSeason(eq(groups.getFirst()), anyList()), times(1));
        }
    }

    // Helper methods
    private SeasonPhaseGroup mockCupOfNationsGroup() {
        return mockSeasonPhaseGroup(TournamentUtils.CUP_OF_NATIONS_ID, 1);
    }

    private SeasonPhaseGroup mockSeasonPhaseGroup(int tournamentId, int phaseId) {
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonTournament tournament = mock(SeasonTournament.class);
        pl.derleta.chess.domain.model.reference.tournament.Tournament refTournament = mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class);
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);

        when(refTournament.id()).thenReturn(tournamentId);
        when(tournament.tournament()).thenReturn(refTournament);
        when(group.getTournamentIntId()).thenReturn(tournamentId);
        when(group.getPhaseId()).thenReturn(phaseId);
        when(group.tournament()).thenReturn(tournament);
        when(phase.phaseId()).thenReturn(phaseId);
        when(group.phase()).thenReturn(phase);
        when(group.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(group.season()).thenReturn(mock(GameSaveSeason.class));

        return group;
    }

}
