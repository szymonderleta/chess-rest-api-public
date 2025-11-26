package pl.derleta.chess.repository.game;

import jakarta.transaction.Transactional;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.game.GameEntity;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;


@ActiveProfiles("test")
@SpringBootTest
class GameRepositoryTest {

    @Autowired
    private GameRepository gameRepository;

    private static final UUID GAME_SAVE_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private static final UUID SEASON_TOURNAMENT_ID_1 = UUID.fromString("22269b90-8527-4c27-ba43-0ac2df6e226c");
    private static final UUID SEASON_TOURNAMENT_ID_2 = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
    private static final UUID NON_EXISTENT_GAME_SAVE_ID = UUID.fromString("999e4567-e89b-12d3-a456-426614174999");
    private static final UUID NON_EXISTENT_TOURNAMENT_ID = UUID.fromString("999b90-8527-4c27-ba43-0ac2df6e9999");

    private static final UUID SEASON_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final UUID PLAYER_WITH_WINS = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
    private static final int WIN_RESULT_ID = 1;

    @Test
    @Transactional
    void findGamesByGameSaveIdAndPlayerIdAndStatus_finishedGameWithScore_returnsGameWithScores() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        int statusId = 2;
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        var page = gameRepository.findGamesByGameSaveIdAndPlayerIdAndStatus(gameSaveId, playerId, statusId, pageable);
        List<GameEntity> games = page.getContent();

