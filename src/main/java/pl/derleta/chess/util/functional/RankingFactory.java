package pl.derleta.chess.util.functional;

import java.sql.Timestamp;

/**
 * Functional interface for creating ranking objects
 */
@FunctionalInterface
public interface RankingFactory<T> {
    T createRanking(T currentRanking, int points, int actualWinInRow, int bestWinInRow,
                    float winRatio, int wins, int draws, int loses, Timestamp updatedAt);
}
