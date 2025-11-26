package pl.derleta.chess.util.tournament;

import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;


/**
 * Utility methods for creating initial entry players for the Fourth Challenge tournament phase.
 *
 * <p>This class is stateless and provides helpers to distribute ranked players into
 * phase groups for the Fourth Challenge stage. It sorts provided {@link SeasonPhaseGroup}
 * and {@link GameSaveRankingSeason} inputs, limits the number of players processed to
 * {@link #PLAYERS}, and assigns players into groups of size {@link #PlAYERS_PER_GROUP}.</p>
 *
 * <p>All methods are static; the class is thread-safe because it holds no mutable state.</p>
 */
public final class FourthChallengeUtils {

    private FourthChallengeUtils() {
    }

    public static final int PLAYERS = 512;
    public static final int PlAYERS_PER_GROUP = 4;

    /**
     * Creates a collection of {@link SeasonGroupPlayer} objects by distributing players
     * from sorted ranking seasons across the provided sorted phase groups.
     * <p>
     * This method sorts the provided {@link SeasonPhaseGroup} list by their group identifier
     * and the {@link GameSaveRankingSeason} list by their player's ranking position. The players
     * are then distributed into groups based on their positions and the group they belong to.
     *
     * @param phaseGroups    a list of {@link SeasonPhaseGroup} objects representing tournament phase groups
     *                       that need players assigned to them. The list is expected to contain the groups
     *                       to be processed.
     * @param rankingSeasons a list of {@link GameSaveRankingSeason} objects representing rankings of players
     *                       to be distributed among the groups. The list is sorted by position, with a limit
     *                       on the number of players to distribute.
     * @return a collection of {@link SeasonGroupPlayer} objects representing the distributed players
     * across the provided groups based on their ranking and position.
     */
    public static Collection<SeasonGroupPlayer> createEntryPlayers(List<SeasonPhaseGroup> phaseGroups,
                                                                   List<GameSaveRankingSeason> rankingSeasons) {

        var sortedPhaseGroups = phaseGroups.stream()
                .sorted(Comparator.comparingInt(SeasonPhaseGroup::groupId))
                .toList();

        var sortedRankingSeasons = new ArrayList<>(rankingSeasons.stream()
                .sorted(Comparator.comparingInt(GameSaveRankingSeason::position))
                .limit(PLAYERS)
                .toList());

        List<SeasonGroupPlayer> result = new ArrayList<>();

        for (int groupIndex = 0; groupIndex < sortedPhaseGroups.size(); groupIndex++) {
            var group = sortedPhaseGroups.get(groupIndex);
            result.addAll(getGroupPlayers(group, groupIndex, sortedRankingSeasons));
        }
        return result;
    }

    /**
     * Creates a collection of {@link SeasonGroupPlayer} objects for a specified group
     * and group index based on the provided sorted ranking seasons.
     *
     * @param group                the {@link SeasonPhaseGroup} representing the season phase group for which players
     *                             are being retrieved.
     * @param groupIndex           the index of the group within the total list of groups.
     * @param sortedRankingSeasons a sorted list of {@link GameSaveRankingSeason} objects, limited to the
     *                             number of players to be distributed across all groups.
     * @return a collection of {@link SeasonGroupPlayer} objects representing the players in the specified group.
     */
    private static Collection<SeasonGroupPlayer> getGroupPlayers(SeasonPhaseGroup group, int groupIndex, ArrayList<GameSaveRankingSeason> sortedRankingSeasons) {
        final int offset = PLAYERS / PlAYERS_PER_GROUP;
        List<SeasonGroupPlayer> result = new ArrayList<>();
        for (int i = 0; i < PlAYERS_PER_GROUP; i++) {
            int index = i * offset + groupIndex;
            result.add(
                    GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(group, sortedRankingSeasons.get(index).gameSavePlayer())
            );
        }
        return result;
    }

}
