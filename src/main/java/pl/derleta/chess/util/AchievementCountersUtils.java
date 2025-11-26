package pl.derleta.chess.util;

import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


/**
 * Utility class for managing player achievement counters for chess game saves.
 * <p>
 * This class provides static helper methods for:
 * <ul>
 *     <li>Updating monthly achievement counters based on season rankings.</li>
 *     <li>Maintaining MVP (Most Valuable Player) counters.</li>
 *     <li>Tracking and updating point-based and consecutive-months counters.</li>
 *     <li>Resetting event-related achievement counters according to predefined rules.</li>
 * </ul>
 * <p>
 * The class is stateless and cannot be instantiated.
 */
public final class AchievementCountersUtils {

    private AchievementCountersUtils() {
    }

    public static final int SEASON_MVP_COUNTER_ACHIEVEMENT_ID = 56;
    public static final int SEASON_POINTS_COUNTER_ACHIEVEMENT_ID = 86;
    public static final int MONTH_POINTS_COUNTER_ACHIEVEMENT_ID = 87;
    public static final int TOP_100_CONSECUTIVE_MONTHS_COUNTER_ACHIEVEMENT_ID = 88;
    public static final int MIN_RAKING_POINTS_CONSECUTIVE_MONTHS_COUNTER_ACHIEVEMENT_ID = 89;

    private static final double CONSECUTIVE_POINTS_VALUE_TO_REACH = 100;

    public static final List<Integer> RESET_EVENT_COUNTERS_IDS = List.of(
            2, 3, 4, 6, 7, 9, 10, 28, 29, 30,
            61, 62, 63, 64, 65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80,
            91, 92, 93, 94, 95, 96, 97, 98, 99, 100
    );

    /**
     * Updates the monthly achievement counters for a player based on their game save and season ranking.
     * <p>
     * This method processes and updates various achievement counters, including
     * - MVP (Most Valuable Player) counter
     * - Point-related counters (monthly points, season points, consecutive months with minimum points)
     * - Top 100 consecutive months counter
     * </p>
     *
     * @param counters      The list of existing `GameSaveAchievementCounter` objects to update.
     * @param gameSave      The `GameSave` object containing the player's information.
     * @param seasonRanking The list of `GameSaveRankingSeason` objects representing the player's season rankings.
     * @return A list of updated `GameSaveAchievementCounter` objects.
     */
    public static List<GameSaveAchievementCounter> updateMonthCounters(List<GameSaveAchievementCounter> counters, GameSave gameSave, List<GameSaveRankingSeason> seasonRanking) {
        List<GameSaveAchievementCounter> result = new ArrayList<>();

        // Update the MVP counter if applicable
        var updatedMVPCounter = updateMVPCounter(counters, gameSave, seasonRanking);
        if (updatedMVPCounter != null) result.add(updatedMVPCounter);

        // Find the player's season ranking
        var playerSeasonRanking = seasonRanking.stream()
                .filter(item -> item.gameSavePlayerLongId().equals(gameSave.playerId()))
                .findFirst()
                .orElse(null);

        if (playerSeasonRanking != null) {
            // Update point-related counters
            var updatesPointCounters = updatePointCounters(counters, gameSave, playerSeasonRanking.points());
            result.addAll(updatesPointCounters);

            // Update the "Top 100 Consecutive Months" counter
            var updatedTop100ConsecutiveMonthsCounter = updateTop100ConsecutiveMonthsCounter(counters, gameSave, playerSeasonRanking.position());
            result.add(updatedTop100ConsecutiveMonthsCounter);
        }

        return result;
    }

    /**
     * Updates the "Top 100 Consecutive Months" achievement counter for a given game save.
     * <p>
     * This method checks the player's position in the ranking. If the position is within the top 100,
     * the counter is increased. Otherwise, the counter is reset to 0.
     * </p>
     *
     * @param counters A list of existing achievement counters.
     * @param gameSave The game save object containing the player's information.
     * @param position The player's position in the ranking.
     * @return A new or updated `GameSaveAchievementCounter` object for the "Top 100 Consecutive Months" achievement.
     */
    private static GameSaveAchievementCounter updateTop100ConsecutiveMonthsCounter(List<GameSaveAchievementCounter> counters, GameSave gameSave, Integer position) {
        // Find the existing counter for the "Top 100 Consecutive Months" achievement
        var counter = counters.stream()
                .filter(c -> c.achievementId() == TOP_100_CONSECUTIVE_MONTHS_COUNTER_ACHIEVEMENT_ID)
                .findFirst()
                .orElse(null);

        // Increment the counter if the position is within the top 100, otherwise reset it to 0
        if (position <= 100) {
            return incrementCounterValue(TOP_100_CONSECUTIVE_MONTHS_COUNTER_ACHIEVEMENT_ID, counter, gameSave.id());
        } else {
            return updateCounterValue(TOP_100_CONSECUTIVE_MONTHS_COUNTER_ACHIEVEMENT_ID, counter, gameSave.id(), 0.0);
        }
    }

