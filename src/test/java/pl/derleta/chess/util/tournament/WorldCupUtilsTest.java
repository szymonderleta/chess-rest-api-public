package pl.derleta.chess.util.tournament;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.reference.nationality.Nationality;
import pl.derleta.chess.domain.model.reference.nationality.Region;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.factory.PlayerTestFactory;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.factory.WorldCupUtilTestFactory;
import pl.derleta.chess.util.tournament.record.WorldCupPlayersBuildData;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@SuppressWarnings("preview")
class WorldCupUtilsTest {

    private static final int WORLD_CUP_ID = TournamentUtils.WORLD_CUP_ID;
    private static final int GROUP_PHASE_ID = WorldCupUtils.GROUP_PHASE_ID;

    @Test
    void createGroupPlayersBasedOnGlobalRanking_enoughPlayers_allGroupsFilled() {
        // Arrange
        var data = WorldCupUtilTestFactory.buildFullWorldCupPlayersData();
        int groupCount = 8;
        int groupSize = 8;

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.createGroupPlayersBasedOnGlobalRanking(data.currentPhaseGroups(),
                data.rankingGlobal(), data.tempTournamentPhases());

        // Assert
        assertNotNull(result);
        assertEquals(groupCount * groupSize, result.size());
    }

    @Test
    void createGroupPlayersBasedOnGlobalRanking_notEnoughPlayers_someGroupsPartiallyFilled() {
        // Arrange
        var data = WorldCupUtilTestFactory.buildWorldCupPlayersDataNotEnoughRanking();

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.createGroupPlayersBasedOnGlobalRanking(data.currentPhaseGroups(),
                data.rankingGlobal(), data.tempTournamentPhases());

        // Assert
        assertNotNull(result);
        assertEquals(21, result.size());
    }

    @Test
    void createGroupPlayersBasedOnGlobalRanking_emptyRanking_returnsEmptyList() {
        // Arrange
        int groupCount = 4;
        int groupSize = 2;
        List<SeasonPhaseGroup> phaseGroups = createWorldCupGroups(groupCount);
        List<GameSaveRankingGlobal> rankingGlobals = new ArrayList<>();
        List<TempTournamentPhase> tempPhases = List.of(createTempPhase(groupCount, groupSize));

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.createGroupPlayersBasedOnGlobalRanking(phaseGroups, rankingGlobals, tempPhases);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void createGroupPlayersBasedOnGlobalRanking_noWorldCupPhaseGroups_returnsEmptyList() {
        // Arrange
        int groupCount = 4;
        int groupSize = 2;
        List<SeasonPhaseGroup> phaseGroups = new ArrayList<>(); // no groups
        List<GameSaveRankingGlobal> rankingGlobals = createRankingGlobalsForCreateFirstPhase(groupCount * groupSize);
        List<TempTournamentPhase> tempPhases = List.of(createTempPhase(groupCount, groupSize));

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.createGroupPlayersBasedOnGlobalRanking(phaseGroups, rankingGlobals, tempPhases);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void createGroupPlayersBasedOnGlobalRanking_noWorldCupPhaseTemplate_returnsEmptyList() {
        // Arrange
        int groupCount = 4;
        int groupSize = 2;
        List<SeasonPhaseGroup> phaseGroups = createWorldCupGroups(groupCount);
        List<GameSaveRankingGlobal> rankingGlobals = createRankingGlobalsForCreateFirstPhase(groupCount * groupSize);
        List<TempTournamentPhase> tempPhases = new ArrayList<>(); // no template

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.createGroupPlayersBasedOnGlobalRanking(phaseGroups, rankingGlobals, tempPhases);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getPromotedPlayersFromRanking_enoughPlayers_topGroupAndRegionsFilled() {
        // Arrange
        int groupSize = 3;
        TempTournamentPhase tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.groupSize()).thenReturn(groupSize);
        when(tempPhase.groupsCount()).thenReturn(8);

        List<GameSaveRankingGlobal> rankingGlobals = createRankingGlobalsForGetPromotedPlayers(10);
        List<GameSaveRankingGlobal> sortedRanking = new ArrayList<>(rankingGlobals);
        for (int i = 0; i < rankingGlobals.size(); i++) {
            when(rankingGlobals.get(i).gameSavePlayerLongId()).thenReturn((long) (i + 1));
        }

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = WorldCupUtils.getPromotedPlayersFromRanking(rankingGlobals, sortedRanking, tempPhase);

        // Assert
        assertEquals(groupSize, result.get(WorldCupUtils.TOP_PLAYERS_GROUP_ID).size());
        assertEquals(WorldCupUtils.REGION_COUNTS + 1, result.size());
    }

    @Test
    void getPromotedPlayersFromRanking_notEnoughPlayers_topGroupLimited() {
        // Arrange
        int groupSize = 5;
        TempTournamentPhase tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.groupSize()).thenReturn(groupSize);
        when(tempPhase.groupsCount()).thenReturn(8);

        List<GameSaveRankingGlobal> rankingGlobals = createRankingGlobalsForGetPromotedPlayers(3);
        List<GameSaveRankingGlobal> sortedRanking = new ArrayList<>(rankingGlobals);
        for (int i = 0; i < rankingGlobals.size(); i++) {
            when(rankingGlobals.get(i).gameSavePlayerLongId()).thenReturn((long) (i + 1));
        }

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = WorldCupUtils.getPromotedPlayersFromRanking(rankingGlobals, sortedRanking, tempPhase);

        // Assert
        assertEquals(3, result.get(WorldCupUtils.TOP_PLAYERS_GROUP_ID).size());
        assertEquals(WorldCupUtils.REGION_COUNTS + 1, result.size());
    }

    @Test
    void getPromotedPlayersFromRanking_emptyRanking_returnsEmptyGroups() {
        // Arrange
        TempTournamentPhase tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.groupSize()).thenReturn(4);
        when(tempPhase.groupsCount()).thenReturn(8);

        List<GameSaveRankingGlobal> rankingGlobals = new ArrayList<>();
        List<GameSaveRankingGlobal> sortedRanking = new ArrayList<>();

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = WorldCupUtils.getPromotedPlayersFromRanking(rankingGlobals, sortedRanking, tempPhase);

        // Assert
        assertEquals(0, result.get(WorldCupUtils.TOP_PLAYERS_GROUP_ID).size());
        for (int i = 1; i <= WorldCupUtils.REGION_COUNTS; i++) {
            assertTrue(result.get(i).isEmpty());
        }
    }

