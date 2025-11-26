package pl.derleta.chess.util;

import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.*;
import pl.derleta.chess.domain.model.reference.Award;
import pl.derleta.chess.step.base.domain.model.MonthAwardModel;

import java.sql.Timestamp;
import java.util.*;


/**
 * Utility class that centralizes award-related constants and logic for game saves.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Expose predefined award constants (e.g., MVP, Consequencer, Winner).</li>
 *   <li>Build candidate score maps from medals and games.</li>
 *   <li>Create or update {@link pl.derleta.chess.domain.model.game.save.GameSaveAward} instances for a season.</li>
 *   <li>Provide helper methods to locate current awards and player scores.</li>
 * </ul>
 *
 * <p>Design notes:
 * <ul>
 *   <li>All members are static and the class is not instantiable.</li>
 *   <li>Stateless by design; methods produce new objects and are safe for concurrent use.</li>
 *   <li>Null and empty inputs are handled explicitly by the helper methods.</li>
 * </ul>
 *
 * @see pl.derleta.chess.domain.model.reference.Award
 * @see pl.derleta.chess.domain.model.game.save.GameSaveAward
 * @see pl.derleta.chess.step.base.domain.model.MonthAwardModel
 * @since 1.0
 */
public final class AwardUtils {

    public static final int NO_SCORE_VALUE = 0;

    public static final Award MVP_AWARD = new Award(1, "MVP", "Best player in season ranking");
    public static final Award CONSEQUENCER_AWARD = new Award(2, "Consequencer", "Most wins in a row");
    public static final Award WINNER_AWARD = new Award(3, "Total Winner", "Most total wins");
    public static final Award TROPHIER_AWARD = new Award(4, "TROPHIER", "Most medals earned (medals count, then values as 3-gold, 2-silver, 1-bronze, then ranking)");
    public static final Award RATIOLATION_AWARD = new Award(5, "RATIOLATION", "Best wins/lose ratio");
    public static final Award BATTLER_AWARD = new Award(6, "BATTLER", "Most games played");
    public static final Award UNBEATABLE_AWARD = new Award(7, "UNBEATABLE", "Hardest to beat, least losses in season");
    public static final Award HARDBREAKER_AWARD = new Award(8, "HARDBREAKER", "Most wins played as black color");
    public static final Award CHECKMATTER_AWARD = new Award(9, "CHECKMATTER", "Most checkmates");
    public static final Award SWISTERLAND_AWARD = new Award(10, "SWISTERLAND", "Most wins in swiss tournaments");

    private AwardUtils() {
    }

    /**
     * Updates the list of game save awards based on the provided model.
     *
     * @param awards The current list of awards to be updated.
     * @param model  The model containing data for the current month, including season, rankings, medals, and game results.
     * @return A new list of updated awards based on the provided model.
     * <p>
     * The method performs the following:
     * - Checks if the season in the model is null. If so, returns the original awards list.
     * - Initializes a new list to store the updated awards.
     * - Retrieves the season and season ranking from the model.
     * - Updates various awards (e.g., MVP, Consequencer, Winner, etc.) by calling specific helper methods.
     * - Returns the updated list of awards.
     */
    public static List<GameSaveAward> updateAwards(List<GameSaveAward> awards, final MonthAwardModel model) {
        if (model.season() == null) return awards;

        List<GameSaveAward> result = new ArrayList<>();
        var season = model.season();
        var seasonRanking = model.seasonRankingList();

        // Update and add each award to the result list
        result.add(updateMVPAward(awards, seasonRanking, season)); // Most Valuable Player award
        result.add(updateConsequencerAward(awards, seasonRanking, season)); // Most wins in a row
        result.add(updateWinnerAward(awards, seasonRanking, season)); // Most total wins
        result.add(updateTrophierAward(awards, model.medalList(), season)); // Most medals earned
        result.add(updateRatiolationAward(awards, seasonRanking, season)); // Best win/lose ratio
        result.add(updateBattlerAward(awards, seasonRanking, season)); // Most games played
        result.add(updateUnbeatableAward(awards, seasonRanking, season)); // Least loss in the season
        result.add(updateAwardWithScores(awards, model.blackGameWinsList(), season, HARDBREAKER_AWARD)); // Most wins as black
        result.add(updateAwardWithScores(awards, model.checkmateGameWinsList(), season, CHECKMATTER_AWARD)); // Most checkmates
        result.add(updateAwardWithScores(awards, model.swissGameWinsList(), season, SWISTERLAND_AWARD)); // Most wins in Swiss tournaments

        return result;
    }

