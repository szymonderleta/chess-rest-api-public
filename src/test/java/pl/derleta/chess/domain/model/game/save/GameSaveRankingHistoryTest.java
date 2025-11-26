package pl.derleta.chess.domain.model.game.save;

import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


class GameSaveRankingHistoryTest {

    @Test
    void totalGames_positiveNumbers_returnsExpectedInt() {
        // Arrange
        GameSaveRankingHistory history = new GameSaveRankingHistory(
                UUID.randomUUID(),
                UUID.randomUUID(),
                123L,
                Date.valueOf("2020-01-01"),
                1,
                100,
                0.5f,
                3, // wins
                2, // draws
                1, // loses
                new Timestamp(0),
                new Timestamp(0)
        );

        // Act
        int result = history.totalGames();

        // Assert
        assertEquals(6, result);
    }

    @Test
    void totalGames_zeroCounts_returnsZero() {
        // Arrange
        GameSaveRankingHistory history = new GameSaveRankingHistory(
                UUID.randomUUID(),
                UUID.randomUUID(),
                123L,
                Date.valueOf("2020-01-01"),
                1,
                100,
                0f,
                0, // wins
                0, // draws
                0, // loses
                new Timestamp(0),
                new Timestamp(0)
        );

        // Act
        int result = history.totalGames();

        // Assert
        assertEquals(0, result);
    }

    @Test
    void totalGames_nullValues_throwsNullPointerException() {
        // Arrange
        GameSaveRankingHistory history = new GameSaveRankingHistory(
                UUID.randomUUID(),
                UUID.randomUUID(),
                123L,
                Date.valueOf("2020-01-01"),
                1,
                100,
                0f,
                null, // wins are null -> will cause NPE when unboxed
                0,
                0,
                new Timestamp(0),
                new Timestamp(0)
        );

        // Act & Assert
        assertThrows(NullPointerException.class, history::totalGames);
    }
}
