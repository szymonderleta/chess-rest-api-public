package pl.derleta.chess.domain.model.game.save;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


class GameSaveRankingSeasonTest {

    @Test
    void losesRatio_positiveNumbers_returnsExpectedDouble() {
        // Arrange
        GameSaveRankingSeason season = new GameSaveRankingSeason(
                UUID.randomUUID(),
                UUID.randomUUID(),
                1,
                null,
                1,
                0,
                0,
                0,
                0,
                0f,
                3, // wins
                1, // draws
                2, // loses
                null,
                null
        );

        // Act
        double result = season.losesRatio();

        // Assert
        assertEquals(2.0 / 6.0, result, 1e-9);
    }

    @Test
    void losesRatio_zeroLoses_returnsZero() {
        // Arrange
        GameSaveRankingSeason season = new GameSaveRankingSeason(
                UUID.randomUUID(),
                UUID.randomUUID(),
                1,
                null,
                1,
                0,
                0,
                0,
                0,
                0f,
                0, // wins
                5, // draws
                0, // loses
                null,
                null
        );

        // Act
        double result = season.losesRatio();

        // Assert
        assertEquals(0.0, result, 0.0);
    }

    @Test
    void losesRatio_allCountsZero_returnsNaN() {
        // Arrange
        GameSaveRankingSeason season = new GameSaveRankingSeason(
                UUID.randomUUID(),
                UUID.randomUUID(),
                1,
                null,
                1,
                0,
                0,
                0,
                0,
                0f,
                0, // wins
                0, // draws
                0, // loses
                null,
                null
        );

        // Act
        double result = season.losesRatio();

        // Assert
        assertTrue(Double.isNaN(result));
    }

}
