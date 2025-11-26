package pl.derleta.chess.util.ranking;

import pl.derleta.chess.domain.RankingData;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.GameScore;
import pl.derleta.chess.domain.model.game.save.*;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.util.functional.BasePointsCalculator;
import pl.derleta.chess.util.functional.PointsCalculator;
import pl.derleta.chess.util.functional.RankingFactory;

import java.sql.Timestamp;
import java.util.*;

/**
 * Utility class providing methods for managing and calculating player rankings in a chess game system.
 *
 * <p>This class contains static methods for handling both global and seasonal player rankings,
 * including calculating points, updating positions, managing ranking history, and processing
 * tournament phase data. It supports various ranking calculations based on game results,
 * opponent strength, and tournament multipliers.</p>
 *
 * <p>The class defines constants for ranking boundaries, point calculations, and color-based
 * multipliers. It provides generic methods that work with different ranking types through
 * functional interfaces, allowing flexible point calculation strategies.</p>
 *
 * <p>Key functionalities include:</p>
 * <ul>
 * <li>Updating global and season rankings based on game results</li>
 * <li>Calculating points with consideration for opponent ranking, game outcome, and color played</li>
 * <li>Managing win streaks, win ratios, and ranking positions</li>
 * <li>Maintaining ranking history for players</li>
 * <li>Applying tournament phase multipliers to point calculations</li>
 * </ul>
 *
 * <p>This is a final utility class and cannot be instantiated.</p>
 *
 * @see GameSaveRankingGlobal
 * @see GameSaveRankingSeason
 * @see GameScore
 * @see TempTournamentPhase
 */
public final class RankingUtils {

    public static final int MIN_POINTS_POSSIBLE = 0; // store a minimum of possible points in global ranking
    public static final int MAX_POINTS_POSSIBLE = 9999; // store a maximum of possible points in global ranking
    public static final double BLACK_COLOR_MULTIPLIER_BONUS = 0.2; // bonus added for multiplier for playing black color

    public static final int MIN_POINTS_FOR_WIN_SEASON_GAME = 5;
    public static final int MAX_POINTS_FOR_WIN_SEASON_GAME = 100;
    public static final int BASE_POINTS_FOR_WIN_SEASON_GAME = 50;
    public static final int BASE_POINTS_FOR_DRAW_SEASON_GAME = 1;
    public static final int MIN_POINTS_FOR_DRAW_SEASON_GAME = 0;

    /**
     * Updates the global ranking of players based on their game results and temporary tournament phase data.
     *
     * <p>This method processes the current global ranking, calculates updated ranking statistics for each player
     * based on the games they have played, and sorts the rankings by points, wins, draws, and losses. It also
     * updates the positions of players in the ranking.</p>
     *
     * @param globalRanking A list of `GameSaveRankingGlobal` objects representing the current global ranking of players.
     * @param games         A list of `Game` objects representing the games played in the tournament.
     * @param tempPhaseData A list of `TempTournamentPhase` objects containing phase data for the tournament.
     * @return A list of `GameSaveRankingGlobal` objects with updated ranking statistics and positions.
     */
    public static List<GameSaveRankingGlobal> updateGlobalRanking(List<GameSaveRankingGlobal> globalRanking, List<Game> games, List<TempTournamentPhase> tempPhaseData) {
        // First, calculate updated rankings for each player
        Map<UUID, GameSaveRankingGlobal> updatedRankingsByPlayerId = new HashMap<>();

        for (var item : globalRanking) {
            var playerId = item.gameSavePlayerId();
            var playerGames = games.stream()
                    .filter(g -> g.hasPlayer(playerId))
                    .sorted(Comparator.comparing(Game::date))
                    .toList();

            // Store the calculated ranking by player ID
            updatedRankingsByPlayerId.put(playerId, calculateGlobalRanking(item, playerGames, tempPhaseData));
        }

        // Now sort the updated rankings by points
        List<GameSaveRankingGlobal> sortedRankings = updatedRankingsByPlayerId.values().stream()
                .sorted(Comparator.comparing(GameSaveRankingGlobal::points).reversed()
                        .thenComparing(Comparator.comparing(GameSaveRankingGlobal::wins).reversed())
                        .thenComparing(Comparator.comparing(GameSaveRankingGlobal::draws).reversed())
                        .thenComparing(GameSaveRankingGlobal::loses))
                .toList();

        // Finally, update positions based on the sorted order
        return getUpdatedGlobalPositions(sortedRankings);
    }

