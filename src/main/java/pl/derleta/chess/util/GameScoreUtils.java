package pl.derleta.chess.util;

import pl.derleta.chess.domain.model.dbenum.game.GameResult;
import pl.derleta.chess.domain.model.dbenum.game.GameScoreType;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.GameScore;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Utility class for calculating and building game scores for chess games.
 * This class provides methods to process games, calculate scores, and handle game results.
 */
public final class GameScoreUtils {

    // Private constructor to prevent instantiation of this utility class.
    private GameScoreUtils() {
    }

    // Constants for score calculations
    private static final int POINTS_DIVIDER = 500;
    private static final int RANK_DIVIDER = 1000;

    private static final double POINTS_WEIGHT = 0.6;
    private static final double RANK_WEIGHT = 0.2;
    private static final double RANDOMNESS_WEIGHT = 0.2;

    private static final double DRAW_TOLERANCE = 0.05;

    // Constants for game result points
    private static final BigDecimal WIN_POINTS = new BigDecimal("1.0");
    private static final BigDecimal DRAW_POINTS = new BigDecimal("0.5");

    // Group IDs for different game outcomes
    private static final int WHITE_WIN_GROUP_ID = 1;
    private static final int BLACK_WIN_GROUP_ID = 2;
    private static final int DRAW_GROUP_ID = 3;

    // IDs for game results
    private static final int WIN_ID = 1;
    private static final int DRAW_ID = 2;
    private static final int LOSS_ID = 3;

    /**
     * Builds game scores for CPU vs. CPU games.
     *
     * @param games      List of games to process.
     * @param scoreTypes List of score types to use for scoring.
     * @param results    List of game results to map scores.
     * @return A list of calculated game scores.
     */
    public static List<GameScore> buildCpuVsCpuGameScores(List<Game> games, final List<GameScoreType> scoreTypes, final List<GameResult> results) {
        if (games == null || games.isEmpty()) {
            return List.of();
        }
        var gamesToScore = filterValidCpuVsCpuGames(games);
        if (gamesToScore.isEmpty()) {
            return List.of();
        }
        var scoreTypesMap = sortScoreTypes(scoreTypes);
        var resultsMap = results.stream().collect(Collectors.groupingBy(GameResult::id));
        return buildGameScores(gamesToScore, scoreTypesMap, resultsMap);
    }

    /**
     * Filters valid CPU vs. CPU games from the provided list.
     *
     * @param games List of games to filter.
     * @return A list of valid CPU vs. CPU games.
     */
    private static List<Game> filterValidCpuVsCpuGames(List<Game> games) {
        return games.stream()
                .filter(g -> g.whitePlayer() != null && g.blackPlayer() != null)
                .filter(g -> g.whitePlayer().id() != null && g.blackPlayer().id() != null)
                .filter(g -> !g.whitePlayer().isHuman() && !g.blackPlayer().isHuman())
                .filter(g -> !GameSavePlayer.BYE_PLAYER.equals(g.whitePlayer()) && !GameSavePlayer.BYE_PLAYER.equals(g.blackPlayer()))
                .toList();
    }

    /**
     * Sorts score types into groups based on game outcomes.
     *
     * @param scoreTypes List of score types to sort.
     * @return A map of group IDs to their corresponding score types.
     */
    private static Map<Integer, List<GameScoreType>> sortScoreTypes(List<GameScoreType> scoreTypes) {
        Map<Integer, List<GameScoreType>> result = new HashMap<>();

        List<GameScoreType> whiteWinTypes = new ArrayList<>();
        List<GameScoreType> blackWinTypes = new ArrayList<>();
        List<GameScoreType> drawTypes = new ArrayList<>();

        if (scoreTypes == null || scoreTypes.isEmpty()) {
            return result;
        }

        for (var scoreType : scoreTypes) {
            if (scoreType == null) {
                continue;
            }

            var pWhite = scoreType.pointsWhite();
            var pBlack = scoreType.pointsBlack();

            if (pWhite != null && pWhite.compareTo(WIN_POINTS) == 0) {
                whiteWinTypes.add(scoreType);
            }
            if (pBlack != null && pBlack.compareTo(WIN_POINTS) == 0) {
                blackWinTypes.add(scoreType);
            }
            if (pWhite != null && pBlack != null && pWhite.compareTo(DRAW_POINTS) == 0 && pBlack.compareTo(DRAW_POINTS) == 0) {
                drawTypes.add(scoreType);
            }
        }

        if (!whiteWinTypes.isEmpty()) result.put(WHITE_WIN_GROUP_ID, whiteWinTypes);
        if (!blackWinTypes.isEmpty()) result.put(BLACK_WIN_GROUP_ID, blackWinTypes);
        if (!drawTypes.isEmpty()) result.put(DRAW_GROUP_ID, drawTypes);

        return result;
    }

