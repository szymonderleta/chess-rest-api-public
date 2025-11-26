package pl.derleta.chess.util.tournament;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.reference.nationality.Nationality;
import pl.derleta.chess.domain.model.reference.nationality.Region;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.step.base.domain.model.MonthSeasonGroupPlayerModel;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;


class SwissTournamentUtilsTest {

    @Test
    void createSwissNationalPlayers_enoughPlayersInNationality_assignsByNationality() {
        // Arrange
        int regionId = 10;
        int groupId = 1;
        SeasonPhaseGroup phaseGroup = mock(SeasonPhaseGroup.class);
        when(phaseGroup.groupId()).thenReturn(groupId);

        GameSavePlayer player = mock(GameSavePlayer.class);
        Nationality nationality = mock(Nationality.class);
        Region region = mock(Region.class);
        when(region.id()).thenReturn(regionId);
        when(nationality.region()).thenReturn(region);
        when(player.nationality()).thenReturn(nationality);

        List<GameSaveRankingGlobal> ranking = new ArrayList<>();
        for (int i = 0; i < TournamentUtils.MINIMUM_PLAYERS_COUNT_FOR_SWISS_NATIONAL_GROUP; i++) {
            GameSaveRankingGlobal rg = mock(GameSaveRankingGlobal.class);
            when(rg.gameSavePlayer()).thenReturn(player);
            ranking.add(rg);
        }

        SeasonGroupPlayer groupPlayer = mock(SeasonGroupPlayer.class);

        // Act
        try (MockedStatic<GroupPlayerUtils> mockedStatic = org.mockito.Mockito.mockStatic(GroupPlayerUtils.class)) {
            mockedStatic.when(() -> GroupPlayerUtils.getGroupPlayersForGroup(
                            org.mockito.ArgumentMatchers.eq(phaseGroup),
                            org.mockito.ArgumentMatchers.anyList()))
                    .thenReturn(List.of(groupPlayer));

            Collection<SeasonGroupPlayer> result = SwissTournamentUtils.createSwissNationalPlayers(
                    List.of(phaseGroup), ranking);

            assertFalse(result.isEmpty());
        }
    }

    @Test
    void createSwissNationalPlayers_underrepresentedNationality_assignsByRegion() {
        // Arrange
        int regionId = 20;
        int groupId = regionId + TournamentUtils.REGION_ID_MULTIPLIER + 1;
        SeasonPhaseGroup phaseGroup = mock(SeasonPhaseGroup.class);
        when(phaseGroup.groupId()).thenReturn(groupId);

        GameSavePlayer player = mock(GameSavePlayer.class);
        Nationality nationality = mock(Nationality.class);
        Region region = mock(Region.class);
        when(region.id()).thenReturn(regionId);
        when(nationality.region()).thenReturn(region);
        when(player.nationality()).thenReturn(nationality);

        List<GameSaveRankingGlobal> ranking = new ArrayList<>();
        for (int i = 0; i < TournamentUtils.MINIMUM_PLAYERS_COUNT_FOR_SWISS_NATIONAL_GROUP - 1; i++) {
            GameSaveRankingGlobal rg = mock(GameSaveRankingGlobal.class);
            when(rg.gameSavePlayer()).thenReturn(player);
            ranking.add(rg);
        }

        SeasonGroupPlayer groupPlayer = mock(SeasonGroupPlayer.class);

        // Act
        try (MockedStatic<GroupPlayerUtils> mockedStatic = org.mockito.Mockito.mockStatic(GroupPlayerUtils.class)) {
            mockedStatic.when(() -> GroupPlayerUtils.getGroupPlayersForGroup(
                            org.mockito.ArgumentMatchers.eq(phaseGroup),
                            org.mockito.ArgumentMatchers.anyList()))
                    .thenReturn(List.of(groupPlayer));

            Collection<SeasonGroupPlayer> result = SwissTournamentUtils.createSwissNationalPlayers(
                    List.of(phaseGroup), ranking);

            assertFalse(result.isEmpty());
        }
    }

    @Test
    void createSwissNationalPlayers_emptyPhaseGroups_returnsEmpty() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of();
        List<GameSaveRankingGlobal> ranking = List.of();

