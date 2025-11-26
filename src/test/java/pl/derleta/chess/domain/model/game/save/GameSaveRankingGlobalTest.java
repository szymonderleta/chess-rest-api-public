package pl.derleta.chess.domain.model.game.save;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.factory.RankingTestFactory;

import java.sql.Timestamp;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


class GameSaveRankingGlobalTest {

    @Test
    void totalGames_positiveNumbers_returnsExpectedInt() {
        // Arrange
        GameSaveRankingGlobal model = new GameSaveRankingGlobal(
                UUID.randomUUID(),
                UUID.randomUUID(),
                null, // gameSavePlayer not required for totalGames
                1,
                0,
                0,
                0,
                0,
                0f,
                4, // wins
                3, // draws
                2, // loses
                new Timestamp(0),
                new Timestamp(0)
        );

        // Act
        int result = model.totalGames();

        // Assert
        assertEquals(9, result);
    }

    @Test
    void totalGames_zeroCounts_returnsZero() {
        // Arrange
        GameSaveRankingGlobal model = new GameSaveRankingGlobal(
                UUID.randomUUID(),
                UUID.randomUUID(),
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
                new Timestamp(0),
                new Timestamp(0)
        );

        // Act
        int result = model.totalGames();

        // Assert
        assertEquals(0, result);
    }

    @Test
    void totalGames_nullWins_throwsNullPointerException() {
        // Arrange
        GameSaveRankingGlobal model = new GameSaveRankingGlobal(
                UUID.randomUUID(),
                UUID.randomUUID(),
                null,
                1,
                0,
                0,
                0,
                0,
                0f,
                null, // wins are null -> will cause NPE when unboxed
                1,
                1,
                new Timestamp(0),
                new Timestamp(0)
        );

        // Act & Assert
        assertThrows(NullPointerException.class, model::totalGames);
    }

    @Test
    void gameSavePlayerId_validPlayer_returnsExpectedUUID() {
        // Arrange
        GameSaveRankingGlobal model = RankingTestFactory.createGameSaveRankingGlobal();
        UUID expected = model.gameSavePlayer().id();

        // Act
        UUID result = model.gameSavePlayerId();

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void gameSavePlayerLongId_validPlayer_returnsExpectedLong() {
        // Arrange
        GameSaveRankingGlobal model = RankingTestFactory.createGameSaveRankingGlobal();
        Long expected = model.gameSavePlayer().playerId();

        // Act
        Long result = model.gameSavePlayerLongId();

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void nationalityRegionId_validNested_returnsExpectedInt() {
        // Arrange
        GameSaveRankingGlobal model = RankingTestFactory.createGameSaveRankingGlobal();
        Integer expected = model.gameSavePlayer().nationality().region().id();

        // Act
        Integer result = model.nationalityRegionId();

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void gameSavePlayerNationalityId_validNested_returnsExpectedInt() {
        // Arrange
        GameSaveRankingGlobal model = RankingTestFactory.createGameSaveRankingGlobal();
        Integer expected = model.gameSavePlayer().nationality().id();

        // Act
        Integer result = model.gameSavePlayerNationalityId();

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void gameSavePlayer_nullAccessors_throwNullPointerException() {
        // Arrange
        GameSaveRankingGlobal model = new GameSaveRankingGlobal(
                UUID.randomUUID(),
                UUID.randomUUID(),
                null, // explicit null player to verify NPEs
                1,
                0,
                0,
                0,
                0,
                0f,
                0,
                0,
                0,
                new Timestamp(0),
                new Timestamp(0)
        );

        // Act & Assert
        assertThrows(NullPointerException.class, model::gameSavePlayerId);
        assertThrows(NullPointerException.class, model::gameSavePlayerLongId);
        assertThrows(NullPointerException.class, model::nationalityRegionId);
        assertThrows(NullPointerException.class, model::gameSavePlayerNationalityId);
    }
}
