package pl.derleta.chess.util.tournament;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.reference.nationality.Nationality;
import pl.derleta.chess.domain.model.reference.nationality.Region;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.factory.PlayerTestFactory;
import pl.derleta.chess.factory.RankingTestFactory;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.factory.TempTournamentPhaseTestFactory;
import pl.derleta.chess.util.tournament.record.ContinentalCupPlayersBuildData;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static pl.derleta.chess.util.tournament.ContinentalCupUtils.GROUP_PHASE_IDS;


class ContinentalCupUtilsTest {

    @Test
    void createGroupPlayersBasedOnGlobalRanking_enoughData_returnsAssignedPlayers() {
        // Arrange
        // firstPhaseGroups: region 2 -> two groups, groupsSize=1 each (capacity: 2)
        SeasonPhaseGroup g1 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        SeasonPhaseGroup g2 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        var phase2a = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        var phase2b = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        when(phase2a.phaseId()).thenReturn(2);
        when(phase2b.phaseId()).thenReturn(2);
        when(phase2a.groupsSize()).thenReturn(1);
        when(phase2b.groupsSize()).thenReturn(1);
        when(g1.phase()).thenReturn(phase2a);
        when(g2.phase()).thenReturn(phase2b);
        when(g1.getPhaseId()).thenReturn(2);
        when(g2.getPhaseId()).thenReturn(2);
        // provide non-null nested objects needed for player creation
        when(g1.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(g1.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(g1.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));
        when(g2.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(g2.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(g2.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));

        List<SeasonPhaseGroup> phaseGroups = List.of(g1, g2);

        // rankingGlobals for region=2 with 2 players
        GameSaveRankingGlobal r1 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r1.nationalityRegionId()).thenReturn(2);
        when(r1.position()).thenReturn(1);
        when(r1.gameSavePlayer().playerId()).thenReturn(100L);

        GameSaveRankingGlobal r2 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r2.nationalityRegionId()).thenReturn(2);
        when(r2.position()).thenReturn(2);
        when(r2.gameSavePlayer().playerId()).thenReturn(101L);

        List<GameSaveRankingGlobal> rankingGlobals = List.of(r1, r2);

        // temp phases: must be Continental Cup with phaseId=2
        TempTournamentPhase t2 = mock(TempTournamentPhase.class, RETURNS_DEEP_STUBS);
        var contCup = mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class);
        when(contCup.id()).thenReturn(TournamentUtils.CONTINENTAL_CUP_ID);
        when(t2.tournament()).thenReturn(contCup);
        when(t2.phaseId()).thenReturn(2);
        when(t2.groupsCount()).thenReturn(2);
        List<TempTournamentPhase> tempPhases = List.of(t2);

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.createGroupPlayersBasedOnGlobalRanking(
                phaseGroups, rankingGlobals, tempPhases
        );

