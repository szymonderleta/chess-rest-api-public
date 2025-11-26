package pl.derleta.chess.util.functional;

import pl.derleta.chess.domain.model.game.GameScore;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;

/**
 * Functional interface for points calculation strategy
 */
@FunctionalInterface
public interface PointsCalculator {
    int calculatePoints(GameScore playerScore,
                        GameSavePlayer player,
                        GameSavePlayer opponent,
                        boolean isWhite,
                        TempTournamentPhase tempPhase);
}