    /**
     * Updates the point-related achievement counters for a given game save.
     * <p>
     * This method updates three types of counters:
     * - Monthly points counter: Tracks the points earned in the current month.
     * - Season points counter: Tracks the total points earned in the current season.
     * - Consecutive months counter: Tracks the number of consecutive months when a minimum points threshold is reached.
     * </p>
     *
     * @param counters      A list of existing achievement counters.
     * @param gameSave      The game save object containing the player's information.
     * @param currentPoints The total points earned by the player in the current season.
     * @return A list of updated `GameSaveAchievementCounter` objects for the monthly, season, and consecutive months counters.
     */
    private static List<GameSaveAchievementCounter> updatePointCounters(List<GameSaveAchievementCounter> counters, GameSave gameSave, int currentPoints) {
        // Retrieve the monthly points counter
        var monthCounter = counters.stream()
                .filter(c -> c.achievementId() == MONTH_POINTS_COUNTER_ACHIEVEMENT_ID)
                .findFirst()
                .orElse(null);

        // Retrieve the season points counter
        var seasonCounter = counters.stream()
                .filter(c -> c.achievementId() == SEASON_POINTS_COUNTER_ACHIEVEMENT_ID)
                .findFirst()
                .orElse(null);

        // Retrieve the consecutive months counter
        var consecutiveCounter = counters.stream()
                .filter(c -> c.achievementId() == MIN_RAKING_POINTS_CONSECUTIVE_MONTHS_COUNTER_ACHIEVEMENT_ID)
                .findFirst()
                .orElse(null);

        // Calculate the points earned in the current month
        var currentMonthPoints = currentPoints - (seasonCounter != null ? seasonCounter.value() : 0);

        // Update the monthly points counter
        var updatedMonthCounter = updateCounterValue(MONTH_POINTS_COUNTER_ACHIEVEMENT_ID, monthCounter, gameSave.id(), currentMonthPoints);

        // Update the season points counter
        var updatedSeasonCounter = updateCounterValue(SEASON_POINTS_COUNTER_ACHIEVEMENT_ID, seasonCounter, gameSave.id(), currentPoints);

        // Update the consecutive months counter based on the point threshold
        var updatedConsecutiveCounter = consecutiveCounter;
        if (currentMonthPoints >= CONSECUTIVE_POINTS_VALUE_TO_REACH) {
            updatedConsecutiveCounter = incrementCounterValue(MIN_RAKING_POINTS_CONSECUTIVE_MONTHS_COUNTER_ACHIEVEMENT_ID, consecutiveCounter, gameSave.id());
        } else {
            updatedConsecutiveCounter = updateCounterValue(MIN_RAKING_POINTS_CONSECUTIVE_MONTHS_COUNTER_ACHIEVEMENT_ID, consecutiveCounter, gameSave.id(), 0.0);
        }

        // Return the updated counters
        return List.of(updatedMonthCounter, updatedSeasonCounter, updatedConsecutiveCounter);
    }

    /**
     * Updates the MVP (Most Valuable Player) achievement counter for a given game save.
     * <p>
     * This method checks if the current player is the MVP in the provided season ranking.
     * If the player is the MVP, it either increments the existing achievement counter
     * or creates a new one if it does not exist.
     *
     * @param counters      A list of existing achievement counters.
     * @param gameSave      The game save object containing the player's information.
     * @param seasonRanking A list of season rankings to determine the MVP.
     * @return The updated or newly created `GameSaveAchievementCounter` object, or `null` if the player is not the MVP.
     */
    public static GameSaveAchievementCounter updateMVPCounter(List<GameSaveAchievementCounter> counters, GameSave gameSave, List<GameSaveRankingSeason> seasonRanking) {
        // Find the MVP (player at position 1) in the season ranking
        var mvp = seasonRanking.stream()
                .filter(item -> item.position() == 1)
                .findFirst()
                .orElse(null);

        // Return null if no MVP is found or if the MVP is not the current player
        if (mvp == null || !mvp.gameSavePlayer().playerId().equals(gameSave.playerId())) {
            return null;
        }

        // Find the existing achievement counter for the MVP achievement
        var counter = counters.stream()
                .filter(c -> c.achievementId() == SEASON_MVP_COUNTER_ACHIEVEMENT_ID)
                .findFirst()
                .orElse(null);

        // Increment the counter-value or create a new counter
        return incrementCounterValue(SEASON_MVP_COUNTER_ACHIEVEMENT_ID, counter, gameSave.id());
    }


