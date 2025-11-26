package pl.derleta.chess.util.tournament;

import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.util.GameUtils;

import java.util.ArrayList;
import java.util.List;


/**
 * Utility class for handling operations related to the "Derby" tournament system.
 * This class provides methods to manage, group, and manipulate season phase
 * groups and players for tournaments.
 */
public final class DerbyUtils {

    private DerbyUtils() {}

    /**
     * Creates the list of {@code SeasonGroupPlayer} objects for the first phase of the season tournament.
     * The players are grouped into pairs using a snake system, and these pairs are assigned to groups
     * that match the criteria for the first phase. If there are not enough groups for the number of player
     * pairs, an {@code IllegalArgumentException} is thrown.
     *
     * @param groups  the list of {@code SeasonPhaseGroup} objects available for the first phase
     * @param players the list of {@code SeasonGroupPlayer} objects representing the players to group
     * @return a list of {@code SeasonGroupPlayer} objects grouped for the first phase
     * @throws IllegalArgumentException if there are not enough groups for the number of player pairs
     */
    public static List<SeasonGroupPlayer> createFirstPhaseGroupPlayers(final List<SeasonPhaseGroup> groups,
                                                                       final List<SeasonGroupPlayer> players) {
        if (groups == null || groups.isEmpty() || players == null || players.isEmpty()) {
            return List.of();
        }
        var filteredGroups = getFilteredGroupsForPhase(groups);
        var pairs = GameUtils.createPlayerPairsWithSnakeSystem(players);

        if (filteredGroups.size() < pairs.size()) {
            throw new IllegalArgumentException("Not enough groups for the number of player pairs.");
        }

        List<SeasonGroupPlayer> result = new ArrayList<>();
        for (int i = 0; i < filteredGroups.size() && i < pairs.size(); i++) {
            result.addAll(
                    GroupPlayerUtils.getSeasonGroupPlayers(filteredGroups.get(i), pairs.get(i).getList())
            );
        }

        return result;
    }

    /**
     * Filters a list of {@code SeasonPhaseGroup} objects based on specific criteria related to
     * the tournament's ID and the phase's ID.
     * <p>
     * The filtering criteria are:
     * 1. The tournament and its nested tournament object must not be null.
     * 2. The tournament's ID must match {@code TournamentUtils.DERBY_ID}.
     * 3. The phase must not be null and its {@code phaseId} must match the given {@code phaseId}.
     *
     * @param groups the list of {@code SeasonPhaseGroup} objects to be filtered
     * @return a list of {@code SeasonPhaseGroup} objects that satisfy the filtering criteria
     */
    private static List<SeasonPhaseGroup> getFilteredGroupsForPhase(List<SeasonPhaseGroup> groups) {
        return groups.stream()
                .filter(item -> item.tournament() != null && item.getTournament() != null)
                .filter(item -> item.getTournamentIntId() == TournamentUtils.DERBY_ID)
                .filter(item -> item.phase() != null && item.getPhaseId() == 1)
                .toList();
    }

}
