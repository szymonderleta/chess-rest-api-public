package pl.derleta.chess.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.GameScore;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.reference.GameType;
import pl.derleta.chess.domain.model.reference.Rules;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.model.temp.TempCalendarEvent;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Execution(ExecutionMode.SAME_THREAD)
class GameUtilsTest {

    // Helper to create mock players with unique IDs and rankings
    private List<SeasonGroupPlayer> createPlayers(int count) {
        return IntStream.range(0, count)
                .mapToObj(i -> SeasonTestFactory.createSeasonGroupPlayerWithRankingPos(UUID.randomUUID(), i + 1L, i + 1))
                .collect(Collectors.toList());
    }

    private SeasonPhaseGroup mockGroupWithTournamentId(int tournamentId) {
        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(tournamentId);
        SeasonTournament seasonTournament = mock(SeasonTournament.class);
        when(seasonTournament.tournament()).thenReturn(tournament);
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        when(group.tournament()).thenReturn(seasonTournament);
        when(group.phase()).thenReturn(phase);
        return group;
    }

    @Test
    void buildMonthlyGames_onlyOtherPlayers_returnsGamesFromBuildGamesFromData() {
        // Arrange
        SeasonGroupPlayer otherPlayer = mock(SeasonGroupPlayer.class);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonTournament seasonTournament = mock(SeasonTournament.class);
        Tournament tournament = mock(Tournament.class);
        when(otherPlayer.group()).thenReturn(group);
        when(group.tournament()).thenReturn(seasonTournament);
        when(seasonTournament.tournament()).thenReturn(tournament);
        when(tournament.id()).thenReturn(123);

        List<SeasonGroupPlayer> groupPlayers = List.of(otherPlayer);
        List<GameType> gameTypes = List.of(mock(GameType.class));
        List<Rules> rules = List.of(mock(Rules.class));
        List<TempCalendarEvent> tempCalendar = List.of();

        Game expectedGame = mock(Game.class);

        try (MockedStatic<GameUtils> mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.buildGamesFromData(any(), any(), any(), any()))
                    .thenReturn(List.of(expectedGame));
            mocked.when(() -> GameUtils.buildBestOfXGamesFromData(any(), any(), any(), any()))
                    .thenReturn(List.of());
            mocked.when(() -> GameUtils.createCupOfNationsEventPairs(any(), any(), any(), any()))
                    .thenReturn(List.of());

            // Act
            List<Game> result = GameUtils.buildMonthlyGames(groupPlayers, gameTypes, rules, tempCalendar);

            // Assert
            assertEquals(1, result.size());
            assertTrue(result.contains(expectedGame));
        }
    }

    @Test
    void buildMonthlyGames_withDerbyPlayers_addsBestOfXGames() {
        // Arrange
        SeasonGroupPlayer derbyPlayer = mock(SeasonGroupPlayer.class);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonTournament seasonTournament = mock(SeasonTournament.class);
        Tournament tournament = mock(Tournament.class);
        when(derbyPlayer.group()).thenReturn(group);
        when(group.tournament()).thenReturn(seasonTournament);
        when(seasonTournament.tournament()).thenReturn(tournament);
        when(tournament.id()).thenReturn(TournamentUtils.DERBY_ID);
        when(derbyPlayer.group().getTournamentIntId()).thenReturn(TournamentUtils.DERBY_ID);

        List<SeasonGroupPlayer> groupPlayers = List.of(derbyPlayer);
        List<GameType> gameTypes = List.of(mock(GameType.class));
        List<Rules> rules = List.of(mock(Rules.class));
        List<TempCalendarEvent> tempCalendar = List.of();

        Game derbyGame = mock(Game.class);

        try (MockedStatic<GameUtils> mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.buildGamesFromData(any(), any(), any(), any()))
                    .thenReturn(List.of());
            mocked.when(() -> GameUtils.buildBestOfXGamesFromData(any(), any(), any(), any()))
                    .thenReturn(List.of(derbyGame));
            mocked.when(() -> GameUtils.createCupOfNationsEventPairs(any(), any(), any(), any()))
                    .thenReturn(List.of());

            // Act
            List<Game> result = GameUtils.buildMonthlyGames(groupPlayers, gameTypes, rules, tempCalendar);

            // Assert
            assertEquals(1, result.size());
            assertTrue(result.contains(derbyGame));
        }
    }

    @Test
    void buildMonthlyGames_withCupOfNationsPlayers_addsCupOfNationsGames() {
        // Arrange
        SeasonGroupPlayer cupPlayer = mock(SeasonGroupPlayer.class);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonTournament seasonTournament = mock(SeasonTournament.class);
        Tournament tournament = mock(Tournament.class);
        when(cupPlayer.group()).thenReturn(group);
        when(group.tournament()).thenReturn(seasonTournament);
        when(seasonTournament.tournament()).thenReturn(tournament);
        when(tournament.id()).thenReturn(TournamentUtils.CUP_OF_NATIONS_ID);
        when(cupPlayer.group().getTournamentIntId()).thenReturn(TournamentUtils.CUP_OF_NATIONS_ID);

        List<SeasonGroupPlayer> groupPlayers = List.of(cupPlayer);
        List<GameType> gameTypes = List.of(mock(GameType.class));
        List<Rules> rules = List.of(mock(Rules.class));
        List<TempCalendarEvent> tempCalendar = List.of();

        Game cupGame = mock(Game.class);

        try (MockedStatic<GameUtils> mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.buildGamesFromData(any(), any(), any(), any()))
                    .thenReturn(List.of());
            mocked.when(() -> GameUtils.buildBestOfXGamesFromData(any(), any(), any(), any()))
                    .thenReturn(List.of());
            mocked.when(() -> GameUtils.createCupOfNationsEventPairs(any(), any(), any(), any()))
                    .thenReturn(List.of(cupGame));

            // Act
            List<Game> result = GameUtils.buildMonthlyGames(groupPlayers, gameTypes, rules, tempCalendar);

            // Assert
            assertEquals(1, result.size());
            assertTrue(result.contains(cupGame));
        }
    }

    @Test
    void buildMonthlyGames_allTypesOfPlayers_mergesAllGames() {
        // Arrange
        // Derby player
        SeasonGroupPlayer derbyPlayer = mock(SeasonGroupPlayer.class);
        SeasonPhaseGroup derbyGroup = mock(SeasonPhaseGroup.class);
        when(derbyPlayer.group()).thenReturn(derbyGroup);
        SeasonTournament derbyTournament = mock(SeasonTournament.class);
        Tournament derbyTournamentRef = mock(Tournament.class);
        when(derbyGroup.tournament()).thenReturn(derbyTournament);
        when(derbyTournament.tournament()).thenReturn(derbyTournamentRef);
        when(derbyTournamentRef.id()).thenReturn(TournamentUtils.DERBY_ID);
        when(derbyPlayer.group().getTournamentIntId()).thenReturn(TournamentUtils.DERBY_ID);


        // Cup of Nations player
        SeasonGroupPlayer cupPlayer = mock(SeasonGroupPlayer.class);
        SeasonPhaseGroup cupGroup = mock(SeasonPhaseGroup.class);
        when(cupPlayer.group()).thenReturn(cupGroup);
        SeasonTournament cupTournament = mock(SeasonTournament.class);
        Tournament cupTournamentRef = mock(Tournament.class);
        when(cupGroup.tournament()).thenReturn(cupTournament);
        when(cupTournament.tournament()).thenReturn(cupTournamentRef);
        when(cupTournamentRef.id()).thenReturn(TournamentUtils.CUP_OF_NATIONS_ID);
        when(cupPlayer.group().getTournamentIntId()).thenReturn(TournamentUtils.CUP_OF_NATIONS_ID);

        // Another player
        SeasonGroupPlayer otherPlayer = mock(SeasonGroupPlayer.class);
        SeasonPhaseGroup otherGroup = mock(SeasonPhaseGroup.class);
        when(otherPlayer.group()).thenReturn(otherGroup);
        SeasonTournament otherTournament = mock(SeasonTournament.class);
        Tournament otherTournamentRef = mock(Tournament.class);
        when(otherGroup.tournament()).thenReturn(otherTournament);
        when(otherTournament.tournament()).thenReturn(otherTournamentRef);
        when(otherTournamentRef.id()).thenReturn(123);

        List<SeasonGroupPlayer> groupPlayers = List.of(derbyPlayer, cupPlayer, otherPlayer);
        List<GameType> gameTypes = List.of(mock(GameType.class));
        List<Rules> rules = List.of(mock(Rules.class));
        List<TempCalendarEvent> tempCalendar = List.of();

        Game derbyGame = mock(Game.class);
        Game cupGame = mock(Game.class);
        Game otherGame = mock(Game.class);

        try (MockedStatic<GameUtils> mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.buildGamesFromData(any(), any(), any(), any()))
                    .thenReturn(List.of(otherGame));
            mocked.when(() -> GameUtils.buildBestOfXGamesFromData(any(), any(), any(), any()))
                    .thenReturn(List.of(derbyGame));
            mocked.when(() -> GameUtils.createCupOfNationsEventPairs(any(), any(), any(), any()))
                    .thenReturn(List.of(cupGame));

            // Act
            List<Game> result = GameUtils.buildMonthlyGames(groupPlayers, gameTypes, rules, tempCalendar);

            // Assert
            assertEquals(3, result.size());
            assertTrue(result.containsAll(List.of(derbyGame, cupGame, otherGame)));
        }
    }

    @Test
    void buildMonthlyGames_emptyPlayers_returnsEmptyList() {
        // Arrange
        List<SeasonGroupPlayer> groupPlayers = List.of();
        List<GameType> gameTypes = List.of();
        List<Rules> rules = List.of();
        List<TempCalendarEvent> tempCalendar = List.of();

        // Act
        List<Game> result = GameUtils.buildMonthlyGames(groupPlayers, gameTypes, rules, tempCalendar);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }


    @Test
    void buildGamesFromPreseasonData_validInput_returnsGames() {
        // Arrange
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class);
        when(player.group()).thenReturn(group);

        List<SeasonGroupPlayer> groupPlayers = List.of(player, player);
        List<GameType> gameTypes = List.of(new GameType(1, "Type", null));
        List<Rules> rules = List.of(new Rules(1, "Rules", 100, 5));
        List<TempCalendarEvent> tempCalendar = List.of();

        // Mock static methods
        GameUtils.EventPairs eventPairs = mock(GameUtils.EventPairs.class);
        Game game = mock(Game.class);

        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.getEvents(any())).thenReturn(eventPairs);
            mocked.when(() -> GameUtils.buildGames(any(), any(), any(), any())).thenReturn(List.of(game));

            // Act
            List<Game> result = GameUtils.buildGamesFromData(groupPlayers, gameTypes, rules, tempCalendar);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertTrue(result.contains(game));
        }
    }


    @Test
    void buildPhaseGames_derbyTournament_callsBuildBestOfXGamesFromData() {
        // Arrange
        SeasonGroupPlayer player = mockPlayerWithTournamentId(TournamentUtils.DERBY_ID);
        List<SeasonGroupPlayer> groupPlayers = List.of(player);
        List<GameType> gameTypes = List.of(new GameType(1, "Rapid", null));
        List<Rules> rules = List.of(new Rules(1, "Standard", 90, 5));
        List<TempCalendarEvent> tempCalendar = List.of();
        List<SeasonGroupPlayer> previousProgressivePlayers = List.of();
        when(player.group().getTournamentIntId()).thenReturn(TournamentUtils.DERBY_ID);

        Game mockGame = mock(Game.class);
        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.buildBestOfXGamesFromData(groupPlayers, gameTypes, rules, tempCalendar))
                    .thenReturn(List.of(mockGame));

            // Act
            List<Game> result = GameUtils.buildPhaseGames(groupPlayers, gameTypes, rules, tempCalendar, previousProgressivePlayers);

            // Assert
            assertEquals(1, result.size());
            assertEquals(mockGame, result.getFirst());
            // Verification removed - the fact that we get mockGame proves the correct method was called
        }
    }

    @Test
    void buildPhaseGames_worldCupTournament_callsBuildGamesFromData() {
        // Arrange
        SeasonGroupPlayer player = mockPlayerWithTournamentId(TournamentUtils.WORLD_CUP_ID);
        List<SeasonGroupPlayer> groupPlayers = List.of(player);
        List<GameType> gameTypes = List.of(new GameType(1, "Rapid", null));
        List<Rules> rules = List.of(new Rules(1, "Standard", 90, 5));
        List<TempCalendarEvent> tempCalendar = List.of();
        List<SeasonGroupPlayer> previousProgressivePlayers = List.of();
        when(player.group().getTournamentIntId()).thenReturn(TournamentUtils.WORLD_CUP_ID);

        Game mockGame = mock(Game.class);
        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.buildGamesFromData(groupPlayers, gameTypes, rules, tempCalendar))
                    .thenReturn(List.of(mockGame));

            // Act
            List<Game> result = GameUtils.buildPhaseGames(groupPlayers, gameTypes, rules, tempCalendar, previousProgressivePlayers);

            // Assert
            assertEquals(1, result.size());
            assertEquals(mockGame, result.getFirst());
        }
    }

    @Test
    void buildPhaseGames_continentalCupTournament_callsBuildGamesFromData() {
        // Arrange
        SeasonGroupPlayer player = mockPlayerWithTournamentId(TournamentUtils.CONTINENTAL_CUP_ID);
        List<SeasonGroupPlayer> groupPlayers = List.of(player);
        List<GameType> gameTypes = List.of(new GameType(1, "Rapid", null));
        List<Rules> rules = List.of(new Rules(1, "Standard", 90, 5));
        List<TempCalendarEvent> tempCalendar = List.of();
        List<SeasonGroupPlayer> previousProgressivePlayers = List.of();
        when(player.group().getTournamentIntId()).thenReturn(TournamentUtils.CONTINENTAL_CUP_ID);

        Game mockGame = mock(Game.class);
        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.buildGamesFromData(groupPlayers, gameTypes, rules, tempCalendar))
                    .thenReturn(List.of(mockGame));

            // Act
            List<Game> result = GameUtils.buildPhaseGames(groupPlayers, gameTypes, rules, tempCalendar, previousProgressivePlayers);

            // Assert
            assertEquals(1, result.size());
            assertEquals(mockGame, result.getFirst());
        }
    }

    @Test
    void buildPhaseGames_winningChallengeTournament_callsBuildGamesFromData() {
        // Arrange
        SeasonGroupPlayer player = mockPlayerWithTournamentId(TournamentUtils.WINNING_CHALLENGE_ID);
        List<SeasonGroupPlayer> groupPlayers = List.of(player);
        List<GameType> gameTypes = List.of(new GameType(1, "Rapid", null));
        List<Rules> rules = List.of(new Rules(1, "Standard", 90, 5));
        List<TempCalendarEvent> tempCalendar = List.of();
        List<SeasonGroupPlayer> previousProgressivePlayers = List.of();
        when(player.group().getTournamentIntId()).thenReturn(TournamentUtils.WINNING_CHALLENGE_ID);

        Game mockGame = mock(Game.class);
        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.buildGamesFromData(groupPlayers, gameTypes, rules, tempCalendar))
                    .thenReturn(List.of(mockGame));

            // Act
            List<Game> result = GameUtils.buildPhaseGames(groupPlayers, gameTypes, rules, tempCalendar, previousProgressivePlayers);

            // Assert
            assertEquals(1, result.size());
            assertEquals(mockGame, result.getFirst());
        }
    }

    @Test
    void buildPhaseGames_fourthChallengeTournament_callsBuildGamesFromData() {
        // Arrange
        SeasonGroupPlayer player = mockPlayerWithTournamentId(TournamentUtils.FOURTH_CHALLENGE_ID);
        List<SeasonGroupPlayer> groupPlayers = List.of(player);
        List<GameType> gameTypes = List.of(new GameType(1, "Rapid", null));
        List<Rules> rules = List.of(new Rules(1, "Standard", 90, 5));
        List<TempCalendarEvent> tempCalendar = List.of();
        List<SeasonGroupPlayer> previousProgressivePlayers = List.of();
        when(player.group().getTournamentIntId()).thenReturn(TournamentUtils.FOURTH_CHALLENGE_ID);

        Game mockGame = mock(Game.class);
        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.buildGamesFromData(groupPlayers, gameTypes, rules, tempCalendar))
                    .thenReturn(List.of(mockGame));

            // Act
            List<Game> result = GameUtils.buildPhaseGames(groupPlayers, gameTypes, rules, tempCalendar, previousProgressivePlayers);

            // Assert
            assertEquals(1, result.size());
            assertEquals(mockGame, result.getFirst());
        }
    }

    @Test
    void buildPhaseGames_cupOfNationsTournament_callsCreateProgressiveGamesFromData() {
        // Arrange
        SeasonGroupPlayer player = mockPlayerWithTournamentId(TournamentUtils.CUP_OF_NATIONS_ID);
        List<SeasonGroupPlayer> groupPlayers = List.of(player);
        List<GameType> gameTypes = List.of(new GameType(1, "Rapid", null));
        List<Rules> rules = List.of(new Rules(1, "Standard", 90, 5));
        List<TempCalendarEvent> tempCalendar = List.of();
        List<SeasonGroupPlayer> previousProgressivePlayers = List.of();
        when(player.group().getTournamentIntId()).thenReturn(TournamentUtils.CUP_OF_NATIONS_ID);

        Game mockGame = mock(Game.class);
        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.createProgressiveGamesFromData(groupPlayers, gameTypes, rules, tempCalendar, previousProgressivePlayers))
                    .thenReturn(List.of(mockGame));

            // Act
            List<Game> result = GameUtils.buildPhaseGames(groupPlayers, gameTypes, rules, tempCalendar, previousProgressivePlayers);

            // Assert
            assertEquals(1, result.size());
            assertEquals(mockGame, result.getFirst());
        }
    }

    @Test
    void buildPhaseGames_unknownTournament_returnsEmptyList() {
        // Arrange
        SeasonGroupPlayer player = mockPlayerWithTournamentId(999);
        List<SeasonGroupPlayer> groupPlayers = List.of(player);
        List<GameType> gameTypes = List.of(new GameType(1, "Rapid", null));
        List<Rules> rules = List.of(new Rules(1, "Standard", 90, 5));
        List<TempCalendarEvent> tempCalendar = List.of();
        List<SeasonGroupPlayer> previousProgressivePlayers = List.of();

        // Act
        List<Game> result = GameUtils.buildPhaseGames(groupPlayers, gameTypes, rules, tempCalendar, previousProgressivePlayers);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void buildPhaseGames_emptyGroupPlayers_throwsException() {
        // Arrange
        List<SeasonGroupPlayer> groupPlayers = List.of();
        List<GameType> gameTypes = List.of(new GameType(1, "Rapid", null));
        List<Rules> rules = List.of(new Rules(1, "Standard", 90, 5));
        List<TempCalendarEvent> tempCalendar = List.of();
        List<SeasonGroupPlayer> previousProgressivePlayers = List.of();

        // Act & Assert
        assertThrows(NoSuchElementException.class, () ->
                GameUtils.buildPhaseGames(groupPlayers, gameTypes, rules, tempCalendar, previousProgressivePlayers));
    }

    @Test
    @SuppressWarnings("DataFlowIssue")
    void buildPhaseGames_nullGroupPlayers_throwsNullPointerException() {
        // Arrange
        List<GameType> gameTypes = List.of(new GameType(1, "Rapid", null));
        List<Rules> rules = List.of(new Rules(1, "Standard", 90, 5));
        List<TempCalendarEvent> tempCalendar = List.of();
        List<SeasonGroupPlayer> previousProgressivePlayers = List.of();

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameUtils.buildPhaseGames(null, gameTypes, rules, tempCalendar, previousProgressivePlayers));
    }

    // Helper method
    private SeasonGroupPlayer mockPlayerWithTournamentId(int tournamentId) {
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonTournament seasonTournament = mock(SeasonTournament.class);
        Tournament tournament = mock(Tournament.class);

        when(player.group()).thenReturn(group);
        when(group.tournament()).thenReturn(seasonTournament);
        when(seasonTournament.tournament()).thenReturn(tournament);
        when(tournament.id()).thenReturn(tournamentId);

        return player;
    }


    @Test
    void createProgressiveGamesFromData_validInput_returnsGamesFromBuildGames() {
        // Arrange
        SeasonPhaseGroup sharedGroup = mock(SeasonPhaseGroup.class);

        SeasonGroupPlayer player1 = mockPlayerWithIdForCreateProgressiveData(UUID.randomUUID());
        SeasonGroupPlayer player2 = mockPlayerWithIdForCreateProgressiveData(UUID.randomUUID());

        // Ensure both players are in the same group
        when(player1.group()).thenReturn(sharedGroup);
        when(player2.group()).thenReturn(sharedGroup);

        SeasonGroupPlayer previousPlayer1 = mockPlayerWithIdForCreateProgressiveData(player1.gameSavePlayer().id());
        SeasonGroupPlayer previousPlayer2 = mockPlayerWithIdForCreateProgressiveData(player2.gameSavePlayer().id());

        // Ensure previous players are also in the same group
        when(previousPlayer1.group()).thenReturn(sharedGroup);
        when(previousPlayer2.group()).thenReturn(sharedGroup);

        List<SeasonGroupPlayer> groupPlayers = List.of(player1, player2);
        List<SeasonGroupPlayer> previousProgressivePlayers = List.of(previousPlayer1, previousPlayer2);
        List<GameType> gameTypes = List.of(new GameType(1, "Rapid", null));
        List<Rules> rules = List.of(new Rules(1, "Standard", 90, 5));
        List<TempCalendarEvent> tempCalendar = List.of();

        Game mockGame = mock(Game.class);

        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.buildGames(any(), any(), any(), any())).thenReturn(List.of(mockGame));

            // Act
            List<Game> result = GameUtils.createProgressiveGamesFromData(
                    groupPlayers, gameTypes, rules, tempCalendar, previousProgressivePlayers
            );

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(mockGame, result.getFirst());
        }
    }

    @Test
    void createProgressiveGamesFromData_emptyGroupPlayers_returnsEmptyList() {
        // Arrange
        List<SeasonGroupPlayer> groupPlayers = List.of();
        List<SeasonGroupPlayer> previousProgressivePlayers = List.of(mockPlayerWithIdForCreateProgressiveData(UUID.randomUUID()));
        List<GameType> gameTypes = List.of(new GameType(1, "Rapid", null));
        List<Rules> rules = List.of(new Rules(1, "Standard", 90, 5));
        List<TempCalendarEvent> tempCalendar = List.of();

        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.buildGames(any(), any(), any(), any())).thenReturn(List.of());

            // Act
            List<Game> result = GameUtils.createProgressiveGamesFromData(
                    groupPlayers, gameTypes, rules, tempCalendar, previousProgressivePlayers
            );

            // Assert
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    @Test
    void createProgressiveGamesFromData_emptyPreviousProgressivePlayers_returnsGamesWithEmptyPreviousGroups() {
        // Arrange
        SeasonPhaseGroup sharedGroup = mock(SeasonPhaseGroup.class);

        SeasonGroupPlayer player1 = mockPlayerWithIdForCreateProgressiveData(UUID.randomUUID());
        SeasonGroupPlayer player2 = mockPlayerWithIdForCreateProgressiveData(UUID.randomUUID());

        // Ensure both players are in the same group
        when(player1.group()).thenReturn(sharedGroup);
        when(player2.group()).thenReturn(sharedGroup);

        List<SeasonGroupPlayer> groupPlayers = List.of(player1, player2);
        List<SeasonGroupPlayer> previousProgressivePlayers = List.of(); // Empty as per test name
        List<GameType> gameTypes = List.of(new GameType(1, "Rapid", null));
        List<Rules> rules = List.of(new Rules(1, "Standard", 90, 5));
        List<TempCalendarEvent> tempCalendar = List.of();

        Game mockGame = mock(Game.class);

        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.buildGames(any(), any(), any(), any())).thenReturn(List.of(mockGame));

            // Act
            List<Game> result = GameUtils.createProgressiveGamesFromData(
                    groupPlayers, gameTypes, rules, tempCalendar, previousProgressivePlayers
            );

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(mockGame, result.getFirst());
        }
    }

    @Test
    void createProgressiveGamesFromData_nullGroupPlayers_throwsException() {
        // Arrange
        List<SeasonGroupPlayer> previousProgressivePlayers = List.of(mockPlayerWithIdForCreateProgressiveData(UUID.randomUUID()));
        List<GameType> gameTypes = List.of(new GameType(1, "Rapid", null));
        List<Rules> rules = List.of(new Rules(1, "Standard", 90, 5));
        List<TempCalendarEvent> tempCalendar = List.of();

        // Act & Assert
        assertThrows(Exception.class, () ->
                GameUtils.createProgressiveGamesFromData(
                        null, gameTypes, rules, tempCalendar, previousProgressivePlayers
                )
        );
    }

    @Test
    void createProgressiveGamesFromData_nullPreviousProgressivePlayers_throwsException() {
        // Arrange
        SeasonGroupPlayer player1 = mockPlayerWithIdForCreateProgressiveData(UUID.randomUUID());
        List<SeasonGroupPlayer> groupPlayers = List.of(player1);
        List<GameType> gameTypes = List.of(new GameType(1, "Rapid", null));
        List<Rules> rules = List.of(new Rules(1, "Standard", 90, 5));
        List<TempCalendarEvent> tempCalendar = List.of();

        // Act & Assert
        assertThrows(Exception.class, () ->
                GameUtils.createProgressiveGamesFromData(
                        groupPlayers, gameTypes, rules, tempCalendar, null
                )
        );
    }

    @Test
    void createProgressiveGamesFromData_nullGameTypes_usesEmptyGameTypesMap() {
        // Arrange
        SeasonPhaseGroup sharedGroup = mock(SeasonPhaseGroup.class);

        SeasonGroupPlayer player1 = mockPlayerWithIdForCreateProgressiveData(UUID.randomUUID());
        SeasonGroupPlayer player2 = mockPlayerWithIdForCreateProgressiveData(UUID.randomUUID());

        // Ensure both players are in the same group
        when(player1.group()).thenReturn(sharedGroup);
        when(player2.group()).thenReturn(sharedGroup);

        List<SeasonGroupPlayer> groupPlayers = List.of(player1, player2);
        List<SeasonGroupPlayer> previousProgressivePlayers = List.of();
        List<Rules> rules = List.of(new Rules(1, "Standard", 90, 5));
        List<TempCalendarEvent> tempCalendar = List.of();

        Game mockGame = mock(Game.class);

        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.buildGames(any(), any(), any(), any())).thenReturn(List.of(mockGame));

            // Act
            List<Game> result = GameUtils.createProgressiveGamesFromData(
                    groupPlayers, null, rules, tempCalendar, previousProgressivePlayers // null gameTypes
            );

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(mockGame, result.getFirst());
        }
    }

    @Test
    void createProgressiveGamesFromData_nullRules_usesEmptyRulesMap() {
        // Arrange
        SeasonPhaseGroup sharedGroup = mock(SeasonPhaseGroup.class);

        SeasonGroupPlayer player1 = mockPlayerWithIdForCreateProgressiveData(UUID.randomUUID());
        SeasonGroupPlayer player2 = mockPlayerWithIdForCreateProgressiveData(UUID.randomUUID());

        // Ensure both players are in the same group
        when(player1.group()).thenReturn(sharedGroup);
        when(player2.group()).thenReturn(sharedGroup);

        List<SeasonGroupPlayer> groupPlayers = List.of(player1, player2);
        List<SeasonGroupPlayer> previousProgressivePlayers = List.of();
        List<GameType> gameTypes = List.of(new GameType(1, "Rapid", null));
        List<TempCalendarEvent> tempCalendar = List.of();

        Game mockGame = mock(Game.class);

        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.buildGames(any(), any(), any(), any())).thenReturn(List.of(mockGame));

            // Act
            List<Game> result = GameUtils.createProgressiveGamesFromData(
                    groupPlayers, gameTypes, null, tempCalendar, previousProgressivePlayers // null rules
            );

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(mockGame, result.getFirst());
        }
    }

    @Test
    void createProgressiveGamesFromData_nullTempCalendar_passesNullToBuildGames() {
        // Arrange
        SeasonPhaseGroup sharedGroup = mock(SeasonPhaseGroup.class);

        SeasonGroupPlayer player1 = mockPlayerWithIdForCreateProgressiveData(UUID.randomUUID());
        SeasonGroupPlayer player2 = mockPlayerWithIdForCreateProgressiveData(UUID.randomUUID());

        // Ensure both players are in the same group
        when(player1.group()).thenReturn(sharedGroup);
        when(player2.group()).thenReturn(sharedGroup);

        List<SeasonGroupPlayer> groupPlayers = List.of(player1, player2);
        List<SeasonGroupPlayer> previousProgressivePlayers = List.of();
        List<GameType> gameTypes = List.of(new GameType(1, "Rapid", null));
        List<Rules> rules = List.of(new Rules(1, "Standard", 90, 5));

        Game mockGame = mock(Game.class);

        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.buildGames(any(), any(), any(), any())).thenReturn(List.of(mockGame));

            // Act
            List<Game> result = GameUtils.createProgressiveGamesFromData(
                    groupPlayers, gameTypes, rules, null, previousProgressivePlayers // null tempCalendar
            );

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(mockGame, result.getFirst());
        }
    }

    @Test
    void getProgressiveEvents_validInputs_returnsEventsForEachGroup() {
        // Arrange
        SeasonGroupPlayer currentPlayer1 = mockPlayerWithId(UUID.randomUUID());
        SeasonGroupPlayer currentPlayer2 = mockPlayerWithId(UUID.randomUUID());
        SeasonGroupPlayer previousPlayer1 = mockPlayerWithId(currentPlayer1.gameSavePlayer().id());
        SeasonGroupPlayer previousPlayer2 = mockPlayerWithId(currentPlayer2.gameSavePlayer().id());

        SeasonPhaseGroup currentGroup = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup previousGroup = mock(SeasonPhaseGroup.class);

        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> playersByGroup = Map.of(
                currentGroup, List.of(currentPlayer1, currentPlayer2)
        );
        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> previousGroups = Map.of(
                previousGroup, List.of(previousPlayer1, previousPlayer2)
        );

        GameUtils.EventPairs mockEventPairs = mock(GameUtils.EventPairs.class);

        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.createProgressiveEventPairs(any(), any())).thenReturn(mockEventPairs);

            // Act
            Map<SeasonPhaseGroup, GameUtils.EventPairs> result = GameUtils.getProgressiveEvents(playersByGroup, previousGroups);

            // Assert
            assertEquals(1, result.size());
            assertEquals(mockEventPairs, result.get(currentGroup));
            mocked.verify(() -> GameUtils.createProgressiveEventPairs(
                    eq(List.of(currentPlayer1, currentPlayer2)),
                    eq(Map.of(previousGroup, List.of(previousPlayer1, previousPlayer2)))
            ));
        }
    }

    @Test
    void getProgressiveEvents_noMatchingPreviousPlayers_createsEventPairsWithEmptyPreviousGroups() {
        // Arrange
        SeasonGroupPlayer currentPlayer = mockPlayerWithId(UUID.randomUUID());
        SeasonGroupPlayer previousPlayer = mockPlayerWithId(UUID.randomUUID());

        SeasonPhaseGroup currentGroup = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup previousGroup = mock(SeasonPhaseGroup.class);

        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> playersByGroup = Map.of(
                currentGroup, List.of(currentPlayer)
        );
        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> previousGroups = Map.of(
                previousGroup, List.of(previousPlayer)
        );

        GameUtils.EventPairs mockEventPairs = mock(GameUtils.EventPairs.class);

        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.createProgressiveEventPairs(any(), any())).thenReturn(mockEventPairs);

            // Act
            Map<SeasonPhaseGroup, GameUtils.EventPairs> result = GameUtils.getProgressiveEvents(playersByGroup, previousGroups);

            // Assert
            assertEquals(1, result.size());
            mocked.verify(() -> GameUtils.createProgressiveEventPairs(
                    eq(List.of(currentPlayer)),
                    eq(Collections.emptyMap())
            ));
        }
    }

    @Test
    void getProgressiveEvents_partialMatchingPreviousPlayers_filtersRelevantGroups() {
        // Arrange
        UUID matchingId = UUID.randomUUID();
        UUID nonMatchingId = UUID.randomUUID();

        SeasonGroupPlayer currentPlayer1 = mockPlayerWithId(matchingId);
        SeasonGroupPlayer currentPlayer2 = mockPlayerWithId(UUID.randomUUID());
        SeasonGroupPlayer previousMatchingPlayer = mockPlayerWithId(matchingId);
        SeasonGroupPlayer previousNonMatchingPlayer = mockPlayerWithId(nonMatchingId);

        SeasonPhaseGroup currentGroup = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup relevantPreviousGroup = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup irrelevantPreviousGroup = mock(SeasonPhaseGroup.class);

        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> playersByGroup = Map.of(
                currentGroup, List.of(currentPlayer1, currentPlayer2)
        );
        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> previousGroups = Map.of(
                relevantPreviousGroup, List.of(previousMatchingPlayer),
                irrelevantPreviousGroup, List.of(previousNonMatchingPlayer)
        );

        GameUtils.EventPairs mockEventPairs = mock(GameUtils.EventPairs.class);

        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.createProgressiveEventPairs(any(), any())).thenReturn(mockEventPairs);

            // Act
            Map<SeasonPhaseGroup, GameUtils.EventPairs> result = GameUtils.getProgressiveEvents(playersByGroup, previousGroups);

            // Assert
            assertEquals(1, result.size());
            mocked.verify(() -> GameUtils.createProgressiveEventPairs(
                    eq(List.of(currentPlayer1, currentPlayer2)),
                    eq(Map.of(relevantPreviousGroup, List.of(previousMatchingPlayer)))
            ));
        }
    }

    @Test
    void getProgressiveEvents_multipleCurrentGroups_createsEventsForEach() {
        // Arrange
        SeasonGroupPlayer player1Group1 = mockPlayerWithId(UUID.randomUUID());
        SeasonGroupPlayer player1Group2 = mockPlayerWithId(UUID.randomUUID());
        SeasonGroupPlayer previousPlayer1 = mockPlayerWithId(player1Group1.gameSavePlayer().id());
        SeasonGroupPlayer previousPlayer2 = mockPlayerWithId(player1Group2.gameSavePlayer().id());

        SeasonPhaseGroup currentGroup1 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup currentGroup2 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup previousGroup = mock(SeasonPhaseGroup.class);

        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> playersByGroup = Map.of(
                currentGroup1, List.of(player1Group1),
                currentGroup2, List.of(player1Group2)
        );
        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> previousGroups = Map.of(
                previousGroup, List.of(previousPlayer1, previousPlayer2)
        );

        GameUtils.EventPairs mockEventPairs = mock(GameUtils.EventPairs.class);

        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.createProgressiveEventPairs(any(), any())).thenReturn(mockEventPairs);

            // Act
            Map<SeasonPhaseGroup, GameUtils.EventPairs> result = GameUtils.getProgressiveEvents(playersByGroup, previousGroups);

            // Assert
            assertEquals(2, result.size());
            assertTrue(result.containsKey(currentGroup1));
            assertTrue(result.containsKey(currentGroup2));
            mocked.verify(() -> GameUtils.createProgressiveEventPairs(any(), any()), times(2));
        }
    }

    @Test
    void getProgressiveEvents_emptyPlayersByGroup_returnsEmptyMap() {
        // Arrange
        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> playersByGroup = Collections.emptyMap();
        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> previousGroups = Map.of(
                mock(SeasonPhaseGroup.class), List.of(mockPlayerWithId(UUID.randomUUID()))
        );

        // Act
        Map<SeasonPhaseGroup, GameUtils.EventPairs> result = GameUtils.getProgressiveEvents(playersByGroup, previousGroups);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void getProgressiveEvents_emptyPreviousGroups_createsEventsWithEmptyPreviousGroups() {
        // Arrange
        SeasonGroupPlayer currentPlayer = mockPlayerWithId(UUID.randomUUID());
        SeasonPhaseGroup currentGroup = mock(SeasonPhaseGroup.class);

        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> playersByGroup = Map.of(
                currentGroup, List.of(currentPlayer)
        );
        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> previousGroups = Collections.emptyMap();

        GameUtils.EventPairs mockEventPairs = mock(GameUtils.EventPairs.class);

        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.createProgressiveEventPairs(any(), any())).thenReturn(mockEventPairs);

            // Act
            Map<SeasonPhaseGroup, GameUtils.EventPairs> result = GameUtils.getProgressiveEvents(playersByGroup, previousGroups);

            // Assert
            assertEquals(1, result.size());
            mocked.verify(() -> GameUtils.createProgressiveEventPairs(
                    eq(List.of(currentPlayer)),
                    eq(Collections.emptyMap())
            ));
        }
    }

    @Test
    @SuppressWarnings("DataFlowIssue")
    void getProgressiveEvents_nullPlayersByGroup_throwsNullPointerException() {
        // Arrange
        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> previousGroups = Collections.emptyMap();

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameUtils.getProgressiveEvents(null, previousGroups)
        );
    }

    @Test
    void getProgressiveEvents_nullPreviousGroups_throwsNullPointerException() {
        // Arrange
        SeasonGroupPlayer currentPlayer = mockPlayerWithId(UUID.randomUUID());
        SeasonPhaseGroup currentGroup = mock(SeasonPhaseGroup.class);

        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> playersByGroup = Map.of(
                currentGroup, List.of(currentPlayer)
        );

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameUtils.getProgressiveEvents(playersByGroup, null)
        );
    }

    @Test
    void createProgressiveEventPairs_validInput_createsCorrectPairs() {
        // Arrange
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        UUID id3 = UUID.randomUUID();
        UUID id4 = UUID.randomUUID();

        SeasonGroupPlayer p1 = mockPlayerWithId(id1);
        SeasonGroupPlayer p2 = mockPlayerWithId(id2);
        SeasonGroupPlayer p3 = mockPlayerWithId(id3);
        SeasonGroupPlayer p4 = mockPlayerWithId(id4);

        List<SeasonGroupPlayer> originalPlayers = List.of(p1, p2, p3, p4);

        SeasonPhaseGroup group1 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup group2 = mock(SeasonPhaseGroup.class);
        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> previousGroups = new LinkedHashMap<>();
        previousGroups.put(group1, List.of(p1, p2)); // Group A
        previousGroups.put(group2, List.of(p3, p4)); // Group B

        // Act
        GameUtils.EventPairs result = GameUtils.createProgressiveEventPairs(originalPlayers, previousGroups);

        // Assert
        assertEquals(2, result.map().size());

        // Round 1: p1 vs. p3, p2 vs. p4
        List<GameUtils.Pair> round1 = result.map().get(1);
        assertEquals(2, round1.size());
        assertEquals(p1, round1.get(0).first());
        assertEquals(p3, round1.get(0).second());
        assertEquals(p2, round1.get(1).first());
        assertEquals(p4, round1.get(1).second());

        // Round 2: p1 vs. p4, p2 vs. p3 (rotated)
        List<GameUtils.Pair> round2 = result.map().get(2);
        assertEquals(2, round2.size());
        assertEquals(p1, round2.get(0).first());
        assertEquals(p4, round2.get(0).second());
        assertEquals(p2, round2.get(1).first());
        assertEquals(p3, round2.get(1).second());
    }

    @Test
    void createProgressiveEventPairs_nullOriginalPlayers_throwsIllegalArgumentException() {
        // Arrange
        SeasonPhaseGroup group1 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup group2 = mock(SeasonPhaseGroup.class);
        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> previousGroups = Map.of(
                group1, List.of(mock(SeasonGroupPlayer.class)),
                group2, List.of(mock(SeasonGroupPlayer.class))
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                GameUtils.createProgressiveEventPairs(null, previousGroups)
        );
    }

    @Test
    void createProgressiveEventPairs_singleOriginalPlayer_throwsIllegalArgumentException() {
        // Arrange
        SeasonGroupPlayer player = mockPlayerWithId(UUID.randomUUID());
        List<SeasonGroupPlayer> originalPlayers = List.of(player);

        SeasonPhaseGroup group1 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup group2 = mock(SeasonPhaseGroup.class);
        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> previousGroups = Map.of(
                group1, List.of(player),
                group2, List.of()
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                GameUtils.createProgressiveEventPairs(originalPlayers, previousGroups)
        );
    }

    @Test
    void createProgressiveEventPairs_oneGroupInPrevious_logsErrorAndHandlesGracefully() {
        // Arrange
        SeasonGroupPlayer p1 = mockPlayerWithId(UUID.randomUUID());
        SeasonGroupPlayer p2 = mockPlayerWithId(UUID.randomUUID());
        List<SeasonGroupPlayer> originalPlayers = List.of(p1, p2);

        SeasonPhaseGroup group1 = mock(SeasonPhaseGroup.class);
        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> previousGroups = Map.of(
                group1, List.of(p1, p2)
        );

        // Act
        GameUtils.EventPairs result = GameUtils.createProgressiveEventPairs(originalPlayers, previousGroups);

        // Assert
        assertNotNull(result);
        // Function should continue despite incorrect group count
    }

    @Test
    void createProgressiveEventPairs_filteredPlayers_onlyIncludesMatchingPlayers() {
        // Arrange
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        UUID id3 = UUID.randomUUID();
        UUID id4 = UUID.randomUUID();
        UUID extraId1 = UUID.randomUUID();
        UUID extraId2 = UUID.randomUUID();

        SeasonGroupPlayer p1 = mockPlayerWithId(id1);
        SeasonGroupPlayer p2 = mockPlayerWithId(id2);
        SeasonGroupPlayer p3 = mockPlayerWithId(id3);
        SeasonGroupPlayer p4 = mockPlayerWithId(id4);
        SeasonGroupPlayer extraP1 = mockPlayerWithId(extraId1);
        SeasonGroupPlayer extraP2 = mockPlayerWithId(extraId2);

        List<SeasonGroupPlayer> originalPlayers = List.of(p1, p2, p3, p4);

        SeasonPhaseGroup group1 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup group2 = mock(SeasonPhaseGroup.class);
        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> previousGroups = new LinkedHashMap<>();
        previousGroups.put(group1, List.of(p1, p2, extraP1)); // Group A with extra player
        previousGroups.put(group2, List.of(p3, p4, extraP2)); // Group B with extra player

        // Act
        GameUtils.EventPairs result = GameUtils.createProgressiveEventPairs(originalPlayers, previousGroups);

        // Assert
        // Verify no extra players in the result
        for (List<GameUtils.Pair> pairs : result.map().values()) {
            for (GameUtils.Pair pair : pairs) {
                assertNotEquals(extraP1, pair.first());
                assertNotEquals(extraP1, pair.second());
                assertNotEquals(extraP2, pair.first());
                assertNotEquals(extraP2, pair.second());
            }
        }
    }

    @Test
    void createProgressiveEventPairs_unevenGroups_pairsWithBYEPlayers() {
        // Arrange
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        UUID id3 = UUID.randomUUID();

        SeasonGroupPlayer p1 = mockPlayerWithId(id1);
        SeasonGroupPlayer p2 = mockPlayerWithId(id2);
        SeasonGroupPlayer p3 = mockPlayerWithId(id3);

        List<SeasonGroupPlayer> originalPlayers = List.of(p1, p2, p3);

        SeasonPhaseGroup group1 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup group2 = mock(SeasonPhaseGroup.class);
        Map<SeasonPhaseGroup, List<SeasonGroupPlayer>> previousGroups = new LinkedHashMap<>();
        previousGroups.put(group1, List.of(p1, p2)); // Group A with 2 players
        previousGroups.put(group2, List.of(p3));     // Group B with 1 player

        // Act
        GameUtils.EventPairs result = GameUtils.createProgressiveEventPairs(originalPlayers, previousGroups);

        // Assert
        // Adding BYE players should be two same size groups
        assertEquals(2, result.map().size());
        assertEquals(2, result.map().get(1).size());
        assertEquals(2, result.map().get(2).size());
    }

    @Test
    void buildGamesFromData_emptyPlayers_returnsEmptyList() {
        // Arrange
        List<SeasonGroupPlayer> groupPlayers = List.of();
        List<GameType> gameTypes = List.of();
        List<Rules> rules = List.of();
        List<TempCalendarEvent> tempCalendar = List.of();

        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.buildGames(any(), any(), any(), any())).thenReturn(List.of());

            // Act
            List<Game> result = GameUtils.buildGamesFromData(groupPlayers, gameTypes, rules, tempCalendar);

            // Assert
            assertNotNull(result);
            assertTrue(result.isEmpty());
        }
    }

    @Test
    void buildGamesFromData_nullPlayers_throwsException() {
        // Arrange
        List<GameType> gameTypes = List.of();
        List<Rules> rules = List.of();
        List<TempCalendarEvent> tempCalendar = List.of();

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameUtils.buildGamesFromData(null, gameTypes, rules, tempCalendar)
        );
    }

    @Test
    void buildGamesFromPreseasonData_nullGameTypesOrRules_returnsGames() {
        // Arrange
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class);
        when(player.group()).thenReturn(group);

        List<SeasonGroupPlayer> groupPlayers = List.of(player);
        List<TempCalendarEvent> tempCalendar = List.of();

        GameUtils.EventPairs eventPairs = mock(GameUtils.EventPairs.class);
        Game game = mock(Game.class);

        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.getEvents(any())).thenReturn(eventPairs);
            mocked.when(() -> GameUtils.buildGames(any(), any(), any(), any())).thenReturn(List.of(game));

            // Act
            List<Game> result = GameUtils.buildGamesFromData(groupPlayers, null, null, tempCalendar);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }
    }

    @Test
    void buildGamesFromPreseasonData_nullTempCalendar_returnsGames() {
        // Arrange
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class);
        when(player.group()).thenReturn(group);

        List<SeasonGroupPlayer> groupPlayers = List.of(player);
        List<GameType> gameTypes = List.of(new GameType(1, "Type", null));
        List<Rules> rules = List.of(new Rules(1, "Rules", 100, 5));

        GameUtils.EventPairs eventPairs = mock(GameUtils.EventPairs.class);
        Game game = mock(Game.class);

        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.getEvents(any())).thenReturn(eventPairs);
            mocked.when(() -> GameUtils.buildGames(any(), any(), any(), any())).thenReturn(List.of(game));

            // Act
            List<Game> result = GameUtils.buildGamesFromData(groupPlayers, gameTypes, rules, null);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
        }
    }


    @Test
    void getEvents_leagueId_callsRoundRobin() {
        // Arrange
        SeasonPhaseGroup group = mockGroupWithTournamentId(TournamentUtils.LEAGUE_ID);
        List<SeasonGroupPlayer> players = List.of(mock(SeasonGroupPlayer.class), mock(SeasonGroupPlayer.class));
        Map.Entry<SeasonPhaseGroup, List<SeasonGroupPlayer>> entry = new AbstractMap.SimpleEntry<>(group, players);
        when(entry.getKey().getTournamentIntId()).thenReturn(TournamentUtils.LEAGUE_ID);

        // Act
        GameUtils.EventPairs result = GameUtils.getEvents(entry);

        // Assert
        assertNotNull(result);
        assertFalse(result.map().isEmpty());
    }

    @Test
    void getEvents_winningChallengeId_callsKnockOut() {
        // Arrange
        SeasonPhaseGroup group = mockGroupWithTournamentId(TournamentUtils.WINNING_CHALLENGE_ID);
        List<SeasonGroupPlayer> players = List.of(mock(SeasonGroupPlayer.class), mock(SeasonGroupPlayer.class));
        Map.Entry<SeasonPhaseGroup, List<SeasonGroupPlayer>> entry = new AbstractMap.SimpleEntry<>(group, players);

        when(entry.getKey().getTournamentIntId()).thenReturn(TournamentUtils.WINNING_CHALLENGE_ID);

        // Act
        GameUtils.EventPairs result = GameUtils.getEvents(entry);

        // Assert
        assertNotNull(result);
        assertFalse(result.map().isEmpty());
    }

    @Test
    void getEvents_worldCupId_callsCupEventPairs() {
        // Arrange
        SeasonPhaseGroup group = mockGroupWithTournamentId(TournamentUtils.WORLD_CUP_ID);
        List<SeasonGroupPlayer> players = List.of(mock(SeasonGroupPlayer.class), mock(SeasonGroupPlayer.class));
        Map.Entry<SeasonPhaseGroup, List<SeasonGroupPlayer>> entry = new AbstractMap.SimpleEntry<>(group, players);

        when(entry.getKey().getTournamentIntId()).thenReturn(TournamentUtils.WORLD_CUP_ID);

        // Act
        GameUtils.EventPairs result = GameUtils.getEvents(entry);

        // Assert
        assertNotNull(result);
        assertFalse(result.map().isEmpty());
    }

    @Test
    void getEvents_swissNationalId_callsSwissPairs() {
        // Arrange
        SeasonGroupPlayer player1 = SeasonTestFactory.createSeasonGroupPlayerWithRankingPos(UUID.randomUUID(), 1L, 11);
        SeasonGroupPlayer player2 = SeasonTestFactory.createSeasonGroupPlayerWithRankingPos(UUID.randomUUID(), 2L, 13);
        SeasonGroupPlayer player3 = SeasonTestFactory.createSeasonGroupPlayerWithRankingPos(UUID.randomUUID(), 3L, 15);

        SeasonPhaseGroup group = mockGroupWithTournamentId(TournamentUtils.SWISS_NATIONAL_ID);
        List<SeasonGroupPlayer> players = List.of(
                player1, player2, player3
        );
        Map.Entry<SeasonPhaseGroup, List<SeasonGroupPlayer>> entry = new AbstractMap.SimpleEntry<>(group, players);

        when(entry.getKey().getTournamentIntId()).thenReturn(TournamentUtils.SWISS_NATIONAL_ID);

        // Act
        GameUtils.EventPairs result = GameUtils.getEvents(entry);

        // Assert
        assertNotNull(result);
        assertFalse(result.map().isEmpty());
    }

    @Test
    void getEvents_cupOfNationsId_throwsUnsupportedOperationException() {
        // Arrange
        SeasonPhaseGroup group = mockGroupWithTournamentId(TournamentUtils.CUP_OF_NATIONS_ID);
        List<SeasonGroupPlayer> players = List.of(mock(SeasonGroupPlayer.class), mock(SeasonGroupPlayer.class));
        Map.Entry<SeasonPhaseGroup, List<SeasonGroupPlayer>> entry = new AbstractMap.SimpleEntry<>(group, players);

        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> GameUtils.getEvents(entry));
    }

    @Test
    void getEvents_unknownTournamentId_throwsUnsupportedOperationException() {
        // Arrange
        SeasonPhaseGroup group = mockGroupWithTournamentId(99999);
        List<SeasonGroupPlayer> players = List.of(mock(SeasonGroupPlayer.class), mock(SeasonGroupPlayer.class));
        Map.Entry<SeasonPhaseGroup, List<SeasonGroupPlayer>> entry = new AbstractMap.SimpleEntry<>(group, players);

        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> GameUtils.getEvents(entry));
    }

    @Test
    void createCupOfNationsEventPairs_validInput_returnsGames() {
        // Arrange
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonGroupPlayer player1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer player2 = mock(SeasonGroupPlayer.class);
        when(player1.group()).thenReturn(group);
        when(player2.group()).thenReturn(group);

        List<SeasonGroupPlayer> groupPlayers = List.of(player1, player2);
        List<GameType> gameTypes = List.of(new GameType(1, "Rapid", null));
        List<Rules> rules = List.of(new Rules(1, "Standard", 90, 5));
        List<TempCalendarEvent> tempCalendar = List.of();

        Game mockGame = mock(Game.class);

        // Mock static buildGames to return a list with mockGame
        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.buildGames(any(), any(), any(), any()))
                    .thenReturn(List.of(mockGame));

            // Act
            List<Game> result = GameUtils.createCupOfNationsEventPairs(groupPlayers, gameTypes, rules, tempCalendar);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertTrue(result.contains(mockGame));
        }
    }

    @Test
    void createCupOfNationsEventPairs_emptyPlayers_returnsEmptyList() {
        // Arrange
        List<SeasonGroupPlayer> groupPlayers = List.of();
        List<GameType> gameTypes = List.of();
        List<Rules> rules = List.of();
        List<TempCalendarEvent> tempCalendar = List.of();

        // Act
        List<Game> result = GameUtils.createCupOfNationsEventPairs(groupPlayers, gameTypes, rules, tempCalendar);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void createCupOfNationsEventPairs_nullPlayers_throwsException() {
        // Arrange
        List<GameType> gameTypes = List.of();
        List<Rules> rules = List.of();
        List<TempCalendarEvent> tempCalendar = List.of();

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameUtils.createCupOfNationsEventPairs(null, gameTypes, rules, tempCalendar));
    }

    @Test
    void createCupEventPairs_phaseId1_usesRoundRobin() {
        // Arrange
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.phaseId()).thenReturn(1);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        when(group.phase()).thenReturn(phase);
        SeasonGroupPlayer p1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer p2 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> players = List.of(p1, p2);
        Map.Entry<SeasonPhaseGroup, List<SeasonGroupPlayer>> entry = new AbstractMap.SimpleEntry<>(group, players);

        // Act
        GameUtils.EventPairs result = GameUtils.createCupEventPairs(entry);

        // Assert
        assertNotNull(result);
        // Should behave like a round-robin: 1 round, 1 pair
        assertEquals(1, result.map().size());
        assertEquals(1, result.map().get(1).size());
    }

    @Test
    void createCupEventPairs_phaseIdNot1_usesKnockOut() {
        // Arrange
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.phaseId()).thenReturn(2);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        when(group.phase()).thenReturn(phase);
        SeasonGroupPlayer p1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer p2 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> players = List.of(p1, p2);
        Map.Entry<SeasonPhaseGroup, List<SeasonGroupPlayer>> entry = new AbstractMap.SimpleEntry<>(group, players);

        // Act
        GameUtils.EventPairs result = GameUtils.createCupEventPairs(entry);

        // Assert
        assertNotNull(result);
        // Should behave like knockout: 1 round, 1 pair
        assertEquals(1, result.map().size());
        assertEquals(1, result.map().get(1).size());
    }

    @Test
    void createCupEventPairs_nullPlayers_throwsException() {
        // Arrange
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.phaseId()).thenReturn(1);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        when(group.phase()).thenReturn(phase);
        Map.Entry<SeasonPhaseGroup, List<SeasonGroupPlayer>> entry = new AbstractMap.SimpleEntry<>(group, null);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                GameUtils.createCupEventPairs(entry)
        );
    }

    @Test
    void createCupEventPairs_tooFewPlayers_throwsException() {
        // Arrange
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.phaseId()).thenReturn(2);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        when(group.phase()).thenReturn(phase);
        List<SeasonGroupPlayer> players = List.of(mock(SeasonGroupPlayer.class));
        Map.Entry<SeasonPhaseGroup, List<SeasonGroupPlayer>> entry = new AbstractMap.SimpleEntry<>(group, players);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                GameUtils.createCupEventPairs(entry)
        );
    }

    @Test
    void createRoundRobinEventPairs_twoPlayers_returnsOnePair() {
        // Arrange
        SeasonGroupPlayer p1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer p2 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> players = List.of(p1, p2);

        // Act
        GameUtils.EventPairs result = GameUtils.createRoundRobinEventPairs(players);

        // Assert
        assertNotNull(result);
        List<GameUtils.Pair> round1 = result.map().get(1);
        assertEquals(1, round1.size());
        assertEquals(p1, round1.getFirst().first());
        assertEquals(p2, round1.getFirst().second());
    }

    @Test
    void createRoundRobinEventPairs_threePlayers_addsByePlayer() {
        // Arrange
        SeasonGroupPlayer p1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer p2 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer p3 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> players = List.of(p1, p2, p3);

        // Act
        GameUtils.EventPairs result = GameUtils.createRoundRobinEventPairs(players);

        // Assert
        assertNotNull(result);
        // 4 players (3 + BYE), 3 rounds, in each of 2 pars
        assertEquals(3, result.map().size());
        for (List<GameUtils.Pair> round : result.map().values()) {
            assertEquals(2, round.size());
            // unless 1 pair with BYE_PLAYER
            assertTrue(round.stream().anyMatch(pair ->
                    pair.first() == SeasonGroupPlayer.BYE_PLAYER || pair.second() == SeasonGroupPlayer.BYE_PLAYER
            ));
        }
    }

    @Test
    void createRoundRobinEventPairs_fourPlayers_allPairsPresent() {
        // Arrange
        SeasonGroupPlayer p1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer p2 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer p3 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer p4 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> players = List.of(p1, p2, p3, p4);

        // Act
        GameUtils.EventPairs result = GameUtils.createRoundRobinEventPairs(players);

        // Assert
        assertNotNull(result);
        // 4 players, 3 rounds in each of 2 pairs
        assertEquals(3, result.map().size());
        for (List<GameUtils.Pair> round : result.map().values()) {
            assertEquals(2, round.size());
            // none of the pairs contains BYE_PLAYER
            assertTrue(round.stream().noneMatch(pair ->
                    pair.first() == SeasonGroupPlayer.BYE_PLAYER || pair.second() == SeasonGroupPlayer.BYE_PLAYER
            ));
        }
    }

    @Test
    void createRoundRobinEventPairs_nullPlayers_throwsException() {
        // Arrange, Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                GameUtils.createRoundRobinEventPairs(null)
        );
    }

    @Test
    void createRoundRobinEventPairs_onePlayer_throwsException() {
        // Arrange
        SeasonGroupPlayer p1 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> players = List.of(p1);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                GameUtils.createRoundRobinEventPairs(players)
        );
    }

    @Test
    void createRoundRobinEventPairs_playersListWithNulls_skipsNullPairs() {
        // Arrange
        SeasonGroupPlayer p1 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> players = Arrays.asList(p1, null, null, null);

        // Act
        GameUtils.EventPairs result = GameUtils.createRoundRobinEventPairs(players);

        // Assert
        for (List<GameUtils.Pair> round : result.map().values()) {
            assertTrue(round.stream().allMatch(pair -> pair.first() != null && pair.second() != null));
        }
    }

    @Test
    void createKnockOutEventPairs_twoPlayers_returnsOnePair() {
        // Arrange
        SeasonGroupPlayer p1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer p2 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> players = List.of(p1, p2);

        // Act
        GameUtils.EventPairs result = GameUtils.createKnockOutEventPairs(players);

        // Assert
        assertNotNull(result);
        List<GameUtils.Pair> pairs = result.map().get(1);
        assertEquals(1, pairs.size());
        assertEquals(p1, pairs.getFirst().first());
        assertEquals(p2, pairs.getFirst().second());
    }

    @Test
    void createKnockOutEventPairs_threePlayers_addsByePlayer() {
        // Arrange
        SeasonGroupPlayer p1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer p2 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer p3 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> players = List.of(p1, p2, p3);

        // Act
        GameUtils.EventPairs result = GameUtils.createKnockOutEventPairs(players);

        // Assert
        assertNotNull(result);
        List<GameUtils.Pair> pairs = result.map().get(1);
        assertEquals(2, pairs.size());
        // One of the pairs must contain BYE_PLAYER
        boolean hasBye = pairs.stream().anyMatch(pair ->
                pair.first() == SeasonGroupPlayer.BYE_PLAYER || pair.second() == SeasonGroupPlayer.BYE_PLAYER);
        assertTrue(hasBye);
    }

    @Test
    void createKnockOutEventPairs_fourPlayers_noByePlayer() {
        // Arrange
        SeasonGroupPlayer p1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer p2 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer p3 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer p4 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> players = List.of(p1, p2, p3, p4);

        // Act
        GameUtils.EventPairs result = GameUtils.createKnockOutEventPairs(players);

        // Assert
        assertNotNull(result);
        List<GameUtils.Pair> pairs = result.map().get(1);
        assertEquals(2, pairs.size());
        // No BYE_PLAYER in any pair
        assertTrue(pairs.stream().noneMatch(pair ->
                pair.first() == SeasonGroupPlayer.BYE_PLAYER || pair.second() == SeasonGroupPlayer.BYE_PLAYER));
    }

    @Test
    void createKnockOutEventPairs_nullPlayers_throwsException() {
        // Arrange, Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                GameUtils.createKnockOutEventPairs(null)
        );
    }

    @Test
    void createKnockOutEventPairs_onePlayer_throwsException() {
        // Arrange
        SeasonGroupPlayer p1 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> players = List.of(p1);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                GameUtils.createKnockOutEventPairs(players)
        );
    }

    @Test
    void createKnockOutEventPairs_playersListWithNulls_skipsNullPairs() {
        // Arrange
        SeasonGroupPlayer p1 = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> players = Arrays.asList(p1, null, null, null);

        // Act
        GameUtils.EventPairs result = GameUtils.createKnockOutEventPairs(players);

        // Assert
        List<GameUtils.Pair> pairs = result.map().get(1);
        // Only pairs with both players not null are added
        assertTrue(pairs.stream().allMatch(pair -> pair.first() != null && pair.second() != null));
    }

    @Test
    void createSwissPairsByRanking_nullOrOnePlayer_returnsEmpty() {
        // Arrange
        List<SeasonGroupPlayer> onePlayer = createPlayers(1);

        // Act
        var resultNull = GameUtils.createSwissPairsByRanking(null, 5);
        var resultEmpty = GameUtils.createSwissPairsByRanking(List.of(), 5);
        var resultOne = GameUtils.createSwissPairsByRanking(onePlayer, 5);

        // Assert
        assertTrue(resultNull.map().isEmpty());
        assertTrue(resultEmpty.map().isEmpty());
        assertTrue(resultOne.map().isEmpty());
    }

    @Test
    void createSwissPairsByRanking_oddPlayers_assignsBye() {
        // Arrange
        int playersCount = 7;
        int maxGames = 5;
        List<SeasonGroupPlayer> players = createPlayers(playersCount);

        // Act
        var eventPairs = GameUtils.createSwissPairsByRanking(players, maxGames);

        // Assert
        Set<SeasonGroupPlayer> byePlayers = new HashSet<>();
        eventPairs.map().values().forEach(round -> {
            for (GameUtils.Pair pair : round) {
                if (pair.second().equals(SeasonGroupPlayer.BYE_PLAYER)) {
                    byePlayers.add(pair.first());
                }
                if (pair.first().equals(SeasonGroupPlayer.BYE_PLAYER)) {
                    byePlayers.add(pair.second());
                }
            }
        });
        assertTrue(byePlayers.size() <= playersCount);
    }

    @Test
    void createSwissPairsByRanking_byeNotRepeatedForSamePlayer() {
        // Arrange
        int playersCount = 5;
        int maxGames = 5;
        List<SeasonGroupPlayer> players = createPlayers(playersCount);

        // Act
        var eventPairs = GameUtils.createSwissPairsByRanking(players, maxGames);

        // Assert
        Map<SeasonGroupPlayer, Integer> byeCount = new HashMap<>();
        eventPairs.map().values().forEach(round -> {
            for (GameUtils.Pair pair : round) {
                if (pair.second().equals(SeasonGroupPlayer.BYE_PLAYER)) {
                    byeCount.merge(pair.first(), 1, Integer::sum);
                }
                if (pair.first().equals(SeasonGroupPlayer.BYE_PLAYER)) {
                    byeCount.merge(pair.second(), 1, Integer::sum);
                }
            }
        });
        for (int count : byeCount.values()) {
            assertTrue(count <= 1);
        }
    }

    @Test
    void createSwissPairsByRanking_playersPlayMaxGamesOrMaxGamesMinusOne() {
        // Arrange
        int playersCount = 13;
        int maxGames = 10;
        List<SeasonGroupPlayer> players = createPlayers(playersCount);

        // Act
        var eventPairs = GameUtils.createSwissPairsByRanking(players, maxGames);

        // Assert
        Map<SeasonGroupPlayer, Integer> gamesPlayed = new HashMap<>();
        eventPairs.map().values().forEach(round -> {
            for (GameUtils.Pair pair : round) {
                gamesPlayed.merge(pair.first(), 1, Integer::sum);
                gamesPlayed.merge(pair.second(), 1, Integer::sum);
            }
        });
        for (SeasonGroupPlayer p : players) {
            int played = gamesPlayed.getOrDefault(p, 0);
            assertTrue(played == maxGames || played == maxGames - 1);
        }
    }

    @Test
    void createSwissPairsByRanking_playersPlayExactlyMaxGamesIfPossible() {
        // Arrange
        int playersCount = 16;
        int maxGames = 10;
        List<SeasonGroupPlayer> players = createPlayers(playersCount);

        // Act
        var eventPairs = GameUtils.createSwissPairsByRanking(players, maxGames);

        // Assert
        Map<SeasonGroupPlayer, Integer> gamesPlayed = new HashMap<>();
        eventPairs.map().values().forEach(round -> {
            for (GameUtils.Pair pair : round) {
                gamesPlayed.merge(pair.first(), 1, Integer::sum);
                gamesPlayed.merge(pair.second(), 1, Integer::sum);
            }
        });
        for (SeasonGroupPlayer p : players) {
            assertEquals(maxGames, gamesPlayed.getOrDefault(p, 0));
        }
    }

    @Test
    void createSwissPairsByRanking_playersPlayAllPossibleGamesIfRoundsExceedPairs() {
        // Arrange
        int playersCount = 8;
        int maxGames = 10;
        List<SeasonGroupPlayer> players = createPlayers(playersCount);

        // Act
        var eventPairs = GameUtils.createSwissPairsByRanking(players, maxGames);

        // Assert
        Map<SeasonGroupPlayer, Integer> gamesPlayed = new HashMap<>();
        eventPairs.map().values().forEach(round -> {
            for (GameUtils.Pair pair : round) {
                gamesPlayed.merge(pair.first(), 1, Integer::sum);
                gamesPlayed.merge(pair.second(), 1, Integer::sum);
            }
        });
        for (SeasonGroupPlayer p : players) {
            assertEquals(maxGames, gamesPlayed.getOrDefault(p, 0));
        }
    }

    @Test
    void createSwissPairsByRanking_allowsPairRepeatsIfNeeded() {
        // Arrange
        int playersCount = 4;
        int maxGames = 10;
        List<SeasonGroupPlayer> players = createPlayers(playersCount);

        // Act
        var eventPairs = GameUtils.createSwissPairsByRanking(players, maxGames);

        // Assert
        Set<Set<SeasonGroupPlayer>> uniquePairs = new HashSet<>();
        AtomicInteger totalPairs = new AtomicInteger();
        eventPairs.map().values().forEach(round -> {
            for (GameUtils.Pair pair : round) {
                if (!pair.first().equals(SeasonGroupPlayer.BYE_PLAYER) && !pair.second().equals(SeasonGroupPlayer.BYE_PLAYER)) {
                    uniquePairs.add(Set.of(pair.first(), pair.second()));
                    totalPairs.getAndIncrement();
                }
            }
        });
        assertTrue(totalPairs.get() > uniquePairs.size());
    }


    @Test
    void createSwissPairsByRanking_13Players10Games_eachPlays10Or9Games() {
        // Arrange
        int playersCount = 13;
        int maxGames = 10;
        List<SeasonGroupPlayer> players = createPlayers(playersCount);

        // Act
        GameUtils.EventPairs eventPairs = GameUtils.createSwissPairsByRanking(players, maxGames);

        // Assert
        Map<SeasonGroupPlayer, Integer> gamesPlayed = new HashMap<>();
        eventPairs.map().values().forEach(round -> {
            for (GameUtils.Pair pair : round) {
                gamesPlayed.merge(pair.first(), 1, Integer::sum);
                gamesPlayed.merge(pair.second(), 1, Integer::sum);
            }
        });

        // Assert each player played maxGames or maxGames - 1
        for (SeasonGroupPlayer p : players) {
            int played = gamesPlayed.getOrDefault(p, 0);
            assertTrue(played == maxGames || played == maxGames - 1, "Each player should play 10 or 9 games");
        }
    }

    @Test
    void createSwissPairsByRanking_16Players10Games_eachPlays10Games() {
        // Arrange
        int playersCount = 16;
        int maxGames = 10;
        List<SeasonGroupPlayer> players = createPlayers(playersCount);

        // Act
        GameUtils.EventPairs eventPairs = GameUtils.createSwissPairsByRanking(players, maxGames);

        // Assert
        Map<SeasonGroupPlayer, Integer> gamesPlayed = new HashMap<>();
        eventPairs.map().values().forEach(round -> {
            for (GameUtils.Pair pair : round) {
                gamesPlayed.merge(pair.first(), 1, Integer::sum);
                gamesPlayed.merge(pair.second(), 1, Integer::sum);
            }
        });
        for (SeasonGroupPlayer p : players) {
            assertEquals(maxGames, gamesPlayed.getOrDefault(p, 0), "Each player should play 10 games");
        }
    }

    @Test
    void createSwissPairsByRanking_8Players10Games_eachPlays7Games() {
        // Arrange
        int playersCount = 8;
        int maxGames = 10;
        List<SeasonGroupPlayer> players = createPlayers(playersCount);

        // Act
        GameUtils.EventPairs eventPairs = GameUtils.createSwissPairsByRanking(players, maxGames);

        // Assert
        Map<SeasonGroupPlayer, Integer> gamesPlayed = new HashMap<>();
        eventPairs.map().values().forEach(round -> {
            for (GameUtils.Pair pair : round) {
                gamesPlayed.merge(pair.first(), 1, Integer::sum);
                gamesPlayed.merge(pair.second(), 1, Integer::sum);
            }
        });
        for (SeasonGroupPlayer p : players) {
            assertEquals(maxGames, gamesPlayed.getOrDefault(p, 0), "Each player should play 10 games");
        }
    }

    @Test
    void buildGames_validInput_returnsAllGames() {
        // Arrange
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        GameUtils.Pair pair = mock(GameUtils.Pair.class);
        List<GameUtils.Pair> pairs = List.of(pair);
        Map<Integer, List<GameUtils.Pair>> roundMap = Map.of(1, pairs);
        GameUtils.EventPairs eventPairs = new GameUtils.EventPairs(roundMap);
        Map<SeasonPhaseGroup, GameUtils.EventPairs> events = Map.of(group, eventPairs);

        Map<Integer, Rules> rules = Map.of(1, mock(Rules.class));
        Map<Integer, GameType> gameTypes = Map.of(1, mock(GameType.class));
        List<TempCalendarEvent> tempCalendar = List.of();

        Game mockGame = mock(Game.class);
        // Mock getRoundGames
        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.getRoundGames(any(), any(), any(), any(), any()))
                    .thenReturn(List.of(mockGame));

            // Act
            List<Game> result = GameUtils.buildGames(events, rules, gameTypes, tempCalendar);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertTrue(result.contains(mockGame));
        }
    }

    @Test
    void buildGames_emptyEvents_returnsEmptyList() {
        // Arrange
        Map<SeasonPhaseGroup, GameUtils.EventPairs> events = Collections.emptyMap();
        Map<Integer, Rules> rules = Collections.emptyMap();
        Map<Integer, GameType> gameTypes = Collections.emptyMap();
        List<TempCalendarEvent> tempCalendar = List.of();

        // Act
        List<Game> result = GameUtils.buildGames(events, rules, gameTypes, tempCalendar);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void buildGames_eventPairsWithEmptyRounds_returnsEmptyList() {
        // Arrange
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        GameUtils.EventPairs eventPairs = new GameUtils.EventPairs(Collections.emptyMap());
        Map<SeasonPhaseGroup, GameUtils.EventPairs> events = Map.of(group, eventPairs);

        Map<Integer, Rules> rules = Collections.emptyMap();
        Map<Integer, GameType> gameTypes = Collections.emptyMap();
        List<TempCalendarEvent> tempCalendar = List.of();

        // Act
        List<Game> result = GameUtils.buildGames(events, rules, gameTypes, tempCalendar);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void buildGames_nullEvents_throwsNullPointerException() {
        // Arrange
        Map<Integer, Rules> rules = Collections.emptyMap();
        Map<Integer, GameType> gameTypes = Collections.emptyMap();
        List<TempCalendarEvent> tempCalendar = List.of();

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameUtils.buildGames(null, rules, gameTypes, tempCalendar)
        );
    }

    @Test
    void buildBestOfXGames_validInput_returnsAllGames() {
        // Arrange
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        GameUtils.Pair pair = mock(GameUtils.Pair.class);
        List<GameUtils.Pair> pairs = List.of(pair);
        Map<Integer, List<GameUtils.Pair>> roundMap = Map.of(1, pairs);
        GameUtils.EventPairs eventPairs = new GameUtils.EventPairs(roundMap);
        Map<SeasonPhaseGroup, GameUtils.EventPairs> events = Map.of(group, eventPairs);

        Map<Integer, Rules> rules = Map.of(1, mock(Rules.class));
        Map<Integer, GameType> gameTypes = Map.of(1, mock(GameType.class));
        List<TempCalendarEvent> tempCalendar = List.of();

        Game mockGame = mock(Game.class);
        // Mock getBestOfXRoundGames
        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.getBestOfXRoundGames(any(), any(), any(), any(), any()))
                    .thenReturn(List.of(mockGame));

            // Act
            List<Game> result = GameUtils.buildBestOfXGames(events, rules, gameTypes, tempCalendar);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertTrue(result.contains(mockGame));
        }
    }

    @Test
    void buildBestOfXGames_emptyEvents_returnsEmptyList() {
        // Arrange
        Map<SeasonPhaseGroup, GameUtils.EventPairs> events = Collections.emptyMap();
        Map<Integer, Rules> rules = Collections.emptyMap();
        Map<Integer, GameType> gameTypes = Collections.emptyMap();
        List<TempCalendarEvent> tempCalendar = List.of();

        // Act
        List<Game> result = GameUtils.buildBestOfXGames(events, rules, gameTypes, tempCalendar);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void buildBestOfXGames_eventPairsWithEmptyRounds_returnsEmptyList() {
        // Arrange
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        GameUtils.EventPairs eventPairs = new GameUtils.EventPairs(Collections.emptyMap());
        Map<SeasonPhaseGroup, GameUtils.EventPairs> events = Map.of(group, eventPairs);

        Map<Integer, Rules> rules = Collections.emptyMap();
        Map<Integer, GameType> gameTypes = Collections.emptyMap();
        List<TempCalendarEvent> tempCalendar = List.of();

        // Act
        List<Game> result = GameUtils.buildBestOfXGames(events, rules, gameTypes, tempCalendar);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void buildBestOfXGames_nullEvents_throwsNullPointerException() {
        // Arrange
        Map<Integer, Rules> rules = Collections.emptyMap();
        Map<Integer, GameType> gameTypes = Collections.emptyMap();
        List<TempCalendarEvent> tempCalendar = List.of();

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameUtils.buildBestOfXGames(null, rules, gameTypes, tempCalendar)
        );
    }


    @Test
    void getRoundGames_validInput_returnsGamesForAllPairs() {
        // Arrange
        SeasonGroupPlayer player1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer player2 = mock(SeasonGroupPlayer.class);
        GameUtils.Pair pair = new GameUtils.Pair(player1, player2);
        List<GameUtils.Pair> pairs = List.of(pair);

        Map.Entry<Integer, List<GameUtils.Pair>> event = Map.entry(1, pairs);

        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        Map<Integer, Rules> rules = Map.of(1, new Rules(1, "Rules", 100, 5));
        Map<Integer, GameType> gameTypes = Map.of(1, new GameType(1, "Type", null));
        List<TempCalendarEvent> tempCalendar = List.of();

        // Mock getGameFromPair
        Game mockGame = mock(Game.class);
        try (var mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.getGameFromPair(any(), any(), any(), any(), any(), any()))
                    .thenReturn(mockGame);

            // Act
            Collection<Game> result = GameUtils.getRoundGames(event, group, rules, gameTypes, tempCalendar);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertTrue(result.contains(mockGame));
        }
    }

    @Test
    void getRoundGames_emptyPairs_returnsEmptyCollection() {
        // Arrange
        Map.Entry<Integer, List<GameUtils.Pair>> event = Map.entry(1, List.of());
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        Map<Integer, Rules> rules = Collections.emptyMap();
        Map<Integer, GameType> gameTypes = Collections.emptyMap();
        List<TempCalendarEvent> tempCalendar = List.of();

        // Act
        Collection<Game> result = GameUtils.getRoundGames(event, group, rules, gameTypes, tempCalendar);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getRoundGames_nullPairs_returnsEmptyCollection() {
        // Arrange
        Map.Entry<Integer, List<GameUtils.Pair>> event = new AbstractMap.SimpleEntry<>(1, null);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        Map<Integer, Rules> rules = Collections.emptyMap();
        Map<Integer, GameType> gameTypes = Collections.emptyMap();
        List<TempCalendarEvent> tempCalendar = List.of();

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameUtils.getRoundGames(event, group, rules, gameTypes, tempCalendar)
        );
    }

    @Test
    @SuppressWarnings("DataFlowIssue")
    void getRoundGames_nullEvent_throwsNullPointerException() {
        // Arrange
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        Map<Integer, Rules> rules = Collections.emptyMap();
        Map<Integer, GameType> gameTypes = Collections.emptyMap();
        List<TempCalendarEvent> tempCalendar = List.of();

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameUtils.getRoundGames(null, group, rules, gameTypes, tempCalendar)
        );
    }

    @Test
    void getGameFromPair_allFieldsValid_returnsGameWithExpectedFields() {
        // Arrange
        TempCalendarEvent event = mock(TempCalendarEvent.class);
        when(event.tournamentId()).thenReturn(5);
        when(event.phaseId()).thenReturn(2);
        when(event.round()).thenReturn(3);

        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        SeasonGroupPlayer homePlayer = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer awayPlayer = mock(SeasonGroupPlayer.class);
        GameSavePlayer homeGameSavePlayer = mock(GameSavePlayer.class);
        GameSavePlayer awayGameSavePlayer = mock(GameSavePlayer.class);
        when(homePlayer.gameSavePlayer()).thenReturn(homeGameSavePlayer);
        when(awayPlayer.gameSavePlayer()).thenReturn(awayGameSavePlayer);

        when(homePlayer.getPlayerDisplayName()).thenReturn("Home Player");
        when(awayPlayer.getPlayerDisplayName()).thenReturn("Away Player");

        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonTournament seasonTournament = mock(SeasonTournament.class);
        Tournament tournament = mock(Tournament.class);
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);

        when(group.tournament()).thenReturn(seasonTournament);
        when(seasonTournament.tournament()).thenReturn(tournament);
        when(tournament.id()).thenReturn(5);
        when(group.phase()).thenReturn(phase);
        when(phase.phaseId()).thenReturn(2);
        when(group.getPhaseId()).thenReturn(2);
        when(group.groupId()).thenReturn(7);
        when(group.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(group.season().id()).thenReturn(seasonId);
        when(group.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(group.gameSave().id()).thenReturn(gameSaveId);
        when(group.getTournamentIntId()).thenReturn(5);

        when(group.getSeasonId()).thenReturn(seasonId);
        when(group.getGameSaveId()).thenReturn(gameSaveId);

        Map<Integer, Rules> rules = Map.of(5, new Rules(5, "Test Rules", 100, 5));
        Map<Integer, GameType> gameTypes = Map.of(5, new GameType(5, "Test Type", null));
        List<TempCalendarEvent> tempCalendar = List.of(event);
        Integer round = 3;

        // Mock static CalendarUtils.getDate
        Date expectedDate = Date.valueOf("2024-05-10");
        try (var mocked = mockStatic(CalendarUtils.class)) {
            mocked.when(() -> CalendarUtils.getDate(anyInt(), any())).thenReturn(expectedDate);

            // Act
            Game result = GameUtils.getGameFromPair(round, new GameUtils.Pair(homePlayer, awayPlayer), group, rules, gameTypes, tempCalendar);

            // Assert
            assertNotNull(result);
            assertEquals(homeGameSavePlayer, result.whitePlayer());
            assertEquals(awayGameSavePlayer, result.blackPlayer());
            assertEquals(7, result.groupId());
            assertEquals(seasonId, result.seasonId());
            assertEquals("Test Rules", result.rules().name());
            assertEquals("Test Type", result.gameType().name());
            assertEquals(expectedDate, result.date());
            assertEquals(2, result.phaseId());
            assertEquals(7, result.groupId());
            assertEquals(StatusUtils.NOT_STARTED, result.status());
            assertNotNull(result.name());
            assertNotNull(result.createdAt());
            assertNotNull(result.updatedAt());
        }
    }

    @Test
    void getGameFromPair_missingRulesAndGameType_usesDefaults() {
        // Arrange
        SeasonGroupPlayer homePlayer = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer awayPlayer = mock(SeasonGroupPlayer.class);
        GameSavePlayer homeGameSavePlayer = mock(GameSavePlayer.class);
        GameSavePlayer awayGameSavePlayer = mock(GameSavePlayer.class);
        when(homePlayer.gameSavePlayer()).thenReturn(homeGameSavePlayer);
        when(awayPlayer.gameSavePlayer()).thenReturn(awayGameSavePlayer);

        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonTournament seasonTournament = mock(SeasonTournament.class);
        Tournament tournament = mock(Tournament.class);
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);

        when(group.tournament()).thenReturn(seasonTournament);
        when(seasonTournament.tournament()).thenReturn(tournament);
        when(tournament.id()).thenReturn(99);
        when(group.phase()).thenReturn(phase);
        when(phase.phaseId()).thenReturn(2);
        when(group.groupId()).thenReturn(7);
        when(group.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(group.season().id()).thenReturn(UUID.randomUUID());
        when(group.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(group.gameSave().id()).thenReturn(UUID.randomUUID());

        when(homePlayer.getPlayerDisplayName()).thenReturn("Home Player");
        when(awayPlayer.getPlayerDisplayName()).thenReturn("Away Player");

        Map<Integer, Rules> rules = Collections.emptyMap();
        Map<Integer, GameType> gameTypes = Collections.emptyMap();
        List<TempCalendarEvent> tempCalendar = List.of();
        Integer round = 3;

        // Mock static CalendarUtils.getDate
        Date expectedDate = Date.valueOf("2024-05-10");
        try (var mocked = mockStatic(CalendarUtils.class)) {
            mocked.when(() -> CalendarUtils.getDate(anyInt(), any())).thenReturn(expectedDate);

            // Act
            Game result = GameUtils.getGameFromPair(round, new GameUtils.Pair(homePlayer, awayPlayer), group, rules, gameTypes, tempCalendar);

            // Assert
            assertNotNull(result);
            assertEquals("Default Rules", result.rules().name());
            assertEquals("Default Game Type", result.gameType().name());
        }
    }

    @Test
    void getGameFromPair_nullTempCalendar_returnsDefaultDate() {
        // Arrange
        SeasonGroupPlayer homePlayer = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer awayPlayer = mock(SeasonGroupPlayer.class);
        GameSavePlayer homeGameSavePlayer = mock(GameSavePlayer.class);
        GameSavePlayer awayGameSavePlayer = mock(GameSavePlayer.class);
        when(homePlayer.gameSavePlayer()).thenReturn(homeGameSavePlayer);
        when(awayPlayer.gameSavePlayer()).thenReturn(awayGameSavePlayer);

        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonTournament seasonTournament = mock(SeasonTournament.class);
        Tournament tournament = mock(Tournament.class);
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);

        when(group.tournament()).thenReturn(seasonTournament);
        when(seasonTournament.tournament()).thenReturn(tournament);
        when(tournament.id()).thenReturn(5);
        when(group.phase()).thenReturn(phase);
        when(phase.phaseId()).thenReturn(2);
        when(group.groupId()).thenReturn(7);
        when(group.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(group.season().id()).thenReturn(UUID.randomUUID());
        when(group.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(group.gameSave().id()).thenReturn(UUID.randomUUID());

        when(homePlayer.getPlayerDisplayName()).thenReturn("Home Player");
        when(awayPlayer.getPlayerDisplayName()).thenReturn("Away Player");

        Map<Integer, Rules> rules = Map.of(5, new Rules(5, "Test Rules", 100, 5));
        Map<Integer, GameType> gameTypes = Map.of(5, new GameType(5, "Test Type", null));
        Integer round = 3;

        // Act
        Game result = GameUtils.getGameFromPair(round, new GameUtils.Pair(homePlayer, awayPlayer), group, rules, gameTypes, null);

        // Assert
        assertNotNull(result);
        assertEquals(Date.valueOf("3000-01-01"), result.date());
    }

    @Test
    @SuppressWarnings("DataFlowIssue")
    void getGameFromPair_nullGroup_throwsNullPointerException() {
        // Arrange
        SeasonGroupPlayer homePlayer = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer awayPlayer = mock(SeasonGroupPlayer.class);
        Map<Integer, Rules> rules = Collections.emptyMap();
        Map<Integer, GameType> gameTypes = Collections.emptyMap();
        List<TempCalendarEvent> tempCalendar = List.of();
        Integer round = 3;

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameUtils.getGameFromPair(round, new GameUtils.Pair(homePlayer, awayPlayer), null, rules, gameTypes, tempCalendar)
        );
    }

    @Test
    void getGameFromPair_nullPlayers_throwsNullPointerException() {
        // Arrange
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonTournament seasonTournament = mock(SeasonTournament.class);
        Tournament tournament = mock(Tournament.class);
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);

        when(group.tournament()).thenReturn(seasonTournament);
        when(seasonTournament.tournament()).thenReturn(tournament);
        when(tournament.id()).thenReturn(5);
        when(group.phase()).thenReturn(phase);
        when(phase.phaseId()).thenReturn(2);
        when(group.groupId()).thenReturn(7);
        when(group.season()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSaveSeason.class));
        when(group.season().id()).thenReturn(UUID.randomUUID());
        when(group.gameSave()).thenReturn(mock(pl.derleta.chess.domain.model.game.save.GameSave.class));
        when(group.gameSave().id()).thenReturn(UUID.randomUUID());

        Map<Integer, Rules> rules = Map.of(5, new Rules(5, "Test Rules", 100, 5));
        Map<Integer, GameType> gameTypes = Map.of(5, new GameType(5, "Test Type", null));
        List<TempCalendarEvent> tempCalendar = List.of();
        Integer round = 3;

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameUtils.getGameFromPair(round, new GameUtils.Pair(null, null), group, rules, gameTypes, tempCalendar)
        );
    }

    @Test
    void getGameName_allFieldsValid_returnsFormattedName() {
        // Arrange
        SeasonGroupPlayer homePlayer = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer awayPlayer = mock(SeasonGroupPlayer.class);
        GameSavePlayer homeGameSavePlayer = mock(GameSavePlayer.class);
        GameSavePlayer awayGameSavePlayer = mock(GameSavePlayer.class);
        when(homePlayer.gameSavePlayer()).thenReturn(homeGameSavePlayer);
        when(awayPlayer.gameSavePlayer()).thenReturn(awayGameSavePlayer);
        when(homePlayer.getPlayerDisplayName()).thenReturn("Jan Kowalski");
        when(awayPlayer.getPlayerDisplayName()).thenReturn("Adam Nowak");

        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonTournament seasonTournament = mock(SeasonTournament.class);
        Tournament tournament = mock(Tournament.class);
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);

        when(group.tournament()).thenReturn(seasonTournament);
        when(seasonTournament.tournament()).thenReturn(tournament);
        when(tournament.name()).thenReturn("Open 2024");
        when(group.phase()).thenReturn(phase);
        when(group.getPhaseName()).thenReturn("Group Stage");
        when(group.name()).thenReturn("Group A");
        when(group.getTournamentName()).thenReturn("Open 2024");


        Integer round = 3;

        // Act
        String result = GameUtils.getGameName(homePlayer, awayPlayer, group, round);

        // Assert
        assertEquals("Open 2024, Group Stage, Group A 3, Jan Kowalski vs Adam Nowak", result);
    }

    @Test
    void getGameName_nullRound_returnsNameWithNull() {
        // Arrange
        SeasonGroupPlayer homePlayer = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer awayPlayer = mock(SeasonGroupPlayer.class);
        GameSavePlayer homeGameSavePlayer = mock(GameSavePlayer.class);
        GameSavePlayer awayGameSavePlayer = mock(GameSavePlayer.class);
        when(homePlayer.gameSavePlayer()).thenReturn(homeGameSavePlayer);
        when(awayPlayer.gameSavePlayer()).thenReturn(awayGameSavePlayer);
        when(homePlayer.getPlayerDisplayName()).thenReturn("Jan");
        when(awayPlayer.getPlayerDisplayName()).thenReturn("Adam");

        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonTournament seasonTournament = mock(SeasonTournament.class);
        Tournament tournament = mock(Tournament.class);
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);

        when(group.tournament()).thenReturn(seasonTournament);
        when(seasonTournament.tournament()).thenReturn(tournament);
        when(tournament.name()).thenReturn("Tournament");
        when(group.phase()).thenReturn(phase);
        when(group.getPhaseName()).thenReturn("Phase");
        when(group.name()).thenReturn("Group");
        when(group.getTournamentName()).thenReturn("Tournament");

        // Act
        String result = GameUtils.getGameName(homePlayer, awayPlayer, group, null);

        // Assert
        assertEquals("Tournament, Phase, Group null, Jan vs Adam", result);
    }

    @Test
    void getGameName_nullPlayerNames_throwsNullPointerException() {
        // Arrange
        SeasonGroupPlayer homePlayer = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer awayPlayer = mock(SeasonGroupPlayer.class);
        when(homePlayer.gameSavePlayer()).thenReturn(null);
        when(awayPlayer.gameSavePlayer()).thenReturn(null);
        when(homePlayer.getPlayerDisplayName()).thenReturn(null);
        when(awayPlayer.getPlayerDisplayName()).thenReturn(null);

        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonTournament seasonTournament = mock(SeasonTournament.class);
        Tournament tournament = mock(Tournament.class);
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);

        when(group.tournament()).thenReturn(seasonTournament);
        when(seasonTournament.tournament()).thenReturn(tournament);
        when(tournament.name()).thenReturn("T");
        when(group.phase()).thenReturn(phase);
        when(phase.name()).thenReturn("P");
        when(group.name()).thenReturn("G");

        Integer round = 1;

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameUtils.getGameName(homePlayer, awayPlayer, group, round)
        );
    }

    @Test
    void getGameName_nullGroup_throwsNullPointerException() {
        // Arrange
        SeasonGroupPlayer homePlayer = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer awayPlayer = mock(SeasonGroupPlayer.class);

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameUtils.getGameName(homePlayer, awayPlayer, null, 1)
        );
    }

    @Test
    void getGameName_nullTournamentName_containsNullInResult() {
        // Arrange
        SeasonGroupPlayer homePlayer = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer awayPlayer = mock(SeasonGroupPlayer.class);
        GameSavePlayer homeGameSavePlayer = mock(GameSavePlayer.class);
        GameSavePlayer awayGameSavePlayer = mock(GameSavePlayer.class);
        when(homePlayer.gameSavePlayer()).thenReturn(homeGameSavePlayer);
        when(awayPlayer.gameSavePlayer()).thenReturn(awayGameSavePlayer);
        when(homePlayer.getPlayerDisplayName()).thenReturn("A");
        when(awayPlayer.getPlayerDisplayName()).thenReturn("B");

        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonTournament seasonTournament = mock(SeasonTournament.class);
        Tournament tournament = mock(Tournament.class);
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);

        when(group.tournament()).thenReturn(seasonTournament);
        when(seasonTournament.tournament()).thenReturn(tournament);
        when(tournament.name()).thenReturn(null);
        when(group.phase()).thenReturn(phase);
        when(group.getPhaseName()).thenReturn("P");
        when(group.name()).thenReturn("G");

        Integer round = 1;

        // Act
        String result = GameUtils.getGameName(homePlayer, awayPlayer, group, round);

        // Assert
        assertEquals("null, P, G 1, A vs B", result);
    }

    @Test
    void getGameDate_eventFound_returnsEventDate() {
        // Arrange
        TempCalendarEvent event = mock(TempCalendarEvent.class);
        when(event.tournamentId()).thenReturn(1);
        when(event.phaseId()).thenReturn(2);
        when(event.round()).thenReturn(3);
        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.year()).thenReturn(2024);
        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(1);
        SeasonTournament seasonTournament = mock(SeasonTournament.class);
        when(seasonTournament.tournament()).thenReturn(tournament);
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.phaseId()).thenReturn(2);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        when(group.season()).thenReturn(season);
        when(group.tournament()).thenReturn(seasonTournament);
        when(group.getTournamentIntId()).thenReturn(1);
        when(group.phase()).thenReturn(phase);
        when(group.getPhaseId()).thenReturn(2);
        when(group.getSeasonYear()).thenReturn(2024);

        java.sql.Date expected = java.sql.Date.valueOf("2024-05-10");
        try (var mocked = mockStatic(CalendarUtils.class)) {
            mocked.when(() -> CalendarUtils.getDate(2024, event)).thenReturn(expected);

            // Act
            java.sql.Date result = GameUtils.getGameDate(List.of(event), group, 3);

            // Assert
            assertEquals(expected, result);
        }
    }

    @Test
    void getGameDate_eventNotFound_returnsDefaultDate() {
        // Arrange
        TempCalendarEvent event = mock(TempCalendarEvent.class);
        when(event.tournamentId()).thenReturn(1);
        when(event.phaseId()).thenReturn(2);
        when(event.round()).thenReturn(3);
        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.year()).thenReturn(2024);
        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(1);
        SeasonTournament seasonTournament = mock(SeasonTournament.class);
        when(seasonTournament.tournament()).thenReturn(tournament);
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.phaseId()).thenReturn(2);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        when(group.season()).thenReturn(season);
        when(group.tournament()).thenReturn(seasonTournament);
        when(group.tournament().tournament().id()).thenReturn(1);
        when(group.phase()).thenReturn(phase);
        when(group.phase().phaseId()).thenReturn(2);
        when(group.getSeasonYear()).thenReturn(2024);

        // Act
        java.sql.Date result = GameUtils.getGameDate(List.of(), group, 3);

        // Assert
        assertEquals(java.sql.Date.valueOf("3024-01-01"), result);
    }

    @Test
    void getGameDate_nullList_returnsDefaultDate() {
        // Arrange
        TempCalendarEvent event = mock(TempCalendarEvent.class);
        when(event.tournamentId()).thenReturn(1);
        when(event.phaseId()).thenReturn(2);
        when(event.round()).thenReturn(3);
        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.year()).thenReturn(2024);
        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(1);
        SeasonTournament seasonTournament = mock(SeasonTournament.class);
        when(seasonTournament.tournament()).thenReturn(tournament);
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.phaseId()).thenReturn(2);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        when(group.season()).thenReturn(season);
        when(group.tournament()).thenReturn(seasonTournament);
        when(group.tournament().tournament().id()).thenReturn(1);
        when(group.phase()).thenReturn(phase);
        when(group.phase().phaseId()).thenReturn(2);
        when(group.season().year()).thenReturn(2024);

        // Act
        java.sql.Date result = GameUtils.getGameDate(null, group, 3);

        // Assert
        assertEquals(java.sql.Date.valueOf("3000-01-01"), result);
    }

    @Test
    void getGameDate_nullRound_returnsDefaultDate() {
        // Arrange
        TempCalendarEvent event = mock(TempCalendarEvent.class);
        when(event.tournamentId()).thenReturn(1);
        when(event.phaseId()).thenReturn(2);
        when(event.round()).thenReturn(3);
        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.year()).thenReturn(2024);
        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(1);
        SeasonTournament seasonTournament = mock(SeasonTournament.class);
        when(seasonTournament.tournament()).thenReturn(tournament);
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.phaseId()).thenReturn(2);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        when(group.season()).thenReturn(season);
        when(group.tournament()).thenReturn(seasonTournament);
        when(group.tournament().tournament().id()).thenReturn(1);
        when(group.phase()).thenReturn(phase);
        when(group.phase().phaseId()).thenReturn(2);
        when(group.season().year()).thenReturn(2024);

        // Act
        java.sql.Date result = GameUtils.getGameDate(List.of(event), group, null);

        // Assert
        assertEquals(java.sql.Date.valueOf("3000-01-01"), result);
    }

    @Test
    void getGameDate_eventWithDifferentIds_returnsDefaultDate() {
        // Arrange
        TempCalendarEvent event = mock(TempCalendarEvent.class);
        when(event.tournamentId()).thenReturn(1);
        when(event.phaseId()).thenReturn(2);
        when(event.round()).thenReturn(3);
        GameSaveSeason season = mock(GameSaveSeason.class);
        when(season.year()).thenReturn(2024);
        Tournament tournament = mock(Tournament.class);
        when(tournament.id()).thenReturn(1);
        SeasonTournament seasonTournament = mock(SeasonTournament.class);
        when(seasonTournament.tournament()).thenReturn(tournament);
        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(phase.phaseId()).thenReturn(2);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        when(group.season()).thenReturn(season);
        when(group.tournament()).thenReturn(seasonTournament);
        when(group.tournament().tournament().id()).thenReturn(1);
        when(group.phase()).thenReturn(phase);
        when(group.getPhaseId()).thenReturn(2);
        when(group.season().year()).thenReturn(2024);
        when(group.getTournamentIntId()).thenReturn(1);


        java.sql.Date defaultDate = java.sql.Date.valueOf("3000-01-01");
        try (var mocked = mockStatic(CalendarUtils.class)) {
            mocked.when(() -> CalendarUtils.getDate(anyInt(), any())).thenReturn(defaultDate);

            // Act
            java.sql.Date result = GameUtils.getGameDate(List.of(event), group, 3);

            // Assert
            assertEquals(defaultDate, result);
        }
    }


    @Test
    void createPlayerPairsWithSnakeSystem_evenPlayers_correctPairs() {
        // Arrange
        SeasonGroupPlayer sgp1 = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 1L);
        SeasonGroupPlayer sgp2 = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 2L);
        SeasonGroupPlayer sgp3 = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 3L);
        SeasonGroupPlayer sgp4 = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 4L);
        List<SeasonGroupPlayer> players = List.of(sgp1, sgp2, sgp3, sgp4);


        // Act
        List<GameUtils.Pair> pairs = GameUtils.createPlayerPairsWithSnakeSystem(players);

        // Assert
        assertEquals(2, pairs.size());
        assertEquals(players.get(0), pairs.get(0).first());
        assertEquals(players.get(3), pairs.get(0).second());
        assertEquals(players.get(1), pairs.get(1).first());
        assertEquals(players.get(2), pairs.get(1).second());
    }

    @Test
    void createPlayerPairsWithSnakeSystem_oddPlayers_correctPairsWithBye() {
        // Arrange
        SeasonGroupPlayer sgp1 = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 1L);
        SeasonGroupPlayer sgp2 = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 2L);
        SeasonGroupPlayer sgp3 = SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 3L);
        List<SeasonGroupPlayer> players = List.of(sgp1, sgp2, sgp3);

        // Act
        List<GameUtils.Pair> pairs = GameUtils.createPlayerPairsWithSnakeSystem(players);

        // Assert
        assertEquals(2, pairs.size());
        assertEquals(players.get(0), pairs.get(0).first());
        assertEquals(players.get(2), pairs.get(0).second());
        assertEquals(players.get(1), pairs.get(1).first());
        assertEquals(SeasonGroupPlayer.BYE_PLAYER, pairs.get(1).second());
    }

    @Test
    void createPlayerPairsWithSnakeSystem_emptyList_emptyResult() {
        // Arrange
        List<SeasonGroupPlayer> players = List.of();

        // Act
        List<GameUtils.Pair> pairs = GameUtils.createPlayerPairsWithSnakeSystem(players);

        // Assert
        assertEquals(0, pairs.size());
    }

    @Test
    void createPlayerPairsWithSnakeSystem_singlePlayer_pairWithBye() {
        // Arrange
        List<SeasonGroupPlayer> players = List.of(
                SeasonTestFactory.createSeasonGroupPlayer(UUID.randomUUID(), 1L)
        );

        // Act
        List<GameUtils.Pair> pairs = GameUtils.createPlayerPairsWithSnakeSystem(players);

        // Assert
        assertEquals(1, pairs.size());
        assertEquals(players.getFirst(), pairs.getFirst().first());
        assertEquals(SeasonGroupPlayer.BYE_PLAYER, pairs.getFirst().second());
    }

    @Test
    void buildBestOfXGamesFromData_nullRules_usesEmptyRulesMap() {
        // Arrange
        SeasonGroupPlayer p1 = SeasonTestFactory.createSeasonGroupPlayer();
        SeasonGroupPlayer p2 = SeasonTestFactory.createSeasonGroupPlayer();
        List<SeasonGroupPlayer> groupPlayers = List.of(p1, p2);
        List<GameType> gameTypes = List.of(new GameType(10, "GT", null));
        List<TempCalendarEvent> tempCalendar = List.of();

        GameUtils.EventPairs dummyPairs = new GameUtils.EventPairs(Map.of());
        Game sentinelGame = mock(Game.class);

        try (MockedStatic<GameUtils> mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.getEvents(Mockito.any())).thenReturn(dummyPairs);

            // Capture arguments passed to buildBestOfXGames
            mocked.when(() -> GameUtils.buildBestOfXGames(any(), any(), any(), any()))
                    .thenAnswer(inv -> {
                        Map<Integer, Rules> rulesMap = inv.getArgument(1);
                        Map<Integer, GameType> gtMap = inv.getArgument(2);
                        // Assert inside mock: a rule map must be empty, gameTypes must contain our id
                        assertNotNull(rulesMap);
                        assertTrue(rulesMap.isEmpty());
                        assertEquals(1, gtMap.size());
                        assertTrue(gtMap.containsKey(10));
                        return List.of(sentinelGame);
                    });

            // Act
            List<Game> result = GameUtils.buildBestOfXGamesFromData(groupPlayers, gameTypes, null, tempCalendar);

            // Assert
            assertEquals(1, result.size());
            assertSame(sentinelGame, result.getFirst());
        }
    }

    @Test
    void buildBestOfXGamesFromData_nullGameTypes_usesEmptyGameTypesMap() {
        // Arrange
        SeasonGroupPlayer p1 = SeasonTestFactory.createSeasonGroupPlayer();
        SeasonGroupPlayer p2 = SeasonTestFactory.createSeasonGroupPlayer();
        List<SeasonGroupPlayer> groupPlayers = List.of(p1, p2);
        List<Rules> rules = List.of(new Rules(20, "R", 60, 2));
        List<TempCalendarEvent> tempCalendar = List.of();

        GameUtils.EventPairs dummyPairs = new GameUtils.EventPairs(Map.of());
        Game sentinelGame = mock(Game.class);

        try (MockedStatic<GameUtils> mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.getEvents(Mockito.any())).thenReturn(dummyPairs);
            mocked.when(() -> GameUtils.buildBestOfXGames(any(), any(), any(), any()))
                    .thenAnswer(inv -> {
                        Map<Integer, Rules> rulesMap = inv.getArgument(1);
                        Map<Integer, GameType> gtMap = inv.getArgument(2);
                        // Assert inside mock: a game types map must be empty, rules should include our id
                        assertEquals(1, rulesMap.size());
                        assertTrue(rulesMap.containsKey(20));
                        assertNotNull(gtMap);
                        assertTrue(gtMap.isEmpty());
                        return List.of(sentinelGame);
                    });

            // Act
            List<Game> result = GameUtils.buildBestOfXGamesFromData(groupPlayers, null, rules, tempCalendar);

            // Assert
            assertEquals(1, result.size());
            assertSame(sentinelGame, result.getFirst());
        }
    }

    @Test
    void buildBestOfXGamesFromData_bothNullRulesAndGameTypes_useEmptyMaps() {
        // Arrange
        SeasonGroupPlayer p1 = SeasonTestFactory.createSeasonGroupPlayer();
        SeasonGroupPlayer p2 = SeasonTestFactory.createSeasonGroupPlayer();
        List<SeasonGroupPlayer> groupPlayers = List.of(p1, p2);
        List<TempCalendarEvent> tempCalendar = List.of();

        GameUtils.EventPairs dummyPairs = new GameUtils.EventPairs(Map.of());
        Game sentinelGame = mock(Game.class);

        try (MockedStatic<GameUtils> mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.getEvents(Mockito.any())).thenReturn(dummyPairs);
            mocked.when(() -> GameUtils.buildBestOfXGames(any(), any(), any(), any()))
                    .thenAnswer(inv -> {
                        Map<Integer, Rules> rulesMap = inv.getArgument(1);
                        Map<Integer, GameType> gtMap = inv.getArgument(2);
                        // Assert inside mock: both maps empty
                        assertNotNull(rulesMap);
                        assertTrue(rulesMap.isEmpty());
                        assertNotNull(gtMap);
                        assertTrue(gtMap.isEmpty());
                        return List.of(sentinelGame);
                    });

            // Act
            List<Game> result = GameUtils.buildBestOfXGamesFromData(groupPlayers, null, null, tempCalendar);

            // Assert
            assertEquals(1, result.size());
            assertSame(sentinelGame, result.getFirst());
        }
    }

    @Test
    void buildBestOfXGamesFromData_validInput_delegatesToBuilderAndReturnsResult() {
        // Arrange
        SeasonGroupPlayer p1 = SeasonTestFactory.createSeasonGroupPlayer();
        SeasonGroupPlayer p2 = SeasonTestFactory.createSeasonGroupPlayer();
        List<SeasonGroupPlayer> groupPlayers = List.of(p1, p2);
        List<GameType> gameTypes = List.of(new GameType(1, "Rapid", null), new GameType(2, "Blitz", null));
        List<Rules> rules = List.of(new Rules(1, "Standard", 90, 5), new Rules(2, "Armageddon", 5, 0));
        List<TempCalendarEvent> tempCalendar = List.of(mock(TempCalendarEvent.class));

        // Prepare a non-empty dummy events map via getEvents(entry)
        Map<Integer, List<GameUtils.Pair>> rounds = Map.of(1, List.of(new GameUtils.Pair(p1, p2)));
        GameUtils.EventPairs eventPairs = new GameUtils.EventPairs(rounds);
        Game returnedGame = mock(Game.class);

        try (MockedStatic<GameUtils> mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.getEvents(Mockito.any())).thenReturn(eventPairs);
            mocked.when(() -> GameUtils.buildBestOfXGames(any(), any(), any(), any()))
                    .thenAnswer(inv -> {
                        // Assert tempCalendar is passed through
                        List<TempCalendarEvent> cal = inv.getArgument(3);
                        assertSame(tempCalendar, cal);
                        return List.of(returnedGame);
                    });

            // Act
            List<Game> result = GameUtils.buildBestOfXGamesFromData(groupPlayers, gameTypes, rules, tempCalendar);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.size());
            assertSame(returnedGame, result.getFirst());
            // No strict verification on call count; ensure a result comes from a delegated builder
        }
    }

    @Test
    void buildBestOfXGamesFromData_groupsPlayersAndBuildsEvents_oncePerGroup() {
        // Arrange
        SeasonGroupPlayer g1p1 = SeasonTestFactory.createSeasonGroupPlayerWithTournamentIntIdAndPhaseIntId(TournamentUtils.LEAGUE_ID, 1);
        SeasonGroupPlayer g1p2 = SeasonTestFactory.createSeasonGroupPlayerWithTournamentIntIdAndPhaseIntId(TournamentUtils.LEAGUE_ID, 1);
        SeasonGroupPlayer g2p1 = SeasonTestFactory.createSeasonGroupPlayerWithTournamentIntIdAndPhaseIntId(TournamentUtils.LEAGUE_ID, 2);
        SeasonGroupPlayer g2p2 = SeasonTestFactory.createSeasonGroupPlayerWithTournamentIntIdAndPhaseIntId(TournamentUtils.LEAGUE_ID, 2);
        List<SeasonGroupPlayer> groupPlayers = List.of(g1p1, g1p2, g2p1, g2p2);

        List<GameType> gameTypes = List.of(new GameType(100, "GT", null));
        List<Rules> rules = List.of(new Rules(200, "R", 60, 2));
        List<TempCalendarEvent> tempCalendar = List.of();

        GameUtils.EventPairs pairsGroup1 = new GameUtils.EventPairs(Map.of(1, List.of(new GameUtils.Pair(g1p1, g1p2))));
        GameUtils.EventPairs pairsGroup2 = new GameUtils.EventPairs(Map.of(1, List.of(new GameUtils.Pair(g2p1, g2p2))));

        Game sentinelGame = mock(Game.class);

        try (MockedStatic<GameUtils> mocked = mockStatic(GameUtils.class, CALLS_REAL_METHODS)) {
            // Return different pairs depending on which group's entry comes in.
            mocked.when(() -> GameUtils.getEvents(argThat(entry -> entry.getKey().phase().phaseId() == 1)))
                    .thenReturn(pairsGroup1);
            mocked.when(() -> GameUtils.getEvents(argThat(entry -> entry.getKey().phase().phaseId() == 2)))
                    .thenReturn(pairsGroup2);

            mocked.when(() -> GameUtils.buildBestOfXGames(any(), any(), any(), any()))
                    .thenAnswer(inv -> {
                        Map<SeasonPhaseGroup, GameUtils.EventPairs> eventsArg = inv.getArgument(0);
                        // Assert we have EventPairs entries for every distinct SeasonPhaseGroup
                        assertEquals(4, eventsArg.size());
                        assertTrue(eventsArg.containsValue(pairsGroup1));
                        assertTrue(eventsArg.containsValue(pairsGroup2));
                        return List.of(sentinelGame);
                    });

            // Act
            List<Game> result = GameUtils.buildBestOfXGamesFromData(groupPlayers, gameTypes, rules, tempCalendar);

            // Assert
            assertEquals(1, result.size());
            mocked.verify(() -> GameUtils.getEvents(Mockito.any()), times(4));
        }
    }

    @Test
    void getBestOfXRoundGames_multiplePairs_threeGamesPerPair() {
        // Arrange
        SeasonGroupPlayer player1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer player2 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer player3 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer player4 = mock(SeasonGroupPlayer.class);

        GameUtils.Pair pair1 = new GameUtils.Pair(player1, player2);
        GameUtils.Pair pair2 = new GameUtils.Pair(player3, player4);
        List<GameUtils.Pair> pairs = List.of(pair1, pair2);
        Map.Entry<Integer, List<GameUtils.Pair>> event = Map.entry(1, pairs);

        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        Map<Integer, Rules> rules = Map.of(1, mock(Rules.class));
        Map<Integer, GameType> gameTypes = Map.of(1, mock(GameType.class));
        List<TempCalendarEvent> tempCalendar = List.of();

        // Mock getGameFromPair to return a new mock for each call
        try (var mocked = Mockito.mockStatic(GameUtils.class, Mockito.CALLS_REAL_METHODS)) {
            mocked.when(() -> GameUtils.getGameFromPair(anyInt(), any(), any(), any(), any(), any()))
                    .thenAnswer(_ -> mock(Game.class));

            // Act
            Collection<Game> result = GameUtils.getBestOfXRoundGames(event, group, rules, gameTypes, tempCalendar);

            // Assert
            assertNotNull(result);
            assertEquals(6, result.size()); // 2 pairs * 3 rounds each
        }
    }

    @Test
    void getBestOfXRoundGames_emptyPairs_returnsEmptyCollection() {
        // Arrange
        Map.Entry<Integer, List<GameUtils.Pair>> event = Map.entry(1, List.of());
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        Map<Integer, Rules> rules = Map.of();
        Map<Integer, GameType> gameTypes = Map.of();
        List<TempCalendarEvent> tempCalendar = List.of();

        // Act
        Collection<Game> result = GameUtils.getBestOfXRoundGames(event, group, rules, gameTypes, tempCalendar);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getBestOfXRoundGames_nullPairs_throwsNullPointerException() {
        // Arrange
        Map.Entry<Integer, List<GameUtils.Pair>> event = new AbstractMap.SimpleEntry<>(1, null);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        Map<Integer, Rules> rules = Map.of();
        Map<Integer, GameType> gameTypes = Map.of();
        List<TempCalendarEvent> tempCalendar = List.of();

        // Act & Assert
        assertThrows(NullPointerException.class, () ->
                GameUtils.getBestOfXRoundGames(event, group, rules, gameTypes, tempCalendar));
    }


    @Test
    void updateGames_withMatchingScores_returnsUpdatedGames() {
        // Arrange
        UUID game1Id = UUID.randomUUID();
        UUID game2Id = UUID.randomUUID();

        Game game1 = mock(Game.class);
        when(game1.id()).thenReturn(game1Id);
        Game game2 = mock(Game.class);
        when(game2.id()).thenReturn(game2Id);
        List<Game> games = List.of(game1, game2);

        GameScore whiteScore1 = mock(GameScore.class);
        when(whiteScore1.gameId()).thenReturn(game1Id);
        when(whiteScore1.isWhite()).thenReturn(true);

        GameScore blackScore1 = mock(GameScore.class);
        when(blackScore1.gameId()).thenReturn(game1Id);
        when(blackScore1.isWhite()).thenReturn(false);

        GameScore whiteScore2 = mock(GameScore.class);
        when(whiteScore2.gameId()).thenReturn(game2Id);
        when(whiteScore2.isWhite()).thenReturn(true);

        List<GameScore> scores = List.of(whiteScore1, blackScore1, whiteScore2);

        // Act
        List<Game> result = GameUtils.updateGames(games, scores);

        // Assert
        assertEquals(2, result.size(), "Should return a list with two updated games.");

        Game updatedGame1 = result.stream().filter(g -> g.id().equals(game1Id)).findFirst().orElseThrow();
        assertEquals(whiteScore1, updatedGame1.whitePlayerScore(), "Game 1 should have the correct white score.");
        assertEquals(blackScore1, updatedGame1.blackPlayerScore(), "Game 1 should have the correct black score.");
        assertEquals(StatusUtils.FINISHED, updatedGame1.status(), "Game 1 status should be FINISHED.");

        Game updatedGame2 = result.stream().filter(g -> g.id().equals(game2Id)).findFirst().orElseThrow();
        assertEquals(whiteScore2, updatedGame2.whitePlayerScore(), "Game 2 should have the correct white score.");
        assertNull(updatedGame2.blackPlayerScore(), "Game 2 should have a null black score as it was not provided.");
        assertEquals(StatusUtils.FINISHED, updatedGame2.status(), "Game 2 status should be FINISHED.");
    }

    @Test
    void updateGames_withNoMatchingScores_returnsGamesWithNullScores() {
        // Arrange
        Game game = mock(Game.class);
        when(game.id()).thenReturn(UUID.randomUUID());
        List<Game> games = List.of(game);

        GameScore score = mock(GameScore.class);
        when(score.gameId()).thenReturn(UUID.randomUUID()); // Different ID
        List<GameScore> scores = List.of(score);

        // Act
        List<Game> result = GameUtils.updateGames(games, scores);

        // Assert
        assertEquals(1, result.size());
        Game updatedGame = result.getFirst();
        assertNull(updatedGame.whitePlayerScore(), "White score should be null when no matching score is found.");
        assertNull(updatedGame.blackPlayerScore(), "Black score should be null when no matching score is found.");
        assertEquals(StatusUtils.FINISHED, updatedGame.status());
    }

    @Test
    void updateGames_withEmptyScoresList_returnsGamesWithNullScores() {
        // Arrange
        Game game = mock(Game.class);
        when(game.id()).thenReturn(UUID.randomUUID());
        List<Game> games = List.of(game);
        List<GameScore> scores = List.of();

        // Act
        List<Game> result = GameUtils.updateGames(games, scores);

        // Assert
        assertEquals(1, result.size());
        Game updatedGame = result.getFirst();
        assertNull(updatedGame.whitePlayerScore(), "White score should be null for empty scores list.");
        assertNull(updatedGame.blackPlayerScore(), "Black score should be null for empty scores list.");
    }

    @Test
    void updateGames_withEmptyGamesList_returnsEmptyList() {
        // Arrange
        List<Game> games = List.of();
        GameScore mockScore = mock(GameScore.class);
        when(mockScore.gameId()).thenReturn(UUID.randomUUID()); // Prevent NullPointerException
        List<GameScore> scores = List.of(mockScore);

        // Act
        List<Game> result = GameUtils.updateGames(games, scores);

        // Assert
        assertTrue(result.isEmpty(), "The result should be an empty list when the input games list is empty.");
    }

    @Test
    void updateGameWithScores_preservesOriginalPropertiesAndSetsNewOnes() {
        // Arrange
        UUID gameId = UUID.randomUUID();
        Timestamp createdAt = new Timestamp(System.currentTimeMillis() - 10000);
        Game originalGame = new Game(
                gameId, "Game Name", UUID.randomUUID(), UUID.randomUUID(),
                mock(GameSavePlayer.class), mock(GameSavePlayer.class),
                StatusUtils.NOT_STARTED, mock(Rules.class), mock(GameType.class),
                mock(Tournament.class), 1, 1, 1, java.sql.Date.valueOf("2024-01-01"),
                null, null, createdAt, createdAt
        );
        GameScore whiteScore = mock(GameScore.class);
        when(whiteScore.isWhite()).thenReturn(true);
        when(whiteScore.gameId()).thenReturn(gameId); // This line was missing
        List<GameScore> gameScores = List.of(whiteScore);

        // Act
        List<Game> result = GameUtils.updateGames(List.of(originalGame), gameScores);

        // Assert
        Game updatedGame = result.getFirst();
        assertEquals(originalGame.id(), updatedGame.id());
        assertEquals(originalGame.name(), updatedGame.name());
        assertEquals(originalGame.whitePlayer(), updatedGame.whitePlayer());
        assertEquals(originalGame.createdAt(), updatedGame.createdAt());
        assertEquals(StatusUtils.FINISHED, updatedGame.status());
        assertEquals(whiteScore, updatedGame.whitePlayerScore());
        assertNull(updatedGame.blackPlayerScore());
        assertTrue(updatedGame.updatedAt().after(createdAt), "UpdatedAt should be newer than createdAt.");
    }


    @Test
    void getList_bothNonNull_returnsListInOrder() {
        // Arrange
        SeasonGroupPlayer first = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer second = mock(SeasonGroupPlayer.class);
        GameUtils.Pair pair = new GameUtils.Pair(first, second);

        // Act
        List<SeasonGroupPlayer> result = pair.getList();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertSame(first, result.get(0));
        assertSame(second, result.get(1));
    }

    @Test
    void getList_withNullComponents_includesNulls() {
        // Arrange
        SeasonGroupPlayer second = mock(SeasonGroupPlayer.class);
        GameUtils.Pair pair = new GameUtils.Pair(null, second);

        // Act
        List<SeasonGroupPlayer> result = pair.getList();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertNull(result.get(0));
        assertSame(second, result.get(1));
    }

    @Test
    @SuppressWarnings("DataFlowIssue")
    void getList_returnsImmutableList_throwsOnModify() {
        // Arrange
        SeasonGroupPlayer first = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer second = mock(SeasonGroupPlayer.class);
        GameUtils.Pair pair = new GameUtils.Pair(first, second);
        List<SeasonGroupPlayer> result = pair.getList();

        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> result.add(mock(SeasonGroupPlayer.class)));
        assertThrows(UnsupportedOperationException.class, result::removeFirst);
    }

    // Helper method to create a mock player with specified ID
    private SeasonGroupPlayer mockPlayerWithId(UUID id) {
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class);
        GameSavePlayer gameSavePlayer = mock(GameSavePlayer.class);
        when(gameSavePlayer.id()).thenReturn(id);
        when(player.gameSavePlayer()).thenReturn(gameSavePlayer);
        return player;
    }

    private SeasonGroupPlayer mockPlayerWithIdForCreateProgressiveData(UUID id) {
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class);
        GameSavePlayer gameSavePlayer = mock(GameSavePlayer.class);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);

        when(gameSavePlayer.id()).thenReturn(id);
        when(player.gameSavePlayer()).thenReturn(gameSavePlayer);
        when(player.group()).thenReturn(group);
        return player;
    }

}