    /**
     * Retrieves the ranking history of a player from the global ranking list.
     *
     * @param rankingGlobal A list of global ranking entities representing the current global rankings.
     * @param gameSave      The game save object containing the player's ID and the current game date.
     * @return A `GameSaveRankingHistory` object containing the player's ranking history, or `null` if the player is not found in the global ranking.
     */
    public static GameSaveRankingHistory getPlayerHistoryFromGlobal(final List<GameSaveRankingGlobal> rankingGlobal, final GameSave gameSave) {
        var playerId = gameSave.gameSavePlayerId();
        var date = gameSave.currentGameDate();
        var playerRanking = rankingGlobal.stream()
                .filter(item -> item.gameSavePlayerId().equals(playerId)).findFirst();
        if (playerRanking.isEmpty()) return null;
        Timestamp now = new Timestamp(System.currentTimeMillis());
        var rankingItem = playerRanking.get();

        return new GameSaveRankingHistory(
                UUID.randomUUID(),
                rankingItem.gameSaveId(),
                rankingItem.gameSavePlayerLongId(),
                date,
                rankingItem.position(),
                rankingItem.points(),
                rankingItem.winRatio(),
                rankingItem.wins(),
                rankingItem.draws(),
                rankingItem.loses(),
                now,
                now
        );
    }

    /**
     * Updates the season ranking of players based on their game results and temporary tournament phase data.
     *
     * <p>This method processes the current season ranking, calculates updated ranking statistics for each player
     * based on the games they have played, and sorts the rankings by points, wins, draws, and losses. It also
     * updates the positions of players in the ranking.</p>
     *
     * @param rankingSeasons A list of `GameSaveRankingSeason` objects representing the current season ranking of players.
     * @param games          A list of `Game` objects representing the games played in the tournament.
     * @param tempPhaseData  A list of `TempTournamentPhase` objects containing phase data for the tournament.
     * @return A list of `GameSaveRankingSeason` objects with updated ranking statistics and positions.
     */
    public static List<GameSaveRankingSeason> updateSeasonRanking(List<GameSaveRankingSeason> rankingSeasons, List<Game> games, List<TempTournamentPhase> tempPhaseData) {
        // First, calculate updated rankings for each player
        Map<UUID, GameSaveRankingSeason> updatedRankingsByPlayerId = new HashMap<>();

        // Iterate through each player in the global ranking
        for (var item : rankingSeasons) {
            // Get the player's ID
            var playerId = item.gameSavePlayerId();

            // Filter and sort the games played by the player (oldest games first)
            var playerGames = games.stream()
                    .filter(g -> g.hasPlayer(playerId))
                    .sorted(Comparator.comparing(Game::date)) // oldest first
                    .toList();

            // Calculate the updated ranking for the player and add it to the result list
            updatedRankingsByPlayerId.put(playerId,
                    calculateSeasonRanking(item, playerGames, tempPhaseData)
            );
        }

        // Sort the rankings by points, wins, draws, and losses
        var sortedRankings = updatedRankingsByPlayerId.values().stream()
                .sorted(
                        Comparator.comparing(GameSaveRankingSeason::points).reversed()
                                .thenComparing(GameSaveRankingSeason::wins)
                                .thenComparing(GameSaveRankingSeason::draws)
                                .thenComparing(GameSaveRankingSeason::loses))
                .toList();

        // Update the positions of players in the ranking and return the final list
        return getUpdatedSeasonPositions(sortedRankings);
    }

