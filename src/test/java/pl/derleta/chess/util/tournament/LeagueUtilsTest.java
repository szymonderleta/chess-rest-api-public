package pl.derleta.chess.util.tournament;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.domain.model.reference.tournament.PhaseType;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.factory.*;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;


@SuppressWarnings("preview")
class LeagueUtilsTest {

    // ---------- Helpers ----------

    private SeasonPhaseGroup createPhaseGroup(int tournamentId, int phaseId, int groupId) {
        GameSave gs = GameSaveTestFactory.createGameSave();
        Status status = StatusTestFactory.createStatusCompleted();
        SeasonTournament st = new SeasonTournament(
                UUID.randomUUID(),
                "Test Tournament",
                gs,
                pl.derleta.chess.factory.SeasonTestFactory.createGameSaveSeason(2023, gs),
                TournamentTestFactory.createTournament(tournamentId),
                status,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
        SeasonTournamentPhase phase = new SeasonTournamentPhase(
                UUID.randomUUID(),
                "Phase",
                gs,
                pl.derleta.chess.factory.SeasonTestFactory.createGameSaveSeason(2023, gs),
                st,
                phaseId,
                status,
                2,
                4,
                new PhaseType(1, "Group", "Group Phase"),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
        return new SeasonPhaseGroup(
                UUID.randomUUID(),
                STR."Group \{groupId}",
                phase,
                groupId,
                status,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    private SeasonGroupPlayer createGroupPlayerFor(int tournamentId, int phaseId, int groupId, int position) {
        SeasonPhaseGroup group = createPhaseGroup(tournamentId, phaseId, groupId);
        GameSavePlayer gp = PlayerTestFactory.createGameSavePlayerCpu();
        return new SeasonGroupPlayer(
                UUID.randomUUID(),
                group.gameSave(),
                group.season(),
                group.tournament(),
                group.phase(),
                group,
                gp,
                gp.playerId(),
                position,
                0, 0, 0, 0, 0,
                TournamentUtils.DEFAULT_GROUP_PAIR,
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );
    }

    private TempTournamentPhase createTemp(int tournamentId, int phaseId, int groups, int groupSize, int promoPos, int degradationPos) {
        return new TempTournamentPhase(
                phaseId,
                TournamentTestFactory.createTournament(tournamentId),
                phaseId,
                STR."Phase\{phaseId}",
                "desc",
                groups,
                groupSize,
                new PhaseType(1, "Group", "Group Phase"),
                promoPos,
                degradationPos,
                1.0,
                1,
                false
        );
    }

    @Test
    void sortPlayersByPromotionStatus_basicDistribution_shouldSortCorrectly() {
        // Arrange
        int tournamentId = TournamentUtils.LEAGUE_ID;
        TempTournamentPhase t1 = createTemp(tournamentId, 1, 2, 4, 2, 5);
        List<SeasonGroupPlayer> p1 = IntStream.rangeClosed(1, 6)
                .mapToObj(pos -> createGroupPlayerFor(tournamentId, 1, 1, pos))
                .collect(Collectors.toList());

        TempTournamentPhase t2 = createTemp(tournamentId, 2, 2, 4, 1, 4);
        List<SeasonGroupPlayer> p2 = IntStream.rangeClosed(1, 5)
                .mapToObj(pos -> createGroupPlayerFor(tournamentId, 2, 1, pos))
                .toList();

        Map<Integer, List<SeasonGroupPlayer>> previous = new HashMap<>();
        previous.put(1, p1);
        previous.put(2, p2);

        Map<Integer, TempTournamentPhase> temps = new HashMap<>();
        temps.put(1, t1);
        temps.put(2, t2);

        // Act
        var data = invokeSort(previous, temps);

        // Assert
        assertEquals(2, data.promotionPlayers().get(0).size());
        assertEquals(2, data.noChangePlayers().get(1).size());
        assertEquals(2, data.degradationPlayers().get(2).size());
        assertEquals(1, data.promotionPlayers().get(1).size());
        assertEquals(2, data.noChangePlayers().get(2).size());
        assertEquals(2, data.degradationPlayers().get(3).size());
    }

    @Test
    void sortPlayersByPromotionStatus_missingTemplate_shouldSkipPhase() {
        // Arrange
        int tournamentId = TournamentUtils.LEAGUE_ID;
        List<SeasonGroupPlayer> p1 = IntStream.rangeClosed(1, 3)
                .mapToObj(pos -> createGroupPlayerFor(tournamentId, 10, 1, pos))
                .toList();
        Map<Integer, List<SeasonGroupPlayer>> previous = Map.of(10, p1);
        Map<Integer, TempTournamentPhase> temps = Map.of();

        // Act
        var data = invokeSort(previous, temps);

        // Assert
        assertTrue(data.promotionPlayers().isEmpty());
        assertTrue(data.noChangePlayers().isEmpty());
        assertTrue(data.degradationPlayers().isEmpty());
    }

    private LeagueUtils.PromotionPlayerData invokeSort(Map<Integer, List<SeasonGroupPlayer>> previous,
                                                       Map<Integer, TempTournamentPhase> temps) {
        return pl.derleta.chess.util.tournament.LeagueUtils.sortPlayersByPromotionStatus(previous, temps);
    }

    @Test
    void getPlayersForGroup_shouldCombineAndMapToPhaseGroup() {
        // Arrange  
        SeasonPhaseGroup target = createPhaseGroup(TournamentUtils.LEAGUE_ID, 5, 2);
        List<SeasonGroupPlayer> noChange = List.of(createGroupPlayerFor(1, 4, 2, 3));
        List<SeasonGroupPlayer> promoted = List.of(createGroupPlayerFor(1, 4, 1, 1));
        List<SeasonGroupPlayer> degraded = List.of(createGroupPlayerFor(1, 6, 3, 7));

        // Act
        List<SeasonGroupPlayer> result = LeagueUtils.getPlayersForGroup(target, noChange, promoted, degraded);

        // Assert
        assertEquals(3, result.size());
        result.forEach(p -> assertEquals(target, p.group()));
    }

    @Test
    void getLeagueDivisionGroupPlayers_singleGroup_shouldUseSubgroupIndex() {
        // Arrange
        SeasonPhaseGroup g = createPhaseGroup(1, 1, 1);
        List<SeasonGroupPlayer> promoted = IntStream.range(0, 3)
                .mapToObj(i -> createGroupPlayerFor(1, 0, 0, i + 1)).toList();
        List<SeasonGroupPlayer> noChange = IntStream.range(0, 2)
                .mapToObj(i -> createGroupPlayerFor(1, 1, 1, i + 1)).toList();
        List<SeasonGroupPlayer> degraded = IntStream.range(0, 1)
                .mapToObj(i -> createGroupPlayerFor(1, 2, 2, i + 1)).toList();

        // Act
        var res = LeagueUtils.getLeagueDivisionGroupPlayers(List.of(g), promoted, noChange, degraded);

        // Assert
        assertEquals(6, res.size());
        res.forEach(p -> assertEquals(g, p.group()));
    }

    @Test
    void getLeagueDivisionGroupPlayers_multipleGroups_shouldDistributeAndRespectNoChange() {
        // Arrange
        SeasonPhaseGroup g1 = createPhaseGroup(1, 1, 10);
        SeasonPhaseGroup g2 = createPhaseGroup(1, 1, 20);
        List<SeasonPhaseGroup> phaseGroups = List.of(g1, g2);

        List<SeasonGroupPlayer> noChange = new ArrayList<>();
        noChange.add(createGroupPlayerFor(1, 1, 10, 3));
        noChange.add(createGroupPlayerFor(1, 1, 20, 4));

        List<SeasonGroupPlayer> promoted = IntStream.range(0, 4)
                .mapToObj(i -> createGroupPlayerFor(1, 0, 0, i + 1)).toList();
        List<SeasonGroupPlayer> degraded = IntStream.range(0, 2)
                .mapToObj(i -> createGroupPlayerFor(1, 2, 0, i + 1)).toList();

        // Act
        var res = LeagueUtils.getLeagueDivisionGroupPlayers(phaseGroups, promoted, noChange, degraded);

        // Assert
        assertEquals(noChange.size() + promoted.size() + degraded.size(), res.size());
        assertTrue(res.stream().allMatch(p -> p.group().equals(g1) || p.group().equals(g2)));
        Map<Integer, Long> countsByGroupId = res.stream().collect(Collectors.groupingBy(p -> p.group().groupId(), Collectors.counting()));
        assertTrue(countsByGroupId.containsKey(10));
        assertTrue(countsByGroupId.containsKey(20));
        long g1CountFromNoChange = res.stream().filter(p -> p.group().equals(g1)).count();
        long g2CountFromNoChange = res.stream().filter(p -> p.group().equals(g2)).count();
        assertTrue(g1CountFromNoChange >= 1);
        assertTrue(g2CountFromNoChange >= 1);
    }

    @Test
    void generateLeagueDivisionGroupPlayers_shouldMapByPhaseIdKeys() {
        // Arrange
        List<SeasonPhaseGroup> p1Groups = List.of(createPhaseGroup(1, 1, 1));
        List<SeasonPhaseGroup> p2Groups = List.of(createPhaseGroup(1, 2, 1));
        Map<Integer, List<SeasonPhaseGroup>> phasesGrouped = new TreeMap<>();
        phasesGrouped.put(1, p1Groups);
        phasesGrouped.put(2, p2Groups);

        Map<Integer, List<SeasonGroupPlayer>> promos = new HashMap<>();
        Map<Integer, List<SeasonGroupPlayer>> noChange = new HashMap<>();
        Map<Integer, List<SeasonGroupPlayer>> degrades = new HashMap<>();
        promos.put(1, List.of(createGroupPlayerFor(1, 0, 0, 1)));
        noChange.put(1, List.of(createGroupPlayerFor(1, 1, 1, 3)));
        degrades.put(1, List.of(createGroupPlayerFor(1, 2, 0, 7)));

        var data = new LeagueUtils.PromotionPlayerData(promos, noChange, degrades);

        // Act
        var res = LeagueUtils.generateLeagueDivisionGroupPlayers(phasesGrouped, data);

        // Assert
        assertEquals(3, res.size());
        assertTrue(res.stream().allMatch(p -> p.group().equals(p1Groups.getFirst()) || p.group().equals(p2Groups.getFirst())));
    }

    @Test
    void buildLeagueGroupPlayers_shouldIntegrateSortingAndGrouping() {
        // Arrange
        int tId = TournamentUtils.LEAGUE_ID;
        SeasonPhaseGroup cur21 = createPhaseGroup(tId, 2, 1);
        SeasonPhaseGroup cur22 = createPhaseGroup(tId, 2, 2);
        List<SeasonPhaseGroup> phaseGroups = List.of(cur21, cur22);

        List<SeasonGroupPlayer> prev = new ArrayList<>();
        prev.add(createGroupPlayerFor(tId, 1, 1, 1));
        prev.add(createGroupPlayerFor(tId, 1, 1, 2));
        prev.add(createGroupPlayerFor(tId, 1, 1, 3));
        prev.add(createGroupPlayerFor(tId, 1, 2, 4));
        prev.add(createGroupPlayerFor(tId, 1, 2, 5));
        prev.add(createGroupPlayerFor(tId, 1, 2, 6));

        TempTournamentPhase temp1 = createTemp(tId, 1, 2, 3, 0, 4);
        TempTournamentPhase temp2 = createTemp(tId, 2, 2, 3, 1, 0);
        List<TempTournamentPhase> temps = List.of(temp1, temp2);

        // Act
        var res = LeagueUtils.buildLeagueGroupPlayers(phaseGroups, prev, temps);

        // Assert
        assertEquals(3, res.size());
        assertTrue(res.stream().allMatch(p -> p.phase().phaseId() == 2));
        Map<Integer, Long> countsByGroupId = res.stream().collect(Collectors.groupingBy(p -> p.group().groupId(), Collectors.counting()));
        assertEquals(3, countsByGroupId.values().stream().mapToLong(Long::longValue).sum());
        assertTrue(countsByGroupId.containsKey(1));
        assertTrue(countsByGroupId.containsKey(2));
    }

    @Test
    void buildLeagueGroupPlayersBasedOnGlobalRanking_shouldDistributeAndThrowOnInsufficient() {
        // Arrange
        int tId = TournamentUtils.LEAGUE_ID;
        TempTournamentPhase temp1 = createTemp(tId, 1, 2, 3, 0, 0);
        TempTournamentPhase temp2 = createTemp(tId, 2, 1, 2, 0, 0);
        TempTournamentPhase tempX = createTemp(999, 99, 5, 5, 0, 0);
        List<TempTournamentPhase> temps = List.of(temp2, tempX, temp1);

        List<SeasonPhaseGroup> phaseGroups = new ArrayList<>();
        phaseGroups.add(createPhaseGroup(tId, 1, 1));
        phaseGroups.add(createPhaseGroup(tId, 1, 2));
        phaseGroups.add(createPhaseGroup(tId, 2, 1));

        List<GameSaveRankingGlobal> ranking = IntStream.rangeClosed(1, 8)
                .mapToObj(_ -> RankingTestFactory.createGameSaveRankingGlobal())
                .collect(Collectors.toList());

        List<GameSaveRankingGlobal> shortRanking = IntStream.rangeClosed(1, 5)
                .mapToObj(_ -> RankingTestFactory.createGameSaveRankingGlobal())
                .collect(Collectors.toList());

        // Act & Assert
        var res = LeagueUtils.buildLeagueGroupPlayersBasedOnGlobalRanking(phaseGroups, ranking, temps);
        assertEquals(8, res.size());
        assertTrue(res.stream().allMatch(p -> p.phase().phaseId() == 1 || p.phase().phaseId() == 2));

        assertThrows(IllegalArgumentException.class, () ->
                LeagueUtils.buildLeagueGroupPlayersBasedOnGlobalRanking(phaseGroups, shortRanking, temps)
        );
    }

    @Test
    void processDivisionGroups_shouldThrowOnTooFewPlayers_andGetGroupPlayerForPhaseShouldSplit() {
        // Arrange
        int tId = TournamentUtils.LEAGUE_ID;
        TempTournamentPhase temp = createTemp(tId, 7, 3, 2, 0, 0);
        List<GameSaveRankingGlobal> ranking = IntStream.rangeClosed(1, 6)
                .mapToObj(_ -> RankingTestFactory.createGameSaveRankingGlobal())
                .toList();
        Map<Integer, List<SeasonPhaseGroup>> phaseGroupsByPhaseId = new HashMap<>();
        List<SeasonPhaseGroup> groups = List.of(createPhaseGroup(tId, 7, 1), createPhaseGroup(tId, 7, 2), createPhaseGroup(tId, 7, 3));
        phaseGroupsByPhaseId.put(7, groups);

        // Act & Assert
        var res = LeagueUtils.processDivisionGroups(temp, ranking, 0, phaseGroupsByPhaseId);
        assertEquals(6, res.size());
        assertTrue(res.stream().allMatch(p -> p.group().equals(groups.getFirst()) || p.group().equals(groups.get(1)) || p.group().equals(groups.get(2))));

        assertThrows(IllegalArgumentException.class, () ->
                LeagueUtils.processDivisionGroups(temp, ranking, 2, phaseGroupsByPhaseId)
        );

        var res2 = LeagueUtils.getGroupPlayerForPhase(groups, new ArrayList<>(ranking), temp);
        assertEquals(6, res2.size());
    }

}
