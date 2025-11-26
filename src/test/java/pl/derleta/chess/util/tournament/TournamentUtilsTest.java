package pl.derleta.chess.util.tournament;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.domain.model.reference.nationality.Nationality;
import pl.derleta.chess.domain.model.reference.nationality.Region;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;
import pl.derleta.chess.domain.model.reference.tournament.TournamentGroup;
import pl.derleta.chess.domain.model.reference.tournament.TournamentType;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.domain.model.view.VNationalityCount;
import pl.derleta.chess.factory.PlayerTestFactory;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.factory.StatusTestFactory;
import pl.derleta.chess.factory.TempTournamentPhaseTestFactory;
import pl.derleta.chess.util.StatusUtils;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;


class TournamentUtilsTest {

    @Test
    void markTournamentsAsStartedForMonth_marksCorrectTournaments() {
        // Arrange
        SeasonTournament st1 = SeasonTestFactory.createLeagueNotStarted();
        List<SeasonTournament> tournaments = List.of(st1);

        // Act
        List<SeasonTournament> result = TournamentUtils.markTournamentsAsStartedForMonth(tournaments);

        // Assert
        Assertions.assertEquals(StatusUtils.IN_PROGRESS_STATUS, result.getFirst().status());
        assertNotNull(result.getFirst().status());
    }