    /**
     * Updates the MVP (Most Valuable Player) award based on the season rankings.
     *
     * @param awards        The current list of awards to be updated.
     * @param seasonRanking The list of season rankings used to determine the MVP.
     * @param season        The current game save season.
     * @return The updated MVP award or null if no eligible player is found.
     */
    private static GameSaveAward updateMVPAward(List<GameSaveAward> awards, List<GameSaveRankingSeason> seasonRanking, GameSaveSeason season) {
        return updateAward(awards, seasonRanking, season, MVP_AWARD,
                ranking -> ranking.stream().filter(item -> item.position() == 1).findFirst());
    }

    /**
     * Updates the Consequencer award (most wins in a row) based on the season rankings.
     *
     * @param awards        The current list of awards to be updated.
     * @param seasonRanking The list of season rankings used to determine the Consequencer.
     * @param season        The current game save season.
     * @return The updated Consequencer award or null if no eligible player is found.
     */
    private static GameSaveAward updateConsequencerAward(List<GameSaveAward> awards, List<GameSaveRankingSeason> seasonRanking, GameSaveSeason season) {
        return updateAward(awards, seasonRanking, season, CONSEQUENCER_AWARD,
                ranking -> ranking.stream().max(java.util.Comparator.comparingInt(GameSaveRankingSeason::bestWinInRow)));
    }

    /**
     * Updates the Winner award (most total wins) based on the season rankings.
     *
     * @param awards        The current list of awards to be updated.
     * @param seasonRanking The list of season rankings used to determine the Winner.
     * @param season        The current game save season.
     * @return The updated Winner award or null if no eligible player is found.
     */
    private static GameSaveAward updateWinnerAward(List<GameSaveAward> awards, List<GameSaveRankingSeason> seasonRanking, GameSaveSeason season) {
        return updateAward(awards, seasonRanking, season, WINNER_AWARD,
                ranking -> ranking.stream().max(java.util.Comparator.comparingInt(GameSaveRankingSeason::wins)));
    }

    /**
     * Updates the Ratiolation award (best win/lose ratio) based on the season rankings.
     *
     * @param awards        The current list of awards to be updated.
     * @param seasonRanking The list of season rankings used to determine the Ratiolation.
     * @param season        The current game save season.
     * @return The updated Ratiolation award or null if no eligible player is found.
     */
    private static GameSaveAward updateRatiolationAward(List<GameSaveAward> awards, List<GameSaveRankingSeason> seasonRanking, GameSaveSeason season) {
        return updateAward(awards, seasonRanking, season, RATIOLATION_AWARD,
                ranking -> ranking.stream().max(java.util.Comparator.comparingDouble(GameSaveRankingSeason::winRatio)));
    }

    /**
     * Updates the Battler award (most games played) based on the season rankings.
     *
     * @param awards        The current list of awards to be updated.
     * @param seasonRanking The list of season rankings used to determine the Battler award.
     * @param season        The current game save season.
     * @return The updated Battler award or null if no eligible player is found.
     */
    private static GameSaveAward updateBattlerAward(List<GameSaveAward> awards, List<GameSaveRankingSeason> seasonRanking, GameSaveSeason season) {
        return updateAward(awards, seasonRanking, season, BATTLER_AWARD,
                ranking -> ranking.stream().max(java.util.Comparator.comparingInt(GameSaveRankingSeason::totalGames)));
    }