    /**
     * Updates the positions of players in a ranking list based on their type and current order.
     *
     * <p>This method processes a list of `RankingData` objects, determines the type of the first element
     * (either `GameSaveRankingGlobal` or `GameSaveRankingSeason`), and updates the positions of all elements
     * of the same type in the list. The list is expected to be sorted in descending order of points before
     * calling this method.</p>
     *
     * @param rankingData A list of `RankingData` objects representing the current rankings.
     *                    The list may contain mixed types, but only elements of the same type as the first
     *                    element will be processed.
     * @return A new list of `RankingData` objects with updated positions and position differences.
     * If the input list is empty or contains unsupported types, an empty list is returned.
     */
    public static List<? extends RankingData> getUpdatedPositions(List<? extends RankingData> rankingData) {
        if (rankingData.isEmpty()) return List.of();
        var sorted = rankingData.stream()
                .sorted(Comparator.comparing(RankingData::points).reversed())
                .toList();

        var first = sorted.getFirst();
        if (first instanceof GameSaveRankingGlobal) {
            List<GameSaveRankingGlobal> instances = sorted.stream()
                    .filter(GameSaveRankingGlobal.class::isInstance)
                    .map(r -> (GameSaveRankingGlobal) r)
                    .toList();
            return getUpdatedGlobalPositions(instances);
        } else if (first instanceof GameSaveRankingSeason) {
            List<GameSaveRankingSeason> instances = sorted.stream()
                    .filter(GameSaveRankingSeason.class::isInstance)
                    .map(r -> (GameSaveRankingSeason) r)
                    .toList();
            return getUpdatedSeasonPositions(instances);
        }
        return List.of();
    }

    /**
     * Updates the positions of players in the global ranking list based on their current order.
     *
     * <p>This method takes a list of `GameSaveRankingGlobal` objects, calculates the new positions
     * for each player based on their index in the list, and computes the difference between the
     * old and new positions. It then creates a new list of `GameSaveRankingGlobal` objects with
     * the updated positions and differences while preserving other ranking details.</p>
     *
     * @param rankingData A list of `GameSaveRankingGlobal` objects representing the current global ranking.
     *                    The list is expected to be sorted in descending order of points before calling this method.
     * @return A new list of `GameSaveRankingGlobal` objects with updated positions and position differences.
     */
    public static List<GameSaveRankingGlobal> getUpdatedGlobalPositions(List<GameSaveRankingGlobal> rankingData) {
        // Create a new list to store the updated rankings
        List<GameSaveRankingGlobal> result = new java.util.ArrayList<>();
        for (int i = 0; i < rankingData.size(); i++) {
            GameSaveRankingGlobal item = rankingData.get(i);
            int newPosition = i + 1; // The new position is the index in the sorted list + 1
            int difference = item.position() - newPosition; // Calculate the difference from the old position
            result.add(new GameSaveRankingGlobal(
                    item.id(),
                    item.gameSaveId(),
                    item.gameSavePlayer(),
                    newPosition,
                    difference,
                    item.points(),
                    item.actualWinInRow(),
                    item.bestWinInRow(),
                    item.winRatio(),
                    item.wins(),
                    item.draws(),
                    item.loses(),
                    item.createdAt(),
                    item.updatedAt()
            ));
        }
        return result;
    }