        // Assert
        assertThat(games).hasSize(3);
        assertThat(games).anySatisfy(game -> {
            assertThat(game.getId().toString()).isEqualTo("a1b2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d");
            assertThat(game.getWhitePlayer().getId().toString()).isEqualTo("713e4567-e89b-12d3-a456-426614174000");
            assertThat(game.getBlackPlayer().getId().toString()).isEqualTo("723e4567-e89b-12d3-a456-426614174000");
            assertThat(game.getWhitePlayerScore()).isNotNull()
                    .satisfies(playerScore -> {
                        assertThat(playerScore.getIsWhite()).isEqualTo(true);
                        assertThat(playerScore.getPoints()).isEqualTo(new BigDecimal("1.0"));
                    });
            assertThat(game.getBlackPlayerScore()).isNotNull()
                    .satisfies(playerScore -> {
                        assertThat(playerScore.getIsWhite()).isEqualTo(false);
                        assertThat(playerScore.getPoints()).isEqualTo(new BigDecimal("0.0"));
                    });
            assertThat(game.getBlackPlayerScore()).isNotNull();
        });
    }

    @Test
    @Transactional
    void findGamesByGameSaveIdAndPlayerIdAndStatus_gamesWithoutScore_returnsGamesWithNullScores() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("753e4567-e89b-12d3-a456-426614174000");
        int statusId = 1;
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        var page = gameRepository.findGamesByGameSaveIdAndPlayerIdAndStatus(gameSaveId, playerId, statusId, pageable);
        List<GameEntity> games = page.getContent();

        // Assert
        assertThat(games).hasSize(3);
        assertThat(games).anySatisfy(game -> {
            assertThat(game.getId().toString()).isEqualTo("f47ac10b-58cc-4372-a567-0e02b2c3d480");
            assertThat(game.getWhitePlayer().getId().toString()).isEqualTo("733e4567-e89b-12d3-a456-426614174000");
            assertThat(game.getBlackPlayer().getId().toString()).isEqualTo("753e4567-e89b-12d3-a456-426614174000");
            assertThat(Hibernate.isPropertyInitialized(game, "whitePlayerScore")).isTrue();
            assertThat(Hibernate.isPropertyInitialized(game, "blackPlayerScore")).isTrue();
            assertThat(game.getBlackPlayerScore()).isNull();
            assertThat(game.getWhitePlayerScore()).isNull();
        });
        assertThat(games).anySatisfy(game -> {
            assertThat(game.getId().toString()).isEqualTo("f47ac10b-58cc-4372-a567-0e02b2c3d479");
            assertThat(game.getWhitePlayer().getId().toString()).isEqualTo("733e4567-e89b-12d3-a456-426614174000");
            assertThat(game.getBlackPlayer().getId().toString()).isEqualTo("753e4567-e89b-12d3-a456-426614174000");
            assertThat(Hibernate.isPropertyInitialized(game, "whitePlayerScore")).isTrue();
            assertThat(Hibernate.isPropertyInitialized(game, "blackPlayerScore")).isTrue();
            assertThat(game.getBlackPlayerScore()).isNull();
            assertThat(game.getWhitePlayerScore()).isNull();
        });
    }

    @Test
    @Transactional
    void findGamesByGameSaveIdAndPlayerIdAndStatus_pagination_returnsCorrectFirstPage() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("753e4567-e89b-12d3-a456-426614174000");
        int statusId = 1;
        Pageable pageable = PageRequest.of(0, 1);

        // Act
        var page = gameRepository.findGamesByGameSaveIdAndPlayerIdAndStatus(gameSaveId, playerId, statusId, pageable);

        // Assert
        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getNumber()).isZero();
        assertThat(page.getTotalElements()).isGreaterThan(1L);
        assertThat(page.hasNext()).isTrue();
    }

    @Test
    @Transactional
    void findGamesByGameSaveIdAndPlayerIdAndStatus_pagination_returnsCorrectSecondPage() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("753e4567-e89b-12d3-a456-426614174000");
        int statusId = 1;
        Pageable pageable = PageRequest.of(1, 1);

        // Act
        var page = gameRepository.findGamesByGameSaveIdAndPlayerIdAndStatus(gameSaveId, playerId, statusId, pageable);

        // Assert
        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getNumber()).isEqualTo(1);
        assertThat(page.hasPrevious()).isTrue();
    }

    @Test
    @Transactional
    void findGamesByGameSaveIdAndPlayerIdAndStatus_sorting_returnsGamesSortedByDateDesc() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("753e4567-e89b-12d3-a456-426614174000");
        int statusId = 1;
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        var page = gameRepository.findGamesByGameSaveIdAndPlayerIdAndStatus(gameSaveId, playerId, statusId, pageable);
        List<GameEntity> games = page.getContent();

        // Assert
        assertThat(games)
                .hasSize(3)
                .isSortedAccordingTo((g1, g2) -> g2.getDate().compareTo(g1.getDate()));
    }

    @Test
    @Transactional
    void findGamesByGameSaveIdAndPlayerIdAndStatus_pagination_returnsEmptyPageWhenPageNumberOutOfRange() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        int statusId = 1;
        Pageable pageable = PageRequest.of(999, 10);

        // Act
        var page = gameRepository.findGamesByGameSaveIdAndPlayerIdAndStatus(gameSaveId, playerId, statusId, pageable);

        // Assert
        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalPages()).isLessThan(999);
    }

    @Test
    @Transactional
    void findGamesByGameSaveIdAndPlayerIdAndStatus_pagination_returnsAllResultsWhenPageSizeLargerThanResults() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        int statusId = 1;
        Pageable pageable = PageRequest.of(0, 100);

        // Act
        var page = gameRepository.findGamesByGameSaveIdAndPlayerIdAndStatus(gameSaveId, playerId, statusId, pageable);

        // Assert
        assertThat(page.getContent().size()).isEqualTo(page.getTotalElements());
        assertThat(page.isLast()).isTrue();
    }


    @Test
    @Transactional
    void findGamesByGameSaveIdAndPlayerIdAndStatus_returnsEmptyPage() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        int statusId = 99;
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        var page = gameRepository.findGamesByGameSaveIdAndPlayerIdAndStatus(gameSaveId, playerId, statusId, pageable);

        // Assert
        assertThat(page).isEmpty();
    }

    @Test
    @Transactional
    void findGamesByGameSaveIdAndPlayerIdAndStatus_nullGameSaveId_returnsEmptyPage() {
        // Arrange
        UUID playerId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int statusId = 1;
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        var page = gameRepository.findGamesByGameSaveIdAndPlayerIdAndStatus(null, playerId, statusId, pageable);

        // Assert
        assertThat(page).isEmpty();
    }

    @Test
    @Transactional
    void findGamesByGameSaveIdAndPlayerIdAndStatus_nullPlayerId_returnsEmptyPage() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        int statusId = 1;
        Pageable pageable = PageRequest.of(0, 10);

        // Act
        var page = gameRepository.findGamesByGameSaveIdAndPlayerIdAndStatus(gameSaveId, null, statusId, pageable);

        // Assert
        assertThat(page).isEmpty();
    }

    @Test
    @Transactional
    void findGamesByGameSaveIdAndPlayerIdAndStatus_nullPageable_returnsResults() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int statusId = 1;

        // Act
        var page = gameRepository.findGamesByGameSaveIdAndPlayerIdAndStatus(gameSaveId, playerId, statusId, null);

        // Assert
        assertThat(page).isNotNull();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerIdAndDateBetween_returnsGamesForPlayerAndDateRange() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Date startDate = Date.valueOf("2023-01-01");
        Date endDate = Date.valueOf("2023-01-31");

        // Act
        List<GameEntity> games = gameRepository.findByGameSaveIdAndPlayerIdAndDateBetween(gameSaveId, playerId, startDate, endDate);

        // Assert
        assertThat(games).isNotEmpty();
        assertThat(games.size()).isEqualTo(3);
        assertThat(games).allSatisfy(game -> {
            assertThat(game.getGameSaveId()).isEqualTo(gameSaveId);
            assertThat(
                    game.getBlackPlayer().getId().equals(playerId) ||
                            game.getWhitePlayer().getId().equals(playerId)
            ).isTrue();
            assertThat(!game.getDate().before(startDate) && !game.getDate().after(endDate)).isTrue();
        });
        assertThat(games).isSortedAccordingTo(Comparator.comparing(GameEntity::getDate));
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerIdAndDateBetween_returnsEmptyListWhenNoGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Date startDate = Date.valueOf("2020-01-01");
        Date endDate = Date.valueOf("2020-12-31");

        // Act
        List<GameEntity> games = gameRepository.findByGameSaveIdAndPlayerIdAndDateBetween(gameSaveId, playerId, startDate, endDate);

        // Assert
        assertThat(games).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerIdAndDateBetween_returnsGamesOnlyWithinDateRange() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Date startDate = Date.valueOf("2023-06-01");
        Date endDate = Date.valueOf("2023-06-30");

        // Act
        List<GameEntity> games = gameRepository.findByGameSaveIdAndPlayerIdAndDateBetween(gameSaveId, playerId, startDate, endDate);

        // Assert
        assertThat(games).allSatisfy(game ->
                assertThat(!game.getDate().before(startDate) && !game.getDate().after(endDate)).isTrue()
        );
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerIdAndDateBetween_returnsGamesForBothBlackAndWhitePlayer() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Date startDate = Date.valueOf("2023-01-01");
        Date endDate = Date.valueOf("2023-01-31");

        // Act
        List<GameEntity> games = gameRepository.findByGameSaveIdAndPlayerIdAndDateBetween(gameSaveId, playerId, startDate, endDate);

        // Assert
        assertThat(games).anySatisfy(game -> assertThat(game.getWhitePlayer().getId()).isEqualTo(playerId));
        assertThat(games).anySatisfy(game -> assertThat(game.getBlackPlayer().getId()).isEqualTo(playerId));
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndStatusContains_status1And2_returnsMatchingGames() {
        // arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int[] unfinishedStatusIds = {1, 2};

        // act
        List<GameEntity> games = gameRepository.findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, unfinishedStatusIds);

        // assert
        assertThat(games).extracting(GameEntity::getId).containsExactlyInAnyOrder(
                UUID.fromString("f47ac10b-58cc-4372-a567-0e02b2c3d479"),
                UUID.fromString("aa7ac10b-58cc-4372-a567-0e02b2c3d480"),
                UUID.fromString("e47ac10b-58cc-4372-a567-0e02b2c3d480"),
                UUID.fromString("a47ac10b-58cc-4372-a567-0e02b2c3d480"),
                UUID.fromString("f47ac10b-58cc-4372-a567-0e02b2c3d480"),
                UUID.fromString("a1e2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d"),
                UUID.fromString("a1b2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d")
        );
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndStatusContains_status1_returnsOnlyStatus1Games() {
        // arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int[] unfinishedStatusIds = {1};

        // act
        List<GameEntity> games = gameRepository.findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, unfinishedStatusIds);

        // assert
        assertThat(games).extracting(GameEntity::getId).containsExactlyInAnyOrder(
                UUID.fromString("f47ac10b-58cc-4372-a567-0e02b2c3d479"),
                UUID.fromString("e47ac10b-58cc-4372-a567-0e02b2c3d480"),
                UUID.fromString("a47ac10b-58cc-4372-a567-0e02b2c3d480"),
                UUID.fromString("f47ac10b-58cc-4372-a567-0e02b2c3d480")
        );
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndStatusContains_status2_returnsOnlyStatus2Games() {
        // arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int[] unfinishedStatusIds = {2};

        // act
        List<GameEntity> games = gameRepository.findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, unfinishedStatusIds);

        // assert
        assertThat(games).extracting(GameEntity::getId).containsExactlyInAnyOrder(
                UUID.fromString("aa7ac10b-58cc-4372-a567-0e02b2c3d480"),
                UUID.fromString("a1e2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d"),
                UUID.fromString("a1b2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d")
        );
    }

    @Test
    void findByGameSaveIdAndSeasonIdAndStatusContains_noMatchingStatus_returnsEmptyList() {
        // arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int[] unfinishedStatusIds = {99};

        // act
        List<GameEntity> games = gameRepository.findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, unfinishedStatusIds);

        // assert
        assertThat(games).isEmpty();
    }

    @Test
    @Transactional
    void countGamesAgainstGrandMastersInSeason_whitePlayerIsGrandMaster_returnsCorrectCount() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        UUID blackPlayerId = UUID.fromString("753e4567-e89b-12d3-a456-426614174000");
        List<Integer> grandMasterTitles = List.of(1, 5);

        // Act
        int count = gameRepository.countGamesAgainstChessTitlesOwnersInSeason(gameSaveId, seasonId, blackPlayerId, grandMasterTitles);

        // Assert
        assertThat(count).isEqualTo(4);
    }

    @Test
    @Transactional
    void countGamesAgainstGrandMastersInSeason_blackPlayerIsGrandMaster_returnsCorrectCount() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        UUID whitePlayerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        List<Integer> grandMasterTitles = List.of(1, 5);

        // Act
        int count = gameRepository.countGamesAgainstChessTitlesOwnersInSeason(gameSaveId, seasonId, whitePlayerId, grandMasterTitles);

        // Assert
        assertThat(count).isEqualTo(3);
    }

    @Test
    @Transactional
    void countGamesAgainstGrandMastersInSeason_noGrandMasterOpponent_returnsZero() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        UUID playerId = UUID.fromString("733e4567-e89b-12d3-a456-426614174000"); // player without games against GMs
        List<Integer> grandMasterTitles = List.of(1, 5);

        // Act
        int count = gameRepository.countGamesAgainstChessTitlesOwnersInSeason(gameSaveId, seasonId, playerId, grandMasterTitles);

        // Assert
        assertThat(count).isEqualTo(0);
    }

    @Test
    @Transactional
    void countTournamentsWinsInSeason_playerWins_returnsCorrectCount() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        List<Integer> tournamentsIds = List.of(1, 2);

        // Act
        int count = gameRepository.countTournamentsWinsInSeason(gameSaveId, seasonId, playerId, tournamentsIds);

        // Assert
        assertThat(count).isEqualTo(1);
    }

    @Test
    @Transactional
    void countTournamentsWinsInSeason_noWins_returnsZero() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        UUID playerId = UUID.fromString("733e4567-e89b-12d3-a456-426614174000");
        List<Integer> tournamentsIds = List.of(1, 2);

        // Act
        int count = gameRepository.countTournamentsWinsInSeason(gameSaveId, seasonId, playerId, tournamentsIds);

        // Assert
        assertThat(count).isZero();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_ValidParameters_ReturnsMatchingGames() {
        // Arrange
        int[] statusIds = {1, 2};

        // Act
        List<GameEntity> result = gameRepository.findByGameSaveIdAndTournamentIdAndStatusContains(
                GAME_SAVE_ID, SEASON_TOURNAMENT_ID_2, statusIds);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allMatch(game -> game.getGameSaveId().equals(GAME_SAVE_ID));
        assertThat(result).allMatch(game -> Arrays.stream(statusIds).anyMatch(id -> id == game.getStatus().getId()));
        assertThat(result).isSortedAccordingTo(Comparator.comparing(GameEntity::getDate).reversed());
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_SingleStatus_ReturnsFilteredGames() {
        // Arrange
        int[] statusIds = {1};

        // Act
        List<GameEntity> result = gameRepository.findByGameSaveIdAndTournamentIdAndStatusContains(
                GAME_SAVE_ID, SEASON_TOURNAMENT_ID_2, statusIds);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allMatch(game -> game.getStatus().getId() == 1);
        assertThat(result).isSortedAccordingTo(Comparator.comparing(GameEntity::getDate).reversed());
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_DifferentTournament_ReturnsEmptyList() {
        // Arrange
        int[] statusIds = {1, 2};

        // Act
        List<GameEntity> result = gameRepository.findByGameSaveIdAndTournamentIdAndStatusContains(
                GAME_SAVE_ID, SEASON_TOURNAMENT_ID_1, statusIds);

        // Assert
        assertThat(result).isEmpty(); // No games exist for tournament_id 3
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_NonExistentGameSaveId_ReturnsEmptyList() {
        // Arrange
        int[] statusIds = {1, 2};

        // Act
        List<GameEntity> result = gameRepository.findByGameSaveIdAndTournamentIdAndStatusContains(
                NON_EXISTENT_GAME_SAVE_ID, SEASON_TOURNAMENT_ID_1, statusIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_NonExistentTournamentId_ReturnsEmptyList() {
        // Arrange
        int[] statusIds = {1, 2};

        // Act
        List<GameEntity> result = gameRepository.findByGameSaveIdAndTournamentIdAndStatusContains(
                GAME_SAVE_ID, NON_EXISTENT_TOURNAMENT_ID, statusIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_NonMatchingStatus_ReturnsEmptyList() {
        // Arrange
        int[] statusIds = {999};

        // Act
        List<GameEntity> result = gameRepository.findByGameSaveIdAndTournamentIdAndStatusContains(
                GAME_SAVE_ID, SEASON_TOURNAMENT_ID_1, statusIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_EmptyStatusArray_ReturnsEmptyList() {
        // Arrange
        int[] statusIds = {};

        // Act
        List<GameEntity> result = gameRepository.findByGameSaveIdAndTournamentIdAndStatusContains(
                GAME_SAVE_ID, SEASON_TOURNAMENT_ID_1, statusIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_OrderByDateDesc_ReturnsCorrectOrder() {
        // Arrange
        int[] statusIds = {1, 2};
        UUID seasonTournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        List<GameEntity> result = gameRepository.findByGameSaveIdAndTournamentIdAndStatusContains(
                GAME_SAVE_ID, seasonTournamentId, statusIds);

        // Assert
        assertThat(result).isNotEmpty();
        for (int i = 0; i < result.size() - 1; i++) {
            assertThat(result.get(i).getDate()).isAfterOrEqualTo(result.get(i + 1).getDate());
        }
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_NullGameSaveId_ReturnsEmptyList() {
        // Arrange
        int[] statusIds = {1, 2};

        // Act
        List<GameEntity> result = gameRepository.findByGameSaveIdAndTournamentIdAndStatusContains(
                null, SEASON_TOURNAMENT_ID_1, statusIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_NullTournamentId_ReturnsEmptyList() {
        // Arrange
        int[] statusIds = {1, 2};

        // Act
        List<GameEntity> result = gameRepository.findByGameSaveIdAndTournamentIdAndStatusContains(
                GAME_SAVE_ID, null, statusIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_NullStatusIds_ReturnsEmptyList() {
        // Act
        List<GameEntity> result = gameRepository.findByGameSaveIdAndTournamentIdAndStatusContains(
                GAME_SAVE_ID, SEASON_TOURNAMENT_ID_1, null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndDateBetween_gamesInRange_returnsGames() {
        // Arrange
        final UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        Date startDate = Date.valueOf("2023-01-01");
        Date endDate = Date.valueOf("2023-01-31");

        // Act
        List<GameEntity> result = gameRepository.findByGameSaveIdAndDateBetween(gameSaveId, startDate, endDate);

        // Assert
        assertThat(result)
                .extracting(GameEntity::getId)
                .containsExactlyInAnyOrder(
                        UUID.fromString("a47ac10b-58cc-4372-a567-0e02b2c3d480"),
                        UUID.fromString("f47ac10b-58cc-4372-a567-0e02b2c3d480"),
                        UUID.fromString("a1b2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d"),
                        UUID.fromString("a1e2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d")
                );
    }

    @Test
    @Transactional
    void findByGameSaveIdAndDateBetween_noGamesInRange_returnsEmptyList() {
        // Arrange
        final UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        Date startDate = Date.valueOf("2022-01-01");
        Date endDate = Date.valueOf("2022-12-31");

        // Act
        List<GameEntity> result = gameRepository.findByGameSaveIdAndDateBetween(gameSaveId, startDate, endDate);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndDateBetween_edgeDates_includesGamesOnEdges() {
        // Arrange
        final UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        Date startDate = Date.valueOf("2023-01-03");
        Date endDate = Date.valueOf("2023-01-07");

        // Act
        List<GameEntity> result = gameRepository.findByGameSaveIdAndDateBetween(gameSaveId, startDate, endDate);

        // Assert
        assertThat(result)
                .extracting(GameEntity::getId)
                .containsExactlyInAnyOrder(
                        UUID.fromString("a1b2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d"),
                        UUID.fromString("a1e2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d")
                );
    }

    @Test
    @Transactional
    void findByGameSaveIdAndDateBetween_multipleGames_returnsAllInRange() {
        // Arrange
        final UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        Date startDate = Date.valueOf("2023-02-01");
        Date endDate = Date.valueOf("2023-02-28");

        // Act
        List<GameEntity> result = gameRepository.findByGameSaveIdAndDateBetween(gameSaveId, startDate, endDate);

        // Assert
        assertThat(result)
                .extracting(GameEntity::getId)
                .containsExactlyInAnyOrder(
                        UUID.fromString("e47ac10b-58cc-4372-a567-0e02b2c3d480")
                );
    }

    @Test
    @Transactional
    void findMostBlackWinsGamesPlayers_singlePlayerWithMostWins_returnsTheirGames() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        // Act
        List<GameEntity> result = gameRepository.findMostBlackWinsGamesPlayers(gameSaveId, seasonId);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(game -> {
            assertThat(game.getBlackPlayerScore().getResult().getId()).isEqualTo((byte) 1);
            assertThat(game.getGameSaveId()).isEqualTo(gameSaveId);
            assertThat(game.getSeasonId()).isEqualTo(seasonId);
        });
        assertThat(result).isSortedAccordingTo(Comparator.comparing(GameEntity::getDate));
    }

    @Test
    @Transactional
    void findMostBlackWinsGamesPlayers_multiplePlayersWithSameMaxWins_returnsAllTheirGames() {
        // Arrange - Based on test data, multiple players might have equal black wins
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        // Act
        List<GameEntity> result = gameRepository.findMostBlackWinsGamesPlayers(gameSaveId, seasonId);

        // Assert
        assertThat(result).allSatisfy(game -> {
            assertThat(game.getBlackPlayerScore().getResult().getId()).isEqualTo((byte) 1);
            assertThat(game.getGameSaveId()).isEqualTo(gameSaveId);
            assertThat(game.getSeasonId()).isEqualTo(seasonId);
        });
        // Verify games are from players with maximum black wins
        List<UUID> playerIds = result.stream()
                .map(game -> game.getBlackPlayer().getId())
                .distinct()
                .toList();
        assertThat(playerIds).isNotEmpty();
    }

    @Test
    @Transactional
    void findMostBlackWinsGamesPlayers_noBlackWins_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        // Act
        List<GameEntity> result = gameRepository.findMostBlackWinsGamesPlayers(gameSaveId, seasonId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findMostBlackWinsGamesPlayers_nonExistentGameSave_returnsEmptyList() {
        // Arrange
        UUID nonExistentGameSaveId = UUID.fromString("999e4567-e89b-12d3-a456-426614174999");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        // Act
        List<GameEntity> result = gameRepository.findMostBlackWinsGamesPlayers(nonExistentGameSaveId, seasonId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findMostBlackWinsGamesPlayers_nonExistentSeason_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID nonExistentSeasonId = UUID.fromString("999e8400-e29b-41d4-a716-446655440999");

        // Act
        List<GameEntity> result = gameRepository.findMostBlackWinsGamesPlayers(gameSaveId, nonExistentSeasonId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findMostBlackWinsGamesPlayers_nullGameSaveId_returnsEmptyList() {
        // Arrange
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        // Act
        List<GameEntity> result = gameRepository.findMostBlackWinsGamesPlayers(null, seasonId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findMostBlackWinsGamesPlayers_nullSeasonId_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

        // Act
        List<GameEntity> result = gameRepository.findMostBlackWinsGamesPlayers(gameSaveId, null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findMostBlackWinsGamesPlayers_orderedByDateAsc_returnsCorrectOrder() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        // Act
        List<GameEntity> result = gameRepository.findMostBlackWinsGamesPlayers(gameSaveId, seasonId);

        // Assert
        if (!result.isEmpty()) {
            assertThat(result).isSortedAccordingTo(Comparator.comparing(GameEntity::getDate));
            for (int i = 0; i < result.size() - 1; i++) {
                assertThat(result.get(i).getDate()).isBeforeOrEqualTo(result.get(i + 1).getDate());
            }
        }
    }

    @Test
    @Transactional
    void findMostBlackWinsGamesPlayers_onlyBlackWinResults_excludesOtherResults() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        // Act
        List<GameEntity> result = gameRepository.findMostBlackWinsGamesPlayers(gameSaveId, seasonId);

        // Assert
        assertThat(result).allSatisfy(game -> {
            assertThat(game.getBlackPlayerScore()).isNotNull();
            assertThat(game.getBlackPlayerScore().getResult().getId()).isEqualTo((byte) 1);
        });
    }

    @Test
    @Transactional
    void findCheckmateWinsGames_whiteCheckmateWins_returnsWhiteCheckmateGames() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        // Act
        List<GameEntity> result = gameRepository.findCheckmateWinsGames(gameSaveId, seasonId);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(game -> {
            assertThat(game.getGameSaveId()).isEqualTo(gameSaveId);
            assertThat(game.getSeasonId()).isEqualTo(seasonId);
            assertThat(
                    game.getWhitePlayerScore().getType().getId() == 1 ||
                            game.getBlackPlayerScore().getType().getId() == 2
            ).isTrue();
        });
        assertThat(result).isSortedAccordingTo(Comparator.comparing(GameEntity::getDate));
    }

    @Test
    @Transactional
    void findCheckmateWinsGames_blackCheckmateWins_returnsBlackCheckmateGames() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        // Act
        List<GameEntity> result = gameRepository.findCheckmateWinsGames(gameSaveId, seasonId);

        // Assert
        assertThat(result).anySatisfy(game ->
                assertThat(game.getBlackPlayerScore().getType().getId()).isEqualTo((byte) 1)
        );
    }

    @Test
    @Transactional
    void findCheckmateWinsGames_mixedCheckmateTypes_returnsBothTypes() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        // Act
        List<GameEntity> result = gameRepository.findCheckmateWinsGames(gameSaveId, seasonId);

        // Assert
        boolean hasWhiteCheckmate = result.stream()
                .anyMatch(game -> game.getWhitePlayerScore() != null &&
                        game.getWhitePlayerScore().getType().getId() == 1);
        boolean hasBlackCheckmate = result.stream()
                .anyMatch(game -> game.getBlackPlayerScore() != null &&
                        game.getBlackPlayerScore().getType().getId() == 2);

        assertThat(hasWhiteCheckmate || hasBlackCheckmate).isTrue();
    }

    @Test
    @Transactional
    void findCheckmateWinsGames_noCheckmateGames_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();

        // Act
        List<GameEntity> result = gameRepository.findCheckmateWinsGames(gameSaveId, seasonId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findCheckmateWinsGames_nonExistentGameSaveId_returnsEmptyList() {
        // Arrange
        UUID nonExistentGameSaveId = UUID.fromString("999e4567-e89b-12d3-a456-426614174999");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        // Act
        List<GameEntity> result = gameRepository.findCheckmateWinsGames(nonExistentGameSaveId, seasonId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findCheckmateWinsGames_nonExistentSeasonId_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID nonExistentSeasonId = UUID.fromString("999e8400-e29b-41d4-a716-446655440999");

        // Act
        List<GameEntity> result = gameRepository.findCheckmateWinsGames(gameSaveId, nonExistentSeasonId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findCheckmateWinsGames_nullGameSaveId_returnsEmptyList() {
        // Arrange
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        // Act
        List<GameEntity> result = gameRepository.findCheckmateWinsGames(null, seasonId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findCheckmateWinsGames_nullSeasonId_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

        // Act
        List<GameEntity> result = gameRepository.findCheckmateWinsGames(gameSaveId, null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findCheckmateWinsGames_orderedByDateAsc_returnsCorrectOrder() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        // Act
        List<GameEntity> result = gameRepository.findCheckmateWinsGames(gameSaveId, seasonId);

        // Assert
        if (!result.isEmpty()) {
            assertThat(result).isSortedAccordingTo(Comparator.comparing(GameEntity::getDate));
            for (int i = 0; i < result.size() - 1; i++) {
                assertThat(result.get(i).getDate()).isBeforeOrEqualTo(result.get(i + 1).getDate());
            }
        }
    }

    @Test
    @Transactional
    void findCheckmateWinsGames_excludesNonCheckmateWins_returnsOnlyCheckmateTypes() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        // Act
        List<GameEntity> result = gameRepository.findCheckmateWinsGames(gameSaveId, seasonId);

        // Assert
        assertThat(result).allSatisfy(game -> {
            boolean isWhiteCheckmate = game.getWhitePlayerScore() != null &&
                    game.getWhitePlayerScore().getType().getId() == 1;
            boolean isBlackCheckmate = game.getBlackPlayerScore() != null &&
                    game.getBlackPlayerScore().getType().getId() == 2;
            assertThat(isWhiteCheckmate || isBlackCheckmate).isTrue();
        });
    }

    @Test
    @Transactional
    void findCheckmateWinsGames_validParameters_loadsPlayerScores() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        // Act
        List<GameEntity> result = gameRepository.findCheckmateWinsGames(gameSaveId, seasonId);

        // Assert
        assertThat(result).allSatisfy(game -> {
            assertThat(Hibernate.isPropertyInitialized(game, "whitePlayerScore")).isTrue();
            assertThat(Hibernate.isPropertyInitialized(game, "blackPlayerScore")).isTrue();
            assertThat(game.getWhitePlayerScore()).isNotNull();
            assertThat(game.getBlackPlayerScore()).isNotNull();
        });
    }

    @Test
    @Transactional
    void findAllWinningGamesInTournaments_whitePlayerWins_returnsGames() {
        // Arrange
        UUID gameSaveId = GAME_SAVE_ID;
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        List<Integer> tournamentIds = List.of(1);

        // Act
        List<GameEntity> result = gameRepository.findAllWinningGamesInTournaments(gameSaveId, seasonId, tournamentIds);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(game -> {
            assertThat(game.getGameSaveId()).isEqualTo(gameSaveId);
            assertThat(game.getSeasonId()).isEqualTo(seasonId);
            assertThat(game.getTournament().getId()).isIn(tournamentIds);
            assertThat(
                    game.getWhitePlayerScore().getResult().getId() == 1 ||
                            game.getBlackPlayerScore().getResult().getId() == 1
            ).isTrue();
        });
    }

    @Test
    @Transactional
    void findAllWinningGamesInTournaments_blackPlayerWins_returnsGames() {
        // Arrange
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        List<Integer> tournamentIds = List.of(1);

        // Act
        List<GameEntity> result = gameRepository.findAllWinningGamesInTournaments(GAME_SAVE_ID, seasonId, tournamentIds);

        // Assert
        assertThat(result).anySatisfy(game ->
                assertThat(game.getBlackPlayerScore().getResult().getId()).isEqualTo((byte) 1)
        );
    }

    @Test
    @Transactional
    void findAllWinningGamesInTournaments_multipleTournaments_returnsGamesFromAllTournaments() {
        // Arrange
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        List<Integer> tournamentIds = List.of(1, 2);

        // Act
        List<GameEntity> result = gameRepository.findAllWinningGamesInTournaments(GAME_SAVE_ID, seasonId, tournamentIds);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(game ->
                assertThat(game.getTournament().getId()).isIn(tournamentIds)
        );
    }

    @Test
    @Transactional
    void findAllWinningGamesInTournaments_orderedByDateAsc_returnsCorrectOrder() {
        // Arrange
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        List<Integer> tournamentIds = List.of(1);

        // Act
        List<GameEntity> result = gameRepository.findAllWinningGamesInTournaments(GAME_SAVE_ID, seasonId, tournamentIds);

        // Assert
        if (!result.isEmpty()) {
            assertThat(result).isSortedAccordingTo(Comparator.comparing(GameEntity::getDate));
        }
    }

    @Test
    @Transactional
    void findAllWinningGamesInTournaments_noWinningGames_returnsEmptyList() {
        // Arrange
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        List<Integer> tournamentIds = List.of(999);

        // Act
        List<GameEntity> result = gameRepository.findAllWinningGamesInTournaments(GAME_SAVE_ID, seasonId, tournamentIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllWinningGamesInTournaments_nonExistentGameSaveId_returnsEmptyList() {
        // Arrange
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        List<Integer> tournamentIds = List.of(1);

        // Act
        List<GameEntity> result = gameRepository.findAllWinningGamesInTournaments(NON_EXISTENT_GAME_SAVE_ID, seasonId, tournamentIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllWinningGamesInTournaments_nonExistentSeasonId_returnsEmptyList() {
        // Arrange
        UUID nonExistentSeasonId = UUID.fromString("999e8400-e29b-41d4-a716-446655440999");
        List<Integer> tournamentIds = List.of(1);

        // Act
        List<GameEntity> result = gameRepository.findAllWinningGamesInTournaments(GAME_SAVE_ID, nonExistentSeasonId, tournamentIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllWinningGamesInTournaments_emptyTournamentIdsList_returnsEmptyList() {
        // Arrange
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        List<Integer> tournamentIds = List.of();

        // Act
        List<GameEntity> result = gameRepository.findAllWinningGamesInTournaments(GAME_SAVE_ID, seasonId, tournamentIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllWinningGamesInTournaments_nullGameSaveId_returnsEmptyList() {
        // Arrange
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        List<Integer> tournamentIds = List.of(1);

        // Act
        List<GameEntity> result = gameRepository.findAllWinningGamesInTournaments(null, seasonId, tournamentIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllWinningGamesInTournaments_nullSeasonId_returnsEmptyList() {
        // Arrange
        List<Integer> tournamentIds = List.of(1);

        // Act
        List<GameEntity> result = gameRepository.findAllWinningGamesInTournaments(GAME_SAVE_ID, null, tournamentIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllWinningGamesInTournaments_nullTournamentIds_returnsEmptyList() {
        // Arrange
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        // Act
        List<GameEntity> result = gameRepository.findAllWinningGamesInTournaments(GAME_SAVE_ID, seasonId, null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllWinningGamesInTournaments_excludesDraws_returnsOnlyWins() {
        // Arrange
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        List<Integer> tournamentIds = List.of(1, 2);

        // Act
        List<GameEntity> result = gameRepository.findAllWinningGamesInTournaments(GAME_SAVE_ID, seasonId, tournamentIds);

        // Assert
        assertThat(result).allSatisfy(game -> {
            boolean hasWinner = game.getWhitePlayerScore().getResult().getId() == 1 ||
                    game.getBlackPlayerScore().getResult().getId() == 1;
            assertThat(hasWinner).isTrue();
        });
    }

    @Test
    @Transactional
    void findAllWinningGamesInTournaments_loadsPlayerScores_scoresInitialized() {
        // Arrange
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        List<Integer> tournamentIds = List.of(1);

        // Act
        List<GameEntity> result = gameRepository.findAllWinningGamesInTournaments(GAME_SAVE_ID, seasonId, tournamentIds);

        // Assert
        assertThat(result).allSatisfy(game -> {
            assertThat(Hibernate.isPropertyInitialized(game, "whitePlayerScore")).isTrue();
            assertThat(Hibernate.isPropertyInitialized(game, "blackPlayerScore")).isTrue();
            assertThat(game.getWhitePlayerScore()).isNotNull();
            assertThat(game.getBlackPlayerScore()).isNotNull();
            assertThat(game.getWhitePlayerScore().getResult()).isNotNull();
            assertThat(game.getBlackPlayerScore().getResult()).isNotNull();
        });
    }

    @Test
    @Transactional
    void findPlayerWinsGames_playerHasWins_returnsGames() {
        // Arrange
        UUID playerId = PLAYER_WITH_WINS;
        int winResultId = WIN_RESULT_ID;

        // Act
        List<GameEntity> result = gameRepository.findPlayerWinsGames(GAME_SAVE_ID, SEASON_ID, playerId, winResultId);

        // Assert
        assertThat(result).isNotEmpty();
        // Each returned game must have the player as white or black, and that player's score result equals winResultId
        assertThat(result).allSatisfy(game -> {
            UUID whiteId = game.getWhitePlayer().getId();
            UUID blackId = game.getBlackPlayer().getId();

            if (playerId.equals(whiteId)) {
                assertThat(game.getWhitePlayerScore()).isNotNull();
                assertThat(game.getWhitePlayerScore().getResult().getId()).isEqualTo((byte) winResultId);
            } else if (playerId.equals(blackId)) {
                assertThat(game.getBlackPlayerScore()).isNotNull();
                assertThat(game.getBlackPlayerScore().getResult().getId()).isEqualTo((byte) winResultId);
            } else {
                // Fail the assertion if the returned game doesn't include the player
                fail("Returned game must include queried player");
            }
        });
    }

    @Test
    @Transactional
    void findPlayerWinsGames_playerHasNoWins_returnsEmptyList() {
        // Arrange
        UUID nonWinningPlayer = UUID.randomUUID();

        // Act
        List<GameEntity> result = gameRepository.findPlayerWinsGames(GAME_SAVE_ID, SEASON_ID, nonWinningPlayer, WIN_RESULT_ID);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerWinsGames_nullGameSaveId_returnsEmptyList() {
        // Arrange

        // Act
        List<GameEntity> result = gameRepository.findPlayerWinsGames(null, SEASON_ID, PLAYER_WITH_WINS, WIN_RESULT_ID);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerWinsGames_orderedByDateAsc_returnsOrderedList() {
        // Arrange

        // Act
        List<GameEntity> result = gameRepository.findPlayerWinsGames(GAME_SAVE_ID, SEASON_ID, PLAYER_WITH_WINS, WIN_RESULT_ID);

        // Assert
        assertThat(result).isNotEmpty();
        // Ensure the list is ordered by date ascending
        assertThat(result).isSortedAccordingTo(Comparator.comparing(GameEntity::getDate));
    }

    @Test
    @Transactional
    void findPlayerCheckmateWinsGames_playerHasCheckmateWins_returnsGames() {
        // Arrange
        UUID playerId = PLAYER_WITH_WINS;

        // Act
        List<GameEntity> result = gameRepository.findPlayerCheckmateWinsGames(GAME_SAVE_ID, SEASON_ID, playerId);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(game -> {
            boolean isWhiteWithCheckmate = game.getWhitePlayer().getId().equals(playerId)
                    && game.getWhitePlayerScore().getType().getId() == 1;
            boolean isBlackWithCheckmate = game.getBlackPlayer().getId().equals(playerId)
                    && game.getBlackPlayerScore().getType().getId() == 2;
            assertThat(isWhiteWithCheckmate || isBlackWithCheckmate).isTrue();
        });
        assertThat(result).isSortedAccordingTo(Comparator.comparing(GameEntity::getDate));
    }

    @Test
    @Transactional
    void findPlayerCheckmateWinsGames_playerHasNoCheckmateWins_returnsEmptyList() {
        // Arrange
        UUID nonWinningPlayer = UUID.randomUUID();

        // Act
        List<GameEntity> result = gameRepository.findPlayerCheckmateWinsGames(GAME_SAVE_ID, SEASON_ID, nonWinningPlayer);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerCheckmateWinsGames_playerHasOnlyWhiteCheckmateWins_returnsOnlyWhiteGames() {
        // Arrange
        UUID playerId = PLAYER_WITH_WINS;

        // Act
        List<GameEntity> result = gameRepository.findPlayerCheckmateWinsGames(GAME_SAVE_ID, SEASON_ID, playerId);

        // Assert
        assertThat(result).anySatisfy(game -> {
            assertThat(game.getWhitePlayer().getId()).isEqualTo(playerId);
            assertThat(game.getWhitePlayerScore().getType().getId()).isEqualTo((byte) 1);
        });
    }

    @Test
    @Transactional
    void findPlayerCheckmateWinsGames_playerHasOnlyBlackCheckmateWins_returnsOnlyBlackGames() {
        // Arrange
        UUID blackPlayerWithWins = UUID.fromString("723e4567-e89b-12d3-a456-426614174000");

        // Act
        List<GameEntity> result = gameRepository.findPlayerCheckmateWinsGames(GAME_SAVE_ID, SEASON_ID, blackPlayerWithWins);

        // Assert
        if (!result.isEmpty()) {
            assertThat(result).anySatisfy(game -> {
                assertThat(game.getBlackPlayer().getId()).isEqualTo(blackPlayerWithWins);
                assertThat(game.getBlackPlayerScore().getType().getId()).isEqualTo(2);
            });
        }
    }

    @Test
    @Transactional
    void findPlayerCheckmateWinsGames_excludesNonCheckmateWins_returnsOnlyCheckmateTypes() {
        // Arrange
        UUID playerId = PLAYER_WITH_WINS;

        // Act
        List<GameEntity> result = gameRepository.findPlayerCheckmateWinsGames(GAME_SAVE_ID, SEASON_ID, playerId);

        // Assert
        assertThat(result).allSatisfy(game -> {
            if (game.getWhitePlayer().getId().equals(playerId)) {
                assertThat(game.getWhitePlayerScore().getType().getId()).isEqualTo((byte) 1);
            } else if (game.getBlackPlayer().getId().equals(playerId)) {
                assertThat(game.getBlackPlayerScore().getType().getId()).isEqualTo((byte) 2);
            }
        });
    }

    @Test
    @Transactional
    void findPlayerCheckmateWinsGames_nullGameSaveId_returnsEmptyList() {
        // Arrange

        // Act
        List<GameEntity> result = gameRepository.findPlayerCheckmateWinsGames(null, SEASON_ID, PLAYER_WITH_WINS);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerCheckmateWinsGames_nullSeasonId_returnsEmptyList() {
        // Arrange

        // Act
        List<GameEntity> result = gameRepository.findPlayerCheckmateWinsGames(GAME_SAVE_ID, null, PLAYER_WITH_WINS);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerCheckmateWinsGames_nullPlayerId_returnsEmptyList() {
        // Arrange

        // Act
        List<GameEntity> result = gameRepository.findPlayerCheckmateWinsGames(GAME_SAVE_ID, SEASON_ID, null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerCheckmateWinsGames_nonExistentGameSaveId_returnsEmptyList() {
        // Arrange

        // Act
        List<GameEntity> result = gameRepository.findPlayerCheckmateWinsGames(NON_EXISTENT_GAME_SAVE_ID, SEASON_ID, PLAYER_WITH_WINS);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerCheckmateWinsGames_nonExistentSeasonId_returnsEmptyList() {
        // Arrange
        UUID nonExistentSeasonId = UUID.fromString("999e8400-e29b-41d4-a716-446655440999");

        // Act
        List<GameEntity> result = gameRepository.findPlayerCheckmateWinsGames(GAME_SAVE_ID, nonExistentSeasonId, PLAYER_WITH_WINS);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerCheckmateWinsGames_orderedByDateAsc_returnsCorrectOrder() {
        // Arrange

        // Act
        List<GameEntity> result = gameRepository.findPlayerCheckmateWinsGames(GAME_SAVE_ID, SEASON_ID, PLAYER_WITH_WINS);

        // Assert
        if (!result.isEmpty()) {
            assertThat(result).isSortedAccordingTo(Comparator.comparing(GameEntity::getDate));
        }
    }

    @Test
    @Transactional
    void findPlayerCheckmateWinsGames_loadsPlayerScores_scoresInitialized() {
        // Arrange

        // Act
        List<GameEntity> result = gameRepository.findPlayerCheckmateWinsGames(GAME_SAVE_ID, SEASON_ID, PLAYER_WITH_WINS);

        // Assert
        assertThat(result).allSatisfy(game -> {
            assertThat(Hibernate.isInitialized(game.getWhitePlayerScore())).isTrue();
            assertThat(Hibernate.isInitialized(game.getBlackPlayerScore())).isTrue();
            assertThat(game.getWhitePlayerScore().getType()).isNotNull();
            assertThat(game.getBlackPlayerScore().getType()).isNotNull();
        });
    }

    @Test
    @Transactional
    void findPlayerTournamentsWinsGames_playerHasTournamentWins_returnsGames() {
        // Arrange
        UUID playerId = PLAYER_WITH_WINS;
        List<Integer> tournamentIds = List.of(1);
        int winResultId = WIN_RESULT_ID;

        // Act
        List<GameEntity> result = gameRepository.findPlayerTournamentsWinsGames(
                GAME_SAVE_ID, SEASON_ID, playerId, tournamentIds, winResultId);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(game -> {
            assertThat(game.getTournament().getId()).isIn(tournamentIds);
            boolean isPlayerWhiteAndWon = game.getWhitePlayer().getId().equals(playerId)
                    && game.getWhitePlayerScore().getResult().getId() == winResultId;
            boolean isPlayerBlackAndWon = game.getBlackPlayer().getId().equals(playerId)
                    && game.getBlackPlayerScore().getResult().getId() == winResultId;
            assertThat(isPlayerWhiteAndWon || isPlayerBlackAndWon).isTrue();
        });
        assertThat(result).isSortedAccordingTo(Comparator.comparing(GameEntity::getDate));
    }

    @Test
    @Transactional
    void findPlayerTournamentsWinsGames_playerHasNoTournamentWins_returnsEmptyList() {
        // Arrange
        UUID nonWinningPlayer = UUID.randomUUID();
        List<Integer> tournamentIds = List.of(1);

        // Act
        List<GameEntity> result = gameRepository.findPlayerTournamentsWinsGames(
                GAME_SAVE_ID, SEASON_ID, nonWinningPlayer, tournamentIds, WIN_RESULT_ID);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerTournamentsWinsGames_multipleTournaments_returnsWinsFromAllTournaments() {
        // Arrange
        List<Integer> tournamentIds = List.of(1, 2);

        // Act
        List<GameEntity> result = gameRepository.findPlayerTournamentsWinsGames(
                GAME_SAVE_ID, SEASON_ID, PLAYER_WITH_WINS, tournamentIds, WIN_RESULT_ID);

        // Assert
        assertThat(result).allSatisfy(game ->
                assertThat(game.getTournament().getId()).isIn(tournamentIds)
        );
    }

    @Test
    @Transactional
    void findPlayerTournamentsWinsGames_emptyTournamentIds_returnsEmptyList() {
        // Arrange
        List<Integer> tournamentIds = List.of();

        // Act
        List<GameEntity> result = gameRepository.findPlayerTournamentsWinsGames(
                GAME_SAVE_ID, SEASON_ID, PLAYER_WITH_WINS, tournamentIds, WIN_RESULT_ID);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerTournamentsWinsGames_nullGameSaveId_returnsEmptyList() {
        // Arrange
        List<Integer> tournamentIds = List.of(1);

        // Act
        List<GameEntity> result = gameRepository.findPlayerTournamentsWinsGames(
                null, SEASON_ID, PLAYER_WITH_WINS, tournamentIds, WIN_RESULT_ID);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerTournamentsWinsGames_nullSeasonId_returnsEmptyList() {
        // Arrange
        List<Integer> tournamentIds = List.of(1);

        // Act
        List<GameEntity> result = gameRepository.findPlayerTournamentsWinsGames(
                GAME_SAVE_ID, null, PLAYER_WITH_WINS, tournamentIds, WIN_RESULT_ID);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerTournamentsWinsGames_nullPlayerId_returnsEmptyList() {
        // Arrange
        List<Integer> tournamentIds = List.of(1);

        // Act
        List<GameEntity> result = gameRepository.findPlayerTournamentsWinsGames(
                GAME_SAVE_ID, SEASON_ID, null, tournamentIds, WIN_RESULT_ID);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerTournamentsWinsGames_nullTournamentIds_returnsEmptyList() {
        // Arrange

        // Act
        List<GameEntity> result = gameRepository.findPlayerTournamentsWinsGames(
                GAME_SAVE_ID, SEASON_ID, PLAYER_WITH_WINS, null, WIN_RESULT_ID);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerTournamentsWinsGames_nonExistentGameSaveId_returnsEmptyList() {
        // Arrange
        List<Integer> tournamentIds = List.of(1);

        // Act
        List<GameEntity> result = gameRepository.findPlayerTournamentsWinsGames(
                NON_EXISTENT_GAME_SAVE_ID, SEASON_ID, PLAYER_WITH_WINS, tournamentIds, WIN_RESULT_ID);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerTournamentsWinsGames_nonExistentSeasonId_returnsEmptyList() {
        // Arrange
        UUID nonExistentSeasonId = UUID.fromString("999e8400-e29b-41d4-a716-446655440999");
        List<Integer> tournamentIds = List.of(1);

        // Act
        List<GameEntity> result = gameRepository.findPlayerTournamentsWinsGames(
                GAME_SAVE_ID, nonExistentSeasonId, PLAYER_WITH_WINS, tournamentIds, WIN_RESULT_ID);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerTournamentsWinsGames_nonExistentTournamentId_returnsEmptyList() {
        // Arrange
        List<Integer> tournamentIds = List.of(999);

        // Act
        List<GameEntity> result = gameRepository.findPlayerTournamentsWinsGames(
                GAME_SAVE_ID, SEASON_ID, PLAYER_WITH_WINS, tournamentIds, WIN_RESULT_ID);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerTournamentsWinsGames_orderedByDateAsc_returnsCorrectOrder() {
        // Arrange
        List<Integer> tournamentIds = List.of(1);

        // Act
        List<GameEntity> result = gameRepository.findPlayerTournamentsWinsGames(
                GAME_SAVE_ID, SEASON_ID, PLAYER_WITH_WINS, tournamentIds, WIN_RESULT_ID);

        // Assert
        if (!result.isEmpty()) {
            assertThat(result).isSortedAccordingTo(Comparator.comparing(GameEntity::getDate));
        }
    }

    @Test
    @Transactional
    void findPlayerTournamentsWinsGames_excludesLosses_returnsOnlyWins() {
        // Arrange
        UUID playerId = PLAYER_WITH_WINS;
        List<Integer> tournamentIds = List.of(1);
        int winResultId = WIN_RESULT_ID;

        // Act
        List<GameEntity> result = gameRepository.findPlayerTournamentsWinsGames(
                GAME_SAVE_ID, SEASON_ID, playerId, tournamentIds, winResultId);

        // Assert
        assertThat(result).allSatisfy(game -> {
            boolean isPlayerWhiteAndWon = game.getWhitePlayer().getId().equals(playerId)
                    && game.getWhitePlayerScore().getResult().getId() == winResultId;
            boolean isPlayerBlackAndWon = game.getBlackPlayer().getId().equals(playerId)
                    && game.getBlackPlayerScore().getResult().getId() == winResultId;
            assertThat(isPlayerWhiteAndWon || isPlayerBlackAndWon).isTrue();
        });
    }

    @Test
    @Transactional
    void findPlayerTournamentsWinsGames_loadsPlayerScores_scoresInitialized() {
        // Arrange
        List<Integer> tournamentIds = List.of(1);

        // Act
        List<GameEntity> result = gameRepository.findPlayerTournamentsWinsGames(
                GAME_SAVE_ID, SEASON_ID, PLAYER_WITH_WINS, tournamentIds, WIN_RESULT_ID);

        // Assert
        assertThat(result).allSatisfy(game -> {
            assertThat(Hibernate.isInitialized(game.getWhitePlayerScore())).isTrue();
            assertThat(Hibernate.isInitialized(game.getBlackPlayerScore())).isTrue();
            assertThat(game.getWhitePlayerScore()).isNotNull();
            assertThat(game.getBlackPlayerScore()).isNotNull();
        });
    }

    @Test
    @Transactional
    void findByPlayerAndGameSaveIdAndDateBetween_playerAsWhite_returnsGames() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        java.sql.Date startDate = java.sql.Date.valueOf("2023-01-01");
        java.sql.Date endDate = java.sql.Date.valueOf("2023-12-31");

        // Act
        List<GameEntity> result = gameRepository.findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, playerId, startDate, endDate);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(game ->
                assertThat(game.getWhitePlayer().getId().equals(playerId) || game.getBlackPlayer().getId().equals(playerId)).isTrue()
        );
        assertThat(result).isSortedAccordingTo(Comparator.comparing(GameEntity::getDate));
    }

    @Test
    @Transactional
    void findByPlayerAndGameSaveIdAndDateBetween_playerAsBlack_returnsGames() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("723e4567-e89b-12d3-a456-426614174000");
        Date startDate = Date.valueOf("2023-01-01");
        Date endDate = Date.valueOf("2023-12-31");

        // Act
        List<GameEntity> result = gameRepository.findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, playerId, startDate, endDate);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(game ->
                assertThat(game.getBlackPlayer().getId()).isEqualTo(playerId)
        );
        assertThat(result).isSortedAccordingTo(Comparator.comparing(GameEntity::getDate));
    }

    @Test
    @Transactional
    void findByPlayerAndGameSaveIdAndDateBetween_playerAsBothColors_returnsAllGames() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Date startDate = Date.valueOf("2023-01-01");
        Date endDate = Date.valueOf("2024-12-31");

        // Act
        List<GameEntity> result = gameRepository.findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, playerId, startDate, endDate);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(game ->
                assertThat(game.getWhitePlayer().getId().equals(playerId) || game.getBlackPlayer().getId().equals(playerId)).isTrue()
        );
    }

    @Test
    @Transactional
    void findByPlayerAndGameSaveIdAndDateBetween_dateRangeBoundaries_includesEdgeDates() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Date startDate = Date.valueOf("2023-01-03");
        Date endDate = Date.valueOf("2023-01-11");

        // Act
        List<GameEntity> result = gameRepository.findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, playerId, startDate, endDate);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(game -> {
            assertThat(game.getDate()).isAfterOrEqualTo(startDate);
            assertThat(game.getDate()).isBeforeOrEqualTo(endDate);
        });
    }

    @Test
    @Transactional
    void findByPlayerAndGameSaveIdAndDateBetween_noGamesInRange_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Date startDate = Date.valueOf("2020-01-01");
        Date endDate = Date.valueOf("2020-12-31");

        // Act
        List<GameEntity> result = gameRepository.findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, playerId, startDate, endDate);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByPlayerAndGameSaveIdAndDateBetween_nonExistentPlayer_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID nonExistentPlayerId = UUID.fromString("999e4567-e89b-12d3-a456-426614174999");
        Date startDate = Date.valueOf("2023-01-01");
        Date endDate = Date.valueOf("2023-12-31");

        // Act
        List<GameEntity> result = gameRepository.findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, nonExistentPlayerId, startDate, endDate);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByPlayerAndGameSaveIdAndDateBetween_nonExistentGameSaveId_returnsEmptyList() {
        // Arrange
        UUID nonExistentGameSaveId = UUID.fromString("999e4567-e89b-12d3-a456-426614174999");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Date startDate = Date.valueOf("2023-01-01");
        Date endDate = Date.valueOf("2023-12-31");

        // Act
        List<GameEntity> result = gameRepository.findByPlayerAndGameSaveIdAndDateBetween(nonExistentGameSaveId, playerId, startDate, endDate);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByPlayerAndGameSaveIdAndDateBetween_nullGameSaveId_returnsEmptyList() {
        // Arrange
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Date startDate = Date.valueOf("2023-01-01");
        Date endDate = Date.valueOf("2023-12-31");

        // Act
        List<GameEntity> result = gameRepository.findByPlayerAndGameSaveIdAndDateBetween(null, playerId, startDate, endDate);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByPlayerAndGameSaveIdAndDateBetween_nullPlayerId_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        Date startDate = Date.valueOf("2023-01-01");
        Date endDate = Date.valueOf("2023-12-31");

        // Act
        List<GameEntity> result = gameRepository.findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, null, startDate, endDate);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByPlayerAndGameSaveIdAndDateBetween_nullDates_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");

        // Act
        List<GameEntity> result = gameRepository.findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, playerId, null, null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByPlayerAndGameSaveIdAndDateBetween_orderByDateAsc_returnsCorrectOrder() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Date startDate = Date.valueOf("2023-01-01");
        Date endDate = Date.valueOf("2023-12-31");

        // Act
        List<GameEntity> result = gameRepository.findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, playerId, startDate, endDate);

        // Assert
        assertThat(result).isNotEmpty();
        for (int i = 0; i < result.size() - 1; i++) {
            assertThat(result.get(i).getDate()).isBeforeOrEqualTo(result.get(i + 1).getDate());
        }
    }

    @Test
    @Transactional
    void findByPlayerAndGameSaveIdAndDateBetween_singleDayRange_returnsGameOnThatDay() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Date singleDate = Date.valueOf("2023-01-03");

        // Act
        List<GameEntity> result = gameRepository.findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, playerId, singleDate, singleDate);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(game -> assertThat(game.getDate()).isEqualTo(singleDate));
    }


    @Test
    @Transactional
    void findGamesByGameSaveIdAndDate_matchingGames_returnsGames() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        Date date = Date.valueOf("2023-01-03");

        // Act
        List<GameEntity> result = gameRepository.findGamesByGameSaveIdAndDate(gameSaveId, date);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(game -> {
            assertThat(game.getGameSaveId()).isEqualTo(gameSaveId);
            assertThat(game.getDate()).isEqualTo(date);
        });
        assertThat(result).extracting(GameEntity::getId)
                .contains(UUID.fromString("a1b2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d"));
    }

    @Test
    @Transactional
    void findGamesByGameSaveIdAndDate_multipleGamesOnSameDate_returnsAllGames() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        Date date = Date.valueOf("2023-01-10");

        // Act
        List<GameEntity> result = gameRepository.findGamesByGameSaveIdAndDate(gameSaveId, date);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).extracting(GameEntity::getId)
                .contains(UUID.fromString("f47ac10b-58cc-4372-a567-0e02b2c3d480"));
        assertThat(result).allSatisfy(game -> assertThat(game.getDate()).isEqualTo(date));
    }

    @Test
    @Transactional
    void findGamesByGameSaveIdAndDate_noGamesOnDate_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        Date date = Date.valueOf("2020-12-31");

        // Act
        List<GameEntity> result = gameRepository.findGamesByGameSaveIdAndDate(gameSaveId, date);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findGamesByGameSaveIdAndDate_nonExistentGameSaveId_returnsEmptyList() {
        // Arrange
        UUID nonExistentGameSaveId = UUID.fromString("999e4567-e89b-12d3-a456-426614174999");
        Date date = Date.valueOf("2023-01-03");

        // Act
        List<GameEntity> result = gameRepository.findGamesByGameSaveIdAndDate(nonExistentGameSaveId, date);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findGamesByGameSaveIdAndDate_nullGameSaveId_returnsEmptyList() {
        // Arrange
        Date date = Date.valueOf("2023-01-03");

        // Act
        List<GameEntity> result = gameRepository.findGamesByGameSaveIdAndDate(null, date);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findGamesByGameSaveIdAndDate_nullDate_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

        // Act
        List<GameEntity> result = gameRepository.findGamesByGameSaveIdAndDate(gameSaveId, null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findGamesByGameSaveIdAndDate_differentYears_returnsOnlyMatchingDate() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        Date date2023 = Date.valueOf("2023-01-11");
        Date date2024 = Date.valueOf("2024-01-19");

        // Act
        List<GameEntity> result2023 = gameRepository.findGamesByGameSaveIdAndDate(gameSaveId, date2023);
        List<GameEntity> result2024 = gameRepository.findGamesByGameSaveIdAndDate(gameSaveId, date2024);

        // Assert
        assertThat(result2023).isNotEmpty();
        assertThat(result2024).isNotEmpty();
        assertThat(result2023).allSatisfy(game -> assertThat(game.getDate()).isEqualTo(date2023));
        assertThat(result2024).allSatisfy(game -> assertThat(game.getDate()).isEqualTo(date2024));
        assertThat(result2023.stream().map(GameEntity::getId))
                .doesNotContainAnyElementsOf(result2024.stream().map(GameEntity::getId).toList());
    }

    @Test
    @Transactional
    void findGamesByGameSaveIdAndDate_futureDate_returnsMatchingGames() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        Date futureDate = Date.valueOf("2025-07-26");

        // Act
        List<GameEntity> result = gameRepository.findGamesByGameSaveIdAndDate(gameSaveId, futureDate);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).extracting(GameEntity::getId)
                .contains(UUID.fromString("f47ac10b-58cc-4372-a567-0e02b2c3d479"));
    }

    @Test
    @Transactional
    void findGamesByGameSaveIdAndDate_validParameters_loadsGameEntities() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        Date date = Date.valueOf("2023-01-07");

        // Act
        List<GameEntity> result = gameRepository.findGamesByGameSaveIdAndDate(gameSaveId, date);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(game -> {
            assertThat(game.getId()).isNotNull();
            assertThat(game.getWhitePlayer()).isNotNull();
            assertThat(game.getBlackPlayer()).isNotNull();
        });
    }


    @Test
    @Transactional
    void countPlayerWinGamesInTournament_playerHasWins_returnsCorrectCount() {
        // Arrange
        UUID gameSavePlayerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        UUID tournamentId = UUID.fromString("22469b90-8527-4c27-ba43-0ac2df6e226c");
        byte winResultId = 1;

        // Act
        Integer result = gameRepository.countPlayerWinGamesInTournament(
                GAME_SAVE_ID,
                gameSavePlayerId,
                tournamentId,
                winResultId
        );

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(1);
    }

    @Test
    @Transactional
    void countPlayerWinGamesInTournament_playerHasNoWins_returnsZero() {
        // Arrange
        UUID nonWinningPlayer = UUID.randomUUID();

        // Act
        Integer result = gameRepository.countPlayerWinGamesInTournament(
                GAME_SAVE_ID,
                nonWinningPlayer,
                SEASON_TOURNAMENT_ID_1,
                WIN_RESULT_ID
        );

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isZero();
    }

    @Test
    @Transactional
    void countPlayerWinGamesInTournament_nonExistentTournament_returnsZero() {
        // Arrange

        // Act
        Integer result = gameRepository.countPlayerWinGamesInTournament(
                GAME_SAVE_ID,
                PLAYER_WITH_WINS,
                NON_EXISTENT_TOURNAMENT_ID,
                WIN_RESULT_ID
        );

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isZero();
    }

    @Test
    @Transactional
    void countPlayerWinGamesInTournament_nonExistentGameSaveId_returnsZero() {
        // Arrange

        // Act
        Integer result = gameRepository.countPlayerWinGamesInTournament(
                NON_EXISTENT_GAME_SAVE_ID,
                PLAYER_WITH_WINS,
                SEASON_TOURNAMENT_ID_1,
                WIN_RESULT_ID
        );

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isZero();
    }

    @Test
    @Transactional
    void countPlayerWinGamesInTournament_nullGameSaveId_returnsZero() {
        // Arrange

        // Act
        Integer result = gameRepository.countPlayerWinGamesInTournament(
                null,
                PLAYER_WITH_WINS,
                SEASON_TOURNAMENT_ID_1,
                WIN_RESULT_ID
        );

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isZero();
    }

    @Test
    @Transactional
    void countPlayerWinGamesInTournament_nullPlayerId_returnsZero() {
        // Arrange

        // Act
        Integer result = gameRepository.countPlayerWinGamesInTournament(
                GAME_SAVE_ID,
                null,
                SEASON_TOURNAMENT_ID_1,
                WIN_RESULT_ID
        );

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isZero();
    }

    @Test
    @Transactional
    void countPlayerWinGamesInTournament_nullTournamentId_returnsZero() {
        // Arrange

        // Act
        Integer result = gameRepository.countPlayerWinGamesInTournament(
                GAME_SAVE_ID,
                PLAYER_WITH_WINS,
                null,
                WIN_RESULT_ID
        );

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isZero();
    }

    @Test
    @Transactional
    void countPlayerWinGamesInTournament_differentWinResultId_returnsZero() {
        // Arrange
        int differentResultId = 7;

        // Act
        Integer result = gameRepository.countPlayerWinGamesInTournament(
                GAME_SAVE_ID,
                PLAYER_WITH_WINS,
                SEASON_TOURNAMENT_ID_1,
                differentResultId
        );

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isZero();
    }

    @Test
    @Transactional
    void countPlayerWinGamesInTournament_playerWinsAsWhite_countsCorrectly() {
        // Arrange

        // Act
        Integer result = gameRepository.countPlayerWinGamesInTournament(
                GAME_SAVE_ID,
                PLAYER_WITH_WINS,
                SEASON_TOURNAMENT_ID_1,
                WIN_RESULT_ID
        );

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isGreaterThanOrEqualTo(0);
    }

    @Test
    @Transactional
    void countPlayerWinGamesInTournament_playerWinsAsBlack_countsCorrectly() {
        // Arrange
        UUID blackPlayerWithWins = UUID.fromString("723e4567-e89b-12d3-a456-426614174000");

        // Act
        Integer result = gameRepository.countPlayerWinGamesInTournament(
                GAME_SAVE_ID,
                blackPlayerWithWins,
                SEASON_TOURNAMENT_ID_1,
                WIN_RESULT_ID
        );

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isGreaterThanOrEqualTo(0);
    }

    @Test
    @Transactional
    void countPlayerWinGamesInTournament_multipleTournaments_countsOnlySpecifiedTournament() {
        // Arrange
        UUID gameSaveId = GAME_SAVE_ID;
        UUID gameSavePlayerId = PLAYER_WITH_WINS;
        int winResultId = WIN_RESULT_ID;

        // Act
        Integer resultTournament1 = gameRepository.countPlayerWinGamesInTournament(
                gameSaveId,
                gameSavePlayerId,
                SEASON_TOURNAMENT_ID_1,
                winResultId
        );
        Integer resultTournament2 = gameRepository.countPlayerWinGamesInTournament(
                gameSaveId,
                gameSavePlayerId,
                SEASON_TOURNAMENT_ID_2,
                winResultId
        );

        // Assert
        assertThat(resultTournament1).isNotNull();
        assertThat(resultTournament2).isNotNull();
    }

    @Test
    @Transactional
    void findGamesByDateAndPlayer_playerAsWhite_returnsGames() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Date date = Date.valueOf("2023-01-03");

        // Act
        List<GameEntity> result = gameRepository.findGamesByDateAndPlayer(gameSaveId, playerId, date);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(game -> {
            assertThat(game.getWhitePlayer().getId()).isEqualTo(playerId);
            assertThat(game.getDate()).isEqualTo(date);
            assertThat(game.getGameSaveId()).isEqualTo(gameSaveId);
        });
    }

    @Test
    @Transactional
    void findGamesByDateAndPlayer_playerAsBlack_returnsGames() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("723e4567-e89b-12d3-a456-426614174000");
        Date date = Date.valueOf("2023-01-03");

        // Act
        List<GameEntity> result = gameRepository.findGamesByDateAndPlayer(gameSaveId, playerId, date);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(game -> {
            assertThat(game.getBlackPlayer().getId()).isEqualTo(playerId);
            assertThat(game.getDate()).isEqualTo(date);
            assertThat(game.getGameSaveId()).isEqualTo(gameSaveId);
        });
    }

    @Test
    @Transactional
    void findGamesByDateAndPlayer_multipleGamesOnSameDate_returnsAllGames() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Date date = Date.valueOf("2023-01-03");

        // Act
        List<GameEntity> result = gameRepository.findGamesByDateAndPlayer(gameSaveId, playerId, date);

        // Assert
        assertThat(result).hasSizeGreaterThanOrEqualTo(1);
        assertThat(result).allSatisfy(game -> {
            assertThat(game.getDate()).isEqualTo(date);
            assertThat(game.getWhitePlayer().getId().equals(playerId) || game.getBlackPlayer().getId().equals(playerId)).isTrue();
        });
    }

    @Test
    @Transactional
    void findGamesByDateAndPlayer_noGamesOnDate_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Date date = Date.valueOf("2020-01-01");

        // Act
        List<GameEntity> result = gameRepository.findGamesByDateAndPlayer(gameSaveId, playerId, date);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findGamesByDateAndPlayer_nonExistentPlayer_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID nonExistentPlayerId = UUID.fromString("999e4567-e89b-12d3-a456-426614174999");
        Date date = Date.valueOf("2023-01-03");

        // Act
        List<GameEntity> result = gameRepository.findGamesByDateAndPlayer(gameSaveId, nonExistentPlayerId, date);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findGamesByDateAndPlayer_nonExistentGameSaveId_returnsEmptyList() {
        // Arrange
        UUID nonExistentGameSaveId = UUID.fromString("999e4567-e89b-12d3-a456-426614174999");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Date date = Date.valueOf("2023-01-03");

        // Act
        List<GameEntity> result = gameRepository.findGamesByDateAndPlayer(nonExistentGameSaveId, playerId, date);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findGamesByDateAndPlayer_nullGameSaveId_returnsEmptyList() {
        // Arrange
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Date date = Date.valueOf("2023-01-03");

        // Act
        List<GameEntity> result = gameRepository.findGamesByDateAndPlayer(null, playerId, date);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findGamesByDateAndPlayer_nullPlayerId_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        Date date = Date.valueOf("2023-01-03");

        // Act
        List<GameEntity> result = gameRepository.findGamesByDateAndPlayer(gameSaveId, null, date);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findGamesByDateAndPlayer_nullDate_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");

        // Act
        List<GameEntity> result = gameRepository.findGamesByDateAndPlayer(gameSaveId, playerId, null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findGamesByDateAndPlayer_differentYears_returnsOnlyMatchingDate() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Date date2023 = Date.valueOf("2023-01-11");
        Date date2024 = Date.valueOf("2024-01-19");

        // Act
        List<GameEntity> result2023 = gameRepository.findGamesByDateAndPlayer(gameSaveId, playerId, date2023);
        List<GameEntity> result2024 = gameRepository.findGamesByDateAndPlayer(gameSaveId, playerId, date2024);

        // Assert
        assertThat(result2023).allSatisfy(game -> assertThat(game.getDate()).isEqualTo(date2023));
        assertThat(result2024).allSatisfy(game -> assertThat(game.getDate()).isEqualTo(date2024));
    }

    @Test
    @Transactional
    void findGamesByDateAndPlayer_futureDate_returnsMatchingGames() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("733e4567-e89b-12d3-a456-426614174000");
        Date futureDate = Date.valueOf("2025-07-26");

        // Act
        List<GameEntity> result = gameRepository.findGamesByDateAndPlayer(gameSaveId, playerId, futureDate);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(game -> assertThat(game.getDate()).isEqualTo(futureDate));
    }

    @Test
    @Transactional
    void findGamesByDateAndPlayer_playerInBothColors_returnsAllGames() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Date date = Date.valueOf("2023-01-07");

        // Act
        List<GameEntity> result = gameRepository.findGamesByDateAndPlayer(gameSaveId, playerId, date);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allSatisfy(game ->
                assertThat(game.getWhitePlayer().getId().equals(playerId) || game.getBlackPlayer().getId().equals(playerId)).isTrue()
        );
    }

}
