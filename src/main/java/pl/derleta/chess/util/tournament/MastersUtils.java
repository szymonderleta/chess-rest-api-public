package pl.derleta.chess.util.tournament;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * Utility class providing helper methods related to Masters tournaments.
 * <p>
 * This class contains static methods and is not intended to be instantiated.
 * </p>
 */
public final class MastersUtils {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private MastersUtils() {
    }

    // Logger instance for logging warnings and other information.
    private static final Logger logger = LoggerFactory.getLogger(MastersUtils.class);

    /**
     * Creates a list of players for a specific phase group in the Masters tournament.
     *
     * <p>This method filters the provided groups to include only those belonging to the Masters
     * tournament and phase 1. It then filters the medals to include only those within the top
     * positions based on the year of the season. The filtered medals are shuffled, and a warning
     * is logged if more than one group is found. Finally, the method maps the filtered medals
     * to group players using the first filtered group.</p>
     *
     * @param groups A list of {@link SeasonPhaseGroup} objects representing the phase groups.
     * @param medals A list of {@link GameSaveMedal} objects representing the medals.
     * @return A list of {@link SeasonGroupPlayer} objects created from the filtered groups and medals.
     */
    public static List<SeasonGroupPlayer> createPhaseGroupPlayers(List<SeasonPhaseGroup> groups, List<GameSaveMedal> medals) {
        // Filter groups to include only those for the Masters tournament and phase 1.
        var filteredGroups = groups.stream()
                .filter(g -> g.getTournamentIntId() == TournamentUtils.MASTERS_ID && g.getPhaseId() == 1)
                .toList();
        if (filteredGroups.isEmpty()) return List.of();

        // Determine the size of medals to include based on the year of the season.
        int size = filteredGroups.getFirst().getSeasonYear() % 2 == 0 ? 1 : 3;
        var filteredMedals = new ArrayList<>(medals.stream()
                .filter(m -> m.position() <= size)
                .map(GameSaveMedal::gameSavePlayer)
                .toList());
        if (filteredMedals.isEmpty()) return List.of();

        // Shuffle the filtered medals for randomness.
        Collections.shuffle(filteredMedals);

        // Log a warning if more than one group is found.
        if (filteredGroups.size() > 1)
            logger.warn("More than one group found for Masters, only first one will be used.");

        // Map the filtered medals to group players using the first filtered group.
        return filteredMedals.stream()
                .map(m -> GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(filteredGroups.getFirst(), m))
                .toList();
    }

}