    /**
     * Updates the positions of players in the season ranking list based on their current order.
     *
     * <p>This method takes a list of `GameSaveRankingSeason` objects, calculates the new positions
     * for each player based on their index in the list, and computes the difference between the
     * old and new positions. It then creates a new list of `GameSaveRankingSeason` objects with
     * the updated positions and differences while preserving other ranking details.</p>
     *
     * @param rankingData A list of `GameSaveRankingSeason` objects representing the current season ranking.
     *                    The list is expected to be sorted in descending order of points before calling this method.
     * @return A new list of `GameSaveRankingSeason` objects with updated positions and position differences.
     */
    public static List<GameSaveRankingSeason> getUpdatedSeasonPositions(List<GameSaveRankingSeason> rankingData) {
        // Create a new list to store the updated rankings
        List<GameSaveRankingSeason> result = new java.util.ArrayList<>();
        for (int i = 0; i < rankingData.size(); i++) {
            GameSaveRankingSeason item = rankingData.get(i);
            int newPosition = i + 1; // The new position is the index in the sorted list + 1
            int difference = item.position() - newPosition; // Calculate the difference from the old position
            result.add(new GameSaveRankingSeason(
                    item.id(),
                    item.gameSaveId(),
                    item.rankingId(),
                    item.gameSavePlayer(),
                    newPosition,
                    difference,
                    item.points(),
                    item.actualWinInRow(),
                    item.bestWinInRow(),
                    item.winRatio(),
                    item.wins(),
                    item.draws(),
                    item.loses(),
                    item.createdAt(),
                    item.updatedAt()
            ));
        }
        return result;
    }

    /**
     * Generic method to calculate player ranking statistics based on their game history.
     *
     * <p>This method processes the player's game history, updates their ranking statistics
     * (such as points, win streaks, and win ratio), and returns a new ranking object
     * with the updated details. It supports both global and season rankings.</p>
     *
     * @param <T>              The type of ranking data (GameSaveRankingGlobal or GameSaveRankingSeason).
     * @param currentRanking   The current ranking data for the player.
     * @param playerGames      A list of `Game` objects representing the games played by the player.
     * @param tempPhaseData    A list of `TempTournamentPhase` objects containing phase data for the tournament.
     * @param pointsCalculator A functional interface to calculate points based on game results.
     * @param rankingFactory   A functional interface to create a new ranking object with updated statistics.
     * @return A new ranking object of type `T` with updated statistics for the player.
     * @throws IllegalArgumentException If the ranking type is unsupported.
     */
    private static <T> T calculateRanking(T currentRanking, List<Game> playerGames, List<TempTournamentPhase> tempPhaseData,
                                          PointsCalculator pointsCalculator, RankingFactory<T> rankingFactory) {
        if (playerGames.isEmpty()) return currentRanking;

        UUID playerId;
        int points, actualWinInRow, bestWinInRow, wins, draws, loses;

        if (currentRanking instanceof GameSaveRankingGlobal global) {
            playerId = global.gameSavePlayer().id();
            points = global.points();
            actualWinInRow = global.actualWinInRow();
            bestWinInRow = global.bestWinInRow();
            wins = global.wins();
            draws = global.draws();
            loses = global.loses();
        } else if (currentRanking instanceof GameSaveRankingSeason season) {
            playerId = season.gameSavePlayer().id();
            points = season.points();
            actualWinInRow = season.actualWinInRow();
            bestWinInRow = season.bestWinInRow();
            wins = season.wins();
            draws = season.draws();
            loses = season.loses();
        } else {
            String message = String.format("Unsupported ranking type: %s", currentRanking.getClass().getName());
            throw new IllegalArgumentException(message);
        }

        // Iterate through each game played by the player
        for (var item : playerGames) {
            // Determine if the player played as white or black
            var isWhite = item.whitePlayerId().equals(playerId);
            var whitePlayer = item.whitePlayer();
            var blackPlayer = item.blackPlayer();
            var playerScore = isWhite ? item.whitePlayerScore() : item.blackPlayerScore();
            var player = isWhite ? whitePlayer : blackPlayer;
            var opponent = isWhite ? blackPlayer : whitePlayer;

            // Update win, draw, and loss statistics based on the game result
            if (playerScore.isWinScore()) {
                wins++;
                actualWinInRow++;
                bestWinInRow = Math.max(actualWinInRow, bestWinInRow);
            } else {
                if (playerScore.isDrawScore()) draws++;
                else if (playerScore.isLoseScore()) loses++;
                actualWinInRow = 0;
            }

            // Retrieve the temporary tournament phase for the game
            var tempPhase = getTempPhase(tempPhaseData, item);

            // Calculate and add the points for the game using the provided calculator
            points += pointsCalculator.calculatePoints(playerScore, player, opponent, isWhite, tempPhase);
        }

        // Clamp the points to be within the allowed range
        points = Math.max(MIN_POINTS_POSSIBLE, Math.min(MAX_POINTS_POSSIBLE, points));
        var winRatio = (float) wins / (wins + draws + loses);
        var now = new java.sql.Timestamp(System.currentTimeMillis());

        // Return a new ranking object with updated statistics
        return rankingFactory.createRanking(currentRanking, points, actualWinInRow, bestWinInRow, winRatio, wins, draws, loses, now);
    }

