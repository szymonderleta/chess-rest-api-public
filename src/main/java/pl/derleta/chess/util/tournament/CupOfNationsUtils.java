package pl.derleta.chess.util.tournament;

import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * Utility class for handling operations related to the Cup of Nations tournament.
 * This class provides helper functions to facilitate the creation of groups
 * and assignment of players within the first phase of the tournament.
 */
public final class CupOfNationsUtils {

    private static final int FIRST_PHASE_ID = 1;

    private CupOfNationsUtils() {
    }

    /**
     * Creates and assigns players to the first phase groups of the Cup of Nations tournament.
     * The method shuffles the players from the ranking data and distributes them across
     * the specified groups for the first phase of the tournament.
     *
     * @param rankingSeasons a list of ranking data from the current season that contains player performance and ranking details
     * @param groups         a list of season phase groups to which players need to be assigned for the first phase
     * @return a list of SeasonGroupPlayer objects representing players assigned to the first phase groups;
     * returns an empty list if no valid groups or players are provided
     */
    public static List<SeasonGroupPlayer> createFirstPhaseGroupPlayers(final List<GameSaveRankingSeason> rankingSeasons,
                                                                       final List<SeasonPhaseGroup> groups) {
        var shuffledPlayers = new java.util.ArrayList<>(rankingSeasons.stream()
                .limit(TournamentUtils.CUP_OF_NATIONS_PLAYERS)
                .toList());
        Collections.shuffle(shuffledPlayers);

        var filteredGroups = groups.stream()
                .filter(item -> item.getTournamentIntId() == TournamentUtils.CUP_OF_NATIONS_ID)
                .filter(item -> item.getPhaseId() == FIRST_PHASE_ID)
                .toList();

        if (filteredGroups.isEmpty() || shuffledPlayers.isEmpty()) {
            return Collections.emptyList();
        }

        int playersPerGroup = shuffledPlayers.size() / filteredGroups.size();
        int extraPlayers = shuffledPlayers.size() % filteredGroups.size();

        List<SeasonGroupPlayer> result = new ArrayList<>();
        int playerIndex = 0;

        for (int i = 0; i < filteredGroups.size(); i++) {
            int currentGroupSize = playersPerGroup + (i < extraPlayers ? 1 : 0);
            var subPlayers = shuffledPlayers.subList(playerIndex, playerIndex + currentGroupSize);
            result.addAll(GroupPlayerUtils.createGroupPlayersFromRankingSeason(filteredGroups.get(i), subPlayers));
            playerIndex += currentGroupSize;
        }

        return result;
    }

}