    /**
     * Updates the Unbeatable award (the least loss in the season) based on the season rankings.
     *
     * @param awards        The current list of awards to be updated.
     * @param seasonRanking The list of season rankings used to determine the Unbeatable award.
     * @param season        The current game save season.
     * @return The updated Unbeatable award or null if no eligible player is found.
     */
    private static GameSaveAward updateUnbeatableAward(List<GameSaveAward> awards, List<GameSaveRankingSeason> seasonRanking, GameSaveSeason season) {
        return updateAward(awards, seasonRanking, season, UNBEATABLE_AWARD,
                ranking -> ranking.stream().max(java.util.Comparator.comparingDouble(GameSaveRankingSeason::losesRatio)));
    }

    /**
     * Updates the Trophier award (most medals earned) based on the provided medals and season.
     *
     * @param awards         The current list of awards to be updated.
     * @param gameSaveMedals The list of medals earned by players during the season.
     * @param season         The current game save season.
     * @return The updated Trophier award or null if no eligible player is found.
     * <p>
     * The method performs the following:
     * - Builds a map of candidate scores based on the provided medals.
     * - Returns null if the candidate scores map is null or empty.
     * - Finds the current Trophier award from the list of awards.
     * - Determines the player with the best score from the candidate scores map.
     * - Finds the score of the current player for the season.
     * - Builds and returns the updated Trophier award.
     */
    private static GameSaveAward updateTrophierAward(List<GameSaveAward> awards, List<GameSaveMedal> gameSaveMedals, GameSaveSeason season) {
        var candidateScores = buildTrophierAwardCandidates(gameSaveMedals);
        // Handle null candidateScores
        if (candidateScores == null || candidateScores.isEmpty()) {
            return null;
        }
        var currentAward = findCurrentAward(awards, TROPHIER_AWARD);
        var bestScore = candidateScores.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);
        var playerScore = findPlayerScore(candidateScores, season);
        return buildAward(season, currentAward.orElse(null), bestScore, playerScore, TROPHIER_AWARD);
    }

    /**
     * Builds a map of players and their corresponding trophy points based on the provided list of medals.
     *
     * @param gameSaveMedals The list of medals earned by players during the season.
     *                       Each medal contains information about the player and their position.
     * @return A map where the key is the player and the value is their total trophy points,
     * or null if the input list is null or empty.
     * <p>
     * The method performs the following:
     * - Returns null if the input list is null or empty.
     * - Iterates through the list of medals and calculates points based on the medal position:
     * - Gold (position 1) earns 3 points.
     * - Silver (position 2) earns 2 points.
     * - Bronze (position 3) earns 1 point.
     * - Other positions earn 0 points and are ignored.
     * - Skips null medals or medals with null players.
     * - Aggregates the points for each player in a map.
     */
    public static Map<GameSavePlayer, Integer> buildTrophierAwardCandidates(List<GameSaveMedal> gameSaveMedals) {
        if (gameSaveMedals == null || gameSaveMedals.isEmpty()) return null;

        Map<GameSavePlayer, Integer> trophies = new HashMap<>();
        for (var medal : gameSaveMedals) {
            if (medal == null || medal.gameSavePlayer() == null) continue;

            int points = switch (medal.position()) {
                case 1 -> 3; // gold
                case 2 -> 2; // silver
                case 3 -> 1; // bronze
                default -> 0;      // ignore other positions
            };
            if (points > 0) {
                trophies.merge(medal.gameSavePlayer(), points, Integer::sum);
            }
        }

        return trophies;
    }

    /**
     * Updates an award based on the scores calculated from the provided games.
     *
     * @param awards    The current list of awards to be updated.
     * @param games     The list of games used to calculate scores for the award.
     * @param season    The current game save season.
     * @param awardType The type of award to be updated.
     * @return The updated award or null if no eligible player is found.
     * <p>
     * The method performs the following:
     * - Builds a map of scores for players based on the provided games.
     * - Finds the current award of the specified type from the list of awards.
     * - Determines the player with the highest score.
     * - Finds the score of the current player for the season.
     * - Builds and returns the updated award.
     */
    private static GameSaveAward updateAwardWithScores(List<GameSaveAward> awards, List<Game> games, GameSaveSeason season, Award awardType) {
        var scores = buildWinGameAwardCandidates(games);
        var currentAward = findCurrentAward(awards, awardType);
        var bestScore = scores.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);
        var playerScore = findPlayerScore(scores, season);
        return buildAward(season, currentAward.orElse(null), bestScore, playerScore, awardType);
    }

    /**
     * Builds a map of players and their corresponding win counts based on the provided list of games.
     *
     * @param games The list of games used to calculate win counts for players.
     * @return A map where the key is the player and the value is their total win count,
     * or an empty map if the input list is null or empty.
     * <p>
     * The method performs the following:
     * - Returns an empty map if the input list is null or empty.
     * - Iterates through the list of games and checks the result of each game:
     * - If the white player wins, increments their win count.
     * - If the black player wins, increments their win count.
     * - Skips null games.
     */
    private static Map<GameSavePlayer, Integer> buildWinGameAwardCandidates(List<Game> games) {
        if (games == null || games.isEmpty()) return Collections.emptyMap();

        Map<GameSavePlayer, Integer> result = new HashMap<>();
        for (var game : games) {
            if (game == null) continue;

            if (game.whitePlayerScore().result().IS_WIN()) {
                result.merge(game.whitePlayer(), 1, Integer::sum);
            } else if (game.blackPlayerScore().result().IS_WIN()) {
                result.merge(game.blackPlayer(), 1, Integer::sum);
            }
        }
        return result;
    }

    /**
     * Updates an award based on the provided season rankings and a custom score-finding function.
     *
     * @param awards          The current list of awards to be updated.
     * @param seasonRanking   The list of season rankings used to determine the award.
     * @param season          The current game save season.
     * @param awardType       The type of award to be updated.
     * @param bestScoreFinder A function that determines the best score from the season rankings.
     * @return The updated award or the current award if no eligible player is found.
     * <p>
     * The method performs the following:
     * - Uses the provided `bestScoreFinder` function to find the best score from the season rankings.
     * - Finds the player's score for the current season.
     * - Retrieves the current award of the specified type from the list of awards.
     * - Builds and returns the updated award if the best score and player score are found.
     * - Returns the current award if no updates are made.
     */
    private static GameSaveAward updateAward(List<GameSaveAward> awards, List<GameSaveRankingSeason> seasonRanking, GameSaveSeason season,
                                             Award awardType, java.util.function.Function<List<GameSaveRankingSeason>, Optional<GameSaveRankingSeason>> bestScoreFinder) {
        var bestScore = bestScoreFinder.apply(seasonRanking);
        var playerScore = findPlayerScore(seasonRanking, season);
        var currentAward = findCurrentAward(awards, awardType);

        return bestScore.flatMap(rankingSeason ->
                        playerScore.map(ps -> buildAward(season, currentAward.orElse(null), rankingSeason, ps, awardType)))
                .orElse(currentAward.orElse(null));
    }

    /**
     * Finds the player's score for the current season from the season rankings.
     *
     * @param seasonRanking The list of season rankings containing player scores.
     * @param season        The current game save season.
     * @return An `Optional` containing the player's score if found, or an empty `Optional` if not.
     * <p>
     * The method performs the following:
     * - Filters the season rankings to find the entry matching the player's ID in the current season.
     * - Returns the matching entry wrapped in an `Optional`, or an empty `Optional` if no match is found.
     */
    private static Optional<GameSaveRankingSeason> findPlayerScore(List<GameSaveRankingSeason> seasonRanking, GameSaveSeason season) {
        return seasonRanking.stream()
                .filter(item -> Objects.equals(item.gameSavePlayer().playerId(), season.gameSavePlayerLongId()))
                .findFirst();
    }

    /**
     * Finds the player's score for the current season from the provided score map.
     *
     * @param scoreMap A map where the key is the player and the value is their score.
     * @param season   The current game save season.
     * @return The player's score if found, or {@link #NO_SCORE_VALUE} if no matching player is found.
     * <p>
     * The method performs the following:
     * - Filters the score map to find the entry matching the player's ID in the current season.
     * - Returns the score of the matching entry, or {@link #NO_SCORE_VALUE} if no match is found.
     */
    private static Integer findPlayerScore(Map<GameSavePlayer, Integer> scoreMap, GameSaveSeason season) {
        var result = scoreMap.entrySet().stream()
                .filter(item -> Objects.equals(item.getKey().playerId(), season.gameSavePlayerLongId()))
                .findFirst().orElse(null);
        if (result == null) return NO_SCORE_VALUE;
        else return result.getValue();
    }

    /**
     * Finds the current award of the specified type from the list of awards.
     *
     * @param awards The list of awards to search through.
     * @param award  The type of award to find.
     * @return An {@link Optional} containing the current award if found, or an empty {@link Optional} if not.
     * <p>
     * The method performs the following:
     * - Filters the list of awards to find the entry matching the specified award type.
     * - Returns the matching award wrapped in an {@link Optional}, or an empty {@link Optional} if no match is found.
     */
    private static Optional<GameSaveAward> findCurrentAward(List<GameSaveAward> awards, Award award) {
        return awards.stream()
                .filter(item -> Objects.equals(item.award().id(), award.id()))
                .findFirst();
    }

    /**
     * Builds a new award for the given season based on the provided parameters.
     *
     * @param season       The current game save season.
     * @param currentAward The existing award to be updated or null if creating a new award.
     * @param bestScore    The ranking season entry representing the best score.
     * @param playerScore  The ranking season entry representing the player's score.
     * @param award        The type of award being created or updated.
     * @return A new or updated {@link GameSaveAward} instance, or null if the best score is not provided.
     * <p>
     * The method performs the following:
     * - Returns null if the best score is not provided.
     * - Uses the current timestamp as the creation or update time.
     * - Creates a new award or updates an existing one with the provided details:
     * - If the current award exists, its ID, game save ID, season ID, award type, and creation time are reused.
     * - Otherwise, new values are generated for these fields.
     * - The best score and player score positions are included in the award.
     */
    private static GameSaveAward buildAward(GameSaveSeason season, GameSaveAward currentAward,
                                            GameSaveRankingSeason bestScore, GameSaveRankingSeason playerScore, Award award) {
        if (bestScore == null) return null;
        var now = new Timestamp(System.currentTimeMillis());
        return new GameSaveAward(
                currentAward != null ? currentAward.id() : UUID.randomUUID(),
                currentAward != null ? currentAward.gameSaveId() : season.gameSaveId(),
                currentAward != null ? currentAward.seasonId() : season.id(),
                currentAward != null ? currentAward.award() : award,
                bestScore.gameSavePlayer(),
                (double) bestScore.position(),
                (double) playerScore.position(),
                currentAward != null ? currentAward.createdAt() : now,
                now
        );
    }

    /**
     * Builds a new award for the given season based on the provided parameters.
     *
     * @param season       The current game save season.
     * @param currentAward The existing award to be updated or null if creating a new award.
     * @param bestScore    The entry representing the player with the best score and their score value.
     * @param playerScore  The score of the current player for the season.
     * @param award        The type of award being created or updated.
     * @return A new or updated {@link GameSaveAward} instance, or null if the best score is not provided.
     * <p>
     * The method performs the following:
     * - Returns null if the best score is not provided.
     * - Uses the current timestamp as the creation or update time.
     * - Creates a new award or updates an existing one with the provided details:
     * - If the current award exists, its ID, game save ID, season ID, award type, and creation time are reused.
     * - Otherwise, new values are generated for these fields.
     * - The best score and player score are included in the award.
     */
    private static GameSaveAward buildAward(GameSaveSeason season, GameSaveAward currentAward,
                                            Map.Entry<GameSavePlayer, Integer> bestScore, Integer playerScore, Award award) {
        if (bestScore == null) return null;
        var now = new Timestamp(System.currentTimeMillis());
        return new GameSaveAward(
                currentAward != null ? currentAward.id() : UUID.randomUUID(),
                currentAward != null ? currentAward.gameSaveId() : season.gameSaveId(),
                currentAward != null ? currentAward.seasonId() : season.id(),
                currentAward != null ? currentAward.award() : award,
                bestScore.getKey(),
                (double) bestScore.getValue(),
                (double) playerScore,
                currentAward != null ? currentAward.createdAt() : now,
                now
        );
    }

}
