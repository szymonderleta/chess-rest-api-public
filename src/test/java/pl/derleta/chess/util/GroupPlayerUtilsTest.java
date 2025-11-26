package pl.derleta.chess.util;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import pl.derleta.chess.domain.model.dbenum.game.GameResult;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.*;
import pl.derleta.chess.domain.model.reference.nationality.Nationality;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.factory.GameTestFactory;
import pl.derleta.chess.factory.RankingTestFactory;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.step.base.domain.model.MonthSeasonGroupPlayerModel;
import pl.derleta.chess.step.base.domain.model.PreviousSeasonGroupPlayerModel;
import pl.derleta.chess.util.tournament.*;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.Month;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.*;


class GroupPlayerUtilsTest {

    private List<SeasonGroupPlayer> createPlayers(int count) {
        List<SeasonGroupPlayer> players = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            players.add(SeasonTestFactory.createSeasonGroupPlayer());
        }
        return players;
    }

    private SeasonGroupPlayer createInitialPlayer(Long playerId, UUID gameSavePlayerId) {
        return createInitialPlayer(playerId, gameSavePlayerId, 0, 0, 0, 0);
    }

    private SeasonGroupPlayer createInitialPlayer(Long playerId, UUID gameSavePlayerId, int points, int wins, int loses, int matches) {
        GameSavePlayer gsp = mock(GameSavePlayer.class, RETURNS_DEEP_STUBS);
        when(gsp.id()).thenReturn(gameSavePlayerId);
        when(gsp.playerId()).thenReturn(playerId);

        return new SeasonGroupPlayer(
                UUID.randomUUID(),
                mock(GameSave.class),
                mock(GameSaveSeason.class),
                mock(SeasonTournament.class),
                mock(SeasonTournamentPhase.class),
                mock(SeasonPhaseGroup.class),
                gsp,
                playerId,
                0, // Initial position
                points, wins, 0, loses, matches,
                null,
                java.sql.Timestamp.from(Instant.now()),
                java.sql.Timestamp.from(Instant.now())
        );
    }

    private Game mockGame(GameSavePlayer white, GameSavePlayer black, GameResult whiteResult, GameResult blackResult) {
        Game game = mock(Game.class, RETURNS_DEEP_STUBS);
        when(game.whitePlayer()).thenReturn(white);
        when(game.blackPlayer()).thenReturn(black);
        when(game.whitePlayerScore().result()).thenReturn(whiteResult);
        when(game.blackPlayerScore().result()).thenReturn(blackResult);
        return game;
    }

    @Test
    void updateGroupPlayers_withMultipleGames_updatesStatsAndPositionsCorrectly() {
        // Arrange
        SeasonGroupPlayer player1 = createInitialPlayer(1L, UUID.randomUUID());
        SeasonGroupPlayer player2 = createInitialPlayer(2L, UUID.randomUUID());
        SeasonGroupPlayer player3 = createInitialPlayer(3L, UUID.randomUUID());
        SeasonGroupPlayer player4 = createInitialPlayer(4L, UUID.randomUUID());
        List<SeasonGroupPlayer> initialPlayers = List.of(player1, player2, player3, player4);

        // Create games:
        // Game 1: Player 1 (Win) vs. Player 2 (Loss)
        // Game 2: Player 3 (Draw) vs. Player 4 (Draw)
        // Game 3: Player 1 (Win) vs. Player 3 (Loss)
        Game game1 = mockGame(
                player1.gameSavePlayer(),
                player2.gameSavePlayer(),
                GameTestFactory.createGameResultWin(),
                GameTestFactory.createGameResultLose()
        );

        when(game1.whitePlayerScore()).thenReturn(GameTestFactory.WIN_SCORE);
        when(game1.blackPlayerScore()).thenReturn(GameTestFactory.LOSE_SCORE);

        Game game2 = mockGame(
                player3.gameSavePlayer(),
                player4.gameSavePlayer(),
                GameTestFactory.createGameResultDraw(),
                GameTestFactory.createGameResultDraw()
        );
        Game game3 = mockGame(
                player1.gameSavePlayer(),
                player3.gameSavePlayer(),
                GameTestFactory.createGameResultWin(),
                GameTestFactory.createGameResultLose()
        );
        List<Game> games = List.of(game1, game2, game3);


        when(game2.whitePlayerScore()).thenReturn(GameTestFactory.DRAW_SCORE);
        when(game2.blackPlayerScore()).thenReturn(GameTestFactory.DRAW_SCORE);

        when(game3.whitePlayerScore()).thenReturn(GameTestFactory.WIN_SCORE);
        when(game3.blackPlayerScore()).thenReturn(GameTestFactory.LOSE_SCORE);

        // Act
        List<SeasonGroupPlayer> updatedPlayers = GroupPlayerUtils.updateGroupPlayers(initialPlayers, games);

        // Assert
        assertEquals(4, updatedPlayers.size());
        Map<Long, SeasonGroupPlayer> playerMap = updatedPlayers.stream()
                .collect(Collectors.toMap(SeasonGroupPlayer::playerId, p -> p));

        // Player 1: 2 wins -> 4 points, 2 matches
        SeasonGroupPlayer p1Updated = playerMap.get(1L);
        assertEquals(4, p1Updated.points());
        assertEquals(2, p1Updated.wins());
        assertEquals(0, p1Updated.draws());
        assertEquals(0, p1Updated.loses());
        assertEquals(2, p1Updated.matches());
        assertEquals(1, p1Updated.position());

        // Player 2: 1 loss -> 0 points, 1 match
        SeasonGroupPlayer p2Updated = playerMap.get(2L);
        assertEquals(0, p2Updated.points());
        assertEquals(0, p2Updated.wins());
        assertEquals(0, p2Updated.draws());
        assertEquals(1, p2Updated.loses());
        assertEquals(1, p2Updated.matches());
        assertEquals(4, p2Updated.position());

        // Player 3: 1 draw, 1 loss -> 1 point, 2 matches
        SeasonGroupPlayer p3Updated = playerMap.get(3L);
        assertEquals(1, p3Updated.points());
        assertEquals(0, p3Updated.wins());
        assertEquals(1, p3Updated.draws());
        assertEquals(1, p3Updated.loses());
        assertEquals(2, p3Updated.matches());
        assertEquals(3, p3Updated.position());

        // Player 4: 1 draw -> 1 point, 1 match
        SeasonGroupPlayer p4Updated = playerMap.get(4L);
        assertEquals(1, p4Updated.points());
        assertEquals(0, p4Updated.wins());
        assertEquals(1, p4Updated.draws());
        assertEquals(0, p4Updated.loses());
        assertEquals(1, p4Updated.matches());
        assertEquals(2, p4Updated.position());
    }

    @Test
    void updateGroupPlayers_withEmptyGamesList_returnsPlayersWithOriginalStatsAndNewPositions() {
        // Arrange
        SeasonGroupPlayer player1 = createInitialPlayer(1L, UUID.randomUUID(), 10, 5, 0, 5);
        SeasonGroupPlayer player2 = createInitialPlayer(2L, UUID.randomUUID(), 0, 0, 5, 5);
        List<SeasonGroupPlayer> initialPlayers = List.of(player1, player2);
        List<Game> games = Collections.emptyList();

        // Act
        List<SeasonGroupPlayer> updatedPlayers = GroupPlayerUtils.updateGroupPlayers(initialPlayers, games);

        // Assert
        // The method processes an empty ranking map, resulting in an empty list passed to updatePositions.
        assertTrue(updatedPlayers.isEmpty(), "Result should be empty when no games are played.");
    }

    @Test
    void updateGroupPlayers_withEmptyPlayerList_returnsEmptyList() {
        // Arrange
        List<SeasonGroupPlayer> initialPlayers = Collections.emptyList();
        Game game = mockGame(mock(GameSavePlayer.class), mock(GameSavePlayer.class), GameTestFactory.createGameResultWin(), GameTestFactory.createGameResultLose());
        List<Game> games = List.of(game);

        // Act
        List<SeasonGroupPlayer> updatedPlayers = GroupPlayerUtils.updateGroupPlayers(initialPlayers, games);

        // Assert
        assertTrue(updatedPlayers.isEmpty(), "Result should be empty when the initial player list is empty.");
    }


    @Test
    void buildMonthSeasonPhaseGroups_validMonthSwissContinental_returnsPlayers() {
        // Arrange
        MonthSeasonGroupPlayerModel model = mock(MonthSeasonGroupPlayerModel.class);
        when(model.month()).thenReturn(Month.MARCH);
        List<SeasonPhaseGroup> groups = List.of(mock(SeasonPhaseGroup.class));
        List<SeasonGroupPlayer> expectedPlayers = List.of(mock(SeasonGroupPlayer.class));

        try (MockedStatic<SwissTournamentUtils> utilsMock = mockStatic(SwissTournamentUtils.class)) {
            utilsMock.when(() -> SwissTournamentUtils.createSwissContinentalPlayers(model, groups))
                    .thenReturn(expectedPlayers);

            // Act
            List<SeasonGroupPlayer> result = GroupPlayerUtils.buildMonthSeasonPhaseGroups(model, groups);

            // Assert
            assertEquals(expectedPlayers, result);
        }
    }

    @Test
    void buildMonthSeasonPhaseGroups_validMonthSwissWorld_returnsPlayers() {
        // Arrange
        MonthSeasonGroupPlayerModel model = mock(MonthSeasonGroupPlayerModel.class);
        when(model.month()).thenReturn(Month.JULY);
        List<SeasonPhaseGroup> groups = List.of(mock(SeasonPhaseGroup.class));
        List<SeasonGroupPlayer> expectedPlayers = List.of(mock(SeasonGroupPlayer.class));

        try (MockedStatic<SwissTournamentUtils> utilsMock = mockStatic(SwissTournamentUtils.class)) {
            utilsMock.when(() -> SwissTournamentUtils.createSwissWorldPlayers(model, groups))
                    .thenReturn(expectedPlayers);

            // Act
            List<SeasonGroupPlayer> result = GroupPlayerUtils.buildMonthSeasonPhaseGroups(model, groups);

            // Assert
            assertEquals(expectedPlayers, result);
        }
    }

    @Test
    void buildMonthSeasonPhaseGroups_validMonthAugust_returnsPlayers() {
        // Arrange
        MonthSeasonGroupPlayerModel model = mock(MonthSeasonGroupPlayerModel.class);
        when(model.month()).thenReturn(Month.AUGUST);
        List<SeasonPhaseGroup> groups = List.of(mock(SeasonPhaseGroup.class));
        List<SeasonGroupPlayer> expectedPlayers = List.of(mock(SeasonGroupPlayer.class));

        try (MockedStatic<GroupPlayerUtils> utilsMock = mockStatic(GroupPlayerUtils.class, CALLS_REAL_METHODS)) {
            utilsMock.when(() -> GroupPlayerUtils.createAugustPlayers(model, groups))
                    .thenReturn(expectedPlayers);

            // Act
            List<SeasonGroupPlayer> result = GroupPlayerUtils.buildMonthSeasonPhaseGroups(model, groups);

            // Assert
            assertEquals(expectedPlayers, result);
        }
    }

    @Test
    void buildMonthSeasonPhaseGroups_invalidMonth_returnsEmptyList() {
        // Arrange
        MonthSeasonGroupPlayerModel model = mock(MonthSeasonGroupPlayerModel.class);
        when(model.month()).thenReturn(Month.JANUARY);
        List<SeasonPhaseGroup> groups = List.of(mock(SeasonPhaseGroup.class));

        // Act
        List<SeasonGroupPlayer> result = GroupPlayerUtils.buildMonthSeasonPhaseGroups(model, groups);

        // Assert
        assertEquals(List.of(), result);
    }


    @Test
    void buildPreSeasonPhaseGroups_leagueGroupPlayers_returnsLeaguePlayers() {
        // Arrange
        var group = mock(SeasonPhaseGroup.class);
        var phase = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class);
        when(group.phase()).thenReturn(phase);
        when(phase.getIntTournamentId()).thenReturn(TournamentUtils.LEAGUE_ID);

        var tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class));
        when(tempPhase.tournamentId()).thenReturn(TournamentUtils.LEAGUE_ID);

        var previousSeasonData = mock(PreviousSeasonGroupPlayerModel.class);
        when(previousSeasonData.tempTournamentPhases()).thenReturn(List.of(tempPhase));
        when(previousSeasonData.rankingGlobal()).thenReturn(Collections.emptyList());

        // Act
        var result = GroupPlayerUtils.buildPreSeasonPhaseGroups(previousSeasonData, List.of(group));

        // Assert
        assertNotNull(result);
    }

    @Test
    void buildPreSeasonPhaseGroups_worldCupGroupPlayers_returnsWorldCupPlayers() {
        // Arrange
        var group = mock(SeasonPhaseGroup.class);
        var phase = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class);
        when(group.phase()).thenReturn(phase);
        when(phase.getIntTournamentId()).thenReturn(TournamentUtils.WORLD_CUP_ID);

        var tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class));
        when(tempPhase.tournamentId()).thenReturn(TournamentUtils.WORLD_CUP_ID);

        var previousSeasonData = mock(PreviousSeasonGroupPlayerModel.class);
        when(previousSeasonData.tempTournamentPhases()).thenReturn(List.of(tempPhase));
        when(previousSeasonData.rankingGlobal()).thenReturn(Collections.emptyList());

        // Act
        var result = GroupPlayerUtils.buildPreSeasonPhaseGroups(previousSeasonData, List.of(group));

        // Assert
        assertNotNull(result);
    }

    @Test
    void buildPreSeasonPhaseGroups_continentalCupGroupPlayers_returnsContinentalCupPlayers() {
        // Arrange
        var group = mock(SeasonPhaseGroup.class);
        var phase = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class);
        when(group.phase()).thenReturn(phase);
        when(phase.getIntTournamentId()).thenReturn(TournamentUtils.CONTINENTAL_CUP_ID);

        var tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class));
        when(tempPhase.tournamentId()).thenReturn(TournamentUtils.CONTINENTAL_CUP_ID);

        var previousSeasonData = mock(PreviousSeasonGroupPlayerModel.class);
        when(previousSeasonData.tempTournamentPhases()).thenReturn(List.of(tempPhase));
        when(previousSeasonData.rankingGlobal()).thenReturn(Collections.emptyList());

        // Act
        var result = GroupPlayerUtils.buildPreSeasonPhaseGroups(previousSeasonData, List.of(group));

        // Assert
        assertNotNull(result);
    }

    @Test
    void buildPreSeasonPhaseGroups_swissNationalGroupPlayers_returnsSwissNationalPlayers() {
        // Arrange
        var group = mock(SeasonPhaseGroup.class);
        var phase = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class);
        when(group.phase()).thenReturn(phase);
        when(phase.getIntTournamentId()).thenReturn(TournamentUtils.SWISS_NATIONAL_ID);

        var previousSeasonData = mock(PreviousSeasonGroupPlayerModel.class);
        when(previousSeasonData.tempTournamentPhases()).thenReturn(Collections.emptyList());
        when(previousSeasonData.rankingGlobal()).thenReturn(Collections.emptyList());

        // Act
        var result = GroupPlayerUtils.buildPreSeasonPhaseGroups(previousSeasonData, List.of(group));

        // Assert
        assertNotNull(result);
    }

    @Test
    void buildPreSeasonPhaseGroups_swissRandomGroupPlayers_returnsSwissRandomPlayers() {
        // Arrange
        var group = mock(SeasonPhaseGroup.class);
        var phase = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class);
        when(group.phase()).thenReturn(phase);
        when(phase.getIntTournamentId()).thenReturn(TournamentUtils.SWISS_RANDOM_ID);

        var previousSeasonData = mock(PreviousSeasonGroupPlayerModel.class);
        when(previousSeasonData.tempTournamentPhases()).thenReturn(Collections.emptyList());
        when(previousSeasonData.rankingGlobal()).thenReturn(Collections.emptyList());

        // Act
        var result = GroupPlayerUtils.buildPreSeasonPhaseGroups(previousSeasonData, List.of(group));

        // Assert
        assertNotNull(result);
    }

    @Test
    void buildPreSeasonPhaseGroups_winningChallengeGroupPlayers_returnsWinningChallengePlayers() {
        // Arrange
        var group = mock(SeasonPhaseGroup.class);
        var phase = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class);
        when(group.phase()).thenReturn(phase);
        when(phase.getIntTournamentId()).thenReturn(TournamentUtils.WINNING_CHALLENGE_ID);

        var previousSeasonData = mock(PreviousSeasonGroupPlayerModel.class);
        when(previousSeasonData.tempTournamentPhases()).thenReturn(Collections.emptyList());
        when(previousSeasonData.rankingSeason()).thenReturn(Collections.emptyList());

        // Act
        var result = GroupPlayerUtils.buildPreSeasonPhaseGroups(previousSeasonData, List.of(group));

        // Assert
        assertNotNull(result);
    }

    @Test
    void buildPreSeasonPhaseGroups_fourthChallengeGroupPlayers_returnsFourthChallengePlayers() {
        // Arrange
        var group = mock(SeasonPhaseGroup.class);
        var phase = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class);
        when(group.phase()).thenReturn(phase);
        when(phase.getIntTournamentId()).thenReturn(TournamentUtils.FOURTH_CHALLENGE_ID);

        var previousSeasonData = mock(PreviousSeasonGroupPlayerModel.class);
        when(previousSeasonData.tempTournamentPhases()).thenReturn(Collections.emptyList());
        List<GameSaveRankingSeason> rankingSeasons = new ArrayList<>();
        for (int i = 0; i < 512; i++) {
            GameSaveRankingSeason rankingSeason = mock(GameSaveRankingSeason.class);
            GameSavePlayer gameSavePlayer = mock(GameSavePlayer.class);
            when(rankingSeason.gameSavePlayer()).thenReturn(gameSavePlayer);
            rankingSeasons.add(rankingSeason);
        }
        when(previousSeasonData.rankingSeason()).thenReturn(rankingSeasons);

        // Act
        var result = GroupPlayerUtils.buildPreSeasonPhaseGroups(previousSeasonData, List.of(group));

        // Assert
        assertNotNull(result);
    }

    @Test
    void buildPreSeasonPhaseGroups_emptyGroups_returnsEmptyList() {
        // Arrange
        var previousSeasonData = mock(PreviousSeasonGroupPlayerModel.class);
        when(previousSeasonData.tempTournamentPhases()).thenReturn(Collections.emptyList());

        // Act
        var result = GroupPlayerUtils.buildPreSeasonPhaseGroups(previousSeasonData, Collections.emptyList());

        // Assert
        assertTrue(result.isEmpty());
    }


    @Test
    void createLeagueGroupPlayers_whenNoPreviousPlayers_thenUsesGlobalRanking() {
        // Arrange
        var phaseGroup = mock(SeasonPhaseGroup.class);
        var phase = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class);
        when(phaseGroup.phase()).thenReturn(phase);
        var phaseGroups = List.of(phaseGroup);
        var previousSeasonData = mock(PreviousSeasonGroupPlayerModel.class);
        var tempPhase = mock(TempTournamentPhase.class);
        var tournament = mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class);
        when(tempPhase.tournament()).thenReturn(tournament);
        var tempPhases = List.of(tempPhase);

        var groupPlayer = mock(pl.derleta.chess.domain.model.season.SeasonGroupPlayer.class);
        var playerPhase = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class);
        when(groupPlayer.phase()).thenReturn(playerPhase);

        when(previousSeasonData.leagueGroupPlayers()).thenReturn(List.of(groupPlayer));
        when(previousSeasonData.rankingGlobal()).thenReturn(Collections.emptyList());

        // Act
        var result = GroupPlayerUtils.createLeagueGroupPlayers(phaseGroups, previousSeasonData, tempPhases);

        // Assert
        assertNotNull(result);
    }

    @Test
    void createLeagueGroupPlayers_whenHasPreviousPlayers_thenUsesPreviousPlayers() {
        // Arrange
        var phaseGroup = mock(SeasonPhaseGroup.class);
        var phase = mock(pl.derleta.chess.domain.model.season.SeasonTournamentPhase.class);
        when(phaseGroup.phase()).thenReturn(phase);
        var phaseGroups = List.of(phaseGroup);
        var previousSeasonData = mock(PreviousSeasonGroupPlayerModel.class);
        var tempPhase = mock(TempTournamentPhase.class);
        var tournament = mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class);
        when(tempPhase.tournament()).thenReturn(tournament);
        var tempPhases = List.of(tempPhase);
        when(previousSeasonData.leagueGroupPlayers()).thenReturn(Collections.emptyList());
        when(previousSeasonData.rankingGlobal()).thenReturn(Collections.emptyList());

        // Act
        var result = GroupPlayerUtils.createLeagueGroupPlayers(phaseGroups, previousSeasonData, tempPhases);

        // Assert
        assertNotNull(result);
    }

    @Test
    void createWorldCupGroupPlayers_whenLessThanTwoSeasons_thenUsesGlobalRanking() {
        // Arrange
        SeasonPhaseGroup mockGroup = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        when(mockGroup.tournament().tournament().id()).thenReturn(TournamentUtils.WORLD_CUP_ID);
        when(mockGroup.phase().phaseId()).thenReturn(WorldCupUtils.GROUP_PHASE_ID);

        var phaseGroups = List.of(mockGroup);
        TempTournamentPhase mockTempPhase = mock(TempTournamentPhase.class, RETURNS_DEEP_STUBS);
        Tournament mockTournament = mock(Tournament.class);
        when(mockTempPhase.tournament()).thenReturn(mockTournament);
        when(mockTempPhase.tournament().id()).thenReturn(TournamentUtils.WORLD_CUP_ID);
        when(mockTempPhase.phaseId()).thenReturn(WorldCupUtils.GROUP_PHASE_ID);

        var tempPhases = List.of(mockTempPhase);

        var previousSeasonData = mock(PreviousSeasonGroupPlayerModel.class);
        when(previousSeasonData.finishedSeasons()).thenReturn(1);
        when(previousSeasonData.rankingGlobal()).thenReturn(Collections.emptyList());

        // Act
        var result = GroupPlayerUtils.createWorldCupGroupPlayers(phaseGroups, previousSeasonData, tempPhases);

        // Assert
        assertNotNull(result, "The result should not be null.");
        assertTrue(result.isEmpty(), "The result should be empty since no players were provided.");
    }

    @Test
    void createWorldCupGroupPlayers_whenTwoOrMoreSeasons_thenUsesBuildData() {
        // Arrange
        SeasonPhaseGroup mockGroup = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        when(mockGroup.tournament().tournament().id()).thenReturn(TournamentUtils.WORLD_CUP_ID);
        when(mockGroup.phase().phaseId()).thenReturn(WorldCupUtils.GROUP_PHASE_ID);

        var phaseGroups = List.of(mockGroup);

        var previousSeasonData = mock(PreviousSeasonGroupPlayerModel.class);
        var tempPhases = List.of(mock(TempTournamentPhase.class));

        when(previousSeasonData.finishedSeasons()).thenReturn(2);
        when(previousSeasonData.worldCupGroupPlayers()).thenReturn(Collections.emptyList());
        when(previousSeasonData.continentalCupGroupPlayers()).thenReturn(Collections.emptyList());
        when(previousSeasonData.rankingGlobal()).thenReturn(Collections.emptyList());

        // Act
        var result = GroupPlayerUtils.createWorldCupGroupPlayers(phaseGroups, previousSeasonData, tempPhases);

        // Assert
        assertNotNull(result);
    }

    @Test
    void createContinentalCupGroupPlayers_whenLessThanTwoSeasons_thenUsesGlobalRanking() {
        // Arrange
        SeasonPhaseGroup mockGroup = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        when(mockGroup.phase().phaseId()).thenReturn(1);
        when(mockGroup.groupId()).thenReturn(1);

        var phaseGroups = List.of(mockGroup);

        TempTournamentPhase mockTempPhase = mock(TempTournamentPhase.class, RETURNS_DEEP_STUBS);
        Tournament mockTournament = mock(Tournament.class);
        when(mockTempPhase.tournament()).thenReturn(mockTournament);
        when(mockTournament.id()).thenReturn(TournamentUtils.CONTINENTAL_CUP_ID);
        when(mockTempPhase.phaseId()).thenReturn(1);

        var tempPhases = List.of(mockTempPhase);

        PreviousSeasonGroupPlayerModel previousSeasonData = mock(PreviousSeasonGroupPlayerModel.class);
        when(previousSeasonData.finishedSeasons()).thenReturn(1);
        when(previousSeasonData.rankingGlobal()).thenReturn(Collections.emptyList());

        // Act
        var result = GroupPlayerUtils.createContinentalCupGroupPlayers(phaseGroups, previousSeasonData, tempPhases);

        // Assert
        assertNotNull(result, "Result should not be null.");
        assertTrue(result.isEmpty(), "Result should be empty since no players are provided in rankingGlobal.");

    }

    @Test
    void createContinentalCupGroupPlayers_whenTwoOrMoreSeasons_thenUsesBuildData() {
        // Arrange
        var tournament = mock(pl.derleta.chess.domain.model.season.SeasonTournament.class);
        when(tournament.tournament()).thenReturn(mock(pl.derleta.chess.domain.model.reference.tournament.Tournament.class));
        var phaseGroup = mock(SeasonPhaseGroup.class);
        when(phaseGroup.tournament()).thenReturn(tournament);

        var phaseGroups = List.of(phaseGroup);
        var previousSeasonData = mock(PreviousSeasonGroupPlayerModel.class);
        var tempPhases = List.of(mock(TempTournamentPhase.class));
        when(previousSeasonData.finishedSeasons()).thenReturn(2);
        when(previousSeasonData.continentalCupGroupPlayers()).thenReturn(Collections.emptyList());
        when(previousSeasonData.rankingGlobal()).thenReturn(Collections.emptyList());

        // Act
        var result = GroupPlayerUtils.createContinentalCupGroupPlayers(phaseGroups, previousSeasonData, tempPhases);

        // Assert
        assertNotNull(result);
    }

    @Test
    void createSwissNationalPlayers_validInput_returnsResult() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of(mock(SeasonPhaseGroup.class));
        List<GameSaveRankingGlobal> ranking = List.of(mock(GameSaveRankingGlobal.class));
        List<SeasonGroupPlayer> expected = List.of(mock(SeasonGroupPlayer.class));

        // Act
        try (MockedStatic<SwissTournamentUtils> utilsMock = mockStatic(SwissTournamentUtils.class)) {
            utilsMock.when(() -> SwissTournamentUtils.createSwissNationalPlayers(phaseGroups, ranking))
                    .thenReturn(expected);
            var result = GroupPlayerUtils.createSwissNationalPlayers(phaseGroups, ranking);

            // Assert
            assertEquals(expected, result);
        }
    }

    @Test
    void createSwissNationalPlayers_emptyLists_returnsEmpty() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of();
        List<GameSaveRankingGlobal> ranking = List.of();
        List<SeasonGroupPlayer> expected = List.of();

        // Act
        try (MockedStatic<SwissTournamentUtils> utilsMock = mockStatic(SwissTournamentUtils.class)) {
            utilsMock.when(() -> SwissTournamentUtils.createSwissNationalPlayers(phaseGroups, ranking))
                    .thenReturn(expected);
            var result = GroupPlayerUtils.createSwissNationalPlayers(phaseGroups, ranking);

            // Assert
            assertTrue(result.isEmpty());
        }
    }

    @Test
    void createSwissRandomPlayers_validInput_returnsResult() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of(mock(SeasonPhaseGroup.class));
        List<GameSaveRankingGlobal> ranking = List.of(mock(GameSaveRankingGlobal.class));
        List<SeasonGroupPlayer> expected = List.of(mock(SeasonGroupPlayer.class));

        // Act
        try (MockedStatic<SwissTournamentUtils> utilsMock = mockStatic(SwissTournamentUtils.class)) {
            utilsMock.when(() -> SwissTournamentUtils.createSwissRandomPlayers(phaseGroups, ranking))
                    .thenReturn(expected);
            var result = GroupPlayerUtils.createSwissRandomPlayers(phaseGroups, ranking);

            // Assert
            assertEquals(expected, result);
        }
    }

    @Test
    void createSwissRandomPlayers_emptyLists_returnsEmpty() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of();
        List<GameSaveRankingGlobal> ranking = List.of();
        List<SeasonGroupPlayer> expected = List.of();

        // Act
        try (MockedStatic<SwissTournamentUtils> utilsMock = mockStatic(SwissTournamentUtils.class)) {
            utilsMock.when(() -> SwissTournamentUtils.createSwissRandomPlayers(phaseGroups, ranking))
                    .thenReturn(expected);
            var result = GroupPlayerUtils.createSwissRandomPlayers(phaseGroups, ranking);

            // Assert
            assertTrue(result.isEmpty());
        }
    }

    @Test
    void createWinningChallengePlayers_validInput_returnsResult() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of(mock(SeasonPhaseGroup.class));
        List<GameSaveRankingSeason> rankingSeasons = List.of(mock(GameSaveRankingSeason.class));
        List<SeasonGroupPlayer> expected = List.of(mock(SeasonGroupPlayer.class));

        // Act
        try (MockedStatic<WinningChallengeUtils> utilsMock = mockStatic(WinningChallengeUtils.class)) {
            utilsMock.when(() -> WinningChallengeUtils.createEntryPlayers(phaseGroups, rankingSeasons))
                    .thenReturn(expected);
            var result = GroupPlayerUtils.createWinningChallengePlayers(phaseGroups, rankingSeasons);

            // Assert
            assertEquals(expected, result);
        }
    }

    @Test
    void createWinningChallengePlayers_emptyLists_returnsEmpty() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of();
        List<GameSaveRankingSeason> rankingSeasons = List.of();
        List<SeasonGroupPlayer> expected = List.of();

        // Act
        try (MockedStatic<WinningChallengeUtils> utilsMock = mockStatic(WinningChallengeUtils.class)) {
            utilsMock.when(() -> WinningChallengeUtils.createEntryPlayers(phaseGroups, rankingSeasons))
                    .thenReturn(expected);
            var result = GroupPlayerUtils.createWinningChallengePlayers(phaseGroups, rankingSeasons);

            // Assert
            assertTrue(result.isEmpty());
        }
    }

    @Test
    void createFourthChallengePlayers_validInput_returnsResult() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of(mock(SeasonPhaseGroup.class));
        List<GameSaveRankingSeason> rankingSeasons = List.of(mock(GameSaveRankingSeason.class));
        List<SeasonGroupPlayer> expected = List.of(mock(SeasonGroupPlayer.class));

        // Act
        try (MockedStatic<FourthChallengeUtils> utilsMock = mockStatic(FourthChallengeUtils.class)) {
            utilsMock.when(() -> FourthChallengeUtils.createEntryPlayers(phaseGroups, rankingSeasons))
                    .thenReturn(expected);
            var result = GroupPlayerUtils.createFourthChallengePlayers(phaseGroups, rankingSeasons);

            // Assert
            assertEquals(expected, result);
        }
    }

    @Test
    void createFourthChallengePlayers_emptyLists_returnsEmpty() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of();
        List<GameSaveRankingSeason> rankingSeasons = List.of();
        List<SeasonGroupPlayer> expected = List.of();

        // Act
        try (MockedStatic<FourthChallengeUtils> utilsMock = mockStatic(FourthChallengeUtils.class)) {
            utilsMock.when(() -> FourthChallengeUtils.createEntryPlayers(phaseGroups, rankingSeasons))
                    .thenReturn(expected);
            var result = GroupPlayerUtils.createFourthChallengePlayers(phaseGroups, rankingSeasons);

            // Assert
            assertTrue(result.isEmpty());
        }
    }


    @Test
    void createSeedingPlayersFromSortedLists_validInput_returnsSeededPlayers() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of(mockGroup(1), mockGroup(2));
        List<GameSaveRankingSeason> rankingSeasons = List.of(
                mockRankingSeason(101), mockRankingSeason(102),
                mockRankingSeason(103), mockRankingSeason(104)
        );
        int groupsCount = 2;

        // Act
        List<SeasonGroupPlayer> result = new ArrayList<>(GroupPlayerUtils.createSeedingPlayersFromSortedLists(phaseGroups, rankingSeasons, groupsCount));

        // Assert
        assertEquals(4, result.size());
        // Seeding: group 0: idx 0,2; group 1: idx 1,3
        assertEquals(101L, result.get(0).playerId());
        assertEquals(103L, result.get(1).playerId());
        assertEquals(102L, result.get(2).playerId());
        assertEquals(104L, result.get(3).playerId());
    }

    @Test
    void createSeedingPlayersFromSortedLists_emptyPhaseGroups_returnsEmpty() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of();
        List<GameSaveRankingSeason> rankingSeasons = List.of(mockRankingSeason(101));
        int groupsCount = 2;

        // Act
        var result = GroupPlayerUtils.createSeedingPlayersFromSortedLists(phaseGroups, rankingSeasons, groupsCount);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createSeedingPlayersFromSortedLists_emptyRankingSeasons_returnsEmpty() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of(mockGroup(1), mockGroup(2));
        List<GameSaveRankingSeason> rankingSeasons = List.of();
        int groupsCount = 2;

        // Act
        var result = GroupPlayerUtils.createSeedingPlayersFromSortedLists(phaseGroups, rankingSeasons, groupsCount);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createSeedingPlayersFromSortedLists_lessPlayersThanGroups_assignsOnlyAvailablePlayers() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of(mockGroup(1), mockGroup(2), mockGroup(3));
        List<GameSaveRankingSeason> rankingSeasons = List.of(mockRankingSeason(101));
        int groupsCount = 3;

        // Act
        List<SeasonGroupPlayer> result = new ArrayList<>(GroupPlayerUtils.createSeedingPlayersFromSortedLists(phaseGroups, rankingSeasons, groupsCount));

        // Assert
        assertEquals(1, result.size());
        assertEquals(101L, result.getFirst().playerId());
    }

    @Test
    void createSeedingPlayersFromSortedLists_morePlayersThanGroups_correctSeeding() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of(mockGroup(1), mockGroup(2));
        List<GameSaveRankingSeason> rankingSeasons = List.of(
                mockRankingSeason(201), mockRankingSeason(202),
                mockRankingSeason(203), mockRankingSeason(204),
                mockRankingSeason(205), mockRankingSeason(206)
        );
        int groupsCount = 2;

        // Act
        List<SeasonGroupPlayer> result = new ArrayList<>(GroupPlayerUtils.createSeedingPlayersFromSortedLists(phaseGroups, rankingSeasons, groupsCount));

        // Assert
        assertEquals(6, result.size());
        // Seeding: group 0: idx 0,2,4; group 1: idx 1,3,5
        assertEquals(201L, result.get(0).playerId());
        assertEquals(203L, result.get(1).playerId());
        assertEquals(205L, result.get(2).playerId());
        assertEquals(202L, result.get(3).playerId());
        assertEquals(204L, result.get(4).playerId());
        assertEquals(206L, result.get(5).playerId());
    }

    @Test
    void splitIntoSubgroupsMap_evenDivision_returnsEqualGroups() {
        // Arrange
        List<SeasonGroupPlayer> players = createPlayers(6);

        // Act
        Map<Integer, List<SeasonGroupPlayer>> result = GroupPlayerUtils.splitIntoSubgroupsMap(players, 3);

        // Assert
        assertEquals(3, result.size());
        result.values().forEach(group -> assertEquals(2, group.size()));
    }

    @Test
    void splitIntoSubgroupsMap_unevenDivision_returnsUnequalGroups() {
        // Arrange
        List<SeasonGroupPlayer> players = createPlayers(7);

        // Act
        Map<Integer, List<SeasonGroupPlayer>> result = GroupPlayerUtils.splitIntoSubgroupsMap(players, 3);

        // Assert
        assertEquals(3, result.size());
        assertEquals(3, result.get(0).size());
        assertEquals(2, result.get(1).size());
        assertEquals(2, result.get(2).size());
        assertEquals(7, result.values().stream().mapToInt(List::size).sum());
    }

    @Test
    void splitIntoSubgroupsMap_emptyList_returnsEmptyGroups() {
        // Arrange
        List<SeasonGroupPlayer> players = Collections.emptyList();

        // Act
        Map<Integer, List<SeasonGroupPlayer>> result = GroupPlayerUtils.splitIntoSubgroupsMap(players, 2);

        // Assert
        assertEquals(2, result.size());
        result.values().forEach(group -> assertTrue(group.isEmpty()));
    }

    @Test
    void splitIntoSubgroupsMap_singleGroup_returnsAllPlayersInOneGroup() {
        // Arrange
        List<SeasonGroupPlayer> players = createPlayers(5);

        // Act
        Map<Integer, List<SeasonGroupPlayer>> result = GroupPlayerUtils.splitIntoSubgroupsMap(players, 1);

        // Assert
        assertEquals(1, result.size());
        assertEquals(5, result.get(0).size());
    }

    @Test
    void getGroupPlayersForGroup_returnsCorrectCollection() {
        // Arrange
        SeasonPhaseGroup phaseGroup = SeasonTestFactory.createSeasonPhaseGroup();
        List<GameSaveRankingGlobal> rankingPlayers = List.of(
                RankingTestFactory.createGameSaveRankingGlobal(),
                RankingTestFactory.createGameSaveRankingGlobal()
        );

        // Act
        var result = GroupPlayerUtils.getGroupPlayersForGroup(phaseGroup, rankingPlayers);

        // Assert
        assertEquals(2, result.size());
        result.forEach(player -> {
            assertEquals(phaseGroup, player.group());
            assertNotNull(player.id());
        });
    }


    @Test
    void getSeasonGroupPlayers_ValidInput_ReturnsMappedPlayers() {
        // Arrange
        SeasonPhaseGroup targetGroup = SeasonTestFactory.createSeasonPhaseGroup();
        SeasonGroupPlayer player1 = SeasonTestFactory.createSeasonGroupPlayer();
        SeasonGroupPlayer player2 = SeasonTestFactory.createSeasonGroupPlayer();
        List<SeasonGroupPlayer> inputPlayers = List.of(player1, player2);

        // Act
        List<SeasonGroupPlayer> result = GroupPlayerUtils.getSeasonGroupPlayers(targetGroup, inputPlayers);

        // Assert
        assertEquals(2, result.size());
        result.forEach(p -> assertEquals(targetGroup, p.group()));
    }

    @Test
    void getSeasonGroupPlayers_EmptyList_ReturnsEmptyList() {
        // Arrange
        SeasonPhaseGroup targetGroup = SeasonTestFactory.createSeasonPhaseGroup();
        List<SeasonGroupPlayer> inputPlayers = Collections.emptyList();

        // Act
        List<SeasonGroupPlayer> result = GroupPlayerUtils.getSeasonGroupPlayers(targetGroup, inputPlayers);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getSeasonGroupPlayers_NullGroup_ThrowsException() {
        // Arrange
        List<SeasonGroupPlayer> inputPlayers = List.of(SeasonTestFactory.createSeasonGroupPlayer());

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GroupPlayerUtils.getSeasonGroupPlayers(null, inputPlayers)
        );
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void getSeasonGroupPlayers_NullPlayers_ThrowsException() {
        // Arrange
        SeasonPhaseGroup targetGroup = SeasonTestFactory.createSeasonPhaseGroup();

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GroupPlayerUtils.getSeasonGroupPlayers(targetGroup, null)
        );
    }

    @Test
    void createGroupPlayer_validInput_returnsNewSeasonGroupPlayer() {
        // Arrange
        SeasonPhaseGroup phaseGroup = SeasonTestFactory.createSeasonPhaseGroup();
        SeasonGroupPlayer groupPlayer = SeasonTestFactory.createSeasonGroupPlayer();

        // Act
        SeasonGroupPlayer result = GroupPlayerUtils.createGroupPlayer(phaseGroup, groupPlayer);

        // Assert
        assertNotNull(result);
        assertNotNull(result.id());
        assertEquals(phaseGroup.gameSave(), result.gameSave());
        assertEquals(phaseGroup.season(), result.season());
        assertEquals(phaseGroup.tournament(), result.tournament());
        assertEquals(phaseGroup.phase(), result.phase());
        assertEquals(phaseGroup, result.group());
        assertEquals(groupPlayer.gameSavePlayer(), result.gameSavePlayer());
        assertEquals(groupPlayer.playerId(), result.playerId());
        assertEquals(0, result.position());
        assertEquals(0, result.points());
        assertEquals(0, result.wins());
        assertEquals(0, result.loses());
        assertEquals(0, result.draws());
        assertEquals(0, result.matches());
        assertEquals(TournamentUtils.DEFAULT_GROUP_PAIR, result.pairId());
        assertNotNull(result.createdAt());
        assertNotNull(result.updatedAt());
    }

    @Test
    void createGroupPlayer_fromRankingGlobal_returnsValidSeasonGroupPlayer() {
        // Arrange
        SeasonPhaseGroup phaseGroup = SeasonTestFactory.createSeasonPhaseGroup();
        GameSaveRankingGlobal rankingGlobal = RankingTestFactory.createGameSaveRankingGlobal();

        // Act
        SeasonGroupPlayer result = GroupPlayerUtils.createGroupPlayer(phaseGroup, rankingGlobal);

        // Assert
        assertNotNull(result);
        assertNotNull(result.id());
        assertEquals(phaseGroup.gameSave(), result.gameSave());
        assertEquals(phaseGroup.season(), result.season());
        assertEquals(phaseGroup.tournament(), result.tournament());
        assertEquals(phaseGroup.phase(), result.phase());
        assertEquals(phaseGroup, result.group());
        assertEquals(rankingGlobal.gameSavePlayer(), result.gameSavePlayer());
        assertEquals(rankingGlobal.gameSavePlayer().playerId(), result.playerId());
        assertEquals(0, result.position());
        assertEquals(0, result.points());
        assertEquals(0, result.wins());
        assertEquals(0, result.loses());
        assertEquals(0, result.draws());
        assertEquals(0, result.matches());
        assertNotNull(result.createdAt());
        assertNotNull(result.updatedAt());
    }


    @Test
    void createGroupPlayersFromRankingSeason_ValidInput_ReturnsMappedPlayers() {
        // Arrange
        SeasonPhaseGroup phaseGroup = mock(SeasonPhaseGroup.class);
        GameSavePlayer player1 = mock(GameSavePlayer.class);
        GameSavePlayer player2 = mock(GameSavePlayer.class);
        when(player1.playerId()).thenReturn(1L);
        when(player2.playerId()).thenReturn(2L);

        GameSaveRankingSeason ranking1 = mock(GameSaveRankingSeason.class);
        GameSaveRankingSeason ranking2 = mock(GameSaveRankingSeason.class);
        when(ranking1.gameSavePlayer()).thenReturn(player1);
        when(ranking2.gameSavePlayer()).thenReturn(player2);

        List<GameSaveRankingSeason> rankingPlayers = List.of(ranking1, ranking2);

        // Act
        List<SeasonGroupPlayer> result = GroupPlayerUtils.createGroupPlayersFromRankingSeason(phaseGroup, rankingPlayers);

        // Assert
        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).playerId());
        assertEquals(2L, result.get(1).playerId());
        assertEquals(phaseGroup, result.get(0).group());
        assertEquals(phaseGroup, result.get(1).group());
    }

    @Test
    void createGroupPlayersFromRankingSeason_EmptyRankingList_ReturnsEmptyList() {
        // Arrange
        SeasonPhaseGroup phaseGroup = mock(SeasonPhaseGroup.class);
        List<GameSaveRankingSeason> rankingPlayers = Collections.emptyList();

        // Act
        List<SeasonGroupPlayer> result = GroupPlayerUtils.createGroupPlayersFromRankingSeason(phaseGroup, rankingPlayers);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createGroupPlayersFromRankingSeason_NullPhaseGroup_ThrowsException() {
        // Arrange
        GameSaveRankingSeason ranking = mock(GameSaveRankingSeason.class);
        List<GameSaveRankingSeason> rankingPlayers = List.of(ranking);

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GroupPlayerUtils.createGroupPlayersFromRankingSeason(null, rankingPlayers)
        );
    }

    @Test
    void createGroupPlayersFromRankingSeason_NullGameSavePlayer_ThrowsException() {
        // Arrange
        SeasonPhaseGroup phaseGroup = mock(SeasonPhaseGroup.class);
        GameSaveRankingSeason ranking = mock(GameSaveRankingSeason.class);
        when(ranking.gameSavePlayer()).thenReturn(null);
        List<GameSaveRankingSeason> rankingPlayers = List.of(ranking);

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GroupPlayerUtils.createGroupPlayersFromRankingSeason(phaseGroup, rankingPlayers)
        );
    }

    @Test
    void createGroupPlayerFromGameSavePlayer_validInput_createsPlayerCorrectly() {
        // Arrange
        SeasonPhaseGroup mockPhaseGroup = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        when(mockPhaseGroup.gameSave()).thenReturn(mock(GameSave.class));
        when(mockPhaseGroup.season()).thenReturn(mock(GameSaveSeason.class));
        when(mockPhaseGroup.tournament()).thenReturn(mock(SeasonTournament.class));
        when(mockPhaseGroup.phase()).thenReturn(mock(SeasonTournamentPhase.class));
        when(mockPhaseGroup.groupId()).thenReturn(1);

        GameSavePlayer mockGameSavePlayer = mock(GameSavePlayer.class);
        when(mockGameSavePlayer.playerId()).thenReturn(123L);

        // Act
        SeasonGroupPlayer result = GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(mockPhaseGroup, mockGameSavePlayer);

        // Assert
        assertNotNull(result, "Resulting SeasonGroupPlayer should not be null.");
        assertEquals(123L, result.playerId(), "Player ID should match the input GameSavePlayer's ID.");
        assertSame(mockPhaseGroup, result.group(), "Group in SeasonGroupPlayer should match the input PhaseGroup.");
        assertSame(mockGameSavePlayer, result.gameSavePlayer(), "GameSavePlayer in SeasonGroupPlayer should match the input.");
        assertEquals(0, result.position(), "Position should be initialized to 0.");
        assertEquals(TournamentUtils.DEFAULT_GROUP_PAIR, result.pairId(), "Pair ID should be set to default value.");
    }

    @Test
    void createGroupPlayerFromGameSavePlayer_nullGameSavePlayer_throwsException() {
        // Arrange
        SeasonPhaseGroup mockPhaseGroup = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);

        // Act and Assert
        assertThrows(NullPointerException.class,
                () -> GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(mockPhaseGroup, null),
                "Creating a SeasonGroupPlayer with a null GameSavePlayer should throw NullPointerException."
        );
    }

    @Test
    void createGroupPlayerFromGameSavePlayer_nullPhaseGroup_throwsException() {
        // Arrange
        GameSavePlayer mockGameSavePlayer = mock(GameSavePlayer.class);

        // Act and Assert
        assertThrows(NullPointerException.class,
                () -> GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(null, mockGameSavePlayer),
                "Creating a SeasonGroupPlayer with a null PhaseGroup should throw NullPointerException."
        );
    }

    @Test
    void createGroupPlayerFromGameSavePlayer_validInput_generatesNewUniqueId() {
        // Arrange
        SeasonPhaseGroup mockPhaseGroup = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        when(mockPhaseGroup.gameSave()).thenReturn(mock(GameSave.class));
        when(mockPhaseGroup.season()).thenReturn(mock(GameSaveSeason.class));
        when(mockPhaseGroup.tournament()).thenReturn(mock(SeasonTournament.class));
        when(mockPhaseGroup.phase()).thenReturn(mock(SeasonTournamentPhase.class));

        GameSavePlayer mockGameSavePlayer = mock(GameSavePlayer.class);
        when(mockGameSavePlayer.playerId()).thenReturn(123L);

        // Act
        SeasonGroupPlayer result1 = GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(mockPhaseGroup, mockGameSavePlayer);
        SeasonGroupPlayer result2 = GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(mockPhaseGroup, mockGameSavePlayer);

        // Assert
        assertNotEquals(result1.id(), result2.id(), "Each created SeasonGroupPlayer should have a unique ID.");
    }

    @Test
    void createGroupPlayerFromGameSavePlayer_timestampIsCurrent() throws InterruptedException {
        // Arrange
        SeasonPhaseGroup mockPhaseGroup = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        when(mockPhaseGroup.gameSave()).thenReturn(mock(GameSave.class));
        when(mockPhaseGroup.season()).thenReturn(mock(GameSaveSeason.class));
        when(mockPhaseGroup.tournament()).thenReturn(mock(SeasonTournament.class));
        when(mockPhaseGroup.phase()).thenReturn(mock(SeasonTournamentPhase.class));

        GameSavePlayer mockGameSavePlayer = mock(GameSavePlayer.class);
        when(mockGameSavePlayer.playerId()).thenReturn(123L);


        Timestamp beforeExecution = new Timestamp(System.currentTimeMillis());

        Thread.sleep(10); // to avoid fails when all tests are run together
        // Act
        SeasonGroupPlayer result = GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(mockPhaseGroup, mockGameSavePlayer);
        Timestamp afterExecution = new Timestamp(System.currentTimeMillis());

        // Assert
        assertTrue(result.createdAt().after(beforeExecution), "Timestamp 'createdAt' should be after the test start time.");
        assertTrue(result.createdAt().before(afterExecution) || result.createdAt().equals(afterExecution),
                "Timestamp 'createdAt' should be before or equal to the test completion time.");
    }

    @Test
    void splitIntoNationalGroups_multipleNationalities_groupsAreCorrect() {
        // Arrange
        Nationality nat1 = mock(Nationality.class);
        Nationality nat2 = mock(Nationality.class);
        when(nat1.id()).thenReturn(1);
        when(nat2.id()).thenReturn(2);

        GameSavePlayer player1 = mock(GameSavePlayer.class);
        GameSavePlayer player2 = mock(GameSavePlayer.class);
        GameSavePlayer player3 = mock(GameSavePlayer.class);

        GameSaveRankingGlobal ranking1 = mock(GameSaveRankingGlobal.class);
        GameSaveRankingGlobal ranking2 = mock(GameSaveRankingGlobal.class);
        GameSaveRankingGlobal ranking3 = mock(GameSaveRankingGlobal.class);
        when(ranking1.gameSavePlayer()).thenReturn(player1);
        when(ranking2.gameSavePlayer()).thenReturn(player2);
        when(ranking3.gameSavePlayer()).thenReturn(player3);

        when(ranking1.gameSavePlayerNationalityId()).thenReturn(1);
        when(ranking2.gameSavePlayerNationalityId()).thenReturn(2);
        when(ranking3.gameSavePlayerNationalityId()).thenReturn(1);

        List<GameSaveRankingGlobal> globalRanking = List.of(ranking1, ranking2, ranking3);

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = GroupPlayerUtils.splitIntoNationalGroups(globalRanking);

        // Assert
        assertEquals(2, result.size());
        assertEquals(2, result.get(1).size());
        assertEquals(1, result.get(2).size());
        assertTrue(result.get(1).contains(ranking1));
        assertTrue(result.get(1).contains(ranking3));
        assertTrue(result.get(2).contains(ranking2));
    }

    @Test
    void splitIntoNationalGroups_emptyList_returnsEmptyMap() {
        // Arrange
        List<GameSaveRankingGlobal> globalRanking = List.of();

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = GroupPlayerUtils.splitIntoNationalGroups(globalRanking);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void splitIntoNationalGroups_singleNationality_allInOneGroup() {
        // Arrange
        Nationality nat = mock(Nationality.class);
        when(nat.id()).thenReturn(5);

        GameSavePlayer player1 = mock(GameSavePlayer.class);
        GameSavePlayer player2 = mock(GameSavePlayer.class);

        GameSaveRankingGlobal ranking1 = mock(GameSaveRankingGlobal.class);
        GameSaveRankingGlobal ranking2 = mock(GameSaveRankingGlobal.class);
        when(ranking1.gameSavePlayer()).thenReturn(player1);
        when(ranking2.gameSavePlayer()).thenReturn(player2);

        when(ranking1.gameSavePlayerNationalityId()).thenReturn(5);
        when(ranking2.gameSavePlayerNationalityId()).thenReturn(5);

        List<GameSaveRankingGlobal> globalRanking = List.of(ranking1, ranking2);

        // Act
        Map<Integer, List<GameSaveRankingGlobal>> result = GroupPlayerUtils.splitIntoNationalGroups(globalRanking);

        // Assert
        assertEquals(1, result.size());
        assertEquals(2, result.get(5).size());
        assertTrue(result.get(5).contains(ranking1));
        assertTrue(result.get(5).contains(ranking2));
    }


    @Test
    void buildGroupPlayersForNextGroup_nullTournamentId_throwsNpe() {
        // Arrange
        TempTournamentPhase temp = mock(TempTournamentPhase.class);

        SeasonPhaseGroup phaseGroup = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        when(phaseGroup.getTournamentIntId()).thenReturn(null);

        List<SeasonPhaseGroup> currentGroups = List.of(phaseGroup);
        List<SeasonGroupPlayer> previousPlayers = List.of(mockPlayer(101L, 10, 1));

        // Act & Assert
        NullPointerException ex = assertThrows(NullPointerException.class, () ->
                GroupPlayerUtils.buildGroupPlayersForNextGroup(currentGroups, previousPlayers, temp));

        assertEquals("tournament id instance cannot be null", ex.getMessage());
    }

    @Test
    void buildGroupPlayersForNextGroup_emptyCurrentGroups_throwsException() {
        // Arrange
        TempTournamentPhase temp = mock(TempTournamentPhase.class);

        List<SeasonPhaseGroup> currentGroups = List.of();
        List<SeasonGroupPlayer> previousPlayers = List.of(mockPlayer(101L, 10, 1));

        // Act & Assert
        assertThrows(NoSuchElementException.class, () ->
                GroupPlayerUtils.buildGroupPlayersForNextGroup(currentGroups, previousPlayers, temp));
    }

    @Test
    void buildGroupPlayersForNextGroup_derbyTournament_callsBuildGroupPlayersForNextKnockOutRound() {
        // Arrange
        TempTournamentPhase temp = mock(TempTournamentPhase.class);

        List<SeasonPhaseGroup> currentGroups = List.of(mockPhaseGroupWithTournamentId(TournamentUtils.DERBY_ID));
        List<SeasonGroupPlayer> previousPlayers = List.of(mockPlayer(101L, 10, 1));
        List<SeasonGroupPlayer> expected = List.of(mockPlayer(102L, 11, 1));

        try (var mockedUtils = mockStatic(GroupPlayerUtils.class, CALLS_REAL_METHODS)) {
            mockedUtils.when(() -> GroupPlayerUtils.buildGroupPlayersForNextKnockOutRound(any(), any()))
                    .thenReturn(expected);

            // Act
            var result = GroupPlayerUtils.buildGroupPlayersForNextGroup(currentGroups, previousPlayers, temp);

            // Assert
            assertEquals(expected, result);
            mockedUtils.verify(() -> GroupPlayerUtils.buildGroupPlayersForNextKnockOutRound(currentGroups, previousPlayers));
        }
    }

    @Test
    void buildGroupPlayersForNextGroup_winningChallengeTournament_callsBuildGroupPlayersForNextKnockOutRound() {
        // Arrange
        TempTournamentPhase temp = mock(TempTournamentPhase.class);

        List<SeasonPhaseGroup> currentGroups = List.of(mockPhaseGroupWithTournamentId(TournamentUtils.WINNING_CHALLENGE_ID));
        List<SeasonGroupPlayer> previousPlayers = List.of(mockPlayer(101L, 10, 1));
        List<SeasonGroupPlayer> expected = List.of(mockPlayer(102L, 11, 1));

        try (var mockedUtils = mockStatic(GroupPlayerUtils.class, CALLS_REAL_METHODS)) {
            mockedUtils.when(() -> GroupPlayerUtils.buildGroupPlayersForNextKnockOutRound(any(), any()))
                    .thenReturn(expected);

            // Act
            var result = GroupPlayerUtils.buildGroupPlayersForNextGroup(currentGroups, previousPlayers, temp);

            // Assert
            assertEquals(expected, result);
            mockedUtils.verify(() -> GroupPlayerUtils.buildGroupPlayersForNextKnockOutRound(currentGroups, previousPlayers));
        }
    }

    @Test
    void buildGroupPlayersForNextGroup_worldCupTournament_callsBuildGroupPlayersForCup() {
        // Arrange
        TempTournamentPhase temp = mock(TempTournamentPhase.class);

        List<SeasonPhaseGroup> currentGroups = List.of(mockPhaseGroupWithTournamentId(TournamentUtils.WORLD_CUP_ID));
        List<SeasonGroupPlayer> previousPlayers = List.of(mockPlayer(101L, 10, 1));
        List<SeasonGroupPlayer> expected = List.of(mockPlayer(102L, 11, 1));

        try (var mockedUtils = mockStatic(GroupPlayerUtils.class, CALLS_REAL_METHODS)) {
            mockedUtils.when(() -> GroupPlayerUtils.buildGroupPlayersForCup(
                            eq(currentGroups),
                            eq(previousPlayers),
                            eq(temp)))
                    .thenReturn(expected);

            // Act
            var result = GroupPlayerUtils.buildGroupPlayersForNextGroup(currentGroups, previousPlayers, temp);

            // Assert
            assertEquals(expected, result);
            mockedUtils.verify(() -> GroupPlayerUtils.buildGroupPlayersForCup(
                    eq(currentGroups),
                    eq(previousPlayers),
                    eq(temp)), times(1));
        }
    }

    @Test
    void buildGroupPlayersForNextGroup_continentalCupTournament_callsBuildGroupPlayersForCup() {
        // Arrange
        TempTournamentPhase temp = mock(TempTournamentPhase.class);

        List<SeasonPhaseGroup> currentGroups = List.of(mockPhaseGroupWithTournamentId(TournamentUtils.CONTINENTAL_CUP_ID));
        List<SeasonGroupPlayer> previousPlayers = List.of(mockPlayer(101L, 10, 1));
        List<SeasonGroupPlayer> expected = List.of(mockPlayer(102L, 11, 1));

        try (var mockedUtils = mockStatic(GroupPlayerUtils.class, CALLS_REAL_METHODS)) {
            mockedUtils.when(() -> GroupPlayerUtils.buildGroupPlayersForCup(
                            eq(currentGroups),
                            eq(previousPlayers),
                            eq(temp)))
                    .thenReturn(expected);

            // Act
            var result = GroupPlayerUtils.buildGroupPlayersForNextGroup(currentGroups, previousPlayers, temp);

            // Assert
            assertEquals(expected, result);
            mockedUtils.verify(() -> GroupPlayerUtils.buildGroupPlayersForCup(
                    eq(currentGroups),
                    eq(previousPlayers),
                    eq(temp)), times(1));
        }
    }

    @Test
    void buildGroupPlayersForNextGroup_cupOfNationsTournament_callsBuildGroupPlayersForProgressiveTournament() {
        // Arrange
        TempTournamentPhase temp = mock(TempTournamentPhase.class);

        List<SeasonPhaseGroup> currentGroups = List.of(mockPhaseGroupWithTournamentId(TournamentUtils.CUP_OF_NATIONS_ID));
        List<SeasonGroupPlayer> previousPlayers = List.of(mockPlayer(101L, 10, 1));
        List<SeasonGroupPlayer> expected = List.of(mockPlayer(102L, 11, 1));

        try (var mockedUtils = mockStatic(GroupPlayerUtils.class, CALLS_REAL_METHODS)) {
            mockedUtils.when(() -> GroupPlayerUtils.buildGroupPlayersForProgressiveTournament(any(), any(), any()))
                    .thenReturn(expected);

            // Act
            var result = GroupPlayerUtils.buildGroupPlayersForNextGroup(currentGroups, previousPlayers, temp);

            // Assert
            assertEquals(expected, result);
            mockedUtils.verify(() -> GroupPlayerUtils.buildGroupPlayersForProgressiveTournament(currentGroups, previousPlayers, temp));
        }
    }

    @Test
    void buildGroupPlayersForNextGroup_fourthChallengeTournament_callsBuildGroupPlayersForNextFourthChallengePhase() {
        // Arrange
        TempTournamentPhase temp = mock(TempTournamentPhase.class);

        List<SeasonPhaseGroup> currentGroups = List.of(mockPhaseGroupWithTournamentId(TournamentUtils.FOURTH_CHALLENGE_ID));
        List<SeasonGroupPlayer> previousPlayers = List.of(mockPlayer(101L, 10, 1));
        List<SeasonGroupPlayer> expected = List.of(mockPlayer(102L, 11, 1));

        try (var mockedUtils = mockStatic(GroupPlayerUtils.class, CALLS_REAL_METHODS)) {
            mockedUtils.when(() -> GroupPlayerUtils.buildGroupPlayersForNextFourthChallengePhase(any(), any(), any()))
                    .thenReturn(expected);

            // Act
            var result = GroupPlayerUtils.buildGroupPlayersForNextGroup(currentGroups, previousPlayers, temp);

            // Assert
            assertEquals(expected, result);
            mockedUtils.verify(() -> GroupPlayerUtils.buildGroupPlayersForNextFourthChallengePhase(currentGroups, previousPlayers, temp));
        }
    }

    @Test
    void buildGroupPlayersForNextGroup_unsupportedTournament_returnsEmptyList() {
        // Arrange
        TempTournamentPhase temp = mock(TempTournamentPhase.class);

        List<SeasonPhaseGroup> currentGroups = List.of(mockPhaseGroupWithTournamentId(999)); // Unknown tournament ID
        List<SeasonGroupPlayer> previousPlayers = List.of(mockPlayer(101L, 10, 1));

        // Act
        var result = GroupPlayerUtils.buildGroupPlayersForNextGroup(currentGroups, previousPlayers, temp);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void buildGroupPlayersForNextGroup_integrationTest_correctBehavior() {
        // Arrange
        TempTournamentPhase temp = mock(TempTournamentPhase.class);

        List<SeasonPhaseGroup> currentGroups = List.of(mockPhaseGroupWithTournamentId(TournamentUtils.DERBY_ID));
        List<SeasonGroupPlayer> previousPlayers = new ArrayList<>();
        previousPlayers.add(mockPlayer(101L, 10, 1)); // Winner from group 10
        previousPlayers.add(mockPlayer(102L, 11, 1)); // Winner from group 11

        // Act
        try (var mockedUtils = mockStatic(GroupPlayerUtils.class, CALLS_REAL_METHODS)) {
            mockedUtils.when(() -> GroupPlayerUtils.buildGroupPlayersForNextKnockOutRound(any(), any()))
                    .thenCallRealMethod();

            var result = GroupPlayerUtils.buildGroupPlayersForNextGroup(currentGroups, previousPlayers, temp);

            // Assert
            assertNotNull(result);
            mockedUtils.verify(() -> GroupPlayerUtils.buildGroupPlayersForNextKnockOutRound(currentGroups, previousPlayers));
        }
    }

    // Helper methods


    @Test
    void buildGroupPlayersForCup_nullPhaseId_throwsNpe() {
        // Arrange
        TempTournamentPhase temp = mock(TempTournamentPhase.class);
        when(temp.phaseId()).thenReturn(null); // Ensure phaseId is null

        List<SeasonPhaseGroup> currentGroups = List.of(mockPhaseGroup(1)); // Use valid phase group
        List<SeasonGroupPlayer> previousPlayers = List.of(mockPlayer(101L, 10, 1));

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GroupPlayerUtils.buildGroupPlayersForCup(currentGroups, previousPlayers, temp));
    }

    @Test
    void buildGroupPlayersForCup_emptyCurrentGroups_returnsEmptyList() {
        // Arrange
        TempTournamentPhase temp = mock(TempTournamentPhase.class);
        when(temp.phaseId()).thenReturn(1);

        List<SeasonPhaseGroup> currentGroups = Collections.emptyList();
        List<SeasonGroupPlayer> previousPlayers = List.of(mockPlayer(101L, 10, 1));

        // Act
        List<SeasonGroupPlayer> result = GroupPlayerUtils.buildGroupPlayersForCup(currentGroups, previousPlayers, temp);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void buildGroupPlayersForCup_phaseIdIsFirstKO_callsBuildGroupPlayersFromGroupToKnockOut() {
        // Arrange
        TempTournamentPhase temp = mock(TempTournamentPhase.class);
        when(temp.phaseId()).thenReturn(GroupPlayerUtils.CUP_FIRST_KO_PHASE_ID); // First KO phase ID

        List<SeasonPhaseGroup> currentGroups = List.of(mockPhaseGroup(1));
        List<SeasonGroupPlayer> previousPlayers = List.of(mockPlayer(101L, 10, 1));
        List<SeasonGroupPlayer> expected = List.of(mockPlayer(102L, 11, 1));

        try (var mockedUtils = mockStatic(GroupPlayerUtils.class, CALLS_REAL_METHODS)) {
            mockedUtils.when(() -> GroupPlayerUtils.buildGroupPlayersFromGroupToKnockOut(
                            eq(currentGroups),
                            eq(previousPlayers),
                            eq(temp)))
                    .thenReturn(expected);

            // Act
            var result = GroupPlayerUtils.buildGroupPlayersForCup(currentGroups, previousPlayers, temp);

            // Assert
            assertEquals(expected, result);
            mockedUtils.verify(() -> GroupPlayerUtils.buildGroupPlayersFromGroupToKnockOut(
                    eq(currentGroups),
                    eq(previousPlayers),
                    eq(temp)), times(1));
        }
    }

    @Test
    void buildGroupPlayersForCup_phaseIdIsNotFirstKO_callsBuildGroupPlayersForNextKnockOutRound() {
        // Arrange
        TempTournamentPhase temp = mock(TempTournamentPhase.class);
        when(temp.phaseId()).thenReturn(GroupPlayerUtils.CUP_FIRST_KO_PHASE_ID + 1); // Not the first KO phase

        List<SeasonPhaseGroup> currentGroups = List.of(mockPhaseGroup(1));
        List<SeasonGroupPlayer> previousPlayers = List.of(mockPlayer(101L, 10, 1));
        List<SeasonGroupPlayer> expected = List.of(mockPlayer(102L, 11, 1));

        try (var mockedUtils = mockStatic(GroupPlayerUtils.class, CALLS_REAL_METHODS)) {
            mockedUtils.when(() -> GroupPlayerUtils.buildGroupPlayersForNextKnockOutRound(
                            eq(currentGroups),
                            eq(previousPlayers)))
                    .thenReturn(expected);

            // Act
            var result = GroupPlayerUtils.buildGroupPlayersForCup(currentGroups, previousPlayers, temp);

            // Assert
            assertEquals(expected, result);
            mockedUtils.verify(() -> GroupPlayerUtils.buildGroupPlayersForNextKnockOutRound(
                    eq(currentGroups),
                    eq(previousPlayers)), times(1));
        }
    }

    @Test
    void buildGroupPlayersForCup_integrationTest_correctBehavior() {
        // Arrange
        TempTournamentPhase temp = mock(TempTournamentPhase.class);
        List<SeasonPhaseGroup> currentGroups = List.of(mockPhaseGroup(3));
        List<SeasonGroupPlayer> previousPlayers = new ArrayList<>();
        previousPlayers.add(mockPlayer(101L, 10, 1)); // winner from previous group 10
        previousPlayers.add(mockPlayer(102L, 11, 1)); // winner from previous group 11

        // Act
        var result = GroupPlayerUtils.buildGroupPlayersForCup(currentGroups, previousPlayers, temp);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
    }


    @Test
    @SuppressWarnings("ConstantConditions")
    void buildGroupPlayersForNextKnockOutRound_nullCurrentGroups_throwsNpe() {
        // Arrange
        List<SeasonGroupPlayer> previousGroupPlayers = List.of(mockNextRoundWinner(101L, 10));

        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> GroupPlayerUtils.buildGroupPlayersForNextKnockOutRound(null, previousGroupPlayers));
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void buildGroupPlayersForNextKnockOutRound_nullPreviousPlayers_throwsNpe() {
        // Arrange
        List<SeasonPhaseGroup> currentGroups = List.of(mockNextRoundGroup(0));

        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> GroupPlayerUtils.buildGroupPlayersForNextKnockOutRound(currentGroups, null));
    }

    @Test
    void buildGroupPlayersForNextKnockOutRound_emptyCurrentGroups_returnsEmpty() {
        // Arrange
        List<SeasonPhaseGroup> currentGroups = List.of();
        List<SeasonGroupPlayer> previousGroupPlayers = List.of(mockNextRoundWinner(101L, 10));

        // Act
        var result = GroupPlayerUtils.buildGroupPlayersForNextKnockOutRound(currentGroups, previousGroupPlayers);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildGroupPlayersForNextKnockOutRound_emptyPreviousPlayers_returnsEmpty() {
        // Arrange
        List<SeasonPhaseGroup> currentGroups = List.of(mockNextRoundGroup(0), mockNextRoundGroup(1));
        List<SeasonGroupPlayer> previousGroupPlayers = List.of();

        // Act
        var result = GroupPlayerUtils.buildGroupPlayersForNextKnockOutRound(currentGroups, previousGroupPlayers);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildGroupPlayersForNextKnockOutRound_noWinners_returnsEmpty() {
        // Arrange
        List<SeasonPhaseGroup> currentGroups = List.of(mockNextRoundGroup(0), mockNextRoundGroup(1));
        List<SeasonGroupPlayer> previousGroupPlayers = List.of(
                mockNextRoundPlayer(301L, 10, 2),
                mockNextRoundPlayer(302L, 10, 3),
                mockNextRoundPlayer(303L, 11, 2),
                mockNextRoundPlayer(304L, 11, 3)
        );

        // Act
        var result = GroupPlayerUtils.buildGroupPlayersForNextKnockOutRound(currentGroups, previousGroupPlayers);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildGroupPlayersForNextKnockOutRound_basicSeeding_correctOrder() {
        // Arrange
        List<SeasonPhaseGroup> currentGroups = List.of(mockNextRoundGroup(0), mockNextRoundGroup(1));
        // Winners from previous groups 10 and 11; sorted by previous groupId:
        // winners = [101,103,102,104]
        List<SeasonGroupPlayer> previousGroupPlayers = List.of(
                mockNextRoundWinner(101L, 10),
                mockNextRoundWinner(102L, 11),
                mockNextRoundWinner(103L, 10),
                mockNextRoundWinner(104L, 11),
                mockNextRoundPlayer(105L, 10, 2),
                mockNextRoundPlayer(106L, 11, 2)
        );

        // Act
        var result = new ArrayList<>(GroupPlayerUtils.buildGroupPlayersForNextKnockOutRound(currentGroups, previousGroupPlayers));

        // Assert
        assertEquals(4, result.size());
        // Seeding with 2 groups over sorted winners [101,103,102,104] gives:
        // group 0 -> idx 0,2 => [101,102], group 1 -> idx 1,3 => [103,104]
        assertEquals(101L, result.get(0).playerId());
        assertEquals(102L, result.get(1).playerId());
        assertEquals(103L, result.get(2).playerId());
        assertEquals(104L, result.get(3).playerId());
        assertSame(currentGroups.get(0), result.get(0).group());
        assertSame(currentGroups.get(0), result.get(1).group());
        assertSame(currentGroups.get(1), result.get(2).group());
        assertSame(currentGroups.get(1), result.get(3).group());
    }

    @Test
    void buildGroupPlayersForNextKnockOutRound_moreWinnersThanGroups_correctSeeding() {
        // Arrange
        List<SeasonPhaseGroup> currentGroups = List.of(mockNextRoundGroup(0), mockNextRoundGroup(1), mockNextRoundGroup(2));
        // Using ascending groupIds to preserve the original order after sorting:
        // winner list order -> [200,201,202,203,204,205,206]
        List<SeasonGroupPlayer> previousGroupPlayers = List.of(
                mockNextRoundWinner(200L, 20),
                mockNextRoundWinner(201L, 21),
                mockNextRoundWinner(202L, 22),
                mockNextRoundWinner(203L, 23),
                mockNextRoundWinner(204L, 24),
                mockNextRoundWinner(205L, 25),
                mockNextRoundWinner(206L, 26)
        );

        // Act
        var result = new ArrayList<>(GroupPlayerUtils.buildGroupPlayersForNextKnockOutRound(currentGroups, previousGroupPlayers));

        // Assert
        assertEquals(7, result.size());
        // Seeding with 3 groups: g0 idx 0,3,6 => [200,203,206], g1 idx 1,4 => [201,204], g2 idx 2,5 => [202,205]
        assertEquals(200L, result.get(0).playerId());
        assertEquals(203L, result.get(1).playerId());
        assertEquals(206L, result.get(2).playerId());
        assertEquals(201L, result.get(3).playerId());
        assertEquals(204L, result.get(4).playerId());
        assertEquals(202L, result.get(5).playerId());
        assertEquals(205L, result.get(6).playerId());
        assertSame(currentGroups.getFirst(), result.get(0).group());
        assertSame(currentGroups.getFirst(), result.get(1).group());
        assertSame(currentGroups.getFirst(), result.get(2).group());
        assertSame(currentGroups.get(1), result.get(3).group());
        assertSame(currentGroups.get(1), result.get(4).group());
        assertSame(currentGroups.get(2), result.get(5).group());
        assertSame(currentGroups.get(2), result.get(6).group());
    }

    @Test
    void buildGroupPlayersForNextKnockOutRound_lessWinnersThanGroups_assignsOnlyAvailable() {
        // Arrange
        List<SeasonPhaseGroup> currentGroups = List.of(mockNextRoundGroup(0), mockNextRoundGroup(1), mockNextRoundGroup(2));
        List<SeasonGroupPlayer> previousGroupPlayers = List.of(mockNextRoundWinner(999L, 7));

        // Act
        var result = new ArrayList<>(GroupPlayerUtils.buildGroupPlayersForNextKnockOutRound(currentGroups, previousGroupPlayers));

        // Assert
        assertEquals(1, result.size());
        assertEquals(999L, result.getFirst().playerId());
        assertSame(currentGroups.getFirst(), result.getFirst().group());
    }

    @Test
    void buildGroupPlayersForNextKnockOutRound_mixedPositions_onlyWinnersPromoted() {
        // Arrange
        List<SeasonPhaseGroup> currentGroups = List.of(mockNextRoundGroup(0), mockNextRoundGroup(1));
        List<SeasonGroupPlayer> previousGroupPlayers = List.of(
                mockNextRoundWinner(301L, 30),
                mockNextRoundPlayer(302L, 30, 2),
                mockNextRoundWinner(303L, 31),
                mockNextRoundPlayer(304L, 31, 2)
        );

        // Act
        var result = GroupPlayerUtils.buildGroupPlayersForNextKnockOutRound(currentGroups, previousGroupPlayers);

        // Assert
        assertEquals(2, result.size());
        assertEquals(301L, result.get(0).playerId());
        assertEquals(303L, result.get(1).playerId());
    }

    @Test
    void buildGroupPlayersForNextKnockOutRound_returnsNewInstances_mappedToCurrentGroups() {
        // Arrange
        var g0 = mockNextRoundGroup(0);
        var g1 = mockNextRoundGroup(1);
        List<SeasonPhaseGroup> currentGroups = List.of(g0, g1);

        var prev0 = mockNextRoundWinner(401L, 10);
        var prev1 = mockNextRoundWinner(402L, 11);
        List<SeasonGroupPlayer> previousGroupPlayers = List.of(prev0, prev1);

        // Act
        var result = GroupPlayerUtils.buildGroupPlayersForNextKnockOutRound(currentGroups, previousGroupPlayers);

        // Assert
        assertEquals(2, result.size());
        // New instances (different from previous)
        result.forEach(r -> {
            assertNotSame(prev0, r);
            assertNotSame(prev1, r);
        });
        // Assigned to new groups
        assertEquals(g0, result.get(0).group());
        assertEquals(g1, result.get(1).group());
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void createSeedingPlayersForNextKnockOutRound_nullPhaseGroups_throwsNpe() {
        // Arrange
        List<SeasonGroupPlayer> players = List.of(mockPlayer_for_createSeedingPlayersForNextKnockOutRound(1));

        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> GroupPlayerUtils.createSeedingPlayersForNextKnockOutRound(null, players));
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void createSeedingPlayersForNextKnockOutRound_nullPlayers_throwsNpe() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of(mockGroup_for_createSeedingPlayersForNextKnockOutRound(0));

        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> GroupPlayerUtils.createSeedingPlayersForNextKnockOutRound(phaseGroups, null));
    }

    @Test
    void createSeedingPlayersForNextKnockOutRound_emptyPhaseGroups_returnsEmpty() {
        // Arrange
        List<SeasonPhaseGroup> phaseGroups = List.of();
        List<SeasonGroupPlayer> players = List.of(mockPlayer_for_createSeedingPlayersForNextKnockOutRound(1001));

        // Act
        var result = GroupPlayerUtils.createSeedingPlayersForNextKnockOutRound(phaseGroups, players);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createSeedingPlayersForNextKnockOutRound_emptyPlayers_returnsEmpty() {
        // Arrange
        List<SeasonPhaseGroup> groups = List.of(mockGroup_for_createSeedingPlayersForNextKnockOutRound(0),
                mockGroup_for_createSeedingPlayersForNextKnockOutRound(1));
        List<SeasonGroupPlayer> players = List.of();

        // Act
        var result = GroupPlayerUtils.createSeedingPlayersForNextKnockOutRound(groups, players);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void createSeedingPlayersForNextKnockOutRound_basicSeeding_correctOrder() {
        // Arrange
        List<SeasonPhaseGroup> groups = List.of(mockGroup_for_createSeedingPlayersForNextKnockOutRound(0),
                mockGroup_for_createSeedingPlayersForNextKnockOutRound(1));
        List<SeasonGroupPlayer> players = List.of(
                mockPlayer_for_createSeedingPlayersForNextKnockOutRound(101),
                mockPlayer_for_createSeedingPlayersForNextKnockOutRound(102),
                mockPlayer_for_createSeedingPlayersForNextKnockOutRound(103),
                mockPlayer_for_createSeedingPlayersForNextKnockOutRound(104)
        );

        // Act
        var result = new ArrayList<>(GroupPlayerUtils.createSeedingPlayersForNextKnockOutRound(groups, players));

        // Assert
        assertEquals(4, result.size());
        // Expected order by algorithm: group 0 -> [101, 103], group 1 -> [102, 104]
        assertEquals(101L, result.get(0).playerId());
        assertEquals(103L, result.get(1).playerId());
        assertEquals(102L, result.get(2).playerId());
        assertEquals(104L, result.get(3).playerId());
        assertSame(groups.get(0), result.get(0).group());
        assertSame(groups.get(0), result.get(1).group());
        assertSame(groups.get(1), result.get(2).group());
        assertSame(groups.get(1), result.get(3).group());
    }

    @Test
    void createSeedingPlayersForNextKnockOutRound_morePlayersThanGroups_correctSeeding() {
        // Arrange
        List<SeasonPhaseGroup> groups = List.of(mockGroup_for_createSeedingPlayersForNextKnockOutRound(0),
                mockGroup_for_createSeedingPlayersForNextKnockOutRound(1),
                mockGroup_for_createSeedingPlayersForNextKnockOutRound(2));
        List<SeasonGroupPlayer> players = List.of(
                mockPlayer_for_createSeedingPlayersForNextKnockOutRound(200),
                mockPlayer_for_createSeedingPlayersForNextKnockOutRound(201),
                mockPlayer_for_createSeedingPlayersForNextKnockOutRound(202),
                mockPlayer_for_createSeedingPlayersForNextKnockOutRound(203),
                mockPlayer_for_createSeedingPlayersForNextKnockOutRound(204),
                mockPlayer_for_createSeedingPlayersForNextKnockOutRound(205),
                mockPlayer_for_createSeedingPlayersForNextKnockOutRound(206)
        );

        // Act
        var result = new ArrayList<>(GroupPlayerUtils.createSeedingPlayersForNextKnockOutRound(groups, players));

        // Assert
        assertEquals(7, result.size());
        // Expected order: g0 -> [200,203,206], g1 -> [201,204], g2 -> [202,205]
        assertEquals(200L, result.get(0).playerId());
        assertEquals(203L, result.get(1).playerId());
        assertEquals(206L, result.get(2).playerId());
        assertEquals(201L, result.get(3).playerId());
        assertEquals(204L, result.get(4).playerId());
        assertEquals(202L, result.get(5).playerId());
        assertEquals(205L, result.get(6).playerId());
        assertSame(groups.getFirst(), result.get(0).group());
        assertSame(groups.get(0), result.get(1).group());
        assertSame(groups.get(0), result.get(2).group());
        assertSame(groups.get(1), result.get(3).group());
        assertSame(groups.get(1), result.get(4).group());
        assertSame(groups.get(2), result.get(5).group());
        assertSame(groups.get(2), result.get(6).group());
    }

    @Test
    void createSeedingPlayersForNextKnockOutRound_lessPlayersThanGroups_assignsOnlyAvailablePlayers() {
        // Arrange
        List<SeasonPhaseGroup> groups = List.of(mockGroup_for_createSeedingPlayersForNextKnockOutRound(0),
                mockGroup_for_createSeedingPlayersForNextKnockOutRound(1),
                mockGroup_for_createSeedingPlayersForNextKnockOutRound(2));
        List<SeasonGroupPlayer> players = List.of(mockPlayer_for_createSeedingPlayersForNextKnockOutRound(999));

        // Act
        var result = new ArrayList<>(GroupPlayerUtils.createSeedingPlayersForNextKnockOutRound(groups, players));

        // Assert
        assertEquals(1, result.size());
        assertEquals(999L, result.getFirst().playerId());
        assertSame(groups.getFirst(), result.getFirst().group());
    }

    @Test
    void buildGroupPlayersFromGroupToKnockOut_validInput_returnsCorrectPairings() {
        // Arrange
        SeasonPhaseGroup group1 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        SeasonPhaseGroup group2 = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        when(group1.groupId()).thenReturn(1);
        when(group2.groupId()).thenReturn(2);
        when(group1.gameSave()).thenReturn(mock(GameSave.class));
        when(group1.season()).thenReturn(mock(GameSaveSeason.class));
        when(group1.tournament()).thenReturn(mock(SeasonTournament.class));
        when(group1.phase()).thenReturn(mock(SeasonTournamentPhase.class));
        when(group2.gameSave()).thenReturn(mock(GameSave.class));
        when(group2.season()).thenReturn(mock(GameSaveSeason.class));
        when(group2.tournament()).thenReturn(mock(SeasonTournament.class));
        when(group2.phase()).thenReturn(mock(SeasonTournamentPhase.class));

        List<SeasonPhaseGroup> currentGroups = List.of(group1, group2);

        GameSavePlayer player1 = mock(GameSavePlayer.class);
        GameSavePlayer player2 = mock(GameSavePlayer.class);
        GameSavePlayer player3 = mock(GameSavePlayer.class);
        GameSavePlayer player4 = mock(GameSavePlayer.class);
        when(player1.playerId()).thenReturn(101L);
        when(player2.playerId()).thenReturn(102L);
        when(player3.playerId()).thenReturn(103L);
        when(player4.playerId()).thenReturn(104L);

        SeasonPhaseGroup prevGroup1 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup prevGroup2 = mock(SeasonPhaseGroup.class);
        when(prevGroup1.groupId()).thenReturn(10);
        when(prevGroup2.groupId()).thenReturn(11);

        SeasonGroupPlayer prevPlayer1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer prevPlayer2 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer prevPlayer3 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer prevPlayer4 = mock(SeasonGroupPlayer.class);

        when(prevPlayer1.gameSavePlayer()).thenReturn(player1);
        when(prevPlayer2.gameSavePlayer()).thenReturn(player2);
        when(prevPlayer3.gameSavePlayer()).thenReturn(player3);
        when(prevPlayer4.gameSavePlayer()).thenReturn(player4);
        when(prevPlayer1.playerId()).thenReturn(101L);
        when(prevPlayer2.playerId()).thenReturn(102L);
        when(prevPlayer3.playerId()).thenReturn(103L);
        when(prevPlayer4.playerId()).thenReturn(104L);
        when(prevPlayer1.groupId()).thenReturn(10);
        when(prevPlayer2.groupId()).thenReturn(10);
        when(prevPlayer3.groupId()).thenReturn(11);
        when(prevPlayer4.groupId()).thenReturn(11);
        when(prevPlayer1.position()).thenReturn(1);
        when(prevPlayer2.position()).thenReturn(2);
        when(prevPlayer3.position()).thenReturn(1);
        when(prevPlayer4.position()).thenReturn(2);

        List<SeasonGroupPlayer> previousGroupPlayers = List.of(prevPlayer1, prevPlayer2, prevPlayer3, prevPlayer4);

        TempTournamentPhase previousTempPhase = mock(TempTournamentPhase.class);
        when(previousTempPhase.promotionPosition()).thenReturn(2);

        // Act
        List<SeasonGroupPlayer> result = GroupPlayerUtils.buildGroupPlayersFromGroupToKnockOut(
                currentGroups, previousGroupPlayers, previousTempPhase);

        // Assert
        assertEquals(4, result.size());

        // First group, first player (highest seeded)
        assertEquals(101L, result.get(0).playerId());
        // First group, second player (lowest seeded)
        assertEquals(104L, result.get(1).playerId());
        // Second group, first player (second highest seeded)
        assertEquals(102L, result.get(2).playerId());
        // Second group, second player (second lowest seeded)
        assertEquals(103L, result.get(3).playerId());

        assertEquals(group1, result.get(0).group());
        assertEquals(group1, result.get(1).group());
        assertEquals(group2, result.get(2).group());
        assertEquals(group2, result.get(3).group());
    }


    @Test
    void buildGroupPlayersFromGroupToKnockOut_notPowerOfTwo_throwsException() {
        // Arrange
        List<SeasonPhaseGroup> currentGroups = List.of(mock(SeasonPhaseGroup.class));

        SeasonPhaseGroup prevGroup = mock(SeasonPhaseGroup.class);
        when(prevGroup.groupId()).thenReturn(1);

        SeasonGroupPlayer prevPlayer1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer prevPlayer2 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer prevPlayer3 = mock(SeasonGroupPlayer.class);

        when(prevPlayer1.group()).thenReturn(prevGroup);
        when(prevPlayer2.group()).thenReturn(prevGroup);
        when(prevPlayer3.group()).thenReturn(prevGroup);
        when(prevPlayer1.position()).thenReturn(1);
        when(prevPlayer2.position()).thenReturn(2);
        when(prevPlayer3.position()).thenReturn(3);

        List<SeasonGroupPlayer> previousGroupPlayers = List.of(prevPlayer1, prevPlayer2, prevPlayer3);

        TempTournamentPhase previousTempPhase = mock(TempTournamentPhase.class);
        when(previousTempPhase.promotionPosition()).thenReturn(3);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> GroupPlayerUtils.buildGroupPlayersFromGroupToKnockOut(
                        currentGroups, previousGroupPlayers, previousTempPhase)
        );

        assertTrue(exception.getMessage().contains("power of 2"));
    }

    @Test
    void buildGroupPlayersFromGroupToKnockOut_mismatchedGroupsAndPlayers_throwsException() {
        // Arrange
        SeasonPhaseGroup group1 = mock(SeasonPhaseGroup.class);
        when(group1.groupId()).thenReturn(1);
        List<SeasonPhaseGroup> currentGroups = List.of(group1);

        SeasonPhaseGroup prevGroup1 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup prevGroup2 = mock(SeasonPhaseGroup.class);
        when(prevGroup1.groupId()).thenReturn(10);
        when(prevGroup2.groupId()).thenReturn(11);

        SeasonGroupPlayer prevPlayer1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer prevPlayer2 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer prevPlayer3 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer prevPlayer4 = mock(SeasonGroupPlayer.class);

        when(prevPlayer1.group()).thenReturn(prevGroup1);
        when(prevPlayer2.group()).thenReturn(prevGroup1);
        when(prevPlayer3.group()).thenReturn(prevGroup2);
        when(prevPlayer4.group()).thenReturn(prevGroup2);
        when(prevPlayer1.position()).thenReturn(1);
        when(prevPlayer2.position()).thenReturn(2);
        when(prevPlayer3.position()).thenReturn(1);
        when(prevPlayer4.position()).thenReturn(2);

        List<SeasonGroupPlayer> previousGroupPlayers = List.of(prevPlayer1, prevPlayer2, prevPlayer3, prevPlayer4);

        TempTournamentPhase previousTempPhase = mock(TempTournamentPhase.class);
        when(previousTempPhase.promotionPosition()).thenReturn(2);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> GroupPlayerUtils.buildGroupPlayersFromGroupToKnockOut(
                        currentGroups, previousGroupPlayers, previousTempPhase)
        );

        assertTrue(exception.getMessage().contains("Number of groups"));
    }

    @Test
    void buildGroupPlayersFromGroupToKnockOut_emptyPreviousPlayers_returnsEmptyList() {
        // Arrange
        List<SeasonPhaseGroup> currentGroups = List.of();
        List<SeasonGroupPlayer> previousGroupPlayers = List.of();

        TempTournamentPhase previousTempPhase = mock(TempTournamentPhase.class);
        when(previousTempPhase.promotionPosition()).thenReturn(1);

        // Act
        List<SeasonGroupPlayer> result = GroupPlayerUtils.buildGroupPlayersFromGroupToKnockOut(
                currentGroups, previousGroupPlayers, previousTempPhase);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void buildGroupPlayersFromGroupToKnockOut_noPlayersQualified_returnsEmptyList() {
        // Arrange
        List<SeasonPhaseGroup> currentGroups = List.of();

        SeasonPhaseGroup prevGroup = mock(SeasonPhaseGroup.class);
        when(prevGroup.groupId()).thenReturn(1);

        SeasonGroupPlayer prevPlayer = mock(SeasonGroupPlayer.class);
        when(prevPlayer.group()).thenReturn(prevGroup);
        when(prevPlayer.position()).thenReturn(2);

        List<SeasonGroupPlayer> previousGroupPlayers = List.of(prevPlayer);

        TempTournamentPhase previousTempPhase = mock(TempTournamentPhase.class);
        when(previousTempPhase.promotionPosition()).thenReturn(1);

        // Act
        List<SeasonGroupPlayer> result = GroupPlayerUtils.buildGroupPlayersFromGroupToKnockOut(
                currentGroups, previousGroupPlayers, previousTempPhase);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void buildGroupPlayersFromGroupToKnockOut_largerTournament_correctSeeding() {
        // Arrange
        // Setup for 8 players, 4 groups in knockout phase
        List<SeasonPhaseGroup> currentGroups = createMockPhaseGroups();

        // Create 8 players from the previous phase (4 groups, 2 players from each group)
        List<SeasonGroupPlayer> previousPlayers = createPreviousPlayers();

        TempTournamentPhase previousTempPhase = mock(TempTournamentPhase.class);
        when(previousTempPhase.promotionPosition()).thenReturn(2);

        // Act
        List<SeasonGroupPlayer> result = GroupPlayerUtils.buildGroupPlayersFromGroupToKnockOut(
                currentGroups, previousPlayers, previousTempPhase);

        // Assert
        assertEquals(8, result.size());

        // Verify expected seeding pattern (1 vs 8, 4 vs 5, 3 vs 6, 2 vs 7)
        assertEquals(101L, result.get(0).playerId()); // 1st player from group 1
        assertEquals(108L, result.get(1).playerId()); // 2nd player from group 4
        assertEquals(102L, result.get(2).playerId()); // 1st player from group 3
        assertEquals(107L, result.get(3).playerId()); // 2nd player from group 2
        assertEquals(103L, result.get(4).playerId()); // 1st player from group 2
        assertEquals(106L, result.get(5).playerId()); // 2nd player from group 3
        assertEquals(104L, result.get(6).playerId()); // 1st player from group 4
        assertEquals(105L, result.get(7).playerId()); // 2nd player from group 1
    }

    // Helper methods for test setup
    private List<SeasonPhaseGroup> createMockPhaseGroups() {
        List<SeasonPhaseGroup> groups = new ArrayList<>();

        for (int i = 1; i <= 4; i++) {
            SeasonPhaseGroup group = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
            when(group.groupId()).thenReturn(i);
            when(group.gameSave()).thenReturn(mock(GameSave.class));
            when(group.season()).thenReturn(mock(GameSaveSeason.class));
            when(group.tournament()).thenReturn(mock(SeasonTournament.class));
            when(group.phase()).thenReturn(mock(SeasonTournamentPhase.class));
            groups.add(group);
        }


        return groups;
    }

    private List<SeasonGroupPlayer> createPreviousPlayers() {
        List<SeasonGroupPlayer> players = new ArrayList<>();
        int playerId = 101;

        for (int g = 1; g <= 4; g++) {
            SeasonPhaseGroup prevGroup = mock(SeasonPhaseGroup.class);
            when(prevGroup.groupId()).thenReturn(g);

            for (int p = 1; p <= 2; p++) {
                GameSavePlayer gsp = mock(GameSavePlayer.class);
                when(gsp.playerId()).thenReturn((long) playerId);

                SeasonGroupPlayer player = mock(SeasonGroupPlayer.class);
                when(player.gameSavePlayer()).thenReturn(gsp);
                when(player.playerId()).thenReturn((long) playerId);
                when(player.group()).thenReturn(prevGroup);
                when(player.groupId()).thenReturn(g);
                when(player.position()).thenReturn(p);

                players.add(player);
                playerId++;
            }
        }

        return players;
    }

    @Test
    void buildGroupPlayersForProgressiveTournament_validInput_returnsMergedAndSortedPlayers() {
        // Arrange
        // Two new groups for the progressive phase
        SeasonPhaseGroup newGroup1 = mockNextRoundGroup(1);
        SeasonPhaseGroup newGroup2 = mockNextRoundGroup(2);
        List<SeasonPhaseGroup> currentGroups = List.of(newGroup1, newGroup2);

        // Four previous groups, with 2 players qualifying from each
        List<SeasonGroupPlayer> previousPlayers = List.of(
                // Players from previous group 10
                mockPlayer(101L, 10, 1),
                mockPlayer(102L, 10, 2),
                mockPlayer(103L, 10, 3), // This player should not qualify
                // Players from previous group 11
                mockPlayer(104L, 11, 1),
                mockPlayer(105L, 11, 2),
                // Players from previous group 12
                mockPlayer(106L, 12, 1),
                mockPlayer(107L, 12, 2),
                // Players from previous group 13
                mockPlayer(108L, 13, 1),
                mockPlayer(109L, 13, 2)
        );

        TempTournamentPhase tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.promotionPosition()).thenReturn(2); // Top 2 players from each group are promoted

        // Act
        List<SeasonGroupPlayer> result = GroupPlayerUtils.buildGroupPlayersForProgressiveTournament(currentGroups, previousPlayers, tempPhase);

        // Assert
        // 4 groups * 2 promoted players = 8 total players
        assertEquals(8, result.size());

        // Group players by their new group ID and collect their player IDs into sets
        Map<Integer, Set<Long>> playersByGroupId = result.stream()
                .collect(Collectors.groupingBy(
                        SeasonGroupPlayer::groupId,
                        Collectors.mapping(SeasonGroupPlayer::playerId, Collectors.toSet())
                ));

        // Verify players in new group 1
        Set<Long> group1PlayerIds = playersByGroupId.getOrDefault(1, Collections.emptySet());
        assertEquals(Set.of(101L, 102L, 104L, 105L), group1PlayerIds, "Group 1 should contain the correct players.");

// Verify players in new group 2
        Set<Long> group2PlayerIds = playersByGroupId.getOrDefault(2, Collections.emptySet());
        assertEquals(Set.of(106L, 107L, 108L, 109L), group2PlayerIds, "Group 2 should contain the correct players.");

//        // Verify players from old groups 10 and 11 are merged into new group 1
//        assertTrue(result.stream().filter(p -> p.group().groupId() == 1).anyMatch(p -> p.playerId() == 101L));
//        assertTrue(result.stream().filter(p -> p.group().groupId() == 1).anyMatch(p -> p.playerId() == 102L));
//        assertTrue(result.stream().filter(p -> p.group().groupId() == 1).anyMatch(p -> p.playerId() == 104L));
//        assertTrue(result.stream().filter(p -> p.group().groupId() == 1).anyMatch(p -> p.playerId() == 105L));
//
//        // Verify players from old groups 12 and 13 are merged into new group 2
//        assertTrue(result.stream().filter(p -> p.group().groupId() == 2).anyMatch(p -> p.playerId() == 106L));
//        assertTrue(result.stream().filter(p -> p.group().groupId() == 2).anyMatch(p -> p.playerId() == 107L));
//        assertTrue(result.stream().filter(p -> p.group().groupId() == 2).anyMatch(p -> p.playerId() == 108L));
//        assertTrue(result.stream().filter(p -> p.group().groupId() == 2).anyMatch(p -> p.playerId() == 109L));

        // Verify a nonqualified player is not in the result
        assertFalse(result.stream().anyMatch(p -> p.playerId() == 103L));
    }

    @Test
    void buildGroupPlayersForProgressiveTournament_mismatchedGroupCounts_throwsIllegalArgumentException() {
        // Arrange
        // One new group
        SeasonPhaseGroup newGroup1 = mockPhaseGroup(1);
        List<SeasonPhaseGroup> currentGroups = List.of(newGroup1);

        // Four previous groups, which is not double the new group count
        List<SeasonGroupPlayer> previousPlayers = List.of(
                mockPlayer(101L, 10, 1),
                mockPlayer(102L, 11, 1),
                mockPlayer(103L, 12, 1),
                mockPlayer(104L, 13, 1)
        );

        TempTournamentPhase tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.promotionPosition()).thenReturn(1);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                GroupPlayerUtils.buildGroupPlayersForProgressiveTournament(currentGroups, previousPlayers, tempPhase)
        );

        assertTrue(exception.getMessage().contains("Number of new groups (1) should be half the number of qualified groups (4)"));
    }

    @Test
    void buildGroupPlayersForProgressiveTournament_noQualifiedPlayers_returnsEmptyList() {
        // Arrange
        SeasonPhaseGroup newGroup1 = mockPhaseGroup(1);
        List<SeasonPhaseGroup> currentGroups = List.of(newGroup1);

        List<SeasonGroupPlayer> previousPlayers = List.of(
                mockPlayer(101L, 10, 2),
                mockPlayer(102L, 11, 3)
        );

        TempTournamentPhase tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.promotionPosition()).thenReturn(1); // No players are in position 1 or better

        // Act & Assert
        // Validation will fail because qualified groups (0) are not double new groups (1)
        assertThrows(IllegalArgumentException.class, () ->
                GroupPlayerUtils.buildGroupPlayersForProgressiveTournament(currentGroups, previousPlayers, tempPhase)
        );
    }

    @Test
    void buildGroupPlayersForProgressiveTournament_emptyPreviousPlayers_throwsException() {
        // Arrange
        SeasonPhaseGroup newGroup1 = mockPhaseGroup(1);
        List<SeasonPhaseGroup> currentGroups = List.of(newGroup1);
        List<SeasonGroupPlayer> previousPlayers = Collections.emptyList();
        TempTournamentPhase tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.promotionPosition()).thenReturn(1);

        // Act & Assert
        // Validation fails: qualified groups (0) != 2 * new groups (1)
        assertThrows(IllegalArgumentException.class, () ->
                GroupPlayerUtils.buildGroupPlayersForProgressiveTournament(currentGroups, previousPlayers, tempPhase)
        );
    }

    @Test
    void buildGroupPlayersForProgressiveTournament_emptyCurrentGroups_returnsEmptyListAndDoesNotThrow() {
        // Arrange
        List<SeasonPhaseGroup> currentGroups = Collections.emptyList();
        List<SeasonGroupPlayer> previousPlayers = List.of(
                mockPlayer(101L, 10, 1),
                mockPlayer(102L, 11, 1)
        );
        TempTournamentPhase tempPhase = mock(TempTournamentPhase.class);
        when(tempPhase.promotionPosition()).thenReturn(1);

        // Act
        GroupPlayerUtils.buildGroupPlayersForProgressiveTournament(currentGroups, previousPlayers, tempPhase);

        // Assert
        // Validation passes because 0 * 2 == 2 is false, but if there are no new groups, the loop doesn't run.
        // The validation should be `newGroupCount * 2 != qualifiedGroupCount`.
        // With 0 new groups and 2 qualified groups, it throws.
        // If we had 0 qualified groups, it would pass and return empty.
        // Let's test the case where it returns empty.
        List<SeasonGroupPlayer> emptyPrevious = Collections.emptyList();
        List<SeasonGroupPlayer> emptyResult = GroupPlayerUtils.buildGroupPlayersForProgressiveTournament(currentGroups, emptyPrevious, tempPhase);

        assertTrue(emptyResult.isEmpty());
    }

    @Test
    void createGroupPlayersFromGameSavePlayer_validInput_returnsMappedPlayers() {
        // Arrange
        SeasonPhaseGroup newGroup = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        GameSavePlayer gsp1 = mock(GameSavePlayer.class);
        GameSavePlayer gsp2 = mock(GameSavePlayer.class);
        SeasonGroupPlayer oldPlayer1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer oldPlayer2 = mock(SeasonGroupPlayer.class);
        when(oldPlayer1.gameSavePlayer()).thenReturn(gsp1);
        when(oldPlayer2.gameSavePlayer()).thenReturn(gsp2);
        List<SeasonGroupPlayer> oldPlayers = List.of(oldPlayer1, oldPlayer2);

        SeasonGroupPlayer newPlayer1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer newPlayer2 = mock(SeasonGroupPlayer.class);

        try (MockedStatic<GroupPlayerUtils> mockedUtils = mockStatic(GroupPlayerUtils.class, CALLS_REAL_METHODS)) {
            mockedUtils.when(() -> GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(newGroup, gsp1)).thenReturn(newPlayer1);
            mockedUtils.when(() -> GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(newGroup, gsp2)).thenReturn(newPlayer2);

            // Act
            Collection<SeasonGroupPlayer> result = GroupPlayerUtils.createGroupPlayersFromGameSavePlayer(newGroup, oldPlayers);

            // Assert
            assertNotNull(result);
            assertEquals(2, result.size());
            assertTrue(result.containsAll(List.of(newPlayer1, newPlayer2)));
            mockedUtils.verify(() -> GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(newGroup, gsp1), times(1));
            mockedUtils.verify(() -> GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(newGroup, gsp2), times(1));
        }
    }

    @Test
    void createGroupPlayersFromGameSavePlayer_emptyPlayerList_returnsEmptyCollection() {
        // Arrange
        SeasonPhaseGroup newGroup = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        List<SeasonGroupPlayer> oldPlayers = Collections.emptyList();

        // Act
        Collection<SeasonGroupPlayer> result = GroupPlayerUtils.createGroupPlayersFromGameSavePlayer(newGroup, oldPlayers);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void createGroupPlayersFromGameSavePlayer_nullGroup_throwsException() {
        // Arrange
        SeasonGroupPlayer oldPlayer = mock(SeasonGroupPlayer.class);
        when(oldPlayer.gameSavePlayer()).thenReturn(mock(GameSavePlayer.class));
        List<SeasonGroupPlayer> oldPlayers = List.of(oldPlayer);

        try (MockedStatic<GroupPlayerUtils> mockedUtils = mockStatic(GroupPlayerUtils.class, CALLS_REAL_METHODS)) {
            // This setup ensures that the inner method throws an exception when the group is null.
            mockedUtils.when(() -> GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(isNull(), any(GameSavePlayer.class)))
                    .thenThrow(new NullPointerException("Group cannot be null"));

            // Act & Assert
            assertThrows(NullPointerException.class, () -> GroupPlayerUtils.createGroupPlayersFromGameSavePlayer(null, oldPlayers));
        }
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void createGroupPlayersFromGameSavePlayer_nullPlayerList_throwsNullPointerException() {
        // Arrange
        SeasonPhaseGroup newGroup = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);

        // Act & Assert
        assertThrows(NullPointerException.class, () -> GroupPlayerUtils.createGroupPlayersFromGameSavePlayer(newGroup, null));
    }

    @Test
    void buildGroupPlayersForNextFourthChallengePhase_validInputs_returnsDistributedPlayers() {
        // Arrange
        TempTournamentPhase previousTempPhase = mock(TempTournamentPhase.class);
        when(previousTempPhase.promotionPosition()).thenReturn(2);

        // Create 4 new groups, each with a size of 2
        List<SeasonPhaseGroup> currentGroups = new ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            SeasonPhaseGroup group = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
            when(group.phase().groupsSize()).thenReturn(2);
            when(group.groupId()).thenReturn(i);
            currentGroups.add(group);
        }

        // Create 10 previous players, 8 of whom will qualify
        List<SeasonGroupPlayer> previousGroupPlayers = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            previousGroupPlayers.add(mockPlayer(100L + i, 1, i <= 8 ? 1 : 3));
        }

        // Mock the static method call to return a predictable object
        try (MockedStatic<GroupPlayerUtils> mocked = mockStatic(GroupPlayerUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(any(SeasonPhaseGroup.class), any(GameSavePlayer.class)))
                    .thenAnswer(invocation -> {
                        SeasonPhaseGroup group = invocation.getArgument(0);
                        GameSavePlayer player = invocation.getArgument(1);
                        // First, get the value from the mock
                        long playerId = player.playerId();

                        SeasonGroupPlayer newPlayer = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
                        when(newPlayer.group()).thenReturn(group);
                        // Then, use the retrieved value to complete the stubbing
                        when(newPlayer.playerId()).thenReturn(playerId);
                        return newPlayer;
                    });

            // Act
            List<SeasonGroupPlayer> result = GroupPlayerUtils.buildGroupPlayersForNextFourthChallengePhase(currentGroups, previousGroupPlayers, previousTempPhase);

            // Assert
            // 8 players should qualify and be distributed into 4 groups of 2
            assertEquals(8, result.size());
            Map<Integer, Long> playersPerGroup = result.stream()
                    .collect(Collectors.groupingBy(p -> p.group().groupId(), Collectors.counting()));
            assertEquals(4, playersPerGroup.size());
            assertTrue(playersPerGroup.values().stream().allMatch(count -> count == 2));
        }
    }

    @Test
    void buildGroupPlayersForNextFourthChallengePhase_noPlayersQualify_returnsEmptyList() {
        // Arrange
        TempTournamentPhase previousTempPhase = mock(TempTournamentPhase.class);
        when(previousTempPhase.promotionPosition()).thenReturn(1); // Only position 1 qualifies

        List<SeasonPhaseGroup> currentGroups = List.of(mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS));
        List<SeasonGroupPlayer> previousGroupPlayers = List.of(
                mockPlayer(101L, 1, 2),
                mockPlayer(102L, 1, 3)
        );

        // Act
        List<SeasonGroupPlayer> result = GroupPlayerUtils.buildGroupPlayersForNextFourthChallengePhase(currentGroups, previousGroupPlayers, previousTempPhase);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildGroupPlayersForNextFourthChallengePhase_notEnoughPlayersToFillAllGroups_returnsPartiallyFilledGroups() {
        // Arrange
        TempTournamentPhase previousTempPhase = mock(TempTournamentPhase.class);
        when(previousTempPhase.promotionPosition()).thenReturn(1);

        // 2 groups of sizes 2, total capacity = 4
        List<SeasonPhaseGroup> currentGroups = new ArrayList<>();
        for (int i = 1; i <= 2; i++) {
            SeasonPhaseGroup group = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
            when(group.phase().groupsSize()).thenReturn(2);
            currentGroups.add(group);
        }

        // Only 3 players qualify
        List<SeasonGroupPlayer> previousGroupPlayers = List.of(
                mockPlayer(101L, 1, 1),
                mockPlayer(102L, 1, 1),
                mockPlayer(103L, 1, 1),
                mockPlayer(104L, 1, 2)
        );

        // Act
        List<SeasonGroupPlayer> result = GroupPlayerUtils.buildGroupPlayersForNextFourthChallengePhase(currentGroups, previousGroupPlayers, previousTempPhase);

        // Assert
        assertEquals(3, result.size());
    }

    @Test
    void buildGroupPlayersForNextFourthChallengePhase_emptyCurrentGroups_returnsEmptyList() {
        // Arrange
        List<SeasonPhaseGroup> currentGroups = Collections.emptyList();
        List<SeasonGroupPlayer> previousGroupPlayers = List.of(mockPlayer(101L, 1, 1));
        TempTournamentPhase previousTempPhase = mock(TempTournamentPhase.class);

        // Act
        List<SeasonGroupPlayer> result = GroupPlayerUtils.buildGroupPlayersForNextFourthChallengePhase(currentGroups, previousGroupPlayers, previousTempPhase);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void buildGroupPlayersForNextFourthChallengePhase_nullCurrentGroups_throwsNullPointerException() {
        // Arrange
        List<SeasonGroupPlayer> previousGroupPlayers = List.of(mockPlayer(101L, 1, 1));
        TempTournamentPhase previousTempPhase = mock(TempTournamentPhase.class);

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GroupPlayerUtils.buildGroupPlayersForNextFourthChallengePhase(null, previousGroupPlayers, previousTempPhase)
        );
    }

    @Test
    void buildGroupPlayersForNextFourthChallengePhase_nullPreviousGroupPlayers_throwsNullPointerException() {
        // Arrange
        List<SeasonPhaseGroup> currentGroups = List.of(mock(SeasonPhaseGroup.class));
        TempTournamentPhase previousTempPhase = mock(TempTournamentPhase.class);

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GroupPlayerUtils.buildGroupPlayersForNextFourthChallengePhase(currentGroups, null, previousTempPhase)
        );
    }

    @Test
    void buildGroupPlayersForNextFourthChallengePhase_nullPreviousTempPhase_throwsNullPointerException() {
        // Arrange
        List<SeasonPhaseGroup> currentGroups = List.of(mock(SeasonPhaseGroup.class));
        List<SeasonGroupPlayer> previousGroupPlayers = List.of(mockPlayer(101L, 1, 1));

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GroupPlayerUtils.buildGroupPlayersForNextFourthChallengePhase(currentGroups, previousGroupPlayers, null)
        );
    }

    @Test
    void buildGroupPlayersForNextFourthChallengePhase_nullGroupPhase_throwsNullPointerException() {
        // Arrange
        TempTournamentPhase previousTempPhase = mock(TempTournamentPhase.class);
        when(previousTempPhase.promotionPosition()).thenReturn(1);

        SeasonPhaseGroup groupWithNullPhase = mock(SeasonPhaseGroup.class);
        when(groupWithNullPhase.phase()).thenReturn(null); // This will cause the NPE
        List<SeasonPhaseGroup> currentGroups = List.of(groupWithNullPhase);

        List<SeasonGroupPlayer> previousGroupPlayers = List.of(mockPlayer(101L, 1, 1));

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GroupPlayerUtils.buildGroupPlayersForNextFourthChallengePhase(currentGroups, previousGroupPlayers, previousTempPhase)
        );
    }

    @Test
    void buildMonthSeasonPhaseGroups_validMonthAugust_returnsCombinedSwissContinentalAndCupOfNations() {
        // Arrange
        MonthSeasonGroupPlayerModel model = mock(MonthSeasonGroupPlayerModel.class);
        List<SeasonPhaseGroup> groups = List.of(mock(SeasonPhaseGroup.class));

        when(model.month()).thenReturn(Month.AUGUST);
        List<GameSaveRankingSeason> rankingSeasons = List.of(mock(GameSaveRankingSeason.class));
        when(model.rankingSeasons()).thenReturn(rankingSeasons);

        SeasonGroupPlayer swiss1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer swiss2 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> swissContinentalPlayers = List.of(swiss1, swiss2);

        SeasonGroupPlayer cup1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer cup2 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> cupOfNationsPlayers = List.of(cup1, cup2);

        try (MockedStatic<SwissTournamentUtils> swissMock =
                     mockStatic(SwissTournamentUtils.class);
             MockedStatic<CupOfNationsUtils> cupMock =
                     mockStatic(CupOfNationsUtils.class)) {

            swissMock.when(() ->
                    SwissTournamentUtils.createSwissContinentalPlayers(model, groups)
            ).thenReturn(swissContinentalPlayers);

            cupMock.when(() ->
                    CupOfNationsUtils.createFirstPhaseGroupPlayers(rankingSeasons, groups)
            ).thenReturn(cupOfNationsPlayers);

            // Act
            List<SeasonGroupPlayer> result =
                    GroupPlayerUtils.buildMonthSeasonPhaseGroups(model, groups);

            // Assert
            assertEquals(4, result.size());
            assertTrue(result.containsAll(swissContinentalPlayers));
            assertTrue(result.containsAll(cupOfNationsPlayers));

            swissMock.verify(() ->
                    SwissTournamentUtils.createSwissContinentalPlayers(model, groups)
            );
            cupMock.verify(() ->
                    CupOfNationsUtils.createFirstPhaseGroupPlayers(rankingSeasons, groups)
            );
        }
    }

    @Test
    void buildMonthSeasonPhaseGroups_october_combinesSwissWorldAndDerby() {
        // Arrange
        MonthSeasonGroupPlayerModel model = mock(MonthSeasonGroupPlayerModel.class);
        List<SeasonPhaseGroup> groups = List.of(mock(SeasonPhaseGroup.class));

        when(model.month()).thenReturn(Month.OCTOBER);
        var leagueGroupPlayers = List.of(mock(SeasonGroupPlayer.class));
        when(model.leagueGroupPlayers()).thenReturn(leagueGroupPlayers);

        SeasonGroupPlayer swiss1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer swiss2 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> swissWorldPlayers = List.of(swiss1, swiss2);

        SeasonGroupPlayer derby1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer derby2 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> derbyPlayers = List.of(derby1, derby2);

        try (MockedStatic<SwissTournamentUtils> swissMock =
                     mockStatic(SwissTournamentUtils.class);
             MockedStatic<DerbyUtils> derbyMock =
                     mockStatic(DerbyUtils.class)) {

            swissMock.when(() ->
                    SwissTournamentUtils.createSwissWorldPlayers(model, groups)
            ).thenReturn(swissWorldPlayers);

            derbyMock.when(() ->
                    DerbyUtils.createFirstPhaseGroupPlayers(groups, leagueGroupPlayers)
            ).thenReturn(derbyPlayers);

            // Act
            List<SeasonGroupPlayer> result =
                    GroupPlayerUtils.buildMonthSeasonPhaseGroups(model, groups);

            // Assert
            assertEquals(4, result.size());
            assertTrue(result.containsAll(swissWorldPlayers));
            assertTrue(result.containsAll(derbyPlayers));

            swissMock.verify(() ->
                    SwissTournamentUtils.createSwissWorldPlayers(model, groups)
            );
            derbyMock.verify(() ->
                    DerbyUtils.createFirstPhaseGroupPlayers(groups, leagueGroupPlayers)
            );
        }
    }

    @Test
    void buildMonthSeasonPhaseGroups_december_combinesSwissWorldAndMasters() {
        // Arrange
        MonthSeasonGroupPlayerModel model = mock(MonthSeasonGroupPlayerModel.class);
        List<SeasonPhaseGroup> groups = List.of(mock(SeasonPhaseGroup.class));

        // Make sure month() is not null and selects the December path
        when(model.month()).thenReturn(Month.DECEMBER);
        when(model.medals()).thenReturn(List.of()); // or proper medals list if needed

        SeasonGroupPlayer swiss1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer swiss2 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> swissWorldPlayers = List.of(swiss1, swiss2);

        SeasonGroupPlayer masters1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer masters2 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> mastersPlayers = List.of(masters1, masters2);

        when(model.medals()).thenReturn(List.of()); // whatever is needed

        try (MockedStatic<SwissTournamentUtils> swissMock = mockStatic(SwissTournamentUtils.class);
             MockedStatic<MastersUtils> mastersMock = mockStatic(MastersUtils.class)) {

            swissMock.when(() ->
                    SwissTournamentUtils.createSwissWorldPlayers(model, groups)
            ).thenReturn(swissWorldPlayers);

            mastersMock.when(() ->
                    MastersUtils.createPhaseGroupPlayers(groups, model.medals())
            ).thenReturn(mastersPlayers);

            // Act
            List<SeasonGroupPlayer> result =
                    GroupPlayerUtils.buildMonthSeasonPhaseGroups(model, groups /* plus whatever selects December */);

            // Assert
            assertEquals(4, result.size());
            assertTrue(result.containsAll(swissWorldPlayers));
            assertTrue(result.containsAll(mastersPlayers));

            swissMock.verify(() ->
                    SwissTournamentUtils.createSwissWorldPlayers(model, groups)
            );
            mastersMock.verify(() ->
                    MastersUtils.createPhaseGroupPlayers(groups, model.medals())
            );
        }
    }

    @Test
    void buildPreSeasonPhaseGroups_unsupportedTournamentId_returnsEmptyList() {
        // Arrange
        PreviousSeasonGroupPlayerModel previousSeasonData = mock(PreviousSeasonGroupPlayerModel.class, RETURNS_DEEP_STUBS);
        // group with some tournament id that is not handled in switch
        SeasonPhaseGroup unsupportedGroup = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        when(unsupportedGroup.getTournamentIntId()).thenReturn(999); // no case for 999

        List<SeasonPhaseGroup> groups = List.of(unsupportedGroup);

        // Act
        List<SeasonGroupPlayer> result = GroupPlayerUtils.buildPreSeasonPhaseGroups(previousSeasonData, groups);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty()); // loop ran once, but no branch added players
    }

    @Test
    void buildPreSeasonPhaseGroups_allTournamentTypes_allBranchesExecuted() {
        // Arrange
        // one group per tournament id
        SeasonPhaseGroup leagueGroup = mockPhaseGroupWithTournamentId(TournamentUtils.LEAGUE_ID);
        SeasonPhaseGroup worldCupGroup = mockPhaseGroupWithTournamentId(TournamentUtils.WORLD_CUP_ID);
        SeasonPhaseGroup continentalGroup = mockPhaseGroupWithTournamentId(TournamentUtils.CONTINENTAL_CUP_ID);
        SeasonPhaseGroup swissNationalGroup = mockPhaseGroupWithTournamentId(TournamentUtils.SWISS_NATIONAL_ID);
        SeasonPhaseGroup swissRandomGroup = mockPhaseGroupWithTournamentId(TournamentUtils.SWISS_RANDOM_ID);
        SeasonPhaseGroup winningChallengeGroup = mockPhaseGroupWithTournamentId(TournamentUtils.WINNING_CHALLENGE_ID);
        SeasonPhaseGroup fourthChallengeGroup = mockPhaseGroupWithTournamentId(TournamentUtils.FOURTH_CHALLENGE_ID);

        List<SeasonPhaseGroup> groups = List.of(
                leagueGroup,
                worldCupGroup,
                continentalGroup,
                swissNationalGroup,
                swissRandomGroup,
                winningChallengeGroup,
                fourthChallengeGroup
        );

        PreviousSeasonGroupPlayerModel previousSeasonData =
                mock(PreviousSeasonGroupPlayerModel.class, RETURNS_DEEP_STUBS);

        // temp phases per tournament id (only needed for league/world/continental)
        TempTournamentPhase leaguePhase = mock(TempTournamentPhase.class);
        TempTournamentPhase worldPhase = mock(TempTournamentPhase.class);
        TempTournamentPhase continentalPhase = mock(TempTournamentPhase.class);
        when(previousSeasonData.tempTournamentPhases()).thenReturn(
                List.of(leaguePhase, worldPhase, continentalPhase)
        );
        when(leaguePhase.tournamentId()).thenReturn(TournamentUtils.LEAGUE_ID);
        when(worldPhase.tournamentId()).thenReturn(TournamentUtils.WORLD_CUP_ID);
        when(continentalPhase.tournamentId()).thenReturn(TournamentUtils.CONTINENTAL_CUP_ID);

        // rankings used by swiss / challenge branches
        List<GameSaveRankingGlobal> globalRanking = List.of(mock(GameSaveRankingGlobal.class));
        List<GameSaveRankingSeason> seasonRanking = List.of(mock(GameSaveRankingSeason.class));
        when(previousSeasonData.rankingGlobal()).thenReturn(globalRanking);
        when(previousSeasonData.rankingSeason()).thenReturn(seasonRanking);

        // stub return values for each create* method so we can assert they were called
        SeasonGroupPlayer leaguePlayer = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer worldCupPlayer = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer continentalPlayer = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer swissNationalPlayer = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer swissRandomPlayer = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer winningChallengePlayer = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer fourthChallengePlayer = mock(SeasonGroupPlayer.class);

        try (MockedStatic<GroupPlayerUtils> mocked =
                     mockStatic(GroupPlayerUtils.class, CALLS_REAL_METHODS)) {

            mocked.when(() -> GroupPlayerUtils.createLeagueGroupPlayers(
                            anyList(), eq(previousSeasonData), anyList()))
                    .thenReturn(List.of(leaguePlayer));

            mocked.when(() -> GroupPlayerUtils.createWorldCupGroupPlayers(
                            anyList(), eq(previousSeasonData), anyList()))
                    .thenReturn(List.of(worldCupPlayer));

            mocked.when(() -> GroupPlayerUtils.createContinentalCupGroupPlayers(
                            anyList(), eq(previousSeasonData), anyList()))
                    .thenReturn(List.of(continentalPlayer));

            mocked.when(() -> GroupPlayerUtils.createSwissNationalPlayers(
                            anyList(), eq(globalRanking)))
                    .thenReturn(List.of(swissNationalPlayer));

            mocked.when(() -> GroupPlayerUtils.createSwissRandomPlayers(
                            anyList(), eq(globalRanking)))
                    .thenReturn(List.of(swissRandomPlayer));

            mocked.when(() -> GroupPlayerUtils.createWinningChallengePlayers(
                            anyList(), eq(seasonRanking)))
                    .thenReturn(List.of(winningChallengePlayer));

            mocked.when(() -> GroupPlayerUtils.createFourthChallengePlayers(
                            anyList(), eq(seasonRanking)))
                    .thenReturn(List.of(fourthChallengePlayer));

            // Act
            List<SeasonGroupPlayer> result =
                    GroupPlayerUtils.buildPreSeasonPhaseGroups(previousSeasonData, groups);

            // Assert: all branch results are aggregated
            assertEquals(7, result.size());
            assertTrue(result.contains(leaguePlayer));
            assertTrue(result.contains(worldCupPlayer));
            assertTrue(result.contains(continentalPlayer));
            assertTrue(result.contains(swissNationalPlayer));
            assertTrue(result.contains(swissRandomPlayer));
            assertTrue(result.contains(winningChallengePlayer));
            assertTrue(result.contains(fourthChallengePlayer));

            // Optional: verify each create* was called once
            mocked.verify(() -> GroupPlayerUtils.createLeagueGroupPlayers(anyList(), eq(previousSeasonData), anyList()));
            mocked.verify(() -> GroupPlayerUtils.createWorldCupGroupPlayers(anyList(), eq(previousSeasonData), anyList()));
            mocked.verify(() -> GroupPlayerUtils.createContinentalCupGroupPlayers(anyList(), eq(previousSeasonData), anyList()));
            mocked.verify(() -> GroupPlayerUtils.createSwissNationalPlayers(anyList(), eq(globalRanking)));
            mocked.verify(() -> GroupPlayerUtils.createSwissRandomPlayers(anyList(), eq(globalRanking)));
            mocked.verify(() -> GroupPlayerUtils.createWinningChallengePlayers(anyList(), eq(seasonRanking)));
            mocked.verify(() -> GroupPlayerUtils.createFourthChallengePlayers(anyList(), eq(seasonRanking)));
        }
    }

    // Helpers

    private SeasonPhaseGroup mockPhaseGroupWithTournamentId(Integer tournamentId) {
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        SeasonTournament tournament = mock(SeasonTournament.class, RETURNS_DEEP_STUBS);
        when(group.tournament()).thenReturn(tournament);
        when(group.getTournamentIntId()).thenReturn(tournamentId);
        when(group.gameSave()).thenReturn(mock(GameSave.class));
        when(group.season()).thenReturn(mock(GameSaveSeason.class));
        when(group.phase()).thenReturn(mock(SeasonTournamentPhase.class));
        return group;
    }

    private SeasonPhaseGroup mockPhaseGroup(Integer phaseId) {
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        when(group.phase().phaseId()).thenReturn(phaseId);
        when(group.gameSave()).thenReturn(mock(GameSave.class));
        when(group.season()).thenReturn(mock(GameSaveSeason.class));
        when(group.tournament()).thenReturn(mock(SeasonTournament.class));
        return group;
    }

    private SeasonGroupPlayer mockPlayer(long playerId, int groupId, int position) {
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        GameSavePlayer gsp = mock(GameSavePlayer.class);
        when(gsp.playerId()).thenReturn(playerId);
        when(player.gameSavePlayer()).thenReturn(gsp);
        SeasonPhaseGroup prevGroup = mock(SeasonPhaseGroup.class);
        when(prevGroup.groupId()).thenReturn(groupId);
        when(player.groupId()).thenReturn(groupId);
        when(player.group()).thenReturn(prevGroup);
        when(player.position()).thenReturn(position);
        when(player.playerId()).thenReturn(playerId);
        return player;
    }

    // Current (destination) group with required stubbing for player creation
    private static SeasonPhaseGroup mockNextRoundGroup(int id) {
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        when(group.groupId()).thenReturn(id);
        when(group.gameSave()).thenReturn(mock(GameSave.class));
        when(group.season()).thenReturn(mock(GameSaveSeason.class));
        when(group.tournament()).thenReturn(mock(SeasonTournament.class));
        when(group.phase()).thenReturn(mock(SeasonTournamentPhase.class));
        return group;
    }

    // Previous round player with position = 1 (winner)
    private static SeasonGroupPlayer mockNextRoundWinner(long playerId, int previousGroupId) {
        return mockNextRoundPlayer(playerId, previousGroupId, 1);
    }

    // Previous round player with given position
    private static SeasonGroupPlayer mockNextRoundPlayer(long playerId, int previousGroupId, int position) {
        SeasonGroupPlayer p = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        GameSavePlayer gp = mock(GameSavePlayer.class);
        when(gp.playerId()).thenReturn(playerId);
        when(p.gameSavePlayer()).thenReturn(gp);
        SeasonPhaseGroup prevGroup = mock(SeasonPhaseGroup.class);
        when(prevGroup.groupId()).thenReturn(previousGroupId);
        when(p.group()).thenReturn(prevGroup);
        when(p.groupId()).thenReturn(previousGroupId);
        when(p.position()).thenReturn(position);
        when(p.playerId()).thenReturn(playerId);
        return p;
    }

    private static SeasonPhaseGroup mockGroup_for_createSeedingPlayersForNextKnockOutRound(int id) {
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class, RETURNS_DEEP_STUBS);
        when(group.groupId()).thenReturn(id);
        when(group.gameSave()).thenReturn(mock(GameSave.class));
        when(group.season()).thenReturn(mock(GameSaveSeason.class));
        when(group.tournament()).thenReturn(mock(SeasonTournament.class));
        when(group.phase()).thenReturn(mock(SeasonTournamentPhase.class));
        return group;
    }

    private static SeasonGroupPlayer mockPlayer_for_createSeedingPlayersForNextKnockOutRound(long playerId) {
        GameSavePlayer gp = mock(GameSavePlayer.class);
        when(gp.playerId()).thenReturn(playerId);

        SeasonGroupPlayer p = mock(SeasonGroupPlayer.class, RETURNS_DEEP_STUBS);
        when(p.gameSavePlayer()).thenReturn(gp);
        when(p.playerId()).thenReturn(playerId);
        return p;
    }

    private SeasonPhaseGroup mockGroup(int id) {
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        when(group.groupId()).thenReturn(id);
        return group;
    }

    private GameSaveRankingSeason mockRankingSeason(long playerId) {
        GameSaveRankingSeason ranking = mock(GameSaveRankingSeason.class);
        GameSavePlayer player = mock(GameSavePlayer.class);
        when(player.playerId()).thenReturn(playerId);
        when(ranking.gameSavePlayer()).thenReturn(player);
        return ranking;
    }

}

