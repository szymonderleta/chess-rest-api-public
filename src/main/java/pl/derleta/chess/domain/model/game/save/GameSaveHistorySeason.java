package pl.derleta.chess.domain.model.game.save;

import pl.derleta.chess.domain.model.ModelData;

import java.util.List;

public record GameSaveHistorySeason(
        GameSaveRankingSeason rankingSeason,
        List<GameSaveAward> awards,
        List<GameSaveMedal> medals,
        Integer totalGames,
        Integer totalPrizes
) implements ModelData {

    /**
     * Compact constructor for the `GameSaveHistorySeason` record.
     * <p>
     * Ensures immutability by creating defensive copies of the awards and medals lists.
     * If `totalGames` is null and `rankingSeason` is provided, calculates the total games
     * as the sum of wins, draws, and losses from the `rankingSeason`.
     * Calculates the total prizes as the sum of the sizes of the medals and awards lists.
     * </p>
     *
     * @param rankingSeason the ranking season data associated with the game save
     * @param awards        the list of awards received during the season
     * @param medals        the list of medals received during the season
     * @param totalGames    the total number of games played during the season (calculated if null)
     * @param totalPrizes   the total number of prizes received during the season (calculated)
     */
    public GameSaveHistorySeason {
        // Defensive copy to ensure immutability
        awards = List.copyOf(awards != null ? awards : List.of());
        medals = List.copyOf(medals != null ? medals : List.of());

        if (totalGames == null && rankingSeason != null) {
            totalGames = rankingSeason.wins() + rankingSeason.draws() + rankingSeason.loses();
        }

        totalPrizes = medals.size() + awards.size();
    }
}