    /**
     * Increments the value of a given achievement counter or creates a new one if it does not exist.
     *
     * @param achievementId The ID of the achievement to be updated.
     * @param counter       The existing achievement counters to be incremented. If null, a new counter will be created.
     * @param gameSaveId    The ID of the game save associated with the achievement.
     * @return A new or updated `GameSaveAchievementCounter` object with the incremented value.
     */
    private static GameSaveAchievementCounter incrementCounterValue(final int achievementId, final GameSaveAchievementCounter counter, final UUID gameSaveId) {
        var now = new Timestamp(System.currentTimeMillis());
        return new GameSaveAchievementCounter(
                achievementId,
                counter != null ? counter.gameSaveId() : gameSaveId,
                (counter != null ? counter.value() : 0) + 1,
                counter != null ? counter.createdAt() : now,
                now
        );
    }

    /**
     * Updates the value of a given achievement counter or creates a new one if it does not exist.
     * <p>
     * This method either updates the value of an existing achievement counter or creates a new
     * `GameSaveAchievementCounter` object with the provided achievement ID, game save ID, and value.
     * The current timestamp is used for the `updatedAt` field, and the `createdAt` field is preserved
     * if the counter already exists.
     * </p>
     *
     * @param achievementId The ID of the achievement to be updated.
     * @param counter       The existing achievement counters to be updated. If null, a new counter will be created.
     * @param gameSaveId    The ID of the game save associated with the achievement.
     * @param value         The new value to set for the achievement counter.
     * @return A new or updated `GameSaveAchievementCounter` object with the specified value.
     */
    private static GameSaveAchievementCounter updateCounterValue(final int achievementId, final GameSaveAchievementCounter counter, final UUID gameSaveId, final double value) {
        var now = new Timestamp(System.currentTimeMillis());
        return new GameSaveAchievementCounter(
                achievementId,
                counter != null ? counter.gameSaveId() : gameSaveId,
                value,
                counter != null ? counter.createdAt() : now,
                now
        );
    }

    /**
     * Resets the values of specific achievement counters to 0.0.
     * <p>
     * This method identifies counters that are eligible for resetting based on their achievement ID
     * and current value. It then updates their values to 0.0 while preserving other properties.
     * </p>
     *
     * @param counters A list of `GameSaveAchievementCounter` objects to be processed.
     * @return A list of updated `GameSaveAchievementCounter` objects with their values reset to 0.0.
     */
    public static List<GameSaveAchievementCounter> resetEventCounters(List<GameSaveAchievementCounter> counters) {
        var countersToReset = getValidResetEventCounters(counters);
        List<GameSaveAchievementCounter> result = new ArrayList<>();
        for (var counter : countersToReset) {
            result.add(updateCounterValue(counter.achievementId(), counter, counter.gameSaveId(), 0.0));
        }
        return result;
    }

    /**
     * Filters the list of achievement counters to identify those eligible for resetting.
     * <p>
     * A counter is considered valid for resetting if:
     * - Its achievement ID is included in the predefined `RESET_EVENT_COUNTERS_IDS` list.
     * - Its current value is greater than 0.
     * </p>
     *
     * @param counters A list of `GameSaveAchievementCounter` objects to be filtered.
     * @return A list of `GameSaveAchievementCounter` objects that meet the criteria for resetting.
     */
    public static List<GameSaveAchievementCounter> getValidResetEventCounters(List<GameSaveAchievementCounter> counters) {
        return counters.stream()
                .filter(counter -> RESET_EVENT_COUNTERS_IDS.contains(counter.achievementId()))
                .filter(counter -> counter.value() > 0.0)
                .toList();
    }

}