    @Test
    void markTournamentsAsStartedForMonth_doesNothingForEmptyList() {
        // Act
        List<SeasonTournament> result = TournamentUtils.markTournamentsAsStartedForMonth(List.of());

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void markTournamentsAsStartedForMonth_doesNotMarkUnlistedTournament() {
        // Arrange
        SeasonTournament st = SeasonTestFactory.createDerby();

        // Act
        List<SeasonTournament> result = TournamentUtils.markTournamentsAsStartedForMonth(List.of(st));

        // Assert
        assertEquals(StatusTestFactory.createStatusNotStarted(), result.getFirst().status());
    }

    @Test
    void buildSeasonTournamentPhases_emptySeasonTournaments_returnsEmptyList() {
        // Arrange
        List<SeasonTournament> seasonTournaments = List.of();
        List<TempTournamentPhase> templatePhases = List.of(mockTempPhase());

        // Act
        List<SeasonTournamentPhase> result = TournamentUtils.buildSeasonTournamentPhases(seasonTournaments, templatePhases);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildSeasonTournamentPhases_emptyTemplatePhases_returnsEmptyList() {
        // Arrange
        List<SeasonTournament> tournaments = List.of(SeasonTestFactory.createLeagueNotStarted());
        List<TempTournamentPhase> templatePhases = List.of();

        // Act
        List<SeasonTournamentPhase> result = TournamentUtils.buildSeasonTournamentPhases(tournaments, templatePhases);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildSeasonTournamentPhases_matchingTournamentIds_returnsPhases() {
        // Arrange
        SeasonTournament tournament = SeasonTestFactory.createLeagueNotStarted();
        TempTournamentPhase tempPhase = TempTournamentPhaseTestFactory.createTempTournamentPhase();
        List<SeasonTournament> tournaments = List.of(tournament);
        List<TempTournamentPhase> templatePhases = List.of(tempPhase);

        // Act
        List<SeasonTournamentPhase> result = TournamentUtils.buildSeasonTournamentPhases(tournaments, templatePhases);

        // Assert
        assertEquals(1, result.size());
        assertEquals(tempPhase.name(), result.getFirst().name());
        assertEquals(tournament, result.getFirst().tournament());
    }

    @Test
    void buildSeasonTournamentPhases_noMatchingTournamentIds_returnsEmptyList() {
        // Arrange
        SeasonTournament tournament = SeasonTestFactory.createLeagueNotStarted();
        TempTournamentPhase tempPhase = TempTournamentPhaseTestFactory.createTempTournamentPhaseWithId999();
        List<SeasonTournament> tournaments = List.of(tournament);
        List<TempTournamentPhase> templatePhases = List.of(tempPhase);

        // Act
        List<SeasonTournamentPhase> result = TournamentUtils.buildSeasonTournamentPhases(tournaments, templatePhases);

        // Assert
        assertTrue(result.isEmpty());
    }


    @Test
    void groupLetter_returnsAFor1() {
        assertEquals("A", TournamentUtils.groupLetter(1));
    }

    @Test
    void groupLetter_returnsZFor26() {
        assertEquals("Z", TournamentUtils.groupLetter(26));
    }

    @Test
    void groupLetter_returnsAAFor27() {
        assertEquals("AA", TournamentUtils.groupLetter(27));
    }

    @Test
    void groupLetter_returnsABFor28() {
        assertEquals("AB", TournamentUtils.groupLetter(28));
    }

    @Test
    void groupLetter_returnsAZFor52() {
        assertEquals("AZ", TournamentUtils.groupLetter(52));
    }

    @Test
    void groupLetter_returnsBAFor53() {
        assertEquals("BA", TournamentUtils.groupLetter(53));
    }

    @Test
    void groupLetter_throwsExceptionForZeroOrNegative() {
        assertThrows(IllegalArgumentException.class, () -> TournamentUtils.groupLetter(0));
        assertThrows(IllegalArgumentException.class, () -> TournamentUtils.groupLetter(-1));
    }


    @Test
    void buildSeasonPhaseGroups_swissContinental_groupsNamedByRegion() {
        // Arrange: phase for SWISS_CONTINENTAL (id=6) with 3 groups
        SeasonTournamentPhase phase = createPhaseWithTournamentIdAndGroups(TournamentUtils.SWISS_CONTINENTAL_ID, 3);

        // Act
        List<SeasonPhaseGroup> result = TournamentUtils.buildSeasonPhaseGroups(List.of(phase), List.of());

        // Assert: groups 1..3 map to Africa, North America, South America
        assertEquals(3, result.size());
        assertEquals("Group Africa", result.get(0).name());
        assertEquals("Group North America", result.get(1).name());
        assertEquals("Group South America", result.get(2).name());
    }

    @Test
    void buildSeasonPhaseGroups_generic_emptyWhenGroupsCountNullOrZero() {
        // Arrange: use WORLD_CUP (generic path uses letters) but with invalid groupsCount
        SeasonTournamentPhase phaseNull = createPhaseWithTournamentIdAndGroups(TournamentUtils.WORLD_CUP_ID, null);
        SeasonTournamentPhase phaseZero = createPhaseWithTournamentIdAndGroups(TournamentUtils.WORLD_CUP_ID, 0);

        // Act
        List<SeasonPhaseGroup> resNull = TournamentUtils.buildSeasonPhaseGroups(List.of(phaseNull), List.of());
        List<SeasonPhaseGroup> resZero = TournamentUtils.buildSeasonPhaseGroups(List.of(phaseZero), List.of());

        // Assert
        assertTrue(resNull.isEmpty());
        assertTrue(resZero.isEmpty());
    }

    @Test
    void buildSeasonPhaseGroups_swissNational_groupingByNationalityAndRegion() {
        // Arrange: phase for DERBY (Swiss National logic)
        SeasonTournamentPhase phase = createPhaseWithTournamentIdAndGroups(TournamentUtils.DERBY_ID, 0);

        // Sufficient nationality: individual group
        VNationalityCount poland = new VNationalityCount(
                101,
                UUID.randomUUID(),
                new Nationality(101, "Poland", "POL", new Region(7, "Europe")),
                12L
        );

        // Insufficient nationalities in Asia (region id 5) total below threshold -> Insufficient group
        VNationalityCount asiaN1 = new VNationalityCount(201, UUID.randomUUID(), new Nationality(201, "Nepal", "NEP", new Region(5, "Asia")), 3L);
        VNationalityCount asiaN2 = new VNationalityCount(202, UUID.randomUUID(), new Nationality(202, "Laos", "LAO", new Region(5, "Asia")), 4L);

        // Insufficient nationalities in North America (region id 2) but sum >= threshold -> Active regional group
        VNationalityCount na1 = new VNationalityCount(301, UUID.randomUUID(), new Nationality(301, "Cuba", "CUB", new Region(2, "North America")), 6L);
        VNationalityCount na2 = new VNationalityCount(302, UUID.randomUUID(), new Nationality(302, "Haiti", "HAI", new Region(2, "North America")), 7L);

        List<VNationalityCount> counts = List.of(poland, asiaN1, asiaN2, na1, na2);

        // Act
        List<SeasonPhaseGroup> groups = TournamentUtils.buildSeasonPhaseGroups(List.of(phase), counts);

        // Assert
        // Expect 3 groups: one for Poland, one Insufficient Asia, one Group North America
        assertEquals(3, groups.size());
        assertTrue(groups.stream().anyMatch(g -> g.name().equals("Group Poland") && g.groupId() == 101 && g.status().equals(StatusUtils.NOT_STARTED)));
        assertTrue(groups.stream().anyMatch(g -> g.name().equals("Insufficient Asia") && g.groupId() == 5 * 1000 && g.status().equals(StatusUtils.INSUFFICIENT_PLAYERS)));
        assertTrue(groups.stream().anyMatch(g -> g.name().equals("Group North America") && g.groupId() == 2 * 1000 && g.status().equals(StatusUtils.NOT_STARTED)));
    }

    @Test
    void groupRegion_validAndOverflow() {
        assertEquals("Unknown", TournamentUtils.groupRegion(0));
        assertEquals("Africa", TournamentUtils.groupRegion(1));
        assertEquals("North America", TournamentUtils.groupRegion(2));
        // overflow
        assertEquals("Unknown", TournamentUtils.groupRegion(999));
    }

    @Test
    void filterByTournamentAndGroupPlayersByPhaseId_filtersAndGroupsCorrectly() {
        // Arrange
        var player1 = SeasonTestFactory.createSeasonGroupPlayerWithTournamentIntIdAndPhaseIntId(1, 100);
        var player2 = SeasonTestFactory.createSeasonGroupPlayerWithTournamentIntIdAndPhaseIntId(1, 101);
        var player3 = SeasonTestFactory.createSeasonGroupPlayerWithTournamentIntIdAndPhaseIntId(2, 100);
        List<SeasonGroupPlayer> players = List.of(player1, player2, player3);

        // Act
        Map<Integer, List<SeasonGroupPlayer>> result = TournamentUtils.filterByTournamentAndGroupPlayersByPhaseId(players, 1);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.containsKey(100));
        assertTrue(result.containsKey(101));
        assertFalse(result.containsKey(102));
        assertEquals(player1, result.get(100).getFirst());
        assertEquals(player2, result.get(101).getFirst());
    }

    @Test
    void filterByTournamentAndGroupPlayersByPhaseId_emptyList_returnsEmptyMap() {
        Map<Integer, List<SeasonGroupPlayer>> result = TournamentUtils.filterByTournamentAndGroupPlayersByPhaseId(List.of(), 1);
        assertTrue(result.isEmpty());
    }

    @Test
    void groupTemplatePhasesByPhaseId_groupsByPhaseIdCorrectly() {
        // Arrange
        var temp1 = TempTournamentPhaseTestFactory.createTempTournamentPhaseWithPhaseId(10);
        var temp2 = TempTournamentPhaseTestFactory.createTempTournamentPhaseWithPhaseId(20);
        List<TempTournamentPhase> phases = List.of(temp1, temp2);

        // Act
        Map<Integer, TempTournamentPhase> result = TournamentUtils.groupTemplatePhasesByPhaseId(phases);

        // Assert
        assertEquals(2, result.size());
        assertEquals(temp1, result.get(10));
        assertEquals(temp2, result.get(20));
    }

    @Test
    void groupTemplatePhasesByPhaseId_emptyList_returnsEmptyMap() {
        Map<Integer, TempTournamentPhase> result = TournamentUtils.groupTemplatePhasesByPhaseId(List.of());
        assertTrue(result.isEmpty());
    }

    @Test
    void groupPhaseGroupsById_groupsByPhaseIdCorrectly() {
        // Arrange
        var phaseGroup1 = SeasonTestFactory.createSeasonPhaseGroupWithPhaseIntId(5);
        var phaseGroup2 = SeasonTestFactory.createSeasonPhaseGroupWithPhaseIntId(6);
        var phaseGroup3 = SeasonTestFactory.createSeasonPhaseGroupWithPhaseIntId(5);
        List<SeasonPhaseGroup> groups = List.of(phaseGroup1, phaseGroup2, phaseGroup3);

        // Act
        Map<Integer, List<SeasonPhaseGroup>> result = TournamentUtils.groupPhaseGroupsById(groups);

        // Assert
        assertEquals(2, result.size());
        assertEquals(2, result.get(5).size());
        assertEquals(1, result.get(6).size());
        assertTrue(result.get(5).contains(phaseGroup1));
        assertTrue(result.get(5).contains(phaseGroup3));
        assertTrue(result.get(6).contains(phaseGroup2));
    }

    @Test
    void groupPhaseGroupsById_emptyList_returnsEmptyMap() {
        Map<Integer, List<SeasonPhaseGroup>> result = TournamentUtils.groupPhaseGroupsById(List.of());
        assertTrue(result.isEmpty());
    }

    @Test
    void initEmptyMap_sizeZero_returnsEmptyMap() {
        // Arrange
        int size = 0;

        // Act
        Map<Integer, List<GameSavePlayer>> result = TournamentUtils.initEmptyMap(size);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void initEmptyMap_sizeOne_returnsMapWithSingleEmptyList() {
        // Arrange
        int size = 1;

        // Act
        Map<Integer, List<GameSavePlayer>> result = TournamentUtils.initEmptyMap(size);

        // Assert
        assertEquals(1, result.size());
        assertTrue(result.containsKey(0));
        assertTrue(result.get(0).isEmpty());
    }

    @Test
    void initEmptyMap_sizeThree_returnsMapWithThreeEmptyLists() {
        // Arrange
        int size = 3;

        // Act
        Map<Integer, List<GameSavePlayer>> result = TournamentUtils.initEmptyMap(size);

        // Assert
        assertEquals(3, result.size());
        for (int i = 0; i < size; i++) {
            assertTrue(result.containsKey(i));
            assertTrue(result.get(i).isEmpty());
        }
    }

    @Test
    void initEmptyMap_negativeSize_returnsEmptyMap() {
        // Arrange
        int size = -2;

        // Act
        Map<Integer, List<GameSavePlayer>> result = TournamentUtils.initEmptyMap(size);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void initEmptyMap_emptySet_returnsEmptyMap() {
        // Arrange
        Set<Integer> keys = Set.of();

        // Act
        Map<Integer, List<GameSavePlayer>> result = TournamentUtils.initEmptyMap(keys);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void initEmptyMap_singleKey_returnsMapWithEmptyList() {
        // Arrange
        Set<Integer> keys = Set.of(1);

        // Act
        Map<Integer, List<GameSavePlayer>> result = TournamentUtils.initEmptyMap(keys);

        // Assert
        assertEquals(1, result.size());
        assertTrue(result.containsKey(1));
        assertTrue(result.get(1).isEmpty());
    }

    @Test
    void initEmptyMap_multipleKeys_returnsMapWithEmptyLists() {
        // Arrange
        Set<Integer> keys = Set.of(1, 2, 3);

        // Act
        Map<Integer, List<GameSavePlayer>> result = TournamentUtils.initEmptyMap(keys);

        // Assert
        assertEquals(3, result.size());
        for (Integer key : keys) {
            assertTrue(result.containsKey(key));
            assertTrue(result.get(key).isEmpty());
        }
    }

    @Test
    void initEmptyMap_duplicateKeys_returnsMapWithUniqueKeys() {
        // Arrange
        Set<Integer> keys = new HashSet<>(Arrays.asList(1, 1, 2));

        // Act
        Map<Integer, List<GameSavePlayer>> result = TournamentUtils.initEmptyMap(keys);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.containsKey(1));
        assertTrue(result.containsKey(2));
    }

    @Test
    void getUniquePlayerIds_emptyMap_returnsEmptySet() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> groupPlayers = new HashMap<>();

        // Act
        Set<Long> result = TournamentUtils.getUniquePlayerIds(groupPlayers);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getUniquePlayerIds_singleGroupSinglePlayer_returnsSingleId() {
        // Arrange
        GameSavePlayer player = PlayerTestFactory.createGameSavePlayer(UUID.randomUUID(), 1L);
        Map<Integer, List<GameSavePlayer>> groupPlayers = Map.of(1, List.of(player));

        // Act
        Set<Long> result = TournamentUtils.getUniquePlayerIds(groupPlayers);

        // Assert
        assertEquals(Set.of(1L), result);
    }

    @Test
    void getUniquePlayerIds_multipleGroupsWithDuplicates_returnsUniqueIds() {
        // Arrange
        GameSavePlayer player1 = PlayerTestFactory.createGameSavePlayer(UUID.randomUUID(), 1L);
        GameSavePlayer player2 = PlayerTestFactory.createGameSavePlayer(UUID.randomUUID(), 2L);
        GameSavePlayer player3 = PlayerTestFactory.createGameSavePlayer(UUID.randomUUID(), 1L); // duplicate
        Map<Integer, List<GameSavePlayer>> groupPlayers = Map.of(
                1, List.of(player1, player2),
                2, List.of(player3)
        );

        // Act
        Set<Long> result = TournamentUtils.getUniquePlayerIds(groupPlayers);

        // Assert
        assertEquals(Set.of(1L, 2L), result);
    }

    @Test
    void getUniquePlayerIds_groupWithEmptyList_returnsEmptySet() {
        // Arrange
        Map<Integer, List<GameSavePlayer>> groupPlayers = Map.of(1, List.of());

        // Act
        Set<Long> result = TournamentUtils.getUniquePlayerIds(groupPlayers);

        // Assert
        assertTrue(result.isEmpty());
    }

    // helper methods
    private TempTournamentPhase mockTempPhase() {
        return TempTournamentPhaseTestFactory.createTempTournamentPhase();
    }

    private SeasonTournamentPhase createPhaseWithTournamentIdAndGroups(int tournamentId, Integer groupsCount) {
        // Build minimal SeasonTournamentPhase tailored for tests
        SeasonTournament baseTournament = SeasonTestFactory.createSeasonTournament();
        // Replace the tournament with the desired id
        SeasonTournament tournament = getSeasonTournament(tournamentId, baseTournament);
        return new SeasonTournamentPhase(
                UUID.randomUUID(),
                "Phase",
                tournament.gameSave(),
                tournament.season(),
                tournament,
                1,
                StatusUtils.NOT_STARTED,
                groupsCount,
                8,
                new pl.derleta.chess.domain.model.reference.tournament.PhaseType(1, "Group Stages Phase", "..."),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z"))
        );
    }

    private static SeasonTournament getSeasonTournament(int tournamentId, SeasonTournament baseTournament) {
        Tournament t = new Tournament(
                tournamentId,
                "T",
                "D",
                new TournamentType(1, "Groups"),
                new TournamentGroup(1, "G"),
                1,
                2023
        );
        return new SeasonTournament(
                baseTournament.id(),
                baseTournament.name(),
                baseTournament.gameSave(),
                baseTournament.season(),
                t,
                baseTournament.status(),
                baseTournament.createdAt(),
                baseTournament.updatedAt()
        );
    }

    @Test
    void setInProgressSeasonTournaments_emptyList_returnsEmptyList() {
        // Arrange
        List<SeasonTournament> input = List.of();

        // Act
        List<SeasonTournament> result = TournamentUtils.setInProgressSeasonTournaments(input);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void setInProgressSeasonTournaments_allNotStarted_allUpdated() {
        // Arrange
        SeasonTournament t1 = createTournament(StatusUtils.NOT_STARTED);
        SeasonTournament t2 = createTournament(StatusUtils.NOT_STARTED);
        List<SeasonTournament> input = List.of(t1, t2);

        // Act
        List<SeasonTournament> result = TournamentUtils.setInProgressSeasonTournaments(input);

        // Assert
        assertEquals(2, result.size());
        for (int i = 0; i < input.size(); i++) {
            assertEquals(StatusUtils.IN_PROGRESS_STATUS, result.get(i).status());
            assertEquals(input.get(i).id(), result.get(i).id());
            assertNotEquals(input.get(i).updatedAt(), result.get(i).updatedAt());
        }
    }

    @Test
    void setInProgressSeasonTournaments_mixedStatuses_onlyNotStartedUpdated() {
        // Arrange
        SeasonTournament notStarted = createTournament(StatusUtils.NOT_STARTED);
        SeasonTournament inProgress = createTournament(StatusUtils.IN_PROGRESS_STATUS);
        SeasonTournament finished = createTournament(StatusTestFactory.createStatusCompleted());
        List<SeasonTournament> input = List.of(notStarted, inProgress, finished);

        // Act
        List<SeasonTournament> result = TournamentUtils.setInProgressSeasonTournaments(input);

        // Assert
        assertEquals(1, result.size());
        assertEquals(StatusUtils.IN_PROGRESS_STATUS, result.getFirst().status());
        assertEquals(notStarted.id(), result.getFirst().id());
    }

    @Test
    void setInProgressSeasonTournaments_noNotStarted_returnsEmptyList() {
        // Arrange
        SeasonTournament t1 = createTournament(StatusUtils.IN_PROGRESS_STATUS);
        SeasonTournament t2 = createTournament(StatusTestFactory.createStatusCompleted());
        List<SeasonTournament> input = List.of(t1, t2);

        // Act
        List<SeasonTournament> result = TournamentUtils.setInProgressSeasonTournaments(input);

        // Assert
        assertTrue(result.isEmpty());
    }

    // Helper
    private SeasonTournament createTournament(Status status) {
        return new SeasonTournament(
                UUID.randomUUID(),
                "Tournament",
                null,
                null,
                null,
                status,
                new Timestamp(System.currentTimeMillis() - 10000),
                new Timestamp(System.currentTimeMillis() - 1000)
        );
    }

    @Test
    void setInProgressSeasonTournamentPhases_singlePhase_statusAndUpdatedAtChanged() {
        // Arrange
        SeasonTournamentPhase phase = SeasonTestFactory.createSeasonTournamentPhaseNotStartedStatus();
        List<SeasonTournamentPhase> input = List.of(phase);

        // Act
        List<SeasonTournamentPhase> result = TournamentUtils.setInProgressSeasonTournamentPhases(input);

        // Assert
        assertEquals(1, result.size());
        SeasonTournamentPhase updated = result.getFirst();
        assertEquals(StatusUtils.IN_PROGRESS_STATUS, updated.status());
        assertNotEquals(phase.updatedAt(), updated.updatedAt());
        assertEquals(phase.id(), updated.id());
    }

    @Test
    void setInProgressSeasonTournamentPhases_emptyList_returnsEmptyList() {
        // Act
        List<SeasonTournamentPhase> result = TournamentUtils.setInProgressSeasonTournamentPhases(List.of());

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void setInProgressSeasonTournamentPhases_multiplePhases_allUpdated() {
        // Arrange
        SeasonTournamentPhase phase1 = SeasonTestFactory.createSeasonTournamentPhaseNotStartedStatus();
        SeasonTournamentPhase phase2 = SeasonTestFactory.createSeasonTournamentPhaseNotStartedStatus();
        List<SeasonTournamentPhase> input = List.of(phase1, phase2);

        // Act
        List<SeasonTournamentPhase> result = TournamentUtils.setInProgressSeasonTournamentPhases(input);

        // Assert
        assertEquals(2, result.size());
        for (int i = 0; i < input.size(); i++) {
            assertEquals(StatusUtils.IN_PROGRESS_STATUS, result.get(i).status());
            assertNotEquals(input.get(i).updatedAt(), result.get(i).updatedAt());
            assertEquals(input.get(i).id(), result.get(i).id());
        }
    }

    @Test
    void setInProgressSeasonTournamentPhases_originalListUnchanged() {
        // Arrange
        SeasonTournamentPhase phase = SeasonTestFactory.createSeasonTournamentPhase();
        Timestamp originalUpdatedAt = phase.updatedAt();
        List<SeasonTournamentPhase> input = List.of(phase);

        // Act
        TournamentUtils.setInProgressSeasonTournamentPhases(input);

        // Assert
        assertEquals(originalUpdatedAt, phase.updatedAt());
    }

    @Test
    void setInProgressSeasonPhaseGroups_emptyList_returnsEmptyList() {
        // Act
        List<SeasonPhaseGroup> result = TournamentUtils.setInProgressSeasonPhaseGroups(List.of());

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void setInProgressSeasonPhaseGroups_allNotStarted_allUpdated() {
        // Arrange
        SeasonPhaseGroup g1 = createGroup(StatusUtils.NOT_STARTED);
        SeasonPhaseGroup g2 = createGroup(StatusUtils.NOT_STARTED);
        List<SeasonPhaseGroup> input = List.of(g1, g2);

        // Act
        List<SeasonPhaseGroup> result = TournamentUtils.setInProgressSeasonPhaseGroups(input);

        // Assert
        assertEquals(2, result.size());
        for (int i = 0; i < input.size(); i++) {
            assertEquals(StatusUtils.IN_PROGRESS_STATUS, result.get(i).status());
            assertEquals(input.get(i).id(), result.get(i).id());
            assertNotEquals(input.get(i).updatedAt(), result.get(i).updatedAt());
        }
    }

    @Test
    void setInProgressSeasonPhaseGroups_mixedStatuses_onlyNotStartedUpdated() {
        // Arrange
        SeasonPhaseGroup notStarted = createGroup(StatusUtils.NOT_STARTED);
        SeasonPhaseGroup inProgress = createGroup(StatusUtils.IN_PROGRESS_STATUS);
        SeasonPhaseGroup finished = createGroup(StatusUtils.INSUFFICIENT_PLAYERS);
        List<SeasonPhaseGroup> input = List.of(notStarted, inProgress, finished);

        // Act
        List<SeasonPhaseGroup> result = TournamentUtils.setInProgressSeasonPhaseGroups(input);

        // Assert
        assertEquals(1, result.size());
        assertEquals(StatusUtils.IN_PROGRESS_STATUS, result.getFirst().status());
        assertEquals(notStarted.id(), result.getFirst().id());
    }

    @Test
    void setInProgressSeasonPhaseGroups_noNotStarted_returnsEmptyList() {
        // Arrange
        SeasonPhaseGroup g1 = createGroup(StatusUtils.IN_PROGRESS_STATUS);
        SeasonPhaseGroup g2 = createGroup(StatusUtils.INSUFFICIENT_PLAYERS);
        List<SeasonPhaseGroup> input = List.of(g1, g2);

        // Act
        List<SeasonPhaseGroup> result = TournamentUtils.setInProgressSeasonPhaseGroups(input);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void setInProgressSeasonPhaseGroups_originalListUnchanged() {
        // Arrange
        SeasonPhaseGroup group = createGroup(StatusUtils.NOT_STARTED);
        Timestamp originalUpdatedAt = group.updatedAt();
        List<SeasonPhaseGroup> input = List.of(group);

        // Act
        TournamentUtils.setInProgressSeasonPhaseGroups(input);

        // Assert
        assertEquals(originalUpdatedAt, group.updatedAt());
    }

    @Test
    void closeSeasonTournamentPhase_notStartedPhase_statusIsFinished() {
        // Arrange
        SeasonTournamentPhase phase = SeasonTestFactory.createSeasonTournamentPhaseNotStartedStatus();

        // Act
        SeasonTournamentPhase result = TournamentUtils.closeSeasonTournamentPhase(phase);

        // Assert
        assertEquals(StatusUtils.FINISHED, result.status());
        assertEquals(phase.id(), result.id());
        assertNotEquals(phase.updatedAt(), result.updatedAt());
    }

    @Test
    void closeSeasonTournamentPhase_alreadyFinished_statusRemainsFinished() {
        // Arrange
        SeasonTournamentPhase finishedPhase = SeasonTestFactory.createSeasonTournamentPhaseWithStatus(StatusUtils.FINISHED);

        // Act
        SeasonTournamentPhase result = TournamentUtils.closeSeasonTournamentPhase(finishedPhase);

        // Assert
        assertEquals(StatusUtils.FINISHED, result.status());
        assertEquals(finishedPhase.id(), result.id());
    }

    @Test
    void closeSeasonTournamentPhase_originalObjectUnchanged() {
        // Arrange
        SeasonTournamentPhase phase = SeasonTestFactory.createSeasonTournamentPhaseNotStartedStatus();
        Timestamp originalUpdatedAt = phase.updatedAt();

        // Act
        TournamentUtils.closeSeasonTournamentPhase(phase);

        // Assert
        assertEquals(originalUpdatedAt, phase.updatedAt());
        assertEquals(StatusUtils.NOT_STARTED, phase.status());
    }

    @Test
    void closePhaseGroups_emptyList_returnsEmptyList() {
        // Act
        List<SeasonPhaseGroup> result = TournamentUtils.closePhaseGroups(List.of());

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void closePhaseGroups_allInProgress_allClosed() {
        // Arrange
        SeasonPhaseGroup group1 = createGroup(StatusUtils.IN_PROGRESS_STATUS);
        SeasonPhaseGroup group2 = createGroup(StatusUtils.IN_PROGRESS_STATUS);
        List<SeasonPhaseGroup> input = List.of(group1, group2);

        // Act
        List<SeasonPhaseGroup> result = TournamentUtils.closePhaseGroups(input);

        // Assert
        assertEquals(2, result.size());
        for (int i = 0; i < input.size(); i++) {
            assertEquals(StatusUtils.FINISHED, result.get(i).status());
            assertEquals(input.get(i).id(), result.get(i).id());
            assertNotEquals(input.get(i).updatedAt(), result.get(i).updatedAt());
        }
    }

    @Test
    void closePhaseGroups_mixedStatuses_onlyInProgressClosed() {
        // Arrange
        SeasonPhaseGroup inProgress = createGroup(StatusUtils.IN_PROGRESS_STATUS);
        SeasonPhaseGroup notStarted = createGroup(StatusUtils.NOT_STARTED);
        SeasonPhaseGroup finished = createGroup(StatusUtils.FINISHED);
        List<SeasonPhaseGroup> input = List.of(inProgress, notStarted, finished);

        // Act
        List<SeasonPhaseGroup> result = TournamentUtils.closePhaseGroups(input);

        // Assert
        assertEquals(1, result.size());
        assertEquals(StatusUtils.FINISHED, result.getFirst().status());
        assertEquals(inProgress.id(), result.getFirst().id());
    }

    @Test
    void closePhaseGroups_noInProgressGroups_returnsEmptyList() {
        // Arrange
        SeasonPhaseGroup notStarted = createGroup(StatusUtils.NOT_STARTED);
        SeasonPhaseGroup finished = createGroup(StatusUtils.FINISHED);
        List<SeasonPhaseGroup> input = List.of(notStarted, finished);

        // Act
        List<SeasonPhaseGroup> result = TournamentUtils.closePhaseGroups(input);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void closePhaseGroups_originalListUnchanged() {
        // Arrange
        SeasonPhaseGroup group = createGroup(StatusUtils.IN_PROGRESS_STATUS);
        Timestamp originalUpdatedAt = group.updatedAt();
        List<SeasonPhaseGroup> input = List.of(group);

        // Act
        TournamentUtils.closePhaseGroups(input);

        // Assert
        assertEquals(originalUpdatedAt, group.updatedAt());
        assertEquals(StatusUtils.IN_PROGRESS_STATUS, group.status());
    }

    @Test
    void buildSeasonPhaseGroups_worldCup_phaseId1_usesDefaultPrefix() {
        // Arrange: WORLD_CUP with phaseId 1 so getGroupNamePrefix should return GROUP_NAME_PREFIX_DEFAULT
        SeasonTournamentPhase phase = createPhaseWithTournamentIdAndGroups(TournamentUtils.WORLD_CUP_ID, 2);
        // phaseId in helper is set to 1, which is what we need here

        // Act
        List<SeasonPhaseGroup> groups = TournamentUtils.buildSeasonPhaseGroups(List.of(phase), List.of());

        // Assert: generic builder uses letters, so expect "Group A", "Group B"
        assertEquals(2, groups.size());
        assertEquals("Group A", groups.get(0).name());
        assertEquals("Group B", groups.get(1).name());
    }

    @Test
    void buildSeasonPhaseGroups_worldCup_phaseIdGreaterThan1_usesKnockoutPrefix() {
        // Arrange: WORLD_CUP with phaseId > 1 so getGroupNamePrefix should return GROUP_NAME_PREFIX_KNOCKOUT
        SeasonTournamentPhase phaseBase = createPhaseWithTournamentIdAndGroups(TournamentUtils.WORLD_CUP_ID, 2);

        // Recreate phase with the same data but phaseId 2
        SeasonTournamentPhase phase = new SeasonTournamentPhase(
                phaseBase.id(),
                phaseBase.name(),
                phaseBase.gameSave(),
                phaseBase.season(),
                phaseBase.tournament(),
                2, // phaseId > 1 triggers a knockout prefix
                phaseBase.status(),
                phaseBase.groupsCount(),
                phaseBase.groupsSize(),
                phaseBase.type(),
                phaseBase.createdAt(),
                phaseBase.updatedAt()
        );

        // Act
        List<SeasonPhaseGroup> groups = TournamentUtils.buildSeasonPhaseGroups(List.of(phase), List.of());

        // Assert: knockout prefix is also "Group", but we still exercise the `yield GROUP_NAME_PREFIX_KNOCKOUT;` branch.
        // To make sure we really used the generic builder, validate letters and count.
        assertEquals(2, groups.size());
        assertEquals("Group A", groups.get(0).name());
        assertEquals("Group B", groups.get(1).name());
    }

    // Helper
    private SeasonPhaseGroup createGroup(Status status) {
        return new SeasonPhaseGroup(
                UUID.randomUUID(),
                "Group",
                SeasonTestFactory.createSeasonTournamentPhase(),
                1,
                status,
                new Timestamp(System.currentTimeMillis() - 10000),
                new Timestamp(System.currentTimeMillis() - 1000)
        );
    }


}