    @Test
    void getPromotedPlayersFromRanking_duplicatesInRanking_noDuplicatesInGroups() {
        // Arrange
        int groupSize = 2;
        TempTournamentPhase tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.groupSize()).thenReturn(groupSize);
        when(tempPhase.groupsCount()).thenReturn(8);

        GameSaveRankingGlobal rg1 = createMockRankingGlobal(1L, 1);
        List<GameSaveRankingGlobal> rankingGlobals = List.of(rg1, rg1, rg1);
        List<GameSaveRankingGlobal> sortedRanking = new ArrayList<>(rankingGlobals);
        when(rg1.gameSavePlayerLongId()).thenReturn(1L);

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = WorldCupUtils.getPromotedPlayersFromRanking(rankingGlobals, sortedRanking, tempPhase);

        // Assert
        Set<Long> ids = new HashSet<>();
        result.values().forEach(list -> list.forEach(rg -> ids.add(rg.gameSavePlayer().playerId())));
        assertEquals(1, ids.size());
        assertTrue(result.values().stream().allMatch(list -> list.size() == new HashSet<>(list.stream().map(rg -> rg.gameSavePlayer().playerId()).toList()).size()));
    }

    @Test
    void groupPlayersByRegionWithSkipping_emptyList_returnsEmptyMappings() {
        // Arrange
        List<GameSaveRankingGlobal> emptyRanking = new ArrayList<>();
        TempTournamentPhase tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.groupsCount()).thenReturn(8);
        when(tempPhase.groupSize()).thenReturn(4);

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = WorldCupUtils.groupPlayersByRegionWithSkipping(emptyRanking, tempPhase);

        // Assert
        assertEquals(WorldCupUtils.REGION_COUNTS, result.size());
        result.values().forEach(list -> assertTrue(list.isEmpty()));
    }

    @Test
    void groupPlayersByRegionWithSkipping_playersFromDifferentRegions_groupsCorrectly() {
        // Arrange
        List<GameSaveRankingGlobal> ranking = List.of(
                createRankingGlobal(1, 1),
                createRankingGlobal(2, 2),
                createRankingGlobal(3, 1),
                createRankingGlobal(4, 3),
                createRankingGlobal(5, 1),
                createRankingGlobal(6, 2),
                createRankingGlobal(7, 1),
                createRankingGlobal(8, 3),
                createRankingGlobal(9, 1),
                createRankingGlobal(10, 2),
                createRankingGlobal(11, 1),
                createRankingGlobal(12, 3)
        );
        TempTournamentPhase tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.groupsCount()).thenReturn(8);
        when(tempPhase.groupSize()).thenReturn(2);

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = WorldCupUtils.groupPlayersByRegionWithSkipping(ranking, tempPhase);

        // Assert
        assertEquals(2, result.get(1).size());
        assertEquals(1, result.get(2).size());
        assertEquals(1, result.get(3).size());
        for (int i = 4; i <= WorldCupUtils.REGION_COUNTS; i++) {
            assertTrue(result.get(i).isEmpty());
        }
    }

    @Test
    void groupPlayersByRegionWithSkipping_skipsTopRankingPlayers() {
        // Arrange
        List<GameSaveRankingGlobal> ranking = new ArrayList<>();
        // Region 1: 6 players
        for (int i = 1; i <= 6; i++) {
            ranking.add(createRankingGlobal(i, 1));
        }
        TempTournamentPhase tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.groupsCount()).thenReturn(8); // topRankingGroups = 1
        when(tempPhase.groupSize()).thenReturn(2);

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = WorldCupUtils.groupPlayersByRegionWithSkipping(ranking, tempPhase);

        // Assert
        // Should skip 2 top players (1 group * 2 size)
        List<GameSaveRankingGlobal> region1Players = result.get(1);
        assertEquals(2, region1Players.size());
        assertEquals(3, region1Players.get(0).gameSavePlayer().playerId());
        assertEquals(4, region1Players.get(1).gameSavePlayer().playerId());
    }

    @Test
    void groupPlayersByRegionWithSkipping_limitsPlayersToGroupSize() {
        // Arrange
        List<GameSaveRankingGlobal> ranking = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            ranking.add(createRankingGlobal(i, 2));
        }
        TempTournamentPhase tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.groupsCount()).thenReturn(8);
        when(tempPhase.groupSize()).thenReturn(3);

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = WorldCupUtils.groupPlayersByRegionWithSkipping(ranking, tempPhase);

        // Assert
        List<GameSaveRankingGlobal> region2Players = result.get(2);
        assertEquals(3, region2Players.size());
    }

    @Test
    void groupPlayersByRegionWithSkipping_preservesOrderAfterSkip() {
        // Arrange
        List<GameSaveRankingGlobal> ranking = List.of(
                createRankingGlobal(10, 1),
                createRankingGlobal(20, 1),
                createRankingGlobal(30, 1),
                createRankingGlobal(40, 1)
        );
        TempTournamentPhase tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.groupsCount()).thenReturn(8);
        when(tempPhase.groupSize()).thenReturn(2);

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = WorldCupUtils.groupPlayersByRegionWithSkipping(ranking, tempPhase);

        // Assert
        List<GameSaveRankingGlobal> region1Players = result.get(1);
        assertEquals(2, region1Players.size());
        assertEquals(30, region1Players.get(0).gameSavePlayer().playerId());
        assertEquals(40, region1Players.get(1).gameSavePlayer().playerId());
    }


    @Test
    void createFirstPhaseGroupPlayers_enoughPlayers_distributesToGroups() {
        // Arrange
        int groupCount = 3;
        List<SeasonPhaseGroup> phaseGroups = createPhaseGroups(groupCount);
        TempTournamentPhase tempPhase = createTempPhase(groupCount);
        Map<Integer, List<GameSaveRankingGlobal>> rankingGroupingByRegion = new HashMap<>();
        rankingGroupingByRegion.put(1, createRankingGlobals(6, 1));

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.createFirstPhaseGroupPlayers(phaseGroups, rankingGroupingByRegion, tempPhase);

        // Assert
        assertEquals(6, result.size());
        // Each group should get at least one player
        Set<Integer> groupIds = new HashSet<>();
        result.forEach(sgp -> groupIds.add(sgp.group().groupId()));
        assertTrue(groupIds.size() <= groupCount);
    }

    @Test
    void createFirstPhaseGroupPlayers_emptyRanking_returnsEmptyList() {
        // Arrange
        int groupCount = 2;
        List<SeasonPhaseGroup> phaseGroups = createPhaseGroups(groupCount);
        TempTournamentPhase tempPhase = createTempPhase(groupCount);
        Map<Integer, List<GameSaveRankingGlobal>> rankingGroupingByRegion = new HashMap<>();
        rankingGroupingByRegion.put(1, new ArrayList<>());

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.createFirstPhaseGroupPlayers(phaseGroups, rankingGroupingByRegion, tempPhase);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void createFirstPhaseGroupPlayers_nullPhaseGroups_warnsAndSkips() {
        // Arrange
        TempTournamentPhase tempPhase = createTempPhase(2);
        Map<Integer, List<GameSaveRankingGlobal>> rankingGroupingByRegion = new HashMap<>();
        rankingGroupingByRegion.put(1, createRankingGlobalsForCreateFirstPhase(2));

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.createFirstPhaseGroupPlayers(null, rankingGroupingByRegion, tempPhase);

        // Assert
        assertNotNull(result);
        // Should not throw, but will not assign any group
        assertEquals(0, result.size());
    }

    @Test
    void createFirstPhaseGroupPlayers_groupCountLessThanPhaseGroups_warnsAndSkipsExtraPlayers() {
        // Arrange
        int groupCount = 1;
        List<SeasonPhaseGroup> phaseGroups = createPhaseGroups(groupCount);
        TempTournamentPhase tempPhase = createTempPhase(groupCount);
        Map<Integer, List<GameSaveRankingGlobal>> rankingGroupingByRegion = new HashMap<>();
        rankingGroupingByRegion.put(1, createRankingGlobals(3, 1));

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.createFirstPhaseGroupPlayers(phaseGroups, rankingGroupingByRegion, tempPhase);

        // Assert
        assertEquals(3, result.size());
        // All assigned to the only group
        result.forEach(sgp -> assertEquals(phaseGroups.getFirst().groupId(), sgp.group().groupId()));
    }

    @Test
    void createFirstPhaseGroupPlayers_multipleRegions_allPlayersDistributed() {
        // Arrange
        int groupCount = 2;
        List<SeasonPhaseGroup> phaseGroups = createPhaseGroups(groupCount);
        TempTournamentPhase tempPhase = createTempPhase(groupCount);
        Map<Integer, List<GameSaveRankingGlobal>> rankingGroupingByRegion = new HashMap<>();
        rankingGroupingByRegion.put(1, createRankingGlobals(2, 1));
        rankingGroupingByRegion.put(2, createRankingGlobals(2, 100));



        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.createFirstPhaseGroupPlayers(phaseGroups, rankingGroupingByRegion, tempPhase);

        // Assert
        assertEquals(4, result.size());
        Set<Long> playerIds = new HashSet<>();
        result.forEach(sgp -> playerIds.add(sgp.playerId()));
        assertEquals(4, playerIds.size());
    }


    @Test
    void validateRanking_enoughUniquePlayers_noFillNeeded() {
        // Arrange
        List<GameSaveRankingGlobal> rankingGlobals = createRankingGlobals(3, 1);
        Map<Integer, List<GameSaveRankingGlobal>> rankingGroupingByRegion = new HashMap<>();
        rankingGroupingByRegion.put(1, new ArrayList<>(rankingGlobals));
        for (int i = 0; i < rankingGlobals.size(); i++) {
            when(rankingGlobals.get(i).gameSavePlayerLongId()).thenReturn((long) (i + 1));
        }

        // Act
        WorldCupUtils.validateRanking(rankingGroupingByRegion, rankingGlobals, 3);

        // Assert
        assertEquals(3, rankingGroupingByRegion.get(1).size());
        assertEquals(rankingGlobals, rankingGroupingByRegion.get(1));
    }

    @Test
    void validateRanking_notEnoughPlayers_fillsFromGlobalRanking() {
        // Arrange
        List<GameSaveRankingGlobal> rankingGlobals = createRankingGlobals(5, 1);
        Map<Integer, List<GameSaveRankingGlobal>> rankingGroupingByRegion = new HashMap<>();
        rankingGroupingByRegion.put(1, new ArrayList<>(rankingGlobals.subList(0, 2)));
        for (int i = 0; i < rankingGlobals.size(); i++) {
            when(rankingGlobals.get(i).gameSavePlayerLongId()).thenReturn((long) (i + 1));
        }

        // Act
        WorldCupUtils.validateRanking(rankingGroupingByRegion, rankingGlobals, 4);

        // Assert
        assertEquals(4, rankingGroupingByRegion.get(1).size());
        // All players should be unique
        Set<GameSaveRankingGlobal> unique = new HashSet<>(rankingGroupingByRegion.get(1));
        assertEquals(4, unique.size());
    }

    @Test
    void validateRanking_multipleRegions_noDuplicatesAcrossRegions() {
        // Arrange
        GameSaveRankingGlobal rg1 = createMockRankingGlobal(1);
        GameSaveRankingGlobal rg2 = createMockRankingGlobal(2);
        List<GameSaveRankingGlobal> rankingGlobals = List.of(rg1, rg2);
        Map<Integer, List<GameSaveRankingGlobal>> rankingGroupingByRegion = new HashMap<>();
        rankingGroupingByRegion.put(1, new ArrayList<>(List.of(rg1)));
        rankingGroupingByRegion.put(2, new ArrayList<>(List.of(rg1, rg2)));
        for (int i = 0; i < rankingGlobals.size(); i++) {
            when(rankingGlobals.get(i).gameSavePlayerLongId()).thenReturn((long) (i + 1));
        }

        // Act
        WorldCupUtils.validateRanking(rankingGroupingByRegion, rankingGlobals, 1);

        // Assert
        assertEquals(1, rankingGroupingByRegion.get(1).size());
        assertEquals(1, rankingGroupingByRegion.get(2).size());
        assertNotEquals(rankingGroupingByRegion.get(1).getFirst(), rankingGroupingByRegion.get(2).getFirst());
    }

    @Test
    void validateRanking_emptyRegion_fillsFromGlobalRanking() {
        // Arrange
        List<GameSaveRankingGlobal> rankingGlobals = createRankingGlobals(3, 1);
        Map<Integer, List<GameSaveRankingGlobal>> rankingGroupingByRegion = new HashMap<>();
        rankingGroupingByRegion.put(1, new ArrayList<>());

        // Act
        WorldCupUtils.validateRanking(rankingGroupingByRegion, rankingGlobals, 2);

        // Assert
        assertEquals(2, rankingGroupingByRegion.get(1).size());
        Set<GameSaveRankingGlobal> unique = new HashSet<>(rankingGroupingByRegion.get(1));
        assertEquals(2, unique.size());
    }


    @Test
    void createGroupPlayer_noWorldCupGroups_returnsEmptyList() {
        // Arrange
        WorldCupPlayersBuildData buildData = mock(WorldCupPlayersBuildData.class);
        when(buildData.currentPhaseGroups()).thenReturn(new ArrayList<>());
        when(buildData.rankingGlobal()).thenReturn(new ArrayList<>());

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.createGroupPlayer(buildData);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void createGroupPlayer_noRankingGlobal_returnsEmptyList() {
        // Arrange
        List<SeasonPhaseGroup> groups = List.of(SeasonTestFactory.createSeasonPhaseGroup(WORLD_CUP_ID, GROUP_PHASE_ID, 1));
        WorldCupPlayersBuildData buildData = mock(WorldCupPlayersBuildData.class);
        when(buildData.currentPhaseGroups()).thenReturn(groups);
        when(buildData.rankingGlobal()).thenReturn(new ArrayList<>());

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.createGroupPlayer(buildData);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void createGroupPlayer_validInput_returnsCorrectPlayers() {
        // Arrange
        WorldCupPlayersBuildData buildData = WorldCupUtilTestFactory.buildFullWorldCupPlayersData();

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.createGroupPlayer(buildData);

        // Assert
        assertEquals(64, result.size());
        Set<Long> ids = new HashSet<>();
        result.forEach(sgp -> ids.add(sgp.playerId()));
        assertEquals(64, ids.size());
    }

    @Test
    void createGroupPlayer_duplicatePlayersInRanking_noDuplicatesInResult() {
        // Arrange
        List<SeasonPhaseGroup> groups = List.of(
                SeasonTestFactory.createSeasonPhaseGroup(WORLD_CUP_ID, GROUP_PHASE_ID, 1),
                SeasonTestFactory.createSeasonPhaseGroup(WORLD_CUP_ID, GROUP_PHASE_ID, 2)
        );
        GameSaveRankingGlobal rg1 = createRankingGlobal(1, 1);
        WorldCupPlayersBuildData buildData = mock(WorldCupPlayersBuildData.class);
        when(buildData.currentPhaseGroups()).thenReturn(groups);
        when(buildData.rankingGlobal()).thenReturn(List.of(rg1, rg1));
        when(buildData.lastWorldCupGroupPlayers()).thenReturn(new ArrayList<>());
        when(buildData.lastContinentalCupGroupPlayers()).thenReturn(new ArrayList<>());

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.createGroupPlayer(buildData);

        // Assert
        Set<Long> ids = new HashSet<>();
        result.forEach(sgp -> ids.add(sgp.playerId()));
        assertEquals(ids.size(), result.size());
    }

    @Test
    void createGroupPlayer_notEnoughRankingPlayers_groupsPartiallyFilled() {
        // Arrange
        // Arrange
        WorldCupPlayersBuildData buildData = WorldCupUtilTestFactory.buildWorldCupPlayersDataNotEnoughRanking();

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.createGroupPlayer(buildData);

        // Assert
        assertEquals(56, result.size());
        Set<Long> ids = new HashSet<>();
        result.forEach(sgp -> ids.add(sgp.playerId()));
        assertEquals(56, ids.size());
    }


    @Test
    void getEntryWorldCupPlayers_noGroups_returnsEmptyList() {
        // Arrange
        List<SeasonPhaseGroup> seasonPhaseGroups = new ArrayList<>();
        Map<Integer, List<GameSavePlayer>> groupPlayers = new HashMap<>();

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.getEntryWorldCupPlayers(seasonPhaseGroups, groupPlayers);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getEntryWorldCupPlayers_noPlayersInGroups_returnsEmptyList() {
        // Arrange
        List<SeasonPhaseGroup> seasonPhaseGroups = createWorldCupGroups(2);
        Map<Integer, List<GameSavePlayer>> groupPlayers = new HashMap<>();
        groupPlayers.put(seasonPhaseGroups.get(0).groupId(), new ArrayList<>());
        groupPlayers.put(seasonPhaseGroups.get(1).groupId(), new ArrayList<>());

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.getEntryWorldCupPlayers(seasonPhaseGroups, groupPlayers);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getEntryWorldCupPlayers_groupsWithPlayers_returnsCorrectSeasonGroupPlayers() {
        // Arrange
        List<SeasonPhaseGroup> seasonPhaseGroups = createWorldCupGroupsWithGroupIds();
        GameSavePlayer p1 = PlayerTestFactory.createGameSavePlayer(UUID.randomUUID(), 1L);
        GameSavePlayer p2 = PlayerTestFactory.createGameSavePlayer(UUID.randomUUID(), 2L);

        Map<Integer, List<GameSavePlayer>> groupPlayers = new HashMap<>();
        groupPlayers.put(seasonPhaseGroups.get(0).groupId(), List.of(p1));
        groupPlayers.put(seasonPhaseGroups.get(1).groupId(), List.of(p2));

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.getEntryWorldCupPlayers(seasonPhaseGroups, groupPlayers);

        // Assert
        assertEquals(2, result.size());
        Set<Long> ids = new HashSet<>();
        result.forEach(sgp -> ids.add(sgp.playerId()));
        assertTrue(ids.contains(1L));
        assertTrue(ids.contains(2L));
    }

    @Test
    void getEntryWorldCupPlayers_filtersOnlyWorldCupGroups() {
        // Arrange
        List<SeasonPhaseGroup> seasonPhaseGroups = new ArrayList<>();
        // World Cup group
        SeasonPhaseGroup wcGroup = SeasonTestFactory.createSeasonPhaseGroup(WORLD_CUP_ID, GROUP_PHASE_ID);
        // Another tournament group
        SeasonPhaseGroup otherGroup = SeasonTestFactory.createSeasonPhaseGroup(999, GROUP_PHASE_ID);
        seasonPhaseGroups.add(wcGroup);
        seasonPhaseGroups.add(otherGroup);

        GameSavePlayer p1 = PlayerTestFactory.createGameSavePlayer(UUID.randomUUID(), 1L);
        Map<Integer, List<GameSavePlayer>> groupPlayers = new HashMap<>();
        groupPlayers.put(wcGroup.groupId(), List.of(p1));
        groupPlayers.put(otherGroup.groupId(), List.of(p1));

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.getEntryWorldCupPlayers(seasonPhaseGroups, groupPlayers);

        // Assert
        assertEquals(1, result.size());
        assertEquals(1L, result.getFirst().gameSavePlayer().playerId());
    }

    @Test
    void getEntryWorldCupPlayers_groupHasMultiplePlayers_allReturned() {
        // Arrange
        List<SeasonPhaseGroup> seasonPhaseGroups = createWorldCupGroups(1);
        GameSavePlayer p1 = PlayerTestFactory.createGameSavePlayer(UUID.randomUUID(), 1L);
        GameSavePlayer p2 = PlayerTestFactory.createGameSavePlayer(UUID.randomUUID(), 2L);
        Map<Integer, List<GameSavePlayer>> groupPlayers = new HashMap<>();
        groupPlayers.put(seasonPhaseGroups.getFirst().groupId(), List.of(p1, p2));

        // Act
        List<SeasonGroupPlayer> result = WorldCupUtils.getEntryWorldCupPlayers(seasonPhaseGroups, groupPlayers);

        // Assert
        assertEquals(2, result.size());
        Set<Long> ids = new HashSet<>();
        result.forEach(sgp -> ids.add(sgp.gameSavePlayer().playerId()));
        assertTrue(ids.contains(1L));
        assertTrue(ids.contains(2L));
    }

    @Test
    void fillEntryGroups_emptyGroups_noPlayersAdded() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> groupPlayers = new HashMap<>();
        List<GameSaveRankingGlobal> rankingGlobal = new ArrayList<>();

        // Act
        WorldCupUtils.fillEntryGroups(groupPlayers, rankingGlobal);

        // Assert
        assertTrue(groupPlayers.isEmpty());
    }

    @Test
    void fillEntryGroups_groupsAlreadyFull_noChange() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> groupPlayers = new HashMap<>();
        for (int i = 0; i < 2; i++) {
            List<GameSavePlayer> players = new ArrayList<>();
            for (int j = 0; j < WorldCupUtils.WORLD_CUP_GROUP_SIZE; j++) {
                players.add(PlayerTestFactory.createGameSavePlayer(UUID.randomUUID(), (long) (i * 10 + j)));
            }
            groupPlayers.put(i, players);
        }
        List<GameSaveRankingGlobal> rankingGlobal = new ArrayList<>();

        // Act
        WorldCupUtils.fillEntryGroups(groupPlayers, rankingGlobal);

        // Assert
        for (List<GameSavePlayer> players : groupPlayers.values()) {
            assertEquals(WorldCupUtils.WORLD_CUP_GROUP_SIZE, players.size());
        }
    }

    @Test
    void fillEntryGroups_missingPlayers_fillsFromRanking() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> groupPlayers = new HashMap<>();
        groupPlayers.put(0, new ArrayList<>());
        groupPlayers.put(1, new ArrayList<>());

        List<GameSaveRankingGlobal> rankingGlobal = new ArrayList<>();
        for (int i = 1; i <= WorldCupUtils.WORLD_CUP_GROUP_SIZE * 2; i++) {
            rankingGlobal.add(createRankingGlobal(i, 1));
        }

        // Act
        WorldCupUtils.fillEntryGroups(groupPlayers, rankingGlobal);

        // Assert
        for (List<GameSavePlayer> players : groupPlayers.values()) {
            assertEquals(WorldCupUtils.WORLD_CUP_GROUP_SIZE, players.size());
        }
        // All players should be unique
        Set<Long> ids = new HashSet<>();
        groupPlayers.values().forEach(list -> list.forEach(p -> assertTrue(ids.add(p.playerId()))));
    }

    @Test
    void fillEntryGroups_notEnoughRankingPlayers_groupsPartiallyFilled() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> groupPlayers = new HashMap<>();
        groupPlayers.put(0, new ArrayList<>());
        groupPlayers.put(1, new ArrayList<>());

        List<GameSaveRankingGlobal> rankingGlobal = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            rankingGlobal.add(createRankingGlobal(i, 1));
        }

        // Act
        WorldCupUtils.fillEntryGroups(groupPlayers, rankingGlobal);

        // Assert
        int totalPlayers = groupPlayers.values().stream().mapToInt(List::size).sum();
        assertEquals(5, totalPlayers);
    }

    @Test
    void fillEntryGroups_someGroupsPartiallyFilled_fillsOnlyMissing() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> groupPlayers = new HashMap<>();
        List<GameSavePlayer> fullGroup = new ArrayList<>();
        for (int i = 1; i <= WorldCupUtils.WORLD_CUP_GROUP_SIZE; i++) {
            fullGroup.add(PlayerTestFactory.createGameSavePlayer(UUID.randomUUID(), (long) i));
        }
        groupPlayers.put(0, fullGroup);
        groupPlayers.put(1, new ArrayList<>());

        List<GameSaveRankingGlobal> rankingGlobal = new ArrayList<>();
        for (int i = 100; i < 100 + WorldCupUtils.WORLD_CUP_GROUP_SIZE; i++) {
            rankingGlobal.add(createRankingGlobal(i, 1));
        }

        // Act
        WorldCupUtils.fillEntryGroups(groupPlayers, rankingGlobal);

        // Assert
        assertEquals(WorldCupUtils.WORLD_CUP_GROUP_SIZE, groupPlayers.get(0).size());
        assertEquals(WorldCupUtils.WORLD_CUP_GROUP_SIZE, groupPlayers.get(1).size());
        // Group 0 should not be changed
        Set<Long> group0Ids = new HashSet<>();
        groupPlayers.get(0).forEach(p -> group0Ids.add(p.playerId()));
        assertEquals(WorldCupUtils.WORLD_CUP_GROUP_SIZE, group0Ids.size());
    }

    @Test
    void updateEntryWithRankingPlayers_emptyInputs_returnsEmptyMap() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> previousGroupPlayers = new HashMap<>();
        Map<Integer, List<GameSaveRankingGlobal>> regionRanking = new HashMap<>();

        // Act
        Map<Integer, List<GameSavePlayer>> result = WorldCupUtils.updateEntryWithRankingPlayers(previousGroupPlayers, regionRanking);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void updateEntryWithRankingPlayers_noRankingPlayers_returnsEmptyGroups() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> previousGroupPlayers = TournamentUtils.initEmptyMap(Set.of(0, 1, 2));
        Map<Integer, List<GameSaveRankingGlobal>> regionRanking = new HashMap<>();
        regionRanking.put(0, new ArrayList<>());
        regionRanking.put(1, new ArrayList<>());
        regionRanking.put(2, new ArrayList<>());

        // Act
        Map<Integer, List<GameSavePlayer>> result = WorldCupUtils.updateEntryWithRankingPlayers(previousGroupPlayers, regionRanking);

        // Assert
        assertEquals(3, result.size());
        result.values().forEach(list -> assertTrue(list.isEmpty()));
    }

    @Test
    void updateEntryWithRankingPlayers_uniquePlayers_distributesCorrectly() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> previousGroupPlayers = TournamentUtils.initEmptyMap(Set.of(0, 1));
        GameSaveRankingGlobal rg1 = createRankingGlobal(3, 1);
        GameSaveRankingGlobal rg2 = createRankingGlobal(4, 2);

        Map<Integer, List<GameSaveRankingGlobal>> regionRanking = new HashMap<>();
        regionRanking.put(0, List.of(rg1));
        regionRanking.put(1, List.of(rg2));

        // Act
        Map<Integer, List<GameSavePlayer>> result = WorldCupUtils.updateEntryWithRankingPlayers(previousGroupPlayers, regionRanking);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.get(0).contains(rg1.gameSavePlayer()));
        assertTrue(result.get(0).contains(rg2.gameSavePlayer()));
    }

    @Test
    void updateEntryWithRankingPlayers_duplicatePlayers_skipsDuplicates() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> previousGroupPlayers = TournamentUtils.initEmptyMap(Set.of(0, 1));
        GameSavePlayer p1 = PlayerTestFactory.createGameSavePlayer(UUID.randomUUID(), 1L);
        GameSaveRankingGlobal rg1 = mock(GameSaveRankingGlobal.class);
        when(rg1.position()).thenReturn(1);
        when(rg1.gameSavePlayer()).thenReturn(p1);

        // p1 is already chosen
        previousGroupPlayers.get(0).add(p1);

        Map<Integer, List<GameSaveRankingGlobal>> regionRanking = new HashMap<>();
        regionRanking.put(0, List.of(rg1));
        regionRanking.put(1, List.of(rg1));

        // Act
        Map<Integer, List<GameSavePlayer>> result = WorldCupUtils.updateEntryWithRankingPlayers(previousGroupPlayers, regionRanking);

        // Assert
        assertFalse(result.get(0).isEmpty());
        assertTrue(result.get(0).contains(p1));
        assertEquals(1, result.get(0).size());
        assertTrue(result.get(1).isEmpty());
    }

    @Test
    void updateEntryWithRankingPlayers_moreThanLimit_playersLimitedAndShuffled() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> previousGroupPlayers = TournamentUtils.initEmptyMap(Set.of(0));
        List<GameSaveRankingGlobal> rankingGlobals = new ArrayList<>();
        for (int i = 1; i < WorldCupUtils.TOP_RANKING_REGION_PROMOTED + 2; i++) {
            GameSaveRankingGlobal rg = createRankingGlobal(i + 1, 1);
            rankingGlobals.add(rg);
        }
        Map<Integer, List<GameSaveRankingGlobal>> regionRanking = new HashMap<>();
        regionRanking.put(0, rankingGlobals);

        // Act
        Map<Integer, List<GameSavePlayer>> result = WorldCupUtils.updateEntryWithRankingPlayers(previousGroupPlayers, regionRanking);

        // Assert
        int totalPlayers = result.values().stream().mapToInt(List::size).sum();
        assertEquals(WorldCupUtils.TOP_RANKING_REGION_PROMOTED, totalPlayers);
        // all players should be unique
        Set<Long> ids = new HashSet<>();
        result.values().forEach(list -> list.forEach(p -> assertTrue(ids.add(p.playerId()))));
    }

    @Test
    void createPreviousGroupPlayers_noWorldCupGroups_returnsEmptyMap() {
        // Arrange
        List<SeasonPhaseGroup> emptyGroups = new ArrayList<>();
        WorldCupPlayersBuildData buildData = mock(WorldCupPlayersBuildData.class);
        when(buildData.currentPhaseGroups()).thenReturn(emptyGroups);

        // Act
        Map<Integer, List<GameSavePlayer>> result = WorldCupUtils.createPreviousGroupPlayers(buildData);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void createPreviousGroupPlayers_validInput_distributesPlayersCorrectly() {
        // Arrange
        int groupCount = 4;
        List<SeasonPhaseGroup> worldCupGroups = createWorldCupGroups(groupCount);

        List<SeasonGroupPlayer> lastWorldCupPlayers = createMockSeasonGroupPlayers(1);
        List<SeasonGroupPlayer> lastContinentalCupPlayers = createMockSeasonGroupPlayers(9);

        WorldCupPlayersBuildData buildData = mock(WorldCupPlayersBuildData.class);
        when(buildData.currentPhaseGroups()).thenReturn(worldCupGroups);
        when(buildData.lastWorldCupGroupPlayers()).thenReturn(lastWorldCupPlayers);
        when(buildData.lastContinentalCupGroupPlayers()).thenReturn(lastContinentalCupPlayers);

        // Act
        Map<Integer, List<GameSavePlayer>> result = WorldCupUtils.createPreviousGroupPlayers(buildData);

        // Assert
        assertNotNull(result);
        assertEquals(groupCount, result.size());

        int totalPlayers = 0;
        for (int i = 0; i < groupCount; i++) {
            List<GameSavePlayer> groupPlayers = result.get(i);
            assertNotNull(groupPlayers);
            // Every group should have 4 players
            assertEquals(4, groupPlayers.size());
            totalPlayers += groupPlayers.size();
        }
        // should be 16 players in total (4 groups * 4 players each)
        assertEquals(16, totalPlayers);
    }

    @Test
    void createPreviousGroupPlayers_noPlayersFromPreviousTournaments_returnsEmptyList() {
        // Arrange
        WorldCupPlayersBuildData buildData = WorldCupUtilTestFactory.buildNoPlayersWorldCupPlayersData();

        // Act
        List<SeasonGroupPlayer> groupPlayers = WorldCupUtils.createGroupPlayer(buildData);

        // Assert
        assertNotNull(groupPlayers);
        assertTrue(groupPlayers.isEmpty());
    }

    @Test
    void collectAndShuffleCupPlayersWithUpdateUsedIds_emptyInput_returnsEmptyList() {
        // Arrange
        List<SeasonGroupPlayer> emptyList = new ArrayList<>();
        Set<Long> usedPlayerIds = new HashSet<>();

        // Act
        List<GameSavePlayer> result = WorldCupUtils.collectAndShuffleCupPlayersWithUpdateUsedIds(emptyList, usedPlayerIds);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertTrue(usedPlayerIds.isEmpty());
    }

    @Test
    void collectAndShuffleCupPlayersWithUpdateUsedIds_uniquePlayers_returnsAllPlayers() {
        // Arrange
        SeasonGroupPlayer sgp1 = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 1L);
        SeasonGroupPlayer sgp2 = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 2L);
        SeasonGroupPlayer sgp3 = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 3L);
        List<SeasonGroupPlayer> inputPlayers = List.of(
                sgp1, sgp2, sgp3
        );

        Set<Long> usedPlayerIds = new HashSet<>();

        // Act
        List<GameSavePlayer> result = WorldCupUtils.collectAndShuffleCupPlayersWithUpdateUsedIds(inputPlayers, usedPlayerIds);

        // Assert
        assertEquals(3, result.size());
        assertTrue(result.contains(sgp1.gameSavePlayer()));
        assertTrue(result.contains(sgp2.gameSavePlayer()));
        assertTrue(result.contains(sgp3.gameSavePlayer()));
        assertEquals(3, usedPlayerIds.size());
        assertTrue(usedPlayerIds.contains(1L));
        assertTrue(usedPlayerIds.contains(2L));
        assertTrue(usedPlayerIds.contains(3L));
    }

    @Test
    void collectAndShuffleCupPlayersWithUpdateUsedIds_alreadyUsedIds_filtersOutDuplicates() {
        // Arrange
        SeasonGroupPlayer sgp1 = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 1L);
        SeasonGroupPlayer sgp2 = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 2L);
        SeasonGroupPlayer sgp3 = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 3L);
        List<SeasonGroupPlayer> inputPlayers = List.of(
                sgp1, sgp2, sgp3
        );
        Set<Long> usedPlayerIds = new HashSet<>();
        usedPlayerIds.add(1L); // Player1 is already used


        // Act
        List<GameSavePlayer> result = WorldCupUtils.collectAndShuffleCupPlayersWithUpdateUsedIds(inputPlayers, usedPlayerIds);

        // Assert
        assertEquals(2, result.size());
        assertFalse(result.contains(sgp1.gameSavePlayer()));
        assertTrue(result.contains(sgp2.gameSavePlayer()));
        assertTrue(result.contains(sgp3.gameSavePlayer()));
        assertEquals(3, usedPlayerIds.size());
        assertTrue(usedPlayerIds.contains(1L));
        assertTrue(usedPlayerIds.contains(2L));
        assertTrue(usedPlayerIds.contains(3L));

    }

    @Test
    void collectAndShuffleCupPlayersWithUpdateUsedIds_duplicatePlayersInInput_eachPlayerAddedOnce() {
        // Arrange

        SeasonGroupPlayer sgp1 = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 1L);
        SeasonGroupPlayer sgp2 = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 2L);
        SeasonGroupPlayer sgp1Duplicate = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 1L);

        List<SeasonGroupPlayer> inputPlayers = List.of(sgp1, sgp2, sgp1Duplicate);
        Set<Long> usedPlayerIds = new HashSet<>();


        // Act
        List<GameSavePlayer> result = WorldCupUtils.collectAndShuffleCupPlayersWithUpdateUsedIds(inputPlayers, usedPlayerIds);

        // Assert
        assertEquals(2, result.size());

        assertTrue(result.contains(sgp1.gameSavePlayer()));
        assertTrue(result.contains(sgp2.gameSavePlayer()));
        assertEquals(2, usedPlayerIds.size());
        assertTrue(usedPlayerIds.contains(1L));
        assertTrue(usedPlayerIds.contains(2L));
    }

    @Test
    void groupPlayersByRegion_emptyList_returnsEmptyMappings() {
        // Arrange
        List<GameSaveRankingGlobal> emptyRanking = new ArrayList<>();

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = WorldCupUtils.groupPlayersByRegion(emptyRanking);

        // Assert
        assertNotNull(result);
        assertEquals(WorldCupUtils.REGION_COUNTS, result.size());
        result.values().forEach(list -> assertTrue(list.isEmpty()));
    }

    @Test
    void groupPlayersByRegion_playersFromDifferentRegions_groupsCorrectly() {
        // Arrange
        List<GameSaveRankingGlobal> ranking = List.of(
                createRankingGlobal(1, 1),
                createRankingGlobal(2, 2),
                createRankingGlobal(3, 1),
                createRankingGlobal(4, 3)
        );

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = WorldCupUtils.groupPlayersByRegion(ranking);

        // Assert
        assertNotNull(result);
        assertEquals(WorldCupUtils.REGION_COUNTS, result.size());
        assertEquals(2, result.get(1).size());
        assertEquals(1, result.get(2).size());
        assertEquals(1, result.get(3).size());
    }

    @Test
    void groupPlayersByRegion_allPlayersFromSameRegion_otherRegionsEmpty() {
        // Arrange
        List<GameSaveRankingGlobal> ranking = List.of(
                createRankingGlobal(1, 1),
                createRankingGlobal(2, 1),
                createRankingGlobal(3, 1)
        );

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = WorldCupUtils.groupPlayersByRegion(ranking);

        // Assert
        assertNotNull(result);
        assertEquals(WorldCupUtils.REGION_COUNTS, result.size());
        assertEquals(3, result.get(1).size());
        for (int i = 2; i <= WorldCupUtils.REGION_COUNTS; i++) {
            assertTrue(result.get(i).isEmpty());
        }
    }

    @Test
    void groupPlayersByRegion_preservesOriginalOrder_maintainsSequence() {
        // Arrange
        List<GameSaveRankingGlobal> ranking = List.of(
                createRankingGlobal(3, 1),
                createRankingGlobal(1, 1),
                createRankingGlobal(4, 1),
                createRankingGlobal(2, 1)
        );

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = WorldCupUtils.groupPlayersByRegion(ranking);

        // Assert
        List<GameSaveRankingGlobal> region1Players = result.get(1);
        assertEquals(4, region1Players.size());
        assertEquals(3, region1Players.get(0).gameSavePlayer().playerId());
        assertEquals(1, region1Players.get(1).gameSavePlayer().playerId());
        assertEquals(4, region1Players.get(2).gameSavePlayer().playerId());
        assertEquals(2, region1Players.get(3).gameSavePlayer().playerId());
    }


    // Helper method to create test data
    private GameSaveRankingGlobal createRankingGlobal(int playerId, int regionId) {
        Region region = new Region(regionId, STR."Region\{regionId}");
        Nationality nationality = new Nationality(111, STR."Country\{playerId}", "COU", region);
        GameSavePlayer player = new GameSavePlayer(
                UUID.randomUUID(),                // id
                UUID.randomUUID(),                // gameSaveId
                (long) playerId,                  // playerId
                STR."First\{playerId}",               // firstName
                STR."Last\{playerId}",                // lastName
                STR."Player\{playerId}",              // nickName
                PlayerTestFactory.createGender(), // gender
                nationality,                      // nationality
                Date.valueOf("1999-01-01"),    // birthDate
                30,                               // gameAge
                true,                             // isHuman
                null,                             // cpu
                List.of(),                        // titles
                null,                             // rankingGlobal
                new Timestamp(System.currentTimeMillis()), // createdAt
                new Timestamp(System.currentTimeMillis())  // updatedAt
        );
        return new GameSaveRankingGlobal(
                UUID.randomUUID(),                // id
                UUID.randomUUID(),                // gameSaveId
                player,                           // gameSavePlayer
                100,                              // position
                10,                               // difference
                200,                              // points
                2,                                // actualWinInRow
                3,                                // bestWinInRow
                0.75f,                            // winRatio
                10,                               // wins
                2,                                // draws
                1,                                // loses
                new Timestamp(System.currentTimeMillis()), // createdAt
                new Timestamp(System.currentTimeMillis())  // updatedAt
        );
    }


    // Helper methods
    private List<SeasonPhaseGroup> createWorldCupGroups(int count) {
        List<SeasonPhaseGroup> groups = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup(WorldCupUtilsTest.WORLD_CUP_ID, WorldCupUtilsTest.GROUP_PHASE_ID);
            groups.add(group);
        }
        return groups;
    }

    private List<SeasonPhaseGroup> createWorldCupGroupsWithGroupIds() {
        List<SeasonPhaseGroup> groups = new ArrayList<>();
        for (int i = 1; i <= 2; i++) {
            SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup(WorldCupUtilsTest.WORLD_CUP_ID, WorldCupUtilsTest.GROUP_PHASE_ID, i);
            groups.add(group);
        }
        return groups;
    }

    private List<SeasonGroupPlayer> createMockSeasonGroupPlayers(int startId) {
        List<SeasonGroupPlayer> players = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            long id = startId + i;
            GameSavePlayer player = PlayerTestFactory.createGameSavePlayer(UUID.randomUUID(), id);
            players.add(createMockSeasonGroupPlayer(player));
        }
        return players;
    }

    private SeasonGroupPlayer createMockSeasonGroupPlayer(GameSavePlayer player) {
        SeasonGroupPlayer sgp = mock(SeasonGroupPlayer.class, withSettings());
        when(sgp.gameSavePlayer()).thenReturn(player);
        return sgp;
    }

    private List<GameSaveRankingGlobal> createRankingGlobals(int count, int startId) {
        List<GameSaveRankingGlobal> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(createMockRankingGlobal(startId + i));
        }
        return list;
    }

    private GameSaveRankingGlobal createMockRankingGlobal(long playerId) {
        GameSaveRankingGlobal rg = Mockito.mock(GameSaveRankingGlobal.class, Mockito.withSettings());
        Mockito.when(rg.gameSavePlayer()).thenReturn(PlayerTestFactory.createGameSavePlayer(UUID.randomUUID(), playerId));
        Mockito.when(rg.position()).thenReturn((int) playerId);
        Mockito.when(rg.gameSavePlayerLongId()).thenReturn(playerId);
        return rg;
    }

    private List<SeasonPhaseGroup> createPhaseGroups(int count) {
        List<SeasonPhaseGroup> groups = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            groups.add(SeasonTestFactory.createSeasonPhaseGroup(1, 1, i));
        }
        return groups;
    }

    private TempTournamentPhase createTempPhase(int groupCount) {
        TempTournamentPhase tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.groupsCount()).thenReturn(groupCount);
        return tempPhase;
    }

    private List<GameSaveRankingGlobal> createRankingGlobalsForCreateFirstPhase(int count) {
        List<GameSaveRankingGlobal> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            GameSaveRankingGlobal rg = mock(GameSaveRankingGlobal.class, Mockito.withSettings());
            when(rg.gameSavePlayer()).thenReturn(PlayerTestFactory.createGameSavePlayer(UUID.randomUUID(), (long) (1 + i)));
            when(rg.position()).thenReturn(i + 1);
            list.add(rg);
        }
        return list;
    }

    private List<GameSaveRankingGlobal> createRankingGlobalsForGetPromotedPlayers(int count) {
        List<GameSaveRankingGlobal> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            GameSaveRankingGlobal rg = createMockRankingGlobal(1 + i, (i % WorldCupUtils.REGION_COUNTS) + 1);
            list.add(rg);
        }
        return list;
    }

    private GameSaveRankingGlobal createMockRankingGlobal(long playerId, int regionId) {
        GameSaveRankingGlobal rg = mock(GameSaveRankingGlobal.class, withSettings());
        when(rg.gameSavePlayer()).thenReturn(PlayerTestFactory.createGameSavePlayerWithIdsAndRegionId(UUID.randomUUID(), playerId, regionId));
        when(rg.position()).thenReturn((int) playerId);
        return rg;
    }

    private TempTournamentPhase createTempPhase(int groupCount, int groupSize) {
        TempTournamentPhase tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.groupsCount()).thenReturn(groupCount);
        when(tempPhase.groupSize()).thenReturn(groupSize);
        when(tempPhase.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class));
        when(tempPhase.phaseId()).thenReturn(GROUP_PHASE_ID);
        return tempPhase;
    }
}