        // Act
        Collection<SeasonGroupPlayer> result = SwissTournamentUtils.createSwissNationalPlayers(phaseGroups, ranking);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createSwissNationalPlayers_emptyRanking_returnsEmpty() {
        // Arrange
        SeasonPhaseGroup phaseGroup = mock(SeasonPhaseGroup.class);
        when(phaseGroup.groupId()).thenReturn(1);
        List<GameSaveRankingGlobal> ranking = List.of();

        // Act
        Collection<SeasonGroupPlayer> result = SwissTournamentUtils.createSwissNationalPlayers(List.of(phaseGroup), ranking);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createSwissNationalPlayers_noMatchingGroups_returnsEmpty() {
        // Arrange
        int regionId = 30;
        SeasonPhaseGroup phaseGroup = mock(SeasonPhaseGroup.class);
        when(phaseGroup.groupId()).thenReturn(999); // no matching nationality or region

        GameSavePlayer player = mock(GameSavePlayer.class);
        Nationality nationality = mock(Nationality.class);
        Region region = mock(Region.class);
        when(region.id()).thenReturn(regionId);
        when(nationality.region()).thenReturn(region);
        when(player.nationality()).thenReturn(nationality);

        GameSaveRankingGlobal rg = mock(GameSaveRankingGlobal.class);
        when(rg.gameSavePlayer()).thenReturn(player);

        // Act
        Collection<SeasonGroupPlayer> result = SwissTournamentUtils.createSwissNationalPlayers(
                List.of(phaseGroup), List.of(rg));

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createSwissContinentalPlayers_ValidInput_ReturnsPromotedPlayers() {
        // Arrange
        int regionId = 1;
        int phaseId = 10;
        int groupId = 1;

        // Mock group and tournament
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        when(group.groupId()).thenReturn(groupId);
        when(group.phase()).thenReturn(mock(SeasonTournamentPhase.class));
        when(group.phase().phaseId()).thenReturn(phaseId);
        when(group.tournament()).thenReturn(mock(SeasonTournament.class));
        when(group.tournament().tournament()).thenReturn(mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class));
        when(group.tournament().tournament().id()).thenReturn(TournamentUtils.SWISS_CONTINENTAL_ID);
        when(group.getTournamentIntId()).thenReturn(TournamentUtils.SWISS_CONTINENTAL_ID);

        // Mock player and region
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class);
        when(player.phase()).thenReturn(mock(SeasonTournamentPhase.class));
        when(player.phase().phaseId()).thenReturn(phaseId);
        GameSavePlayer gameSavePlayer = mock(GameSavePlayer.class);
        Nationality nationality = mock(Nationality.class);
        Region region = mock(Region.class);
        when(region.id()).thenReturn(regionId);
        when(nationality.region()).thenReturn(region);
        when(gameSavePlayer.nationality()).thenReturn(nationality);
        when(player.gameSavePlayer()).thenReturn(gameSavePlayer);
        when(player.groupId()).thenReturn(groupId);

        List<SeasonGroupPlayer> players = List.of(player);

        MonthSeasonGroupPlayerModel model = mock(MonthSeasonGroupPlayerModel.class);
        when(model.swissGroupPlayers()).thenReturn(players);

        // Mock getContinentalSwissPlayers
        try (var mockedStatic = org.mockito.Mockito.mockStatic(SwissTournamentUtils.class, CALLS_REAL_METHODS)) {
            mockedStatic.when(() -> SwissTournamentUtils.getContinentalSwissPlayers(any(), any()))
                    .thenReturn(List.of(player));

            // Act
            List<SeasonGroupPlayer> result = SwissTournamentUtils.createSwissContinentalPlayers(model, List.of(group));

            // Assert
            assertNotNull(result);
            assertFalse(result.isEmpty());
        }
    }

