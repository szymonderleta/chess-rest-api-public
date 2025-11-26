package pl.derleta.chess.util.tournament;

import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;


/**
 * Utility class for managing the Winning Challenge tournament logic.
 * <p>
 * This class provides methods for creating and organizing tournament players
 * based on their rankings and associated phase groups. It is designed to be
 * stateless and cannot be instantiated.
 * </p>
 */
public final class WinningChallengeUtils {

    private WinningChallengeUtils() {
    }

    public static final int PLAYERS = 512;

    /**
     * Creates a collection of entry players by organizing them into groups based on their rankings and
     * associated phase groups.
     *
     * @param phaseGroups    a list of phase groups, where each group represents a stage in the tournament
     *                       for organizing the players.
     * @param rankingSeasons a list of ranking season entries, where each entry includes a player's ranking
     *                       and statistics in the game save season.
     * @return a collection of {@code SeasonGroupPlayer} instances representing the players divided into groups
     * based on the provided phase groups and their rankings.
     */
    public static Collection<SeasonGroupPlayer> createEntryPlayers(List<SeasonPhaseGroup> phaseGroups,
                                                                   List<GameSaveRankingSeason> rankingSeasons) {

        var sortedPhaseGroups = phaseGroups.stream()
                .sorted(Comparator.comparingInt(SeasonPhaseGroup::groupId));

        var sortedRankingSeasons = rankingSeasons.stream()
                .sorted(Comparator.comparingInt(GameSaveRankingSeason::position))
                .limit(PLAYERS);

        int groups = PLAYERS / 2;
        return GroupPlayerUtils.createSeedingPlayersFromSortedLists(sortedPhaseGroups.toList(), sortedRankingSeasons.toList(), groups);
    }

}