    /**
     * Calculates the global ranking for a player based on their current ranking,
     * the games they have played, and the temporary tournament phase data.
     *
     * @param currentRanking The current global ranking of the player as a `GameSaveRankingGlobal` object.
     * @param playerGames    A list of `Game` objects representing the games played by the player.
     * @param tempPhaseData  A list of `TempTournamentPhase` objects containing phase data for the tournament.
     * @return A new `GameSaveRankingGlobal` object with updated ranking details for the player.
     */
    public static GameSaveRankingGlobal calculateGlobalRanking(
            GameSaveRankingGlobal currentRanking,
            List<Game> playerGames,
            List<TempTournamentPhase> tempPhaseData) {

        return calculateRanking(
                currentRanking,
                playerGames,
                tempPhaseData,
                RankingUtils::calculateGlobalGamePoints,
                (ranking, points, actualWinInRow, bestWinInRow, winRatio, wins, draws, loses, now) ->
                        new GameSaveRankingGlobal(
                                ranking.id(),
                                ranking.gameSaveId(),
                                ranking.gameSavePlayer(),
                                ranking.position(),
                                ranking.difference(),
                                points,
                                actualWinInRow,
                                bestWinInRow,
                                winRatio,
                                wins,
                                draws,
                                loses,
                                ranking.createdAt(),
                                now
                        )
        );
    }

    /**
     * Calculates the season ranking for a player based on their current ranking,
     * the games they have played, and the temporary tournament phase data.
     *
     * <p>This method processes the player's game history, updates their ranking statistics
     * (such as points, win streaks, and win ratio), and returns a new `GameSaveRankingSeason`
     * object with the updated details.</p>
     *
     * @param currentRanking The current season ranking of the player as a `GameSaveRankingSeason` object.
     * @param playerGames    A list of `Game` objects representing the games played by the player.
     * @param tempPhaseData  A list of `TempTournamentPhase` objects containing phase data for the tournament.
     * @return A new `GameSaveRankingSeason` object with updated ranking details for the player.
     */
    public static GameSaveRankingSeason calculateSeasonRanking(
            GameSaveRankingSeason currentRanking,
            List<Game> playerGames,
            List<TempTournamentPhase> tempPhaseData) {

        return calculateRanking(
                currentRanking,
                playerGames,
                tempPhaseData,
                RankingUtils::calculateSeasonGamePoints,
                (ranking, points, actualWinInRow, bestWinInRow, winRatio, wins, draws, loses, now) ->
                        new GameSaveRankingSeason(
                                ranking.id(),
                                ranking.gameSaveId(),
                                ranking.rankingId(),
                                ranking.gameSavePlayer(),
                                ranking.position(),
                                ranking.difference(),
                                points,
                                actualWinInRow,
                                bestWinInRow,
                                winRatio,
                                wins,
                                draws,
                                loses,
                                ranking.createdAt(),
                                now
                        )
        );
    }