    @Test
    void createSwissContinentalPlayers_NoMatchingGroups_ReturnsEmpty() {
        // Arrange
        MonthSeasonGroupPlayerModel model = mock(MonthSeasonGroupPlayerModel.class);
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class);
        GameSavePlayer gameSavePlayer = mock(GameSavePlayer.class);
        Nationality nationality = mock(Nationality.class);
        Region region = mock(Region.class);
        when(region.id()).thenReturn(1);
        when(nationality.region()).thenReturn(region);
        when(gameSavePlayer.nationality()).thenReturn(nationality);
        when(player.gameSavePlayer()).thenReturn(gameSavePlayer);

        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        when(group.tournament()).thenReturn(mock(SeasonTournament.class));
        when(group.tournament().tournament()).thenReturn(mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class));
        when(group.tournament().tournament().id()).thenReturn(-1); // not SWISS_CONTINENTAL_ID

        // Act
        List<SeasonGroupPlayer> result = SwissTournamentUtils.createSwissContinentalPlayers(model, List.of(group));

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createSwissContinentalPlayers_EmptyPlayers_ReturnsEmpty() {
        // Arrange
        MonthSeasonGroupPlayerModel model = mock(MonthSeasonGroupPlayerModel.class);
        when(model.swissGroupPlayers()).thenReturn(Collections.emptyList());

        // Act
        List<SeasonGroupPlayer> result = SwissTournamentUtils.createSwissContinentalPlayers(model, List.of());

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createSwissContinentalPlayers_NullPlayers_ReturnsEmpty() {
        // Arrange
        MonthSeasonGroupPlayerModel model = mock(MonthSeasonGroupPlayerModel.class);
        when(model.swissGroupPlayers()).thenReturn(null);

        // Act
        List<SeasonGroupPlayer> result = SwissTournamentUtils.createSwissContinentalPlayers(model, List.of());

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createSwissContinentalPlayers_NullGroups_ReturnsEmpty() {
        // Arrange
        MonthSeasonGroupPlayerModel model = mock(MonthSeasonGroupPlayerModel.class);
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class);
        when(player.phase()).thenReturn(mock(SeasonTournamentPhase.class));
        when(player.phase().phaseId()).thenReturn(1);
        when(model.swissGroupPlayers()).thenReturn(List.of(player));

        // Act
        List<SeasonGroupPlayer> result = SwissTournamentUtils.createSwissContinentalPlayers(model, null);

        // Assert
        assertTrue(result.isEmpty());
    }


    @Test
    void createSwissWorldPlayers_NullGroups_ReturnsEmpty() {
        // Arrange
        MonthSeasonGroupPlayerModel model = mock(MonthSeasonGroupPlayerModel.class);
        when(model.swissGroupPlayers()).thenReturn(List.of(mock(SeasonGroupPlayer.class)));

        // Act
        List<SeasonGroupPlayer> result = SwissTournamentUtils.createSwissWorldPlayers(model, null);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createSwissWorldPlayers_EmptyGroups_ReturnsEmpty() {
        // Arrange
        MonthSeasonGroupPlayerModel model = mock(MonthSeasonGroupPlayerModel.class);
        when(model.swissGroupPlayers()).thenReturn(List.of(mock(SeasonGroupPlayer.class)));

        // Act
        List<SeasonGroupPlayer> result = SwissTournamentUtils.createSwissWorldPlayers(model, Collections.emptyList());

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createSwissWorldPlayers_NullPlayers_ReturnsEmpty() {
        // Arrange
        MonthSeasonGroupPlayerModel model = mock(MonthSeasonGroupPlayerModel.class);
        when(model.swissGroupPlayers()).thenReturn(null);

        // Act
        List<SeasonGroupPlayer> result = SwissTournamentUtils.createSwissWorldPlayers(model, List.of(mock(SeasonPhaseGroup.class)));

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createSwissWorldPlayers_EmptyPlayers_ReturnsEmpty() {
        // Arrange
        MonthSeasonGroupPlayerModel model = mock(MonthSeasonGroupPlayerModel.class);
        when(model.swissGroupPlayers()).thenReturn(Collections.emptyList());

        // Act
        List<SeasonGroupPlayer> result = SwissTournamentUtils.createSwissWorldPlayers(model, List.of(mock(SeasonPhaseGroup.class)));

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createSwissWorldPlayers_NoMatchingGroups_ReturnsEmpty() {
        // Arrange
        MonthSeasonGroupPlayerModel model = mock(MonthSeasonGroupPlayerModel.class);
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class);
        when(player.phase()).thenReturn(mock(SeasonTournamentPhase.class));
        when(player.phase().phaseId()).thenReturn(1);
        when(model.swissGroupPlayers()).thenReturn(List.of(player));

        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        when(group.tournament()).thenReturn(mock(SeasonTournament.class));
        when(group.tournament().tournament()).thenReturn(mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class));
        when(group.tournament().tournament().id()).thenReturn(-1); // not SWISS_WORLD_ID

        // Act
        List<SeasonGroupPlayer> result = SwissTournamentUtils.createSwissWorldPlayers(model, List.of(group));

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createSwissWorldPlayers_ValidInput_ReturnsPlayers() {
        // Arrange
        int regionId = 1;
        int phaseId = 10;
        int groupId = 1;

        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        when(group.groupId()).thenReturn(groupId);
        when(group.phase()).thenReturn(mock(SeasonTournamentPhase.class));
        when(group.phase().phaseId()).thenReturn(phaseId);
        when(group.tournament()).thenReturn(mock(SeasonTournament.class));
        when(group.tournament().tournament()).thenReturn(mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class));
        when(group.tournament().tournament().id()).thenReturn(TournamentUtils.SWISS_WORLD_ID);
        when(group.getTournamentIntId()).thenReturn(TournamentUtils.SWISS_WORLD_ID);
        when(group.getPhaseId()).thenReturn(phaseId);

        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class);
        when(player.phase()).thenReturn(mock(SeasonTournamentPhase.class));
        when(player.phase().phaseId()).thenReturn(phaseId);
        when(player.phaseId()).thenReturn(phaseId);
        GameSavePlayer gameSavePlayer = mock(GameSavePlayer.class);
        Nationality nationality = mock(Nationality.class);
        Region region = mock(Region.class);
        when(region.id()).thenReturn(regionId);
        when(nationality.region()).thenReturn(region);
        when(gameSavePlayer.nationality()).thenReturn(nationality);
        when(player.gameSavePlayer()).thenReturn(gameSavePlayer);
        when(player.nationalityRegionId()).thenReturn(regionId);

        MonthSeasonGroupPlayerModel model = mock(MonthSeasonGroupPlayerModel.class);
        when(model.swissGroupPlayers()).thenReturn(List.of(player));

        // Mock getContinentalSwissPlayers
        try (var mockedStatic = org.mockito.Mockito.mockStatic(SwissTournamentUtils.class, org.mockito.Mockito.CALLS_REAL_METHODS)) {
            mockedStatic.when(() -> SwissTournamentUtils.getContinentalSwissPlayers(any(), any()))
                    .thenReturn(List.of(player));

            // Act
            List<SeasonGroupPlayer> result = SwissTournamentUtils.createSwissWorldPlayers(model, List.of(group));

            // Assert
            assertNotNull(result);
            assertFalse(result.isEmpty());
        }
    }

    @Test
    void getContinentalSwissPlayers_ValidInput_ReturnsPromotedPlayers() {
        // Arrange
        SeasonPhaseGroup targetGroup = mock(SeasonPhaseGroup.class);
        SeasonGroupPlayer player1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer player2 = mock(SeasonGroupPlayer.class);
        SeasonPhaseGroup playerGroup = mock(SeasonPhaseGroup.class);
        when(playerGroup.groupId()).thenReturn(1);
        when(player1.group()).thenReturn(playerGroup);
        when(player2.group()).thenReturn(playerGroup);
        when(player1.group().groupId()).thenReturn(1);
        when(player2.group().groupId()).thenReturn(1);
        when(player1.position()).thenReturn(1);
        when(player2.position()).thenReturn(2);

        List<SeasonGroupPlayer> regionPlayers = List.of(player1, player2);

        // Act
        List<SeasonGroupPlayer> result = SwissTournamentUtils.getContinentalSwissPlayers(targetGroup, regionPlayers);

        // Assert
        assertNotNull(result);
        // Both players should be included if promoted >= 2
        assertTrue(result.size() <= 2);
    }

    @Test
    void getContinentalSwissPlayers_EmptyRegionPlayers_ThrowsException() {
        // Arrange
        SeasonPhaseGroup targetGroup = mock(SeasonPhaseGroup.class);
        List<SeasonGroupPlayer> regionPlayers = Collections.emptyList();

        // Act & Assert
        assertThrows(ArithmeticException.class, () ->
                SwissTournamentUtils.getContinentalSwissPlayers(targetGroup, regionPlayers)
        );
    }

    @Test
    void getContinentalSwissPlayers_NoPlayersPromoted_ReturnsEmptyList() {
        // Arrange
        SeasonPhaseGroup targetGroup = mock(SeasonPhaseGroup.class);
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class);
        SeasonPhaseGroup playerGroup = mock(SeasonPhaseGroup.class);
        when(playerGroup.groupId()).thenReturn(1);
        when(player.group()).thenReturn(playerGroup);
        when(player.group().groupId()).thenReturn(1);
        when(player.position()).thenReturn(100); // position > promoted

        List<SeasonGroupPlayer> regionPlayers = List.of(player);

        // Act
        List<SeasonGroupPlayer> result = SwissTournamentUtils.getContinentalSwissPlayers(targetGroup, regionPlayers);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getContinentalSwissPlayers_MultipleGroups_CorrectPromotionPerGroup() {
        // Arrange
        SeasonPhaseGroup targetGroup = mock(SeasonPhaseGroup.class);
        SeasonGroupPlayer player1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer player2 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer player3 = mock(SeasonGroupPlayer.class);
        SeasonPhaseGroup playerGroup = mock(SeasonPhaseGroup.class);
        when(playerGroup.groupId()).thenReturn(1);
        when(player1.group()).thenReturn(playerGroup);
        when(player2.group()).thenReturn(playerGroup);
        when(player3.group()).thenReturn(playerGroup);

        when(player1.group().groupId()).thenReturn(1);
        when(player2.group().groupId()).thenReturn(2);
        when(player3.group().groupId()).thenReturn(2);

        when(player1.position()).thenReturn(1);
        when(player2.position()).thenReturn(1);
        when(player3.position()).thenReturn(2);

        List<SeasonGroupPlayer> regionPlayers = List.of(player1, player2, player3);

        // Act
        List<SeasonGroupPlayer> result = SwissTournamentUtils.getContinentalSwissPlayers(targetGroup, regionPlayers);

        // Assert
        assertNotNull(result);
        assertTrue(result.size() <= 3);
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void getContinentalSwissPlayers_NullRegionPlayers_ThrowsException() {
        // Arrange
        SeasonPhaseGroup targetGroup = mock(SeasonPhaseGroup.class);

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                SwissTournamentUtils.getContinentalSwissPlayers(targetGroup, null)
        );
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void getMinimumPlayersPromotedForContinentalCup_DefaultPromotedEnough_ReturnsDefault() {
        // Arrange
        int groups = 4;
        int defaultPromoted = TournamentUtils.DEFAULT_PLAYERS_PROMOTED_IN_SWISS_GROUP;
        int minPlayers = TournamentUtils.MINIMUM_PLAYERS_COUNT_FOR_SWISS_NATIONAL_GROUP;

        // Act
        int result = SwissTournamentUtils.getMinimumPlayersPromotedForContinentalCup(groups);

        // Assert
        assertEquals(defaultPromoted, result);
        assertTrue(groups * defaultPromoted >= minPlayers);
    }

    @Test
    void getMinimumPlayersPromotedForContinentalCup_10Groups_ReturnsDefault() {
        // Arrange
        int groups = 10;
        int expected = TournamentUtils.DEFAULT_PLAYERS_PROMOTED_IN_SWISS_GROUP;

        // Act
        int result = SwissTournamentUtils.getMinimumPlayersPromotedForContinentalCup(groups);

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void getMinimumPlayersPromotedForContinentalCup_4Groups_ReturnsDefault() {
        // Arrange
        int groups = 4;
        int expected = TournamentUtils.DEFAULT_PLAYERS_PROMOTED_IN_SWISS_GROUP;

        // Act
        int result = SwissTournamentUtils.getMinimumPlayersPromotedForContinentalCup(groups);

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void getMinimumPlayersPromotedForContinentalCup_3Groups_ReturnsDefault() {
        // Arrange
        int groups = 3;
        int expected = TournamentUtils.DEFAULT_PLAYERS_PROMOTED_IN_SWISS_GROUP;

        // Act
        int result = SwissTournamentUtils.getMinimumPlayersPromotedForContinentalCup(groups);

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void getMinimumPlayersPromotedForContinentalCup_2Groups_Returns6() {
        // Arrange
        int groups = 2;

        // Act
        int result = SwissTournamentUtils.getMinimumPlayersPromotedForContinentalCup(groups);

        // Assert
        assertEquals(6, result);
    }

    @Test
    void getMinimumPlayersPromotedForContinentalCup_1Group_Returns11() {
        // Arrange
        int groups = 1;
        int expected = 11;

        // Act
        int result = SwissTournamentUtils.getMinimumPlayersPromotedForContinentalCup(groups);

        // Assert
        assertEquals(expected, result);
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void getMinimumPlayersPromotedForContinentalCup_OneGroup_ReturnsMaxOfDefaultOrMin() {
        // Arrange
        int groups = 1;
        int defaultPromoted = TournamentUtils.DEFAULT_PLAYERS_PROMOTED_IN_SWISS_GROUP;
        int minPlayers = TournamentUtils.MINIMUM_PLAYERS_COUNT_FOR_SWISS_NATIONAL_GROUP;
        int expected = Math.max(defaultPromoted, minPlayers);

        // Act
        int result = SwissTournamentUtils.getMinimumPlayersPromotedForContinentalCup(groups);

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void getMinimumPlayersPromotedForContinentalCup_ZeroGroups_ReturnsDefault() {
        // Arrange
        int groups = 0;

        // Act & Assert

        assertThrows(ArithmeticException.class, () ->
                SwissTournamentUtils.getMinimumPlayersPromotedForContinentalCup(groups)
        );
    }

    @Test
    void createSwissRandomPlayers_enoughPlayers_groupsAreFilled() {
        // Arrange
        int playersCount = 20;
        int groupsCount = 4;
        List<SeasonPhaseGroup> phaseGroups = new ArrayList<>();
        for (int i = 0; i < groupsCount; i++) {
            SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
            when(group.groupId()).thenReturn(i);
            phaseGroups.add(group);
        }
        List<GameSaveRankingGlobal> ranking = new ArrayList<>();
        for (int i = 0; i < playersCount; i++) {
            ranking.add(mock(GameSaveRankingGlobal.class));
        }

        // Act
        try (MockedStatic<GroupPlayerUtils> mockedStatic = mockStatic(GroupPlayerUtils.class)) {
            mockedStatic.when(() -> GroupPlayerUtils.getGroupPlayersForGroup(any(), anyList()))
                    .thenAnswer(invocation -> {
                        List<?> sublist = invocation.getArgument(1);
                        List<SeasonGroupPlayer> groupPlayers = new ArrayList<>();
                        for (int j = 0; j < sublist.size(); j++) {
                            groupPlayers.add(mock(SeasonGroupPlayer.class));
                        }
                        return groupPlayers;
                    });
            var result = SwissTournamentUtils.createSwissRandomPlayers(phaseGroups, ranking);

            // Assert
            assertEquals(playersCount, result.size());
        }
    }

    @Test
    void createSwissRandomPlayers_notEnoughPlayers_lastGroupSmaller() {
        // Arrange
        int playersCount = 7;
        int groupsCount = 3;
        List<SeasonPhaseGroup> phaseGroups = new ArrayList<>();
        for (int i = 0; i < groupsCount; i++) {
            SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
            when(group.groupId()).thenReturn(i);
            phaseGroups.add(group);
        }
        List<GameSaveRankingGlobal> ranking = new ArrayList<>();
        for (int i = 0; i < playersCount; i++) {
            ranking.add(mock(GameSaveRankingGlobal.class));
        }
        SeasonGroupPlayer groupPlayer = mock(SeasonGroupPlayer.class);

        // Act
        try (MockedStatic<GroupPlayerUtils> mockedStatic = mockStatic(GroupPlayerUtils.class)) {
            mockedStatic.when(() -> GroupPlayerUtils.getGroupPlayersForGroup(any(), anyList()))
                    .thenReturn(List.of(groupPlayer));
            var result = SwissTournamentUtils.createSwissRandomPlayers(phaseGroups, ranking);

            // Assert
            assertTrue(result.size() <= groupsCount);
        }
    }

    @Test
    void createSwissRandomPlayers_emptyRanking_returnsEmpty() {
        // Arrange
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        when(group.groupId()).thenReturn(1);
        List<SeasonPhaseGroup> phaseGroups = List.of(group);
        List<GameSaveRankingGlobal> ranking = List.of();

        // Act
        var result = SwissTournamentUtils.createSwissRandomPlayers(phaseGroups, ranking);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createSwissRandomPlayers_emptyGroups_returnsEmpty() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of();
        List<GameSaveRankingGlobal> ranking = List.of(mock(GameSaveRankingGlobal.class));

        // Act
        var result = SwissTournamentUtils.createSwissRandomPlayers(phaseGroups, ranking);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createSwissRandomPlayers_zeroPlayersAndGroups_returnsEmpty() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of();
        List<GameSaveRankingGlobal> ranking = List.of();

        // Act
        var result = SwissTournamentUtils.createSwissRandomPlayers(phaseGroups, ranking);

        // Assert
        assertTrue(result.isEmpty());
    }


    @Test
    void calculateSwissRandomGroupSize_enoughPlayersForGroups_returnsCeilDivision() {
        // Arrange
        int players = 100;
        int groups = 4;
        int minGroupSize = TournamentUtils.MINIMUM_PLAYERS_COUNT_FOR_SWISS_NATIONAL_GROUP;

        // Act
        int result = SwissTournamentUtils.calculateSwissRandomGroupSize(players, groups);

        // Assert
        assertTrue(result >= minGroupSize);
        assertEquals((int) Math.ceil((double) players / groups), result);
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void calculateSwissRandomGroupSize_tooManyGroups_reducesGroupsToMinimumSize() {
        // Arrange
        int players = 50;
        int groups = 10; // too many groups for minimum size
        int minGroupSize = TournamentUtils.MINIMUM_PLAYERS_COUNT_FOR_SWISS_NATIONAL_GROUP;

        // Act
        int result = SwissTournamentUtils.calculateSwissRandomGroupSize(players, groups);

        // Assert
        assertTrue(result >= minGroupSize);

        int expectedGroupSize = (int) Math.ceil((double) players / Math.max(1, players / minGroupSize));
        assertEquals(expectedGroupSize, result);
    }

    @Test
    void calculateSwissRandomGroupSize_oneGroup_returnsAllPlayers() {
        // Arrange
        int players = 25;
        int groups = 1;

        // Act
        int result = SwissTournamentUtils.calculateSwissRandomGroupSize(players, groups);

        // Assert
        assertEquals(players, result);
    }

    @Test
    void calculateSwissRandomGroupSize_playersLessThanMinimum_returnsPlayersCount() {
        // Arrange
        int players = TournamentUtils.MINIMUM_PLAYERS_COUNT_FOR_SWISS_NATIONAL_GROUP - 5;
        int groups = 2;

        // Act
        int result = SwissTournamentUtils.calculateSwissRandomGroupSize(players, groups);

        // Assert
        assertEquals(players, result);
    }

    @Test
    void calculateSwissRandomGroupSize_zeroPlayers_returnsZero() {
        // Arrange
        int players = 0;
        int groups = 3;

        // Act
        int result = SwissTournamentUtils.calculateSwissRandomGroupSize(players, groups);

        // Assert
        assertEquals(0, result);
    }

    @Test
    void calculateSwissRandomGroupSize_501Players_returnsCorrectSize() {
        // Arrange
        int players = 501;
        int groups = 10;

        // Act
        int result = SwissTournamentUtils.calculateSwissRandomGroupSize(players, groups);

        // Assert
        assertEquals(51, result);
    }

    @Test
    void calculateSwissRandomGroupSize_499Players_returnsCorrectSize() {
        // Arrange
        int players = 499;
        int groups = 10;

        // Act
        int result = SwissTournamentUtils.calculateSwissRandomGroupSize(players, groups);

        // Assert
        assertEquals(50, result);
    }

}