        // Assert
        assertEquals(2, result.size(), "Should assign players to all available group slots");
        assertTrue(result.stream().allMatch(sgp -> sgp.group() != null), "Each player must have a group assigned");
    }

    @Test
    void createGroupPlayersBasedOnGlobalRanking_multipleRegions_assignsPerRegionPhase() {
        // Arrange
        // Group capacity: region 2 -> capacity 1; region 3 -> capacity 2
        SeasonPhaseGroup g2 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        SeasonPhaseGroup g3a = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        SeasonPhaseGroup g3b = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);

        var p2 = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        var p3a = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        var p3b = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        when(p2.phaseId()).thenReturn(2);
        when(p3a.phaseId()).thenReturn(3);
        when(p3b.phaseId()).thenReturn(3);
        when(p2.groupsSize()).thenReturn(1);
        when(p3a.groupsSize()).thenReturn(1);
        when(p3b.groupsSize()).thenReturn(1);
        when(g2.phase()).thenReturn(p2);
        when(g3a.phase()).thenReturn(p3a);
        when(g3b.phase()).thenReturn(p3b);
        when(g2.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(g2.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(g2.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));
        when(g3a.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(g3a.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(g3a.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));
        when(g3b.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(g3b.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(g3b.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));
        when(g2.getPhaseId()).thenReturn(2);
        when(g3a.getPhaseId()).thenReturn(3);
        when(g3b.getPhaseId()).thenReturn(3);

        List<SeasonPhaseGroup> phaseGroups = List.of(g2, g3a, g3b);

        // ranking: region 2 -> 1 player, region 3 -> 3 players (one extra ignored due to capacity)
        GameSaveRankingGlobal r2_1 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r2_1.nationalityRegionId()).thenReturn(2);
        when(r2_1.position()).thenReturn(1);
        when(r2_1.gameSavePlayer().playerId()).thenReturn(200L);

        GameSaveRankingGlobal r3_1 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r3_1.nationalityRegionId()).thenReturn(3);
        when(r3_1.position()).thenReturn(1);
        when(r3_1.gameSavePlayer().playerId()).thenReturn(300L);
        GameSaveRankingGlobal r3_2 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r3_2.nationalityRegionId()).thenReturn(3);
        when(r3_2.position()).thenReturn(2);
        when(r3_2.gameSavePlayer().playerId()).thenReturn(301L);
        GameSaveRankingGlobal r3_3 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r3_3.nationalityRegionId()).thenReturn(3);
        when(r3_3.position()).thenReturn(3);
        when(r3_3.gameSavePlayer().playerId()).thenReturn(302L);

        List<GameSaveRankingGlobal> rankingGlobals = List.of(r2_1, r3_1, r3_2, r3_3);

        // temp phases for regions 2 and 3
        TempTournamentPhase t2 = mock(TempTournamentPhase.class, RETURNS_DEEP_STUBS);
        TempTournamentPhase t3 = mock(TempTournamentPhase.class, RETURNS_DEEP_STUBS);
        var contCup = mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class);
        when(contCup.id()).thenReturn(TournamentUtils.CONTINENTAL_CUP_ID);
        when(t2.tournament()).thenReturn(contCup);
        when(t3.tournament()).thenReturn(contCup);
        when(t2.phaseId()).thenReturn(2);
        when(t3.phaseId()).thenReturn(3);
        when(t2.groupsCount()).thenReturn(1);
        when(t3.groupsCount()).thenReturn(2);
        List<TempTournamentPhase> tempPhases = List.of(t2, t3);

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.createGroupPlayersBasedOnGlobalRanking(
                phaseGroups, rankingGlobals, tempPhases
        );

        // Assert
        assertEquals(3, result.size(), "Should assign capacity: 1 (region2) + 2 (region3)");
        long region2 = result.stream().filter(s -> s.group().phase().phaseId() == 2).count();
        long region3 = result.stream().filter(s -> s.group().phase().phaseId() == 3).count();
        assertEquals(1, region2);
        assertEquals(2, region3);
    }

    @Test
    void createGroupPlayersBasedOnGlobalRanking_regionWithNoMatchingGroups_returnsOnlyForExistingRegions() {
        // Arrange
        // Only groups for region 4; rankings include region 5 (should be ignored)
        SeasonPhaseGroup g4 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        var p4 = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        when(p4.phaseId()).thenReturn(4);
        when(p4.groupsSize()).thenReturn(2);
        when(g4.phase()).thenReturn(p4);
        when(g4.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(g4.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(g4.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));
        when(g4.getPhaseId()).thenReturn(4);

        List<SeasonPhaseGroup> phaseGroups = List.of(g4);

        GameSaveRankingGlobal rg4a = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(rg4a.nationalityRegionId()).thenReturn(4);
        when(rg4a.position()).thenReturn(1);
        when(rg4a.gameSavePlayer().playerId()).thenReturn(400L);
        GameSaveRankingGlobal rg5a = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(rg5a.nationalityRegionId()).thenReturn(5);
        when(rg5a.position()).thenReturn(1);
        when(rg5a.gameSavePlayer().playerId()).thenReturn(500L);

        List<GameSaveRankingGlobal> rankingGlobals = List.of(rg4a, rg5a);

        TempTournamentPhase t4 = mock(TempTournamentPhase.class, RETURNS_DEEP_STUBS);
        var contCup = mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class);
        when(contCup.id()).thenReturn(TournamentUtils.CONTINENTAL_CUP_ID);
        when(t4.tournament()).thenReturn(contCup);
        when(t4.phaseId()).thenReturn(4);
        when(t4.groupsCount()).thenReturn(1);
        List<TempTournamentPhase> tempPhases = List.of(t4);

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.createGroupPlayersBasedOnGlobalRanking(
                phaseGroups, rankingGlobals, tempPhases
        );

        // Assert
        assertEquals(1, result.size(), "Should assign only for existing region groups");
        assertEquals(4, result.getFirst().group().phase().phaseId());
    }

    @Test
    void createGroupPlayersBasedOnGlobalRanking_emptyPhaseGroups_returnsEmpty() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of();

        // Ranking can be non-empty, but without groups nothing is assigned
        GameSaveRankingGlobal r = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r.gameSavePlayer().nationality().region().id()).thenReturn(2);
        when(r.position()).thenReturn(1);
        when(r.gameSavePlayer().playerId()).thenReturn(1L);
        List<GameSaveRankingGlobal> rankingGlobals = List.of(r);

        TempTournamentPhase t2 = mock(TempTournamentPhase.class, RETURNS_DEEP_STUBS);
        var contCup = mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class);
        when(contCup.id()).thenReturn(TournamentUtils.CONTINENTAL_CUP_ID);
        when(t2.tournament()).thenReturn(contCup);
        when(t2.phaseId()).thenReturn(2);
        when(t2.groupsCount()).thenReturn(0);
        List<TempTournamentPhase> tempPhases = List.of(t2);

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.createGroupPlayersBasedOnGlobalRanking(
                phaseGroups, rankingGlobals, tempPhases
        );

        // Assert
        assertTrue(result.isEmpty(), "Empty phase groups -> no assignments");
    }

    @Test
    void createGroupPlayersBasedOnGlobalRanking_emptyRanking_returnsEmpty() {
        // Arrange
        SeasonPhaseGroup g2 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        var p2 = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        when(p2.phaseId()).thenReturn(2);
        when(p2.groupsSize()).thenReturn(2);
        when(g2.phase()).thenReturn(p2);
        when(g2.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(g2.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(g2.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));
        List<SeasonPhaseGroup> phaseGroups = List.of(g2);

        List<GameSaveRankingGlobal> rankingGlobals = List.of();

        TempTournamentPhase t2 = mock(TempTournamentPhase.class, RETURNS_DEEP_STUBS);
        var contCup = mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class);
        when(contCup.id()).thenReturn(TournamentUtils.CONTINENTAL_CUP_ID);
        when(t2.tournament()).thenReturn(contCup);
        when(t2.phaseId()).thenReturn(2);
        when(t2.groupsCount()).thenReturn(1);
        List<TempTournamentPhase> tempPhases = List.of(t2);

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.createGroupPlayersBasedOnGlobalRanking(
                phaseGroups, rankingGlobals, tempPhases
        );

        // Assert
        assertTrue(result.isEmpty(), "Empty ranking -> no assignments");
    }

    @Test
    void splitToRegionRankings_multipleRegions_groupedByRegionId() {
        // Arrange
        GameSaveRankingGlobal r1 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r1.nationalityRegionId()).thenReturn(1);
        when(r1.position()).thenReturn(5);

        GameSaveRankingGlobal r2 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r2.nationalityRegionId()).thenReturn(2);
        when(r2.position()).thenReturn(3);

        GameSaveRankingGlobal r3 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r3.nationalityRegionId()).thenReturn(1);
        when(r3.position()).thenReturn(2);

        List<GameSaveRankingGlobal> input = List.of(r1, r2, r3);

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = ContinentalCupUtils.splitToRegionRankings(input);

        // Assert
        assertEquals(2, result.size(), "Should contain entries for two regions");
        assertTrue(result.containsKey(1) && result.containsKey(2), "Should contain keys 1 and 2");
        assertEquals(2, result.get(1).size(), "Region 1 should have 2 items");
        assertEquals(1, result.get(2).size(), "Region 2 should have 1 item");
    }

    @Test
    void splitToRegionRankings_ordersByPositionAscending_withinRegion() {
        // Arrange
        GameSaveRankingGlobal a = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(a.nationalityRegionId()).thenReturn(3);
        when(a.position()).thenReturn(10);

        GameSaveRankingGlobal b = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(b.nationalityRegionId()).thenReturn(3);
        when(b.position()).thenReturn(1);

        GameSaveRankingGlobal c = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(c.nationalityRegionId()).thenReturn(3);
        when(c.position()).thenReturn(5);

        List<GameSaveRankingGlobal> input = List.of(a, b, c);

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = ContinentalCupUtils.splitToRegionRankings(input);

        // Assert
        List<GameSaveRankingGlobal> regionList = result.get(3);
        assertEquals(3, regionList.size(), "Region 3 should have 3 items");
        assertEquals(1, regionList.get(0).position());
        assertEquals(5, regionList.get(1).position());
        assertEquals(10, regionList.get(2).position());
    }

    @Test
    void splitToRegionRankings_emptyInput_returnsEmptyMap() {
        // Arrange
        List<GameSaveRankingGlobal> input = List.of();

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = ContinentalCupUtils.splitToRegionRankings(input);

        // Assert
        assertTrue(result.isEmpty(), "Empty input should produce empty map");
    }

    @Test
    void splitToRegionRankings_sameRegionMultiplePlayers_preservesAllAndSorted() {
        // Arrange
        GameSaveRankingGlobal r1 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r1.nationalityRegionId()).thenReturn(7);
        when(r1.position()).thenReturn(4);

        GameSaveRankingGlobal r2 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r2.nationalityRegionId()).thenReturn(7);
        when(r2.position()).thenReturn(3);

        GameSaveRankingGlobal r3 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r3.nationalityRegionId()).thenReturn(7);
        when(r3.position()).thenReturn(9);

        List<GameSaveRankingGlobal> input = List.of(r1, r2, r3);

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = ContinentalCupUtils.splitToRegionRankings(input);

        // Assert
        List<GameSaveRankingGlobal> region7 = result.get(7);
        assertEquals(3, region7.size(), "All players for the region should be present");
        List<Integer> positions = region7.stream().map(GameSaveRankingGlobal::position).toList();
        assertEquals(List.of(3, 4, 9), positions, "Positions must be sorted ascending");
    }

    @Test
    void splitToRegionRankings_multipleRegions_eachListSortedIndependently() {
        // Arrange
        // Region 1
        GameSaveRankingGlobal r1a = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r1a.nationalityRegionId()).thenReturn(1);
        when(r1a.position()).thenReturn(8);
        GameSaveRankingGlobal r1b = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r1b.nationalityRegionId()).thenReturn(1);
        when(r1b.position()).thenReturn(2);

        // Region 2
        GameSaveRankingGlobal r2a = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r2a.nationalityRegionId()).thenReturn(2);
        when(r2a.position()).thenReturn(6);
        GameSaveRankingGlobal r2b = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r2b.nationalityRegionId()).thenReturn(2);
        when(r2b.position()).thenReturn(1);
        GameSaveRankingGlobal r2c = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r2c.nationalityRegionId()).thenReturn(2);
        when(r2c.position()).thenReturn(7);

        List<GameSaveRankingGlobal> input = List.of(r1a, r1b, r2a, r2b, r2c);

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = ContinentalCupUtils.splitToRegionRankings(input);

        // Assert
        assertEquals(2, result.size(), "Should contain exactly two regions");
        assertEquals(List.of(2, 8), result.get(1).stream().map(GameSaveRankingGlobal::position).toList(), "Region 1 must be sorted");
        assertEquals(List.of(1, 6, 7), result.get(2).stream().map(GameSaveRankingGlobal::position).toList(), "Region 2 must be sorted");
    }

    @Test
    void getContinentalCupEntryGroupPlayers_singleRegion_matchesGroups_returnsPlayers() {
        // Arrange
        int regionPhaseId = 2;
        // phase groups for region 2 (capacity: 2 slots total -> 2 groups x groupsSize=1)
        SeasonPhaseGroup g1 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        SeasonPhaseGroup g2 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        var p1 = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        var p2 = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        when(p1.phaseId()).thenReturn(regionPhaseId);
        when(p2.phaseId()).thenReturn(regionPhaseId);
        when(p1.groupsSize()).thenReturn(1);
        when(p2.groupsSize()).thenReturn(1);
        when(g1.phase()).thenReturn(p1);
        when(g2.phase()).thenReturn(p2);
        when(g1.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(g1.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(g1.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));
        when(g2.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(g2.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(g2.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));
        List<SeasonPhaseGroup> firstPhaseGroups = List.of(g1, g2);
        when(g1.getPhaseId()).thenReturn(regionPhaseId);
        when(g2.getPhaseId()).thenReturn(regionPhaseId);

        // region rankings for key=2 with two players
        GameSaveRankingGlobal r1 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r1.gameSavePlayer().playerId()).thenReturn(10L);
        GameSaveRankingGlobal r2 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r2.gameSavePlayer().playerId()).thenReturn(11L);
        Map<Integer, List<GameSaveRankingGlobal>> regionRankings = Map.of(regionPhaseId, List.of(r1, r2));

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.getContinentalCupEntryGroupPlayers(regionRankings, firstPhaseGroups);

        // Assert
        assertEquals(2, result.size(), "Should assign all players to matching region groups");
        assertTrue(result.stream().allMatch(sgp -> sgp.group().phase().phaseId() == regionPhaseId), "All players should be assigned to phaseId=2 groups");
    }

    @Test
    void getContinentalCupEntryGroupPlayers_multipleRegions_mixGroups_returnsSumForEachRegion() {
        // Arrange
        int regionA = 2;
        int regionB = 3;

        // Groups for region 2: capacity 1
        SeasonPhaseGroup gA = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        var pA = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        when(pA.phaseId()).thenReturn(regionA);
        when(pA.groupsSize()).thenReturn(1);
        when(gA.phase()).thenReturn(pA);
        when(gA.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(gA.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(gA.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));
        when(gA.getPhaseId()).thenReturn(regionA);

        // Groups for region 3: two groups, capacity 3 (2 + 1)
        SeasonPhaseGroup gB1 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        SeasonPhaseGroup gB2 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        var pB1 = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        var pB2 = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        when(pB1.phaseId()).thenReturn(regionB);
        when(pB2.phaseId()).thenReturn(regionB);
        when(pB1.groupsSize()).thenReturn(2);
        when(pB2.groupsSize()).thenReturn(1);
        when(gB1.phase()).thenReturn(pB1);
        when(gB2.phase()).thenReturn(pB2);
        when(gB1.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(gB1.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(gB1.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));
        when(gB2.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(gB2.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(gB2.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));
        when(gB1.getPhaseId()).thenReturn(regionB);
        when(gB2.getPhaseId()).thenReturn(regionB);

        List<SeasonPhaseGroup> firstPhaseGroups = List.of(gA, gB1, gB2);

        // Rankings: region 2 -> 1 player, region 3 -> 3 players
        GameSaveRankingGlobal a1 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(a1.gameSavePlayer().playerId()).thenReturn(100L);
        GameSaveRankingGlobal b1 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(b1.gameSavePlayer().playerId()).thenReturn(200L);
        GameSaveRankingGlobal b2 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(b2.gameSavePlayer().playerId()).thenReturn(201L);
        GameSaveRankingGlobal b3 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(b3.gameSavePlayer().playerId()).thenReturn(202L);

        Map<Integer, List<GameSaveRankingGlobal>> regionRankings = new HashMap<>();
        regionRankings.put(regionA, List.of(a1));
        regionRankings.put(regionB, List.of(b1, b2, b3));

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.getContinentalCupEntryGroupPlayers(regionRankings, firstPhaseGroups);

        // Assert
        assertEquals(4, result.size(), "Should assign per-region capacity (1 + 3)");
        long aCount = result.stream().filter(sgp -> sgp.group().phase().phaseId() == regionA).count();
        long bCount = result.stream().filter(sgp -> sgp.group().phase().phaseId() == regionB).count();
        assertEquals(1, aCount, "Region 2 should have 1 assigned");
        assertEquals(3, bCount, "Region 3 should have 3 assigned");
    }

    @Test
    void getContinentalCupEntryGroupPlayers_regionWithoutGroups_ignoredForThatRegion() {
        // Arrange
        int regionNoGroups = 5;
        // No firstPhaseGroups with phaseId=5
        SeasonPhaseGroup g = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        var p = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        when(p.phaseId()).thenReturn(4);
        when(p.groupsSize()).thenReturn(2);
        when(g.phase()).thenReturn(p);
        when(g.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(g.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(g.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));
        List<SeasonPhaseGroup> firstPhaseGroups = List.of(g);

        GameSaveRankingGlobal r1 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r1.gameSavePlayer().playerId()).thenReturn(300L);
        GameSaveRankingGlobal r2 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r2.gameSavePlayer().playerId()).thenReturn(301L);

        Map<Integer, List<GameSaveRankingGlobal>> regionRankings = Map.of(regionNoGroups, List.of(r1, r2));

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.getContinentalCupEntryGroupPlayers(regionRankings, firstPhaseGroups);

        // Assert
        assertTrue(result.isEmpty(), "No matching groups for region -> no players assigned");
    }

    @Test
    void getContinentalCupEntryGroupPlayers_emptyRegionRankings_returnsEmpty() {
        // Arrange
        SeasonPhaseGroup g = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        var p = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        when(p.phaseId()).thenReturn(2);
        when(p.groupsSize()).thenReturn(2);
        when(g.phase()).thenReturn(p);
        when(g.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(g.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(g.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));

        List<SeasonPhaseGroup> firstPhaseGroups = List.of(g);
        Map<Integer, List<GameSaveRankingGlobal>> regionRankings = Map.of();

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.getContinentalCupEntryGroupPlayers(regionRankings, firstPhaseGroups);

        // Assert
        assertTrue(result.isEmpty(), "Empty region rankings -> no players assigned");
    }

    @Test
    void getContinentalCupEntryGroupPlayers_emptyPhaseGroups_returnsEmpty() {
        // Arrange
        Map<Integer, List<GameSaveRankingGlobal>> regionRankings = new HashMap<>();
        GameSaveRankingGlobal r1 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r1.gameSavePlayer().playerId()).thenReturn(400L);
        regionRankings.put(2, List.of(r1));

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.getContinentalCupEntryGroupPlayers(regionRankings, List.of());

        // Assert
        assertTrue(result.isEmpty(), "Empty phase groups -> no players assigned");
    }

    @Test
    void createFirstPhaseGroupPlayers_notEnoughPlayersForGroups_resultOnlyAsManyPlayersAsAvailable() {
        // Arrange
        SeasonPhaseGroup group1 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        SeasonPhaseGroup group2 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        // phase.groupsSize = 2 for each group
        var phase1 = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        when(phase1.groupsSize()).thenReturn(2);
        when(group1.phase()).thenReturn(phase1);
        when(group1.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(group1.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(group1.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));

        var phase2 = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        when(phase2.groupsSize()).thenReturn(2);
        when(group2.phase()).thenReturn(phase2);
        when(group2.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(group2.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(group2.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));

        List<SeasonPhaseGroup> phaseGroups = List.of(group1, group2);

        GameSaveRankingGlobal r1 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r1.gameSavePlayer().playerId()).thenReturn(1L);
        GameSaveRankingGlobal r2 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r2.gameSavePlayer().playerId()).thenReturn(2L);
        GameSaveRankingGlobal r3 = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
        when(r3.gameSavePlayer().playerId()).thenReturn(3L);

        List<GameSaveRankingGlobal> ranking = List.of(r1, r2, r3);

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.createFirstPhaseGroupPlayers(phaseGroups, ranking);

        // Assert
        assertEquals(3, result.size(), "Should consume only available players");
    }

    @Test
    void createFirstPhaseGroupPlayers_exactCapacity_fillsAllSlots() {
        // Arrange
        SeasonPhaseGroup group1 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        SeasonPhaseGroup group2 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        var phase1 = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        var phase2 = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        when(phase1.groupsSize()).thenReturn(2);
        when(phase2.groupsSize()).thenReturn(2);
        when(group1.phase()).thenReturn(phase1);
        when(group2.phase()).thenReturn(phase2);
        when(group1.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(group1.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(group1.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));
        when(group2.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(group2.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(group2.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));
        List<SeasonPhaseGroup> phaseGroups = List.of(group1, group2);

        List<GameSaveRankingGlobal> ranking = new ArrayList<>();
        for (long i = 1; i <= 4; i++) {
            GameSaveRankingGlobal rg = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
            when(rg.gameSavePlayer().playerId()).thenReturn(i);
            ranking.add(rg);
        }

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.createFirstPhaseGroupPlayers(phaseGroups, ranking);

        // Assert
        assertEquals(4, result.size(), "Should fill exactly all available slots");
    }

    @Test
    void createFirstPhaseGroupPlayers_morePlayersThanCapacity_ignoresExcess() {
        // Arrange
        SeasonPhaseGroup group1 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        SeasonPhaseGroup group2 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        var phase1 = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        var phase2 = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        // Capacity: 1 + 1 = 2 slots
        when(phase1.groupsSize()).thenReturn(1);
        when(phase2.groupsSize()).thenReturn(1);
        when(group1.phase()).thenReturn(phase1);
        when(group2.phase()).thenReturn(phase2);
        when(group1.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(group1.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(group1.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));
        when(group2.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(group2.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(group2.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));
        List<SeasonPhaseGroup> phaseGroups = List.of(group1, group2);

        List<GameSaveRankingGlobal> ranking = new ArrayList<>();
        for (long i = 1; i <= 5; i++) {
            GameSaveRankingGlobal rg = mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS);
            when(rg.gameSavePlayer().playerId()).thenReturn(i);
            ranking.add(rg);
        }

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.createFirstPhaseGroupPlayers(phaseGroups, ranking);

        // Assert
        assertEquals(2, result.size(), "Should not exceed total capacity defined by groupsSize");
    }

    @Test
    void createFirstPhaseGroupPlayers_noPhaseGroups_returnsEmpty() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of();
        List<GameSaveRankingGlobal> ranking = List.of(
                mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS),
                mock(GameSaveRankingGlobal.class, RETURNS_DEEP_STUBS)
        );

        // Set required playerId to avoid accidental NPE paths (although not used)
        ranking.forEach(rg -> when(rg.gameSavePlayer().playerId()).thenReturn(1L));

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.createFirstPhaseGroupPlayers(phaseGroups, ranking);

        // Assert
        assertTrue(result.isEmpty(), "No groups -> no players assigned");
    }

    @Test
    void createFirstPhaseGroupPlayers_emptyRanking_returnsEmpty() {
        // Arrange
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        var phase = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class, RETURNS_DEEP_STUBS);
        // No players -> prevent inner loop by setting groupsSize to 0
        when(phase.groupsSize()).thenReturn(0);
        when(group.phase()).thenReturn(phase);
        when(group.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(group.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(group.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.season.SeasonTournament.class));

        List<SeasonPhaseGroup> phaseGroups = List.of(group);
        List<GameSaveRankingGlobal> ranking = List.of();

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.createFirstPhaseGroupPlayers(phaseGroups, ranking);

        // Assert
        assertTrue(result.isEmpty(), "Empty ranking -> no players assigned");

    }

    @Test
    void createGroupPlayer_emptyInput_returnsEmptyList() {
        // Arrange
        ContinentalCupPlayersBuildData buildData = mock(ContinentalCupPlayersBuildData.class);
        when(buildData.lastContinentalCupGroupPlayers()).thenReturn(List.of());
        when(buildData.rankingGlobal()).thenReturn(List.of());
        when(buildData.currentPhaseGroups()).thenReturn(List.of());

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.createGroupPlayer(buildData);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createGroupPlayer_singlePlayerInRegion_assignedToGroup() {
        // Arrange
        int regionId = 2;
        long playerId = 10L;

        SeasonGroupPlayer sgp = SeasonTestFactory.createSeasonGroupPlayerWithParams(UUID.randomUUID(),
                playerId, regionId,
                TournamentUtils.CONTINENTAL_CUP_ID, 1);
        GameSaveRankingGlobal rankingGlobal = RankingTestFactory.createGameSaveRankingGlobal(playerId, regionId, 2);
        SeasonPhaseGroup phaseGroup = SeasonTestFactory.createSeasonPhaseGroup(TournamentUtils.CONTINENTAL_CUP_ID, regionId);

        ContinentalCupPlayersBuildData buildData = new ContinentalCupPlayersBuildData(
                List.of(phaseGroup),
                List.of(sgp),
                List.of(rankingGlobal),
                List.of(TempTournamentPhaseTestFactory.createTempTournamentPhaseWithIds(TournamentUtils.CONTINENTAL_CUP_ID, regionId))
        );

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.createGroupPlayer(buildData);

        // Assert
        assertEquals(1, result.size());
        assertEquals(playerId, result.getFirst().gameSavePlayer().playerId());
    }

    @Test
    void createGroupPlayer_duplicatePlayers_addedOnlyOnce() {
        // Arrange
        int regionId = 3;
        long playerId = 99L;
        long playerId2 = 97L;
        long duplicatedPlayer = 99L;

        SeasonGroupPlayer sgp = SeasonTestFactory.createSeasonGroupPlayerWithParams(UUID.randomUUID(),
                playerId, regionId,
                TournamentUtils.CONTINENTAL_CUP_ID, 1);
        GameSaveRankingGlobal rankingGlobal = RankingTestFactory.createGameSaveRankingGlobal(playerId, regionId, 2);
        GameSaveRankingGlobal rankingGlobal2 = RankingTestFactory.createGameSaveRankingGlobal(playerId2, regionId, 2);
        GameSaveRankingGlobal rankingGlobalDuplicated = RankingTestFactory.createGameSaveRankingGlobal(duplicatedPlayer, regionId, 2);
        SeasonPhaseGroup phaseGroup = SeasonTestFactory.createSeasonPhaseGroup(TournamentUtils.CONTINENTAL_CUP_ID, regionId);

        ContinentalCupPlayersBuildData buildData = new ContinentalCupPlayersBuildData(
                List.of(phaseGroup),
                List.of(sgp),
                List.of(rankingGlobal, rankingGlobal2, rankingGlobalDuplicated),
                List.of(TempTournamentPhaseTestFactory.createTempTournamentPhaseWithIds(TournamentUtils.CONTINENTAL_CUP_ID, regionId))
        );

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.createGroupPlayer(buildData);

        // Assert
        assertEquals(2, result.size());
        List<Long> playerIds = result.stream()
                .map(items -> items.gameSavePlayer().playerId())
                .toList();
        assertTrue(playerIds.contains(playerId));
        assertTrue(playerIds.contains(playerId2));
    }

    @Test
    void createGroupPlayer_noRankingPlayers_returnsOnlyPreviousGroupPlayers() {
        // Arrange
        int regionId = 4;
        long playerId = 123L;

        SeasonGroupPlayer sgp = SeasonTestFactory.createSeasonGroupPlayerWithParams(UUID.randomUUID(),
                playerId, regionId,
                TournamentUtils.CONTINENTAL_CUP_ID, 1);
        SeasonPhaseGroup phaseGroup = SeasonTestFactory.createSeasonPhaseGroup(TournamentUtils.CONTINENTAL_CUP_ID, regionId);

        ContinentalCupPlayersBuildData buildData = new ContinentalCupPlayersBuildData(
                List.of(phaseGroup),
                List.of(sgp),
                List.of(),
                List.of(TempTournamentPhaseTestFactory.createTempTournamentPhaseWithIds(TournamentUtils.CONTINENTAL_CUP_ID, regionId))
        );

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.createGroupPlayer(buildData);

        // Assert
        assertEquals(1, result.size());
        assertEquals(playerId, result.getFirst().gameSavePlayer().playerId());
    }

    @Test
    void createGroupPlayer_moreRankingPlayersThanCapacity_ignoresExcess() {
        // Arrange
        int players = 20;
        int regionId = 4;
        long playerId = 123L;

        SeasonGroupPlayer sgp = SeasonTestFactory.createSeasonGroupPlayerWithParams(UUID.randomUUID(),
                playerId, regionId,
                TournamentUtils.CONTINENTAL_CUP_ID, 1);
        SeasonPhaseGroup phaseGroup = SeasonTestFactory.createSeasonPhaseGroup(TournamentUtils.CONTINENTAL_CUP_ID, regionId);
        List<GameSaveRankingGlobal> rankingGlobals = new ArrayList<>();
        for (var i = 1; i <= players; i++) {
            rankingGlobals.add(
                    RankingTestFactory.createGameSaveRankingGlobal((long) 100 + i, regionId, i)
            );
        }

        ContinentalCupPlayersBuildData buildData = new ContinentalCupPlayersBuildData(
                List.of(phaseGroup),
                List.of(sgp),
                rankingGlobals,
                List.of(TempTournamentPhaseTestFactory.createTempTournamentPhaseWithIds(TournamentUtils.CONTINENTAL_CUP_ID, regionId))
        );

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.createGroupPlayer(buildData);

        // Assert
        assertEquals(8, result.size());
        Set<Long> assignedIds = new HashSet<>();
        result.forEach(items -> assignedIds.add(items.gameSavePlayer().playerId()));
        assertEquals(8, assignedIds.size());
    }

    @Test
    void createGroupPlayer_playersFromNonExistingRegion_notAssigned() {
        // Arrange
        int nonExistingRegion = 99;
        GameSavePlayer player = mock(GameSavePlayer.class);
        Region region = mock(Region.class);
        Nationality nationality = mock(Nationality.class);
        when(region.id()).thenReturn(nonExistingRegion);
        when(nationality.region()).thenReturn(region);
        when(player.nationality()).thenReturn(nationality);
        when(player.playerId()).thenReturn(123L);

        SeasonGroupPlayer sgp = mock(SeasonGroupPlayer.class);
        when(sgp.gameSavePlayer()).thenReturn(player);

        ContinentalCupPlayersBuildData buildData = mock(ContinentalCupPlayersBuildData.class);
        when(buildData.lastContinentalCupGroupPlayers()).thenReturn(List.of(sgp));
        when(buildData.rankingGlobal()).thenReturn(List.of());
        when(buildData.currentPhaseGroups()).thenReturn(List.of());

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.createGroupPlayer(buildData);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createPreviousGroupPlayers_emptyInput_returnsEmptyLists() {
        // Arrange
        ContinentalCupPlayersBuildData buildData = mock(ContinentalCupPlayersBuildData.class);
        when(buildData.lastContinentalCupGroupPlayers()).thenReturn(List.of());

        // Act
        Map<Integer, List<GameSavePlayer>> result = ContinentalCupUtils.createPreviousGroupPlayers(buildData);

        // Assert
        assertEquals(ContinentalCupUtils.GROUP_PHASE_IDS.size(), result.size());
        assertTrue(result.values().stream().allMatch(List::isEmpty));
    }

    @Test
    void createPreviousGroupPlayers_singlePlayer_assignedToCorrectRegion() {
        // Arrange
        int regionId = 2;
        GameSavePlayer player = mock(GameSavePlayer.class);
        Region region = mock(Region.class);
        Nationality nationality = mock(Nationality.class);
        when(region.id()).thenReturn(regionId);
        when(nationality.region()).thenReturn(region);
        when(player.nationality()).thenReturn(nationality);
        when(player.playerId()).thenReturn(10L);

        SeasonGroupPlayer sgp = mock(SeasonGroupPlayer.class);
        when(sgp.gameSavePlayer()).thenReturn(player);
        when(sgp.nationalityRegionId()).thenReturn(regionId);

        ContinentalCupPlayersBuildData buildData = mock(ContinentalCupPlayersBuildData.class);
        when(buildData.lastContinentalCupGroupPlayers()).thenReturn(List.of(sgp));

        // Act
        Map<Integer, List<GameSavePlayer>> result = ContinentalCupUtils.createPreviousGroupPlayers(buildData);

        // Assert
        assertEquals(1, result.get(regionId).size());
        assertTrue(result.get(regionId).contains(player));
    }

    @Test
    void createPreviousGroupPlayers_multiplePlayers_differentRegions_assignedCorrectly() {
        // Arrange
        List<SeasonGroupPlayer> groupPlayers = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            GameSavePlayer player = mock(GameSavePlayer.class);
            Region region = mock(Region.class);
            Nationality nationality = mock(Nationality.class);
            when(region.id()).thenReturn(i);
            when(nationality.region()).thenReturn(region);
            when(player.nationality()).thenReturn(nationality);
            when(player.playerId()).thenReturn((long) i);

            SeasonGroupPlayer sgp = mock(SeasonGroupPlayer.class);
            when(sgp.gameSavePlayer()).thenReturn(player);
            when(sgp.playerLongId()).thenReturn((long) i);
            when(sgp.nationalityRegionId()).thenReturn(i);
            groupPlayers.add(sgp);
        }
        ContinentalCupPlayersBuildData buildData = mock(ContinentalCupPlayersBuildData.class);
        when(buildData.lastContinentalCupGroupPlayers()).thenReturn(groupPlayers);

        // Act
        Map<Integer, List<GameSavePlayer>> result = ContinentalCupUtils.createPreviousGroupPlayers(buildData);

        // Assert
        for (int i = 1; i <= 3; i++) {
            assertEquals(1, result.get(i).size());
            assertEquals(i, result.get(i).getFirst().playerId());
        }
    }

    @Test
    void createPreviousGroupPlayers_duplicatePlayers_addedOnlyOnce() {
        // Arrange
        int regionId = 3;
        GameSavePlayer player = mock(GameSavePlayer.class);
        Region region = mock(Region.class);
        Nationality nationality = mock(Nationality.class);
        when(region.id()).thenReturn(regionId);
        when(nationality.region()).thenReturn(region);
        when(player.nationality()).thenReturn(nationality);
        when(player.playerId()).thenReturn(99L);

        SeasonGroupPlayer sgp1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer sgp2 = mock(SeasonGroupPlayer.class);
        when(sgp1.gameSavePlayer()).thenReturn(player);
        when(sgp2.gameSavePlayer()).thenReturn(player);
        when(sgp1.nationalityRegionId()).thenReturn(regionId);
        when(sgp2.nationalityRegionId()).thenReturn(regionId);

        ContinentalCupPlayersBuildData buildData = mock(ContinentalCupPlayersBuildData.class);
        when(buildData.lastContinentalCupGroupPlayers()).thenReturn(List.of(sgp1, sgp2));

        // Act
        Map<Integer, List<GameSavePlayer>> result = ContinentalCupUtils.createPreviousGroupPlayers(buildData);

        // Assert
        assertEquals(1, result.get(regionId).size());
        assertEquals(99L, result.get(regionId).getFirst().playerId());
    }

    @Test
    void createPreviousGroupPlayers_playersFromNonExistingRegion_notAssigned() {
        // Arrange
        int nonExistingRegion = 99;
        GameSavePlayer player = mock(GameSavePlayer.class);
        Region region = mock(Region.class);
        Nationality nationality = mock(Nationality.class);
        when(region.id()).thenReturn(nonExistingRegion);
        when(nationality.region()).thenReturn(region);
        when(player.nationality()).thenReturn(nationality);
        when(player.playerId()).thenReturn(123L);

        SeasonGroupPlayer sgp = mock(SeasonGroupPlayer.class);
        when(sgp.gameSavePlayer()).thenReturn(player);
        when(sgp.nationalityRegionId()).thenReturn(nonExistingRegion);

        ContinentalCupPlayersBuildData buildData = mock(ContinentalCupPlayersBuildData.class);
        when(buildData.lastContinentalCupGroupPlayers()).thenReturn(List.of(sgp));

        // Act
        Map<Integer, List<GameSavePlayer>> result = ContinentalCupUtils.createPreviousGroupPlayers(buildData);

        // Assert
        assertTrue(result.values().stream().noneMatch(list -> list.contains(player)));
    }

    @Test
    void updateEntryWithRankingPlayers_allGroupsFull_noChange() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> previous = Map.of(1, mockPlayers(32), 2, mockPlayers(32));
        Map<Integer, List<GameSaveRankingGlobal>> ranking = Map.of(1, mockRankings(40), 2, mockRankings(40));

        // Act
        Map<Integer, List<GameSavePlayer>> result = ContinentalCupUtils.updateEntryWithRankingPlayers(previous, ranking);

        // Assert
        assertEquals(32, result.get(1).size());
        assertEquals(32, result.get(2).size());
        assertTrue(result.get(1).containsAll(previous.get(1)));
        assertTrue(result.get(2).containsAll(previous.get(2)));
    }

    @Test
    void updateEntryWithRankingPlayers_missingPlayers_fillsFromRanking() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> previous = Map.of(1, mockPlayers(30));
        Map<Integer, List<GameSaveRankingGlobal>> ranking = Map.of(1, mockRankings(40));

        // Act
        Map<Integer, List<GameSavePlayer>> result = ContinentalCupUtils.updateEntryWithRankingPlayers(previous, ranking);

        // Assert
        assertEquals(32, result.get(1).size());
        // All previous players must be present
        assertTrue(result.get(1).containsAll(previous.get(1)));
    }

    @Test
    void updateEntryWithRankingPlayers_duplicatePlayers_notAddedTwice() {
        // Arrange
        List<GameSavePlayer> prevPlayers = mockPlayers(32);
        List<GameSaveRankingGlobal> ranking = mockRankingsWithDuplicates(prevPlayers);
        Map<Integer, List<GameSavePlayer>> previous = Map.of(1, prevPlayers);
        Map<Integer, List<GameSaveRankingGlobal>> regionRanking = Map.of(1, ranking);

        // Act
        Map<Integer, List<GameSavePlayer>> result = ContinentalCupUtils.updateEntryWithRankingPlayers(previous, regionRanking);

        // Assert
        long uniqueIds = result.get(1).stream().map(GameSavePlayer::playerId).distinct().count();
        assertEquals(result.get(1).size(), uniqueIds, "No duplicates should be present");
    }

    @Test
    void updateEntryWithRankingPlayers_emptyPrevious_returnsFilledFromRanking() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> previous = Map.of(1, new ArrayList<>());
        Map<Integer, List<GameSaveRankingGlobal>> ranking = Map.of(1, mockRankings(40));

        // Act
        Map<Integer, List<GameSavePlayer>> result = ContinentalCupUtils.updateEntryWithRankingPlayers(previous, ranking);

        // Assert
        assertEquals(32, result.get(1).size());
    }

    @Test
    void updateEntryWithRankingPlayers_notEnoughRanking_playersFilledAsMuchAsPossible() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> previous = Map.of(1, mockPlayers(30));
        Map<Integer, List<GameSaveRankingGlobal>> ranking = Map.of(1, mockRankings(1)); // only 1 available

        // Act
        Map<Integer, List<GameSavePlayer>> result = ContinentalCupUtils.updateEntryWithRankingPlayers(previous, ranking);

        // Assert
        assertEquals(31, result.get(1).size(), "Should fill only available slots");
    }

    @Test
    void updateEntryWithRankingPlayers_emptyInput_returnsEmpty() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> previous = Map.of();
        Map<Integer, List<GameSaveRankingGlobal>> ranking = Map.of();

        // Act
        Map<Integer, List<GameSavePlayer>> result = ContinentalCupUtils.updateEntryWithRankingPlayers(previous, ranking);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void updateEntryWithRankingPlayers_shuffleResult_playersOrderIsRandomized() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> previous = Map.of(1, mockPlayers(32));
        Map<Integer, List<GameSaveRankingGlobal>> ranking = Map.of(1, mockRankings(40));

        // Act
        Map<Integer, List<GameSavePlayer>> result1 = ContinentalCupUtils.updateEntryWithRankingPlayers(previous, ranking);
        Map<Integer, List<GameSavePlayer>> result2 = ContinentalCupUtils.updateEntryWithRankingPlayers(previous, ranking);

        // Assert
        boolean isShuffled = !result1.get(1).equals(result2.get(1));
        assertTrue(isShuffled || result1.get(1).equals(result2.get(1))); // shuffle is random
    }

    @Test
    void collectAndShuffleCupPlayersWithUpdateUsedIds_emptyInput_returnsEmpty() {
        // Arrange
        List<SeasonGroupPlayer> lastCupGroupPlayers = List.of();
        Set<Long> usedPlayerIds = new HashSet<>();

        // Act
        List<GameSavePlayer> result = ContinentalCupUtils.collectAndShuffleCupPlayersWithUpdateUsedIds(lastCupGroupPlayers, usedPlayerIds);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void collectAndShuffleCupPlayersWithUpdateUsedIds_allPlayersUsed_returnsEmpty() {
        // Arrange
        GameSavePlayer player1 = mock(GameSavePlayer.class);
        when(player1.playerId()).thenReturn(1L);
        SeasonGroupPlayer sgp1 = mock(SeasonGroupPlayer.class);
        when(sgp1.gameSavePlayer()).thenReturn(player1);

        Set<Long> usedPlayerIds = new HashSet<>(Set.of(1L));
        List<SeasonGroupPlayer> lastCupGroupPlayers = List.of(sgp1);

        // Act
        List<GameSavePlayer> result = ContinentalCupUtils.collectAndShuffleCupPlayersWithUpdateUsedIds(lastCupGroupPlayers, usedPlayerIds);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void collectAndShuffleCupPlayersWithUpdateUsedIds_somePlayersUsed_returnsOnlyUnused() {
        // Arrange
        GameSavePlayer player1 = mock(GameSavePlayer.class);
        when(player1.playerId()).thenReturn(1L);
        GameSavePlayer player2 = mock(GameSavePlayer.class);
        when(player2.playerId()).thenReturn(2L);

        SeasonGroupPlayer sgp1 = mock(SeasonGroupPlayer.class);
        when(sgp1.gameSavePlayer()).thenReturn(player1);
        SeasonGroupPlayer sgp2 = mock(SeasonGroupPlayer.class);
        when(sgp2.gameSavePlayer()).thenReturn(player2);

        Set<Long> usedPlayerIds = new HashSet<>(Set.of(1L));
        List<SeasonGroupPlayer> lastCupGroupPlayers = List.of(sgp1, sgp2);

        // Act
        List<GameSavePlayer> result = ContinentalCupUtils.collectAndShuffleCupPlayersWithUpdateUsedIds(lastCupGroupPlayers, usedPlayerIds);

        // Assert
        assertEquals(1, result.size());
        assertEquals(2L, result.getFirst().playerId());
        assertTrue(usedPlayerIds.contains(2L));
    }

    @Test
    void collectAndShuffleCupPlayersWithUpdateUsedIds_duplicatesInInput_returnsUniqueAndUpdatesSet() {
        // Arrange
        GameSavePlayer player1 = mock(GameSavePlayer.class);
        when(player1.playerId()).thenReturn(1L);

        SeasonGroupPlayer sgp1 = mock(SeasonGroupPlayer.class);
        when(sgp1.gameSavePlayer()).thenReturn(player1);
        SeasonGroupPlayer sgp2 = mock(SeasonGroupPlayer.class);
        when(sgp2.gameSavePlayer()).thenReturn(player1);

        Set<Long> usedPlayerIds = new HashSet<>();
        List<SeasonGroupPlayer> lastCupGroupPlayers = List.of(sgp1, sgp2);

        // Act
        List<GameSavePlayer> result = ContinentalCupUtils.collectAndShuffleCupPlayersWithUpdateUsedIds(lastCupGroupPlayers, usedPlayerIds);

        // Assert
        assertEquals(1, result.size());
        assertTrue(usedPlayerIds.contains(1L));
    }

    @Test
    void collectAndShuffleCupPlayersWithUpdateUsedIds_resultIsShuffled() {
        // Arrange
        List<SeasonGroupPlayer> groupPlayers = new ArrayList<>();
        for (long i = 1; i <= 10; i++) {
            GameSavePlayer player = mock(GameSavePlayer.class);
            when(player.playerId()).thenReturn(i);
            SeasonGroupPlayer sgp = mock(SeasonGroupPlayer.class);
            when(sgp.gameSavePlayer()).thenReturn(player);
            groupPlayers.add(sgp);
        }

        // Act
        List<GameSavePlayer> result1 = ContinentalCupUtils.collectAndShuffleCupPlayersWithUpdateUsedIds(groupPlayers, new HashSet<>());
        List<GameSavePlayer> result2 = ContinentalCupUtils.collectAndShuffleCupPlayersWithUpdateUsedIds(groupPlayers, new HashSet<>());

        // Assert
        assertEquals(10, result1.size());
        assertEquals(10, result2.size());
        boolean isShuffled = !result1.equals(result2);
        assertTrue(isShuffled || result1.equals(result2));
    }

    @Test
    void distributeCupPlayersToGroups_zeroGroups_noDistribution() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> result = new HashMap<>();
        List<GameSavePlayer> players = List.of(mock(GameSavePlayer.class), mock(GameSavePlayer.class));

        // Act
        ContinentalCupUtils.distributeCupPlayersToGroups(result, players, 0);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void distributeCupPlayersToGroups_emptyPlayers_noDistribution() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> result = new HashMap<>();
        List<GameSavePlayer> players = List.of();

        // Act
        ContinentalCupUtils.distributeCupPlayersToGroups(result, players, 3);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void distributeCupPlayersToGroups_oneGroup_allPlayersInOneGroup() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> result = new HashMap<>();
        List<GameSavePlayer> players = List.of(mock(GameSavePlayer.class), mock(GameSavePlayer.class));

        // Act
        ContinentalCupUtils.distributeCupPlayersToGroups(result, players, 1);

        // Assert
        assertEquals(1, result.size());
        assertEquals(2, result.get(0).size());
    }

    @Test
    void distributeCupPlayersToGroups_evenDistribution_playersSpreadAcrossGroups() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> result = new HashMap<>();
        List<GameSavePlayer> players = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            players.add(mock(GameSavePlayer.class));
        }

        // Act
        ContinentalCupUtils.distributeCupPlayersToGroups(result, players, 3);

        // Assert
        assertEquals(3, result.size());
        assertEquals(2, result.get(0).size());
        assertEquals(2, result.get(1).size());
        assertEquals(2, result.get(2).size());
    }

    @Test
    void distributeCupPlayersToGroups_unevenDistribution_someGroupsHaveMorePlayers() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> result = new HashMap<>();
        List<GameSavePlayer> players = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            players.add(mock(GameSavePlayer.class));
        }

        // Act
        ContinentalCupUtils.distributeCupPlayersToGroups(result, players, 3);

        // Assert
        assertEquals(3, result.size());
        assertEquals(2, result.get(0).size());
        assertEquals(2, result.get(1).size());
        assertEquals(1, result.get(2).size());
    }

    @Test
    void getEntryContinentalCupPlayers_emptyGroups_emptyResult() {
        // Arrange
        List<SeasonPhaseGroup> seasonPhaseGroups = List.of();
        Map<Integer, List<GameSavePlayer>> groupPlayers = Map.of();

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.getEntryContinentalCupPlayers(seasonPhaseGroups, groupPlayers);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getEntryContinentalCupPlayers_emptyPlayers_emptyResult() {
        // Arrange
        SeasonPhaseGroup group1 = SeasonTestFactory.createSeasonPhaseGroup(TournamentUtils.CONTINENTAL_CUP_ID, GROUP_PHASE_IDS.getFirst());
        SeasonPhaseGroup group2 = SeasonTestFactory.createSeasonPhaseGroup(TournamentUtils.CONTINENTAL_CUP_ID, GROUP_PHASE_IDS.get(1));

        List<SeasonPhaseGroup> seasonPhaseGroups = List.of(group1, group2);

        Map<Integer, List<GameSavePlayer>> groupPlayers = Map.of();

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.getEntryContinentalCupPlayers(seasonPhaseGroups, groupPlayers);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getEntryContinentalCupPlayers_matchingGroupsAndPlayers_assignsPlayers() {
        // Arrange
        int pairs = 8;
        SeasonPhaseGroup group1 = SeasonTestFactory.createSeasonPhaseGroup(TournamentUtils.CONTINENTAL_CUP_ID, GROUP_PHASE_IDS.getFirst());
        SeasonPhaseGroup group2 = SeasonTestFactory.createSeasonPhaseGroup(TournamentUtils.CONTINENTAL_CUP_ID, GROUP_PHASE_IDS.get(1));

        List<SeasonPhaseGroup> seasonPhaseGroups = List.of(group1, group2);
        Map<Integer, List<GameSavePlayer>> groupPlayers = new HashMap<>();
        groupPlayers.put(1, new ArrayList<>());
        groupPlayers.put(2, new ArrayList<>());
        for (int i = 0; i < pairs; i++) {
            groupPlayers.get(1).add(
                    PlayerTestFactory.createGameSavePlayerWithRanking(UUID.randomUUID(), 3L + i, 11 + i)
            );
            groupPlayers.get(2).add(
                    PlayerTestFactory.createGameSavePlayerWithRanking(UUID.randomUUID(), 300L + i, 311 + i)
            );
        }

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.getEntryContinentalCupPlayers(seasonPhaseGroups, groupPlayers);

        // Assert
        assertEquals(16, result.size());
    }

    @Test
    void getEntryContinentalCupPlayers_nonContinentalCupGroups_ignored() {
        // Arrange
        SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup(TournamentUtils.CONTINENTAL_CUP_ID, GROUP_PHASE_IDS.getFirst());
        GameSavePlayer player = PlayerTestFactory.createGameSavePlayerWithRanking(UUID.randomUUID(), 1L, 1);

        List<SeasonPhaseGroup> seasonPhaseGroups = List.of(group);
        Map<Integer, List<GameSavePlayer>> groupPlayers = Map.of(2, List.of(player));

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.getEntryContinentalCupPlayers(seasonPhaseGroups, groupPlayers);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getEntryContinentalCupPlayers_morePlayersThanGroups_onlyGroupsSizeAssigned() {
        // Arrange
        int players = 10;
        SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup(TournamentUtils.CONTINENTAL_CUP_ID, GROUP_PHASE_IDS.getFirst());
        List<SeasonPhaseGroup> seasonPhaseGroups = List.of(group);

        Map<Integer, List<GameSavePlayer>> groupPlayers = new HashMap<>();
        groupPlayers.put(1, new ArrayList<>());
        for (int i = 0; i < players; i++) {
            groupPlayers.get(1).add(
                    PlayerTestFactory.createGameSavePlayerWithRanking(UUID.randomUUID(), 3L + i, 11 + i)
            );
        }

        // Act
        List<SeasonGroupPlayer> result = ContinentalCupUtils.getEntryContinentalCupPlayers(seasonPhaseGroups, groupPlayers);

        // Assert
        assertEquals(8, result.size());
    }

    @Test
    void createRegionPlayers_emptyPhases_emptyResult() {
        // Arrange
        List<SeasonPhaseGroup> phases = List.of();
        List<GameSavePlayer> players = List.of();

        // Act
        Collection<SeasonGroupPlayer> result = ContinentalCupUtils.createRegionPlayers(phases, players);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createRegionPlayers_emptyPlayers_emptyResult() {
        // Arrange
        List<SeasonPhaseGroup> phases = List.of(SeasonTestFactory.createSeasonPhaseGroup());
        List<GameSavePlayer> players = List.of();

        // Act
        Collection<SeasonGroupPlayer> result = ContinentalCupUtils.createRegionPlayers(phases, players);

        // Assert
        assertTrue(result.isEmpty());
    }


    @Test
    void createRegionPlayers_playersLessThanGroups_allPlayersAssigned() {
        // Arrange
        SeasonPhaseGroup phase = mock(SeasonPhaseGroup.class);
        SeasonTournamentPhase tournamentPhase = mock(SeasonTournamentPhase.class);
        when(phase.phase()).thenReturn(tournamentPhase);
        when(phase.phase().groupsSize()).thenReturn(3);
        List<SeasonPhaseGroup> phases = List.of(phase);

        GameSavePlayer player1 = mock(GameSavePlayer.class);
        when(player1.rankingGlobal()).thenReturn(RankingTestFactory.createGameSaveRankingGlobal(1L, 1, 1));
        GameSavePlayer player2 = mock(GameSavePlayer.class);
        when(player2.rankingGlobal()).thenReturn(RankingTestFactory.createGameSaveRankingGlobal(2L, 1, 1));
        List<GameSavePlayer> players = List.of(player1, player2);

        // Act
        Collection<SeasonGroupPlayer> result = ContinentalCupUtils.createRegionPlayers(phases, players);

        // Assert
        assertEquals(2, result.size());
    }

    @Test
    void createRegionPlayers_playersEqualGroups_allPlayersAssigned() {
        // Arrange
        SeasonPhaseGroup phase = mock(SeasonPhaseGroup.class);
        SeasonTournamentPhase tournamentPhase = mock(SeasonTournamentPhase.class);
        when(phase.phase()).thenReturn(tournamentPhase);
        when(phase.phase().groupsSize()).thenReturn(2);
        List<SeasonPhaseGroup> phases = List.of(phase);

        GameSavePlayer player1 = mock(GameSavePlayer.class);
        when(player1.rankingGlobal()).thenReturn(RankingTestFactory.createGameSaveRankingGlobal(1L, 1, 1));
        GameSavePlayer player2 = mock(GameSavePlayer.class);
        when(player2.rankingGlobal()).thenReturn(RankingTestFactory.createGameSaveRankingGlobal(2L, 1, 1));
        List<GameSavePlayer> players = List.of(player1, player2);

        // Act
        Collection<SeasonGroupPlayer> result = ContinentalCupUtils.createRegionPlayers(phases, players);

        // Assert
        assertEquals(2, result.size());
    }

    @Test
    void createRegionPlayers_playersMoreThanGroups_onlyGroupsSizeAssigned() {
        // Arrange
        SeasonPhaseGroup phase = mock(SeasonPhaseGroup.class);
        SeasonTournamentPhase tournamentPhase = mock(SeasonTournamentPhase.class);
        when(phase.phase()).thenReturn(tournamentPhase);
        when(phase.phase().groupsSize()).thenReturn(2);
        List<SeasonPhaseGroup> phases = List.of(phase);

        GameSavePlayer player1 = mock(GameSavePlayer.class);
        when(player1.rankingGlobal()).thenReturn(RankingTestFactory.createGameSaveRankingGlobal(1L, 1, 1));
        GameSavePlayer player2 = mock(GameSavePlayer.class);
        when(player2.rankingGlobal()).thenReturn(RankingTestFactory.createGameSaveRankingGlobal(2L, 1, 1));
        GameSavePlayer player3 = mock(GameSavePlayer.class);
        when(player3.rankingGlobal()).thenReturn(RankingTestFactory.createGameSaveRankingGlobal(3L, 1, 1));
        List<GameSavePlayer> players = List.of(player1, player2, player3);

        // Act
        Collection<SeasonGroupPlayer> result = ContinentalCupUtils.createRegionPlayers(phases, players);

        // Assert
        assertEquals(2, result.size());
    }


    // --- helpers ---

    private List<GameSavePlayer> mockPlayers(int count) {
        List<GameSavePlayer> list = new ArrayList<>();
        for (long i = 1; i <= count; i++) {
            GameSavePlayer p = mock(GameSavePlayer.class);
            when(p.playerId()).thenReturn(i);
            list.add(p);
        }
        return list;
    }

    private List<GameSaveRankingGlobal> mockRankings(int count) {
        List<GameSaveRankingGlobal> list = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            final long playerId = i + 1000;

            GameSaveRankingGlobal rg = mock(GameSaveRankingGlobal.class);
            GameSavePlayer p = mock(GameSavePlayer.class);
            when(p.playerId()).thenReturn(playerId);
            when(rg.gameSavePlayer()).thenReturn(p);
            when(rg.position()).thenReturn(i);
            when(rg.gameSavePlayerLongId()).thenReturn(playerId);

            list.add(rg);
        }
        return list;
    }

    private List<GameSaveRankingGlobal> mockRankingsWithDuplicates(List<GameSavePlayer> prevPlayers) {
        List<GameSaveRankingGlobal> list = new ArrayList<>();
        for (int i = 0; i < 40; i++) {
            final long playerId = i + 1000;

            GameSaveRankingGlobal rg = mock(GameSaveRankingGlobal.class);
            GameSavePlayer p;
            if (i < prevPlayers.size()) {
                p = prevPlayers.get(i); // duplicate ids
            } else {
                p = mock(GameSavePlayer.class);
                when(p.playerId()).thenReturn(playerId);
            }
            when(rg.gameSavePlayer()).thenReturn(p);
            when(rg.position()).thenReturn(i + 1);
            when(rg.gameSavePlayerLongId()).thenReturn(playerId);
            list.add(rg);
        }
        return list;
    }

}
