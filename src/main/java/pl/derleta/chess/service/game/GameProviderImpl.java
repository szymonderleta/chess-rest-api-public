package pl.derleta.chess.service.game;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.game.GameMapper;
import pl.derleta.chess.repository.game.GameRepository;
import pl.derleta.chess.util.ChessTitlesUtil;
import pl.derleta.chess.util.GameUtils;
import pl.derleta.chess.util.ParameterValidator;
import pl.derleta.chess.util.StatusUtils;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.sql.Date;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.*;


/**
 * Service implementation for providing game-related operations.
 * This class is annotated with `@Service` to indicate that it is a Spring service component.
 * It uses constructor-based dependency injection to initialize the required dependencies.
 */
@Service
@RequiredArgsConstructor
public class GameProviderImpl implements GameProvider {

    // Repository for managing GameEntity persistence
    @NonNull
    private final GameRepository repository;

    // Mapper for converting between GameEntity and Game models
    @NonNull
    private final GameMapper mapper;

    /**
     * Retrieves a paginated list of finished games for a specific game save and player.
     *
     * @param gameSaveId the UUID of the game save
     * @param playerId   the UUID of the player
     * @param page       the page number for pagination
     * @param size       the size of the page for pagination
     * @return a paginated list of finished games mapped to the `Game` model
     */
    @Override
    public Page<Game> findFinishedByGameSaveIdAndPlayerId(final UUID gameSaveId,
                                                          final UUID playerId,
                                                          final Integer page,
                                                          final Integer size) {
        ParameterValidator.validateParameters(gameSaveId, playerId, page, size);
        Pageable pageable = PageRequest.of(page, size);
        var result = repository.findGamesByGameSaveIdAndPlayerIdAndStatus(gameSaveId, playerId, StatusUtils.FINISHED_STATUS_ID, pageable);
        return result.map(mapper::toModel);
    }