    /**
     * Builds game scores for the provided games using score types and results.
     *
     * @param games         List of games to process.
     * @param scoreTypesMap Map of group IDs to score types.
     * @param results       Map of result IDs to game results.
     * @return A list of calculated game scores.
     */
    public static List<GameScore> buildGameScores(final List<Game> games, final Map<Integer, List<GameScoreType>> scoreTypesMap, Map<Byte, List<GameResult>> results) {
        List<GameScore> scores = new ArrayList<>();

        for (var game : games) {
            var whitePlayer = game.whitePlayer();
            var blackPlayer = game.blackPlayer();

            var scoreDiff = calculateMatchPoints(whitePlayer) - calculateMatchPoints(blackPlayer);
            var isDraw = Math.abs(scoreDiff) < DRAW_TOLERANCE;

            var groupId = isDraw ? DRAW_GROUP_ID : (scoreDiff > 0 ? WHITE_WIN_GROUP_ID : BLACK_WIN_GROUP_ID);
            var resultId = isDraw ? DRAW_ID : (scoreDiff > 0 ? WIN_ID : LOSS_ID);
            var opponentResultId = isDraw ? DRAW_ID : (scoreDiff > 0 ? LOSS_ID : WIN_ID);

            var scoreType = getRandomScoreType(scoreTypesMap.get(groupId));
            scores.add(getScoreForWhite(game, results.get((byte) resultId).getFirst(), scoreType));
            scores.add(getScoreForBlack(game, results.get((byte) opponentResultId).getFirst(), scoreType));
        }

        return scores;
    }

    /**
     * Creates a score for the white player in a game.
     *
     * @param game        The game being scored.
     * @param gameResults The result of the game.
     * @param scoreType   The type of score to assign.
     * @return A GameScore object for the white player.
     */
    private static GameScore getScoreForWhite(Game game, GameResult gameResults, GameScoreType scoreType) {
        return getScore(
                game.id(),
                game.whitePlayerId(),
                true,
                scoreType,
                gameResults
        );
    }

    /**
     * Creates a score for the black player in a game.
     *
     * @param game        The game being scored.
     * @param gameResults The result of the game.
     * @param scoreType   The type of score to assign.
     * @return A GameScore object for the black player.
     */
    private static GameScore getScoreForBlack(Game game, GameResult gameResults, GameScoreType scoreType) {
        return getScore(
                game.id(),
                game.blackPlayerId(),
                false,
                scoreType,
                gameResults
        );
    }

    /**
     * Creates a GameScore object for a player.
     *
     * @param gameId   The ID of the game.
     * @param playerId The ID of the player.
     * @param isWhite  Whether the player is white.
     * @param type     The type of score.
     * @param result   The result of the game.
     * @return A GameScore object.
     */
    private static GameScore getScore(UUID gameId, UUID playerId, Boolean isWhite, GameScoreType type, GameResult result) {
        return new GameScore(
                gameId,
                playerId,
                isWhite,
                type,
                result,
                isWhite ? type.pointsWhite() : type.pointsBlack(),
                new java.sql.Timestamp(System.currentTimeMillis())
        );
    }

    /**
     * Selects a random score type from the provided list.
     *
     * @param gameScoreTypes List of score types to choose from.
     * @return A randomly selected GameScoreType, or null if the list is empty.
     */
    private static GameScoreType getRandomScoreType(final List<GameScoreType> gameScoreTypes) {
        if (gameScoreTypes == null || gameScoreTypes.isEmpty()) {
            return null;
        }
        Random random = new Random();
        int randomIndex = random.nextInt(gameScoreTypes.size());
        return gameScoreTypes.get(randomIndex);
    }

    /**
     * Calculates match points for a player based on their performance.
     *
     * @param player The player whose points are being calculated.
     * @return The calculated match points.
     */
    public static double calculateMatchPoints(final GameSavePlayer player) {
        var points = player.cpu().totalPoints() / POINTS_DIVIDER;
        var rank = player.rankingGlobalPosition() / RANK_DIVIDER;
        Random random = new Random();
        double randomFactor = 1 + (random.nextDouble() * 2 - 1) * RANDOMNESS_WEIGHT;
        return (points * POINTS_WEIGHT + rank * RANK_WEIGHT) * randomFactor;
    }
}