    /**
     * Retrieves a temporary tournament phase based on the provided game and phase data.
     *
     * @param tempPhaseData A list of `TempTournamentPhase` objects representing the available tournament phases.
     * @param game          The `Game` object containing the phase and tournament identifiers to match.
     * @return The matching `TempTournamentPhase` object if found, or `null` if no match is found or if the game or its tournament is null.
     */
    public static TempTournamentPhase getTempPhase(List<TempTournamentPhase> tempPhaseData, Game game) {
        if (game == null || game.tournament() == null) {
            return null;
        }
        var phaseId = game.phaseId();
        var tournamentId = game.tournamentId();

        return tempPhaseData.stream()
                .filter(item -> item.matches(phaseId, tournamentId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Calculates the game points for a player based on the game result, player/opponent rankings,
     * color played, and the tournament phase multiplier.
     *
     * @param playerScore        The `GameScore` object representing the player's score and result.
     * @param player             The `GameSavePlayer` object representing the player.
     * @param opponent           The `GameSavePlayer` object representing the opponent.
     * @param isWhite            A boolean indicating whether the player played as white (true) or black (false).
     * @param tempPhase          The `TempTournamentPhase` object containing the points multiplier for the tournament phase.
     * @param basePointsProvider A functional interface to calculate base points based on the player's score and rankings.
     * @return The calculated game points, clamped between `MIN_POINTS_POSSIBLE` and `MAX_POINTS_POSSIBLE`.
     */
    public static Integer calculateGamePoints(GameScore playerScore, GameSavePlayer player, GameSavePlayer opponent,
                                              boolean isWhite, TempTournamentPhase tempPhase, BasePointsCalculator basePointsProvider) {
        double multiplier = tempPhase.pointsMultiplier();

        int playerRankingPos = player.rankingGlobalPosition();
        int opponentRankingPos = opponent.rankingGlobalPosition();

        // Calculate base points using the provided base points provider
        int basePoints = basePointsProvider.calculateBasePoints(playerScore, opponentRankingPos, playerRankingPos);

        // Adjust multiplier for black color bonus or penalty
        if (!isWhite && basePoints > 0) multiplier += BLACK_COLOR_MULTIPLIER_BONUS;
        else if (!isWhite && basePoints < 0) multiplier -= BLACK_COLOR_MULTIPLIER_BONUS;

        // Calculate final points and clamp them to the allowed range
        int points = (int) (basePoints * multiplier);
        points = Math.max(MIN_POINTS_POSSIBLE, Math.min(MAX_POINTS_POSSIBLE, points)); // clamp to 0-9999

        return points;
    }

    /**
     * Calculates the global game points for a player based on the game result, player/opponent rankings,
     * color played, and the tournament phase multiplier.
     *
     * @param playerScore The `GameScore` object representing the player's score and result.
     * @param player      The `GameSavePlayer` object representing the player.
     * @param opponent    The `GameSavePlayer` object representing the opponent.
     * @param isWhite     A boolean indicating whether the player played as white (true) or black (false).
     * @param tempPhase   The `TempTournamentPhase` object containing the points multiplier for the tournament phase.
     * @return The calculated global game points, clamped between `MIN_POINTS_POSSIBLE` and `MAX_POINTS_POSSIBLE`.
     */
    private static Integer calculateGlobalGamePoints(GameScore playerScore, GameSavePlayer player, GameSavePlayer opponent, boolean isWhite, TempTournamentPhase tempPhase) {
        return calculateGamePoints(playerScore, player, opponent, isWhite, tempPhase, RankingUtils::getBasePointsForGlobalRanking);
    }

    /**
     * Calculates the season game points for a player based on the game result, player/opponent rankings,
     * color played, and the tournament phase multiplier.
     *
     * @param playerScore The `GameScore` object representing the player's score and result.
     * @param player      The `GameSavePlayer` object representing the player.
     * @param opponent    The `GameSavePlayer` object representing the opponent.
     * @param isWhite     A boolean indicating whether the player played as white (true) or black (false).
     * @param tempPhase   The `TempTournamentPhase` object containing the points multiplier for the tournament phase.
     * @return The calculated season game points, clamped between `MIN_POINTS_POSSIBLE` and `MAX_POINTS_POSSIBLE`.
     */
    private static Integer calculateSeasonGamePoints(GameScore playerScore, GameSavePlayer player, GameSavePlayer opponent, boolean isWhite, TempTournamentPhase tempPhase) {
        return calculateGamePoints(playerScore, player, opponent, isWhite, tempPhase, RankingUtils::getBasePointsForSeasonRanking);
    }

    /**
     * Calculates the base points for global ranking based on the player's game result and ranking positions.
     *
     * @param playerScore        The `GameScore` object representing the player's score and result.
     * @param opponentRankingPos The ranking position of the opponent (lower value indicates a better rank).
     * @param playerRankingPos   The ranking position of the player (lower value indicates a better rank).
     * @return The base points for the global ranking:
     * - For a win: Points are based on the ranking difference, with a maximum of +100 and a minimum of 1.
     * - For a draw: Points are half of the win points, with a maximum of +50 and a minimum of 1.
     * - For a loss: Points are based on the ranking difference, with a maximum penalty of -100 and a minimum penalty of -1.
     * - For other results: Returns 0.
     */
    public static int getBasePointsForGlobalRanking(GameScore playerScore, int opponentRankingPos, int playerRankingPos) {
        int diff = opponentRankingPos - playerRankingPos; // positive if the opponent is better ranked

        if (playerScore.isWinScore()) {
            // If you beat a much better player, get up to +100 points. If you beat a much worse player, get minimum (e.g., 1 point).
            return diff < 0 ? Math.max(1, Math.min(100, -diff)) : 5; // e.g., 1st beats 20th: 5 points, 100th beats 1st: 99 points
        } else if (playerScore.isDrawScore()) {
            // Draw: half the win points, but at least 1
            return diff < 0 ? Math.max(1, Math.min(50, -diff / 2)) : 2;
        } else if (playerScore.isLoseScore()) {
            // If you lose to a much worse player, lose up to -100 points. If you lose to a much better player, lose minimum (e.g., -1 point).
            return diff > 0 ? Math.max(-100, -diff) : -1; // e.g., 1st loses to 101st: -100 points, 101st loses to 1st: -1 point
        } else {
            // For any other result, return 0
            return 0;
        }
    }

    /**
     * Calculates the base points for season ranking based on the player's game result and ranking positions.
     *
     * <p>This method determines how many points a player should receive for a game result in the context
     * of a seasonal ranking. The points awarded are based on the game outcome (win, draw, or loss) and
     * the relative ranking positions of the player and opponent.</p>
     *
     * @param playerScore        The GameScore object representing the player's score and result
     * @param opponentRankingPos The ranking position of the opponent (lower value indicates a better rank)
     * @param playerRankingPos   The ranking position of the player (lower value indicates a better rank)
     * @return The base points for the seasonal ranking:
     * <ul>
     * <li>For a win: BASE_POINTS_FOR_WIN (50) plus the ranking difference, capped between
     *     MIN_POINTS_FOR_WIN (5) and MAX_POINTS_FOR_WIN (100)</li>
     * <li>For a draw: BASE_POINTS_FOR_DRAW (1) plus half the ranking difference, with a
     *     minimum of MIN_POINTS_FOR_DRAW (0)</li>
     * <li>For a loss or any other result: 0 points</li>
     * </ul>
     */
    public static int getBasePointsForSeasonRanking(GameScore playerScore, int opponentRankingPos, int playerRankingPos) {
        int diff = opponentRankingPos - playerRankingPos; // positive if the opponent is better ranked

        if (playerScore.isWinScore()) {
            var points = Math.min(MAX_POINTS_FOR_WIN_SEASON_GAME, BASE_POINTS_FOR_WIN_SEASON_GAME + diff);
            return Math.max(MIN_POINTS_FOR_WIN_SEASON_GAME, points);
        } else if (playerScore.isDrawScore()) {
            var points = BASE_POINTS_FOR_DRAW_SEASON_GAME + diff / 2;
            return Math.max(MIN_POINTS_FOR_DRAW_SEASON_GAME, points);
        } else if (playerScore.isLoseScore()) {
            return 0;
        } else {
            return 0;
        }
    }

}
