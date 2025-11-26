package pl.derleta.chess.domain.model.game.save;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.reference.Trophy;
import pl.derleta.chess.factory.GameSaveTestFactory;
import pl.derleta.chess.factory.SeasonTestFactory;

import java.sql.Timestamp;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


class GameSaveTrophyTest {

    @Test
    void withIncrementedTimes_normalCase_timesIncremented() {
        // Arrange
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        Trophy trophy = new Trophy(1, "Test Trophy", "Description");
        Integer bestPlace = 2;
        int times = 3;
        GameSave gameSave = GameSaveTestFactory.create();
        GameSaveSeason firstSeason = SeasonTestFactory.createGameSaveSeason(2024, gameSave);
        Timestamp createdAt = new Timestamp(System.currentTimeMillis() - 1000);
        Timestamp updatedAt = new Timestamp(System.currentTimeMillis() - 1000);

        GameSaveTrophy trophyRecord = new GameSaveTrophy(id, gameSaveId, trophy, bestPlace, times, firstSeason, createdAt, updatedAt);

        // Act
        GameSaveTrophy result = trophyRecord.withIncrementedTimes();

        // Assert
        assertEquals(times + 1, result.times());
        assertEquals(bestPlace, result.bestPlace());
        assertEquals(id, result.id());
        assertEquals(gameSaveId, result.gameSaveId());
        assertEquals(trophy, result.trophy());
        assertEquals(firstSeason, result.firstSeason());
        assertEquals(createdAt, result.createdAt());
        assertTrue(result.updatedAt().getTime() >= updatedAt.getTime());
    }

    @Test
    void withUpdatedBestPlace_newBestPlaceAndSeason_bestPlaceUpdatedAndTimesReset() {
        // Arrange
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        Trophy trophy = new Trophy(2, "Another Trophy", "Desc");
        Integer bestPlace = 5;
        Integer times = 7;
        GameSave gameSave = GameSaveTestFactory.create();
        GameSaveSeason oldSeason = SeasonTestFactory.createGameSaveSeason(2024, gameSave);
        GameSaveSeason newSeason = SeasonTestFactory.createGameSaveSeason(2025, gameSave);
        Timestamp createdAt = new Timestamp(System.currentTimeMillis() - 2000);
        Timestamp updatedAt = new Timestamp(System.currentTimeMillis() - 2000);

        GameSaveTrophy trophyRecord = new GameSaveTrophy(id, gameSaveId, trophy, bestPlace, times, oldSeason, createdAt, updatedAt);

        // Act
        GameSaveTrophy result = trophyRecord.withUpdatedBestPlace(1, newSeason);

        // Assert
        assertEquals(1, result.bestPlace());
        assertEquals(1, result.times());
        assertEquals(newSeason, result.firstSeason());
        assertEquals(id, result.id());
        assertEquals(gameSaveId, result.gameSaveId());
        assertEquals(trophy, result.trophy());
        assertEquals(createdAt, result.createdAt());
        assertTrue(result.updatedAt().getTime() >= updatedAt.getTime());
    }

    @Test
    void withIncrementedTimes_nullTimes_throwsException() {
        // Arrange
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        Trophy trophy = new Trophy(3, "Null Trophy", "Desc");
        Integer bestPlace = 1;
        GameSave gameSave = GameSaveTestFactory.create();
        GameSaveSeason firstSeason = SeasonTestFactory.createGameSaveSeason(2022, gameSave);
        Timestamp createdAt = new Timestamp(System.currentTimeMillis() - 3000);
        Timestamp updatedAt = new Timestamp(System.currentTimeMillis() - 3000);

        GameSaveTrophy trophyRecord = new GameSaveTrophy(id, gameSaveId, trophy, bestPlace, null, firstSeason, createdAt, updatedAt);

        // Act & Assert
        assertThrows(NullPointerException.class, trophyRecord::withIncrementedTimes);
    }

    @Test
    void withUpdatedBestPlace_nullSeason_newSeasonSet() {
        // Arrange
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        Trophy trophy = new Trophy(4, "Null Season Trophy", "Desc");
        Integer bestPlace = 10;
        Integer times = 2;
        GameSave gameSave = GameSaveTestFactory.create();
        GameSaveSeason newSeason = SeasonTestFactory.createGameSaveSeason(2025, gameSave);
        Timestamp createdAt = new Timestamp(System.currentTimeMillis() - 4000);
        Timestamp updatedAt = new Timestamp(System.currentTimeMillis() - 4000);

        GameSaveTrophy trophyRecord = new GameSaveTrophy(id, gameSaveId, trophy, bestPlace, times, null, createdAt, updatedAt);

        // Act
        GameSaveTrophy result = trophyRecord.withUpdatedBestPlace(5, newSeason);

        // Assert
        assertEquals(5, result.bestPlace());
        assertEquals(1, result.times());
        assertEquals(newSeason, result.firstSeason());
    }
}
