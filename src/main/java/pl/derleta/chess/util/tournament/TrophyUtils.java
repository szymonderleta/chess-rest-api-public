package pl.derleta.chess.util.tournament;

import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;
import pl.derleta.chess.domain.model.reference.Trophy;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;


/**
 * Utility class for managing and updating trophies in chess tournaments.
 *
 * <p>
 * Provides static methods for creating, updating, and retrieving trophy information
 * based on player performance in various tournament types. The class maintains a
 * predefined map of available trophies and offers logic to handle trophy assignment
 * and updates according to tournament results.
 * </p>
 *
 * <p>
 * This class is not intended to be instantiated.
 * </p>
 */
public final class TrophyUtils {

    private TrophyUtils() {
    }

    /**
     * A map of predefined trophies, where the key is an integer representing the trophy ID,
     * and the value is a `Trophy` object containing details about the trophy.
     * <p>
     * The map includes various trophies for different achievements, such as league winners,
     * derby winners, and world champions. Each trophy is identified by a unique ID and
     * contains a name and description.
     * <p>
     * Example trophies:
     * - ID 1: "League Trophy" for the best league player.
     * - ID 2: "Derby Trophy" for the best derby player.
     * - ID 3: "World Cup Trophy" for the world champion.
     */
    public static final Map<Integer, Trophy> trophyMap = Map.ofEntries(
            Map.entry(1, new Trophy(1, "League Trophy", "Trophy for best league player")),
            Map.entry(2, new Trophy(2, "Derby Trophy", "Trophy for best derby player")),
            Map.entry(3, new Trophy(3, "World Cup Trophy", "Trophy for world champion")),
            Map.entry(4, new Trophy(4, "Continental Trophy", "Trophy for continental champion")),
            Map.entry(5, new Trophy(5, "Swiss National Trophy", "Trophy for national swiss winner")),
            Map.entry(6, new Trophy(6, "Swiss Continental Trophy", "Trophy for continental swiss winner")),
            Map.entry(7, new Trophy(7, "Swiss World Trophy", "Trophy for world swiss winner")),
            Map.entry(8, new Trophy(8, "Swiss Random Trophy", "Trophy for random swiss winner")),
            Map.entry(9, new Trophy(9, "Cup of Nations Trophy", "Trophy for winner Cup of Nations")),
            Map.entry(10, new Trophy(10, "Winners Trophy", "Trophy for best player in Winners Cup")),
            Map.entry(11, new Trophy(11, "Fourth Trophy", "Trophy for winner Fourth Challenge")),
            Map.entry(12, new Trophy(12, "MASTERS Trophy", "Trophy for winner MASTERS"))
    );


    /**
     * Updates or creates a `GameSaveTrophy` based on the player's performance.
     * <p>
     * This method determines whether to update an existing trophy or create a new one
     * based on the provided `playerScore` and `currentTrophy`:
     * - If both `playerScore` and `currentTrophy` are null, it returns null.
     * - If `playerScore` is null, it returns the `currentTrophy` unchanged.
     * - If `currentTrophy` is null, it creates and returns a new trophy using the player's score.
     * - Otherwise, it updates the `currentTrophy` based on the player's performance.
     *
     * @param playerScore   The `SeasonGroupPlayer` object containing the player's performance details.
     *                      Can be null.
     * @param currentTrophy The `GameSaveTrophy` object representing the player's current trophy.
     *                      Can be null.
     * @return The updated or newly created `GameSaveTrophy` object, or null if both inputs are null.
     */
    public static GameSaveTrophy updateGameSaveTrophy(SeasonGroupPlayer playerScore, GameSaveTrophy currentTrophy) {
        if (playerScore == null && currentTrophy == null) {
            return null;
        }
        if (playerScore == null) {
            return currentTrophy;
        }
        if (currentTrophy == null) return createNewTrophy(playerScore);
        return updateCurrentTrophy(playerScore, currentTrophy);
    }

    /**
     * Updates the current trophy based on the player's performance.
     * <p>
     * This method compares the player's current position in the tournament with the
     * best position recorded in the current trophy. Depending on the comparison:
     * - If the player's position is worse (higher number) than the best position, the current trophy is returned unchanged.
     * - If the player's position matches the best position, the trophy's time counter is incremented.
     * - If the player's position is better (lower number) than the best position, the trophy is updated with the new best position and season.
     *
     * @param playerScore   The `SeasonGroupPlayer` object containing the player's current position and season details.
     *                      Must not be null.
     * @param currentTrophy The `GameSaveTrophy` object representing the player's current trophy. Must not be null.
     * @return The updated `GameSaveTrophy` object based on the player's performance.
     */
    public static GameSaveTrophy updateCurrentTrophy(SeasonGroupPlayer playerScore, GameSaveTrophy currentTrophy) {
        var currentPosition = playerScore.position();
        var trophyPosition = currentTrophy.bestPlace();
        if (trophyPosition < currentPosition) {
            return currentTrophy;
        }
        if (trophyPosition.equals(currentPosition)) return currentTrophy.withIncrementedTimes();
        return currentTrophy.withUpdatedBestPlace(currentPosition, playerScore.season());
    }

    /**
     * Creates a new `GameSaveTrophy` instance for the given player score.
     * <p>
     * This method generates a new trophy for a player based on their performance
     * in a tournament. It uses the player's tournament ID to retrieve the corresponding
     * trophy details from the `trophyMap`. The method also sets the current timestamp
     * for the creation and update times of the trophy.
     *
     * @param playerScore The `SeasonGroupPlayer` object containing the player's score
     *                    and tournament details. Must not be null.
     * @return A new `GameSaveTrophy` instance populated with the player's tournament
     * and performance details.
     * @throws NullPointerException if any required fields in `playerScore` are null.
     */
    private static GameSaveTrophy createNewTrophy(SeasonGroupPlayer playerScore) {
        var trophyId = playerScore.tournamentId();
        var now = Timestamp.from(Instant.now());
        return new GameSaveTrophy(
                UUID.randomUUID(),
                playerScore.gameSaveId(),
                trophyMap.get(trophyId),
                playerScore.position(),
                1,
                playerScore.season(),
                now,
                now
        );
    }

}
