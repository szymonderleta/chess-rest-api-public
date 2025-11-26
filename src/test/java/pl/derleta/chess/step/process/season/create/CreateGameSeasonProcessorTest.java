package pl.derleta.chess.step.process.season.create;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.reference.Ranking;
import pl.derleta.chess.step.base.factory.StatusFactory;
import pl.derleta.chess.domain.raw.GameSaveSeasonRaw;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSavePlayerProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveSeasonProcessProvider;
import pl.derleta.chess.step.service.raw.game.RawGameSaveSeasonProcessUpdater;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CreateGameSeasonProcessorTest {

    private final RawGameSaveSeasonProcessUpdater updater = mock(RawGameSaveSeasonProcessUpdater.class);
    private final CreateGameSeasonProcessor processor = new CreateGameSeasonProcessor(updater);

    @Test
    void processItem_previousSeasonExists_usesPreviousYearPlusOne() {
        // Arrange
        UUID gsId = UUID.randomUUID();
        GameSave gameSave = new GameSave(
                gsId,
                "gs",
                gsId,
                1L,
                StatusFactory.IN_PROGRESS,
                new Date(System.currentTimeMillis()),
                2024,
                1,
                null,
                0.0f,
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );
        GameSaveSeason previous = new GameSaveSeason(
                UUID.randomUUID(),
                gameSave,
                "Season 2025",
                StatusFactory.IN_PROGRESS,
                2025,
                new Ranking(2025, "R"),
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameSavePlayerProcessProvider.class, gameSave,
                GameSaveSeasonProcessProvider.class, previous
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act
        GameSaveSeasonRaw raw = processor.processItem(dataMap, resultMap);

        // Assert
        assertNotNull(raw);
        assertEquals(gsId, raw.gameSaveId());
        assertEquals(2026, raw.year());
        assertEquals("Season 2026", raw.name());
    }

    @Test
    void processItem_nullPreviousSeason_throwsIllegalArgumentException() {
        // Arrange
        UUID gsId = UUID.randomUUID();
        GameSave gameSave = new GameSave(
                gsId,
                "gs",
                gsId,
                1L,
                StatusFactory.IN_PROGRESS,
                new Date(System.currentTimeMillis()),
                2024,
                1,
                null,
                0.0f,
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );

        java.util.HashMap<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        dataMap.put(GameSavePlayerProcessProvider.class, gameSave);
        dataMap.put(GameSaveSeasonProcessProvider.class, null);
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processItem(dataMap, resultMap));
    }

    @Test
    void processItem_missingGameSave_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processItem(dataMap, resultMap));
    }

    @Test
    void processItem_nullGameSave_throwsIllegalArgumentException() {
        // Arrange
        java.util.HashMap<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        dataMap.put(GameSavePlayerProcessProvider.class, null);
        dataMap.put(GameSaveSeasonProcessProvider.class, null);
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processItem(dataMap, resultMap));
    }
}
