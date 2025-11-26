package pl.derleta.chess.step.base.domain.model;

import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;

import java.util.List;
import java.util.Objects;


/**
 * Represents a model for tracking monthly achievements in a game.
 * <p>
 * This record stores information about the current game-save, ranking seasons,
 * last history ranking, games played in the current month, and achievement counters.
 */
public record MonthAchievementModel(
        GameSave gameSave, // The current game-save
        List<GameSaveRankingSeason> rankingSeasons, // The current ranking seasons
        GameSaveRankingHistory lastHistoryRanking, // The last history ranking
        List<Game> games, // The player's games from the current month
        List<GameSaveAchievementCounter> counters  // The achievement counters from the previous step
) implements ProcessModel {

    /**
     * Retrieves the value of a specific achievement counter by its ID.
     *
     * @param counterId The ID of the achievement counter to retrieve.
     * @return The value of the achievement counter.
     * @throws NullPointerException if the counter with the specified ID is not found.
     */
    public double getCounterValue(int counterId) {
        return Objects.requireNonNull(counters.stream()
                        .filter(c -> c.achievementId() == counterId)
                        .findFirst().orElse(null))
                .value();
    }
}