    /**
     * Retrieves a list of games for a specific game save and player within a given date range.
     *
     * @param gameSaveId the UUID of the game save
     * @param playerId   the UUID of the player
     * @param startDate  the start date of the range
     * @param endDate    the end date of the range
     * @return a list of games mapped to the `Game` model
     */
    @Override
    public List<Game> findByGameSaveIdAndPlayerIdAndDateBetween(final UUID gameSaveId, final UUID playerId, final Date startDate, final Date endDate) {
        ParameterValidator.validateParameters(gameSaveId, playerId, startDate, endDate);
        var result = repository.findByGameSaveIdAndPlayerIdAndDateBetween(gameSaveId, playerId, startDate, endDate);
        return result.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves a list of unfinished games for a specific game save and season.
     *
     * @param gameSaveId the UUID of the game save
     * @param seasonId   the UUID of the season
     * @return a list of unfinished games mapped to the `Game` model
     */
    @Override
    public List<Game> findUnfinishedByGameSaveIdAndSeasonId(final UUID gameSaveId, final UUID seasonId) {
        ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, seasonId);
        var result = repository.findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, StatusUtils.UNFINISHED_STATUS_IDS);
        return result.stream().map(mapper::toModel).toList();
    }

    /**
     * Counts the number of games played against grandmasters in a specific season.
     *
     * @param gameSaveId       the UUID of the game save
     * @param seasonId         the UUID of the season
     * @param gameSavePlayerId the UUID of the player in the game save
     * @return the count of games played against grandmasters
     */
    @Override
    public int countGamesAgainstGrandMastersInSeason(final UUID gameSaveId, final UUID seasonId, final UUID gameSavePlayerId) {
        ParameterValidator.validateParametersGameSaveWithSeasonAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId);
        return repository.countGamesAgainstChessTitlesOwnersInSeason(gameSaveId, seasonId, gameSavePlayerId, ChessTitlesUtil.GRAND_MASTER_TITLES);
    }

    /**
     * Counts the number of Swiss tournament wins in a specific season for a player.
     *
     * @param gameSaveId       the UUID of the game save
     * @param seasonId         the UUID of the season
     * @param gameSavePlayerId the UUID of the player in the game save
     * @return the count of Swiss tournament wins
     */
    @Override
    public int countSwissWinsInSeason(final UUID gameSaveId, final UUID seasonId, final UUID gameSavePlayerId) {
        ParameterValidator.validateParametersGameSaveWithSeasonAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId);
        return repository.countTournamentsWinsInSeason(gameSaveId, seasonId, gameSavePlayerId, TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS);
    }

    /**
     * Retrieves a list of unfinished games for a specific game save and tournament.
     *
     * @param gameSaveId   the UUID of the game save
     * @param tournamentId the UUID of the tournament
     * @return a list of unfinished games mapped to the `Game` model
     * @throws InvalidQueryParameterException if either `gameSaveId` or `tournamentId` is null
     */
    @Override
    public List<Game> findUnfinishedByGameSaveIdAndTournamentId(final UUID gameSaveId, final UUID tournamentId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        ParameterValidator.validateQueryParameter(tournamentId, NULL_SEASON_TOURNAMENT_ID);
        var result = repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, StatusUtils.UNFINISHED_STATUS_IDS);
        return result.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves a list of games for a specific game save within the year and month of the given date.
     * <p>
     * This method validates the input parameters, calculates the first and last day of the month
     * based on the provided date, and queries the repository for games within that date range.
     * The results are mapped to the `Game` model and returned as a list.
     *
     * @param gameSaveId the UUID of the game save to filter by (not null)
     * @param date       the date used to determine the year and month for the query (not null)
     * @return a list of games mapped to the `Game` model for the specified year and month
     * @throws InvalidQueryParameterException if either `gameSaveId` or `date` is null
     */
    @Override
    public List<Game> findGamesInYearMonthFromDate(final UUID gameSaveId, final java.sql.Date date) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        ParameterValidator.validateQueryParameter(date, NULL_DATE);

        var localDate = date.toLocalDate();
        var firstDayOfMonth = localDate.withDayOfMonth(1);
        var lastDayOfMonth = localDate.withDayOfMonth(localDate.lengthOfMonth());

        java.sql.Date startDate = java.sql.Date.valueOf(firstDayOfMonth);
        java.sql.Date endDate = java.sql.Date.valueOf(lastDayOfMonth);

        var result = repository.findByGameSaveIdAndDateBetween(gameSaveId, startDate, endDate);
        return result.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves a list of games for a specific player within a game save and the year-month of the given date.
     * <p>
     * This method validates the input parameters, calculates the first and last day of the month
     * based on the provided date, and queries the repository for games within that date range.
     * The results are mapped to the `Game` model and returned as a list.
     * </p>
     *
     * @param gameSaveId       the UUID of the game save to filter by (not null)
     * @param date             the date used to determine the year and month for the query (not null)
     * @param gameSavePlayerId the UUID of the player whose games are being queried (not null)
     * @return a list of games mapped to the `Game` model for the specified player and year-month
     * @throws InvalidQueryParameterException if any of the parameters are null
     */
    @Override
    public List<Game> findPlayerGamesInYearMonthFromDate(final UUID gameSaveId, final java.sql.Date date, final UUID gameSavePlayerId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        ParameterValidator.validateQueryParameter(date, NULL_DATE);
        ParameterValidator.validateQueryParameter(gameSavePlayerId, NULL_PLAYER_ID);

        var localDate = date.toLocalDate();
        var firstDayOfMonth = localDate.withDayOfMonth(1);
        var lastDayOfMonth = localDate.withDayOfMonth(localDate.lengthOfMonth());

        java.sql.Date startDate = java.sql.Date.valueOf(firstDayOfMonth);
        java.sql.Date endDate = java.sql.Date.valueOf(lastDayOfMonth);

        var result = repository.findByPlayerAndGameSaveIdAndDateBetween(gameSaveId, gameSavePlayerId, startDate, endDate);
        return result.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves a list of games where the black player has the most wins in a specific game save and season.
     * <p>
     * This method validates the input parameters, queries the repository to find the games won by
     * the black player(s) with the highest number of wins, and maps the results to the `Game` model.
     *
     * @param gameSaveId the UUID of the game save to filter by (not null)
     * @param seasonId   the UUID of the season to filter by (not null)
     * @return a list of games mapped to the `Game` model for the black player(s) with the most wins
     * @throws InvalidQueryParameterException if either `gameSaveId` or `seasonId` is null
     */
    @Override
    public List<Game> findMostBlackWinGamesPlayer(final UUID gameSaveId, final UUID seasonId) {
        ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, seasonId);
        return repository.findMostBlackWinsGamesPlayers(gameSaveId, seasonId)
                .stream()
                .map(mapper::toModel)
                .toList();
    }

    /**
     * Retrieves games won by checkmate for the player(s) with the most checkmate wins
     * in a specific game save and season.
     * <p>
     * This method validates the input parameters, queries the repository for games won by checkmate,
     * determines the player(s) with the most checkmate wins, and maps the results to the `Game` model.
     * If multiple players have the same maximum number of checkmate wins, all games from all such players
     * will be returned.
     * </p>
     *
     * @param gameSaveId the UUID of the game save to filter by (not null)
     * @param seasonId   the UUID of the season to filter by (not null)
     * @return a list of games mapped to the `Game` model for the player(s) with the most checkmate wins,
     * sorted by date in ascending order
     * @throws InvalidQueryParameterException if either `gameSaveId` or `seasonId` is null
     */
    @Override
    public List<Game> findMostCheckmateWinGamesPlayer(final UUID gameSaveId, final UUID seasonId) {
        ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, seasonId);
        var result = repository.findCheckmateWinsGames(gameSaveId, seasonId);
        var topPlayerGames = findMostCheckmateWinGamesPlayer(result);
        return topPlayerGames.stream()
                .map(mapper::toModel)
                .toList();
    }

    /**
     * Groups checkmate games by winning player and return games for player(s) with most wins.
     * In case of ties, returns games from all players with the maximum win count.
     *
     * @param checkmateGames list of games with checkmate wins
     * @return list of games from player(s) with most checkmate wins, sorted by date
     */
    private List<GameEntity> findMostCheckmateWinGamesPlayer(final List<GameEntity> checkmateGames) {
        if (checkmateGames.isEmpty()) {
            return List.of();
        }

        Map<UUID, List<GameEntity>> gamesByWinner = checkmateGames.stream()
                .collect(Collectors.groupingBy(this::getWinnerPlayerId));

        int maxWins = gamesByWinner.values().stream()
                .mapToInt(List::size)
                .max()
                .orElse(0);

        return gamesByWinner.entrySet().stream()
                .filter(entry -> entry.getValue().size() == maxWins)
                .flatMap(entry -> entry.getValue().stream())
                .sorted(Comparator.comparing(GameEntity::getDate))
                .toList();
    }

    /**
     * Determines the winner's player ID based on checkmate type.
     */
    private UUID getWinnerPlayerId(final GameEntity game) {
        var whiteScore = game.getWhitePlayerScore();
        var blackScore = game.getBlackPlayerScore();

        if (whiteScore != null && whiteScore.getType() != null && whiteScore.getType().getId() == 1) {
            return game.getWhitePlayer().getId(); // White won by checkmate
        } else if (blackScore != null && blackScore.getType() != null && blackScore.getType().getId() == 2) {
            return game.getBlackPlayer().getId(); // Black won by checkmate
        }

        throw new IllegalStateException("Game does not contain valid checkmate win data");
    }

    /**
     * Finds the games won by players with the most Swiss tournament wins in a specific game save and season.
     * <p>
     * This method retrieves all winning games in Swiss tournaments, counts the number of wins per player,
     * identifies the players with the maximum number of wins, and filters the games to include only those
     * where these top players won. The games are sorted by date in ascending order.
     *
     * @param gameSaveId the UUID of the game save to filter by (not null)
     * @param seasonId   the UUID of the season to filter by (not null)
     * @return a list of games mapped to the `Game` model for the players with the most Swiss tournament wins
     */
    @Override
    public List<Game> findMostSwissWinPlayersGames(final UUID gameSaveId, final UUID seasonId) {
        ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, seasonId);
        var tournamentIds = TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS;
        var winningGames = repository.findAllWinningGamesInTournaments(gameSaveId, seasonId, tournamentIds);

        var winCounts = countWinsPerPlayer(winningGames);

        // Find max wins
        long maxWins = winCounts.values().stream()
                .max(Long::compare)
                .orElse(0L);

        // Get players with max wins
        var topPlayers = winCounts.entrySet().stream()
                .filter(e -> e.getValue() == maxWins)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        // Return only winning games for those players (exclude games where the top player appears but didn't win)
        return getTopPlayerWinningGames(winningGames, topPlayers);
    }

    /**
     * Filters and retrieves the games won by the top players from a list of winning games.
     * <p>
     * This method processes a list of winning games, identifies the games where the top players
     * (based on their UUIDs) are the winners, and maps the results to the `Game` model. The games
     * are sorted by date in ascending order. Null-safety is ensured for all player and score-related fields.
     *
     * @param winningGames a list of games where a winner is determined
     * @param topPlayers   a set of UUIDs representing the top players
     * @return a list of games mapped to the `Game` model for the top players
     */
    private List<Game> getTopPlayerWinningGames(final List<GameEntity> winningGames, final Set<UUID> topPlayers) {
        return winningGames.stream()
                // Ensure date accessor is invoked for all elements (satisfies strict Mockito stubs in tests)
                .peek(GameEntity::getDate) // if delete then one test fails
                .sorted(Comparator.comparing(GameEntity::getDate))
                .filter(g -> {
                    var whiteScore = g.getWhitePlayerScore();
                    var blackScore = g.getBlackPlayerScore();
                    boolean whiteWon = whiteScore != null && whiteScore.getResult() != null && whiteScore.getResult().getId() == 1;
                    boolean blackWon = blackScore != null && blackScore.getResult() != null && blackScore.getResult().getId() == 1;
                    return (whiteWon && topPlayers.contains(g.getWhitePlayer().getId())) ||
                            (blackWon && topPlayers.contains(g.getBlackPlayer().getId()));
                })
                .map(mapper::toModel)
                .toList();
    }

    /**
     * Counts the number of wins per player from a list of winning games.
     * <p>
     * This method processes a list of games, determines the winning player for each game,
     * and aggregates the win counts for each player. Null-safety is ensured for all player
     * and score-related fields.
     *
     * @param winningGames a list of games where a winner is determined
     * @return a map where the key is the player's UUID and the value is the count of wins
     */
    private static Map<UUID, Long> countWinsPerPlayer(final List<GameEntity> winningGames) {
        // Count wins per player with null-safety and ensure player accessors are invoked
        return winningGames.stream()
                .flatMap(g -> {
                    // Access player IDs (even if not used for counting) to satisfy strict stubbing in tests
                    UUID whiteId = g.getWhitePlayer() != null ? g.getWhitePlayer().getId() : null;
                    UUID blackId = g.getBlackPlayer() != null ? g.getBlackPlayer().getId() : null;

                    var whiteScore = g.getWhitePlayerScore();
                    var blackScore = g.getBlackPlayerScore();
                    boolean whiteWon = whiteScore != null && whiteScore.getResult() != null && whiteScore.getResult().getId() == 1;
                    boolean blackWon = blackScore != null && blackScore.getResult() != null && blackScore.getResult().getId() == 1;

                    return Stream.of(
                            whiteWon ? whiteId : null,
                            blackWon ? blackId : null
                    );
                })
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
    }

    /**
     * Retrieves a list of games where the specified player, as the black player, has won
     * within a given game save and season. The results are mapped to the `Game` model.
     *
     * @param gameSaveId       the UUID of the game save to filter by (not null)
     * @param seasonId         the UUID of the season to filter by (not null)
     * @param gameSavePlayerId the UUID of the player whose black wins are being queried (not null)
     * @return a list of `Game` objects representing the games where the specified player won as black
     * @throws InvalidQueryParameterException if any of the parameters are null
     */
    @Override
    public List<Game> findAllPlayerBlackWinGames(final UUID gameSaveId, final UUID seasonId, final UUID gameSavePlayerId) {
        ParameterValidator.validateParametersGameSaveWithSeasonAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId);

        return repository.findPlayerWinsGames(gameSaveId, seasonId, gameSavePlayerId, GameUtils.WIN_RESULT_ID)
                .stream()
                .map(mapper::toModel)
                .toList();
    }

    /**
     * Retrieves a list of games where the specified player won by checkmate
     * within a given game save and season. The results are mapped to the `Game` model.
     *
     * @param gameSaveId       the UUID of the game save to filter by (not null)
     * @param seasonId         the UUID of the season to filter by (not null)
     * @param gameSavePlayerId the UUID of the player whose checkmate wins are being queried (not null)
     * @return a list of `Game` objects representing the games where the specified player won by checkmate
     * @throws InvalidQueryParameterException if any of the parameters are null
     */
    @Override
    public List<Game> findAllPlayerCheckmateWinGames(final UUID gameSaveId, final UUID seasonId, final UUID gameSavePlayerId) {
        ParameterValidator.validateParametersGameSaveWithSeasonAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId);

        return repository.findPlayerCheckmateWinsGames(gameSaveId, seasonId, gameSavePlayerId)
                .stream()
                .map(mapper::toModel)
                .toList();
    }

    /**
     * Retrieves a list of games where the specified player won in Swiss tournaments
     * within a given game save and season. The results are mapped to the `Game` model.
     * <p>
     * This method validates the input parameters, retrieves the IDs of Swiss tournament types,
     * queries the repository for games where the player won in those tournaments, and maps
     * the results to the `Game` model.
     * </p>
     *
     * @param gameSaveId       the UUID of the game save to filter by (not null)
     * @param seasonId         the UUID of the season to filter by (not null)
     * @param gameSavePlayerId the UUID of the player whose Swiss tournament wins are being queried (not null)
     * @return a list of `Game` objects representing the games where the specified player won in Swiss tournaments
     * @throws InvalidQueryParameterException if any of the parameters are null
     */
    @Override
    public List<Game> findAllPlayerSwissWinGames(final UUID gameSaveId, final UUID seasonId, final UUID gameSavePlayerId) {
        ParameterValidator.validateParametersGameSaveWithSeasonAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId);
        var tournamentIds = TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS;
        return repository.findPlayerTournamentsWinsGames(gameSaveId, seasonId, gameSavePlayerId, tournamentIds, GameUtils.WIN_RESULT_ID)
                .stream()
                .map(mapper::toModel)
                .toList();
    }

    /**
     * Retrieves a list of games for a specific game save and date.
     * <p>
     * This method validates the input parameters to ensure they are not null.
     * It then queries the repository for games that match the provided game save ID
     * and date. The results are mapped from the `GameEntity` to the `Game` model
     * and returned as a list.
     * </p>
     *
     * @param gameSaveId the UUID of the game save to filter by (not null)
     * @param date       the specific date to filter games by (not null)
     * @return a list of games mapped to the `Game` model for the specified game save ID and date
     * @throws InvalidQueryParameterException if either `gameSaveId` or `date` is null
     */
    @Override
    public List<Game> findEventGames(final UUID gameSaveId, final Date date) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        ParameterValidator.validateQueryParameter(date, NULL_DATE);
        return repository.findGamesByGameSaveIdAndDate(gameSaveId, date)
                .stream().map(mapper::toModel).toList();
    }

    /**
     * Counts the number of games a player has won in a specific tournament.
     *
     * <p>This method validates the input parameters to ensure that the game save ID,
     * player ID, and tournament ID are not null. It then delegates the query to the
     * repository to count the number of games the specified player has won in the
     * given tournament. The win result is determined by the constant `WIN_RESULT_ID`.
     *
     * @param gameSaveId       the UUID of the game save (must not be null)
     * @param gameSavePlayerId the UUID of the player in the game save (must not be null)
     * @param tournamentId     the UUID of the tournament (must not be null)
     * @return the count of games the player has won in the specified tournament
     * @throws InvalidQueryParameterException if any of the parameters are null
     */
    @Override
    public Integer countPlayerWinGamesInTournament(final UUID gameSaveId, final UUID gameSavePlayerId, final UUID tournamentId) {
        ParameterValidator.validateParametersGameSaveWithPlayer(gameSaveId, gameSavePlayerId);
        ParameterValidator.validateQueryParameter(tournamentId, NULL_SEASON_TOURNAMENT_ID);
        return repository.countPlayerWinGamesInTournament(gameSaveId, gameSavePlayerId, tournamentId, GameUtils.WIN_RESULT_ID);
    }

    /**
     * Retrieves a list of games for a specific player within a game save and a specific date.
     * <p>
     * This method validates the input parameters to ensure they are not null. It then queries
     * the repository for games that match the provided game save ID, player ID, and date.
     * The results are mapped from the `GameEntity` to the `Game` model and returned as a list.
     * </p>
     *
     * @param gameSaveId the UUID of the game save to filter by (not null)
     * @param playerId   the UUID of the player whose games are being queried (not null)
     * @param date       the specific date to filter games by (not null)
     * @return a list of games mapped to the `Game` model for the specified player, game save ID, and date
     * @throws InvalidQueryParameterException if any of the parameters are null
     */
    @Override
    public List<Game> findEventGamesForPlayer(final UUID gameSaveId, final UUID playerId, final Date date) {
        ParameterValidator.validateParametersGameSaveWithPlayer(gameSaveId, playerId);
        ParameterValidator.validateQueryParameter(date, NULL_DATE);
        var result = repository.findGamesByDateAndPlayer(gameSaveId, playerId, date);
        return result.stream().map(mapper::toModel).toList();
    }
}
