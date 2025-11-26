package pl.derleta.chess.step.base.domain.model;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;


class MonthAchievementModelTest {

    private static final UUID GAME_SAVE_ID = UUID.randomUUID();
    private static final Timestamp TIMESTAMP = new Timestamp(System.currentTimeMillis());

    private GameSaveAchievementCounter createCounter(int achievementId, double value) {
        return new GameSaveAchievementCounter(achievementId, GAME_SAVE_ID, value, TIMESTAMP, TIMESTAMP);
    }

    @Test
    void getCounterValue_existingCounter_returnsValue() {
        // Arrange
        int counterId = 1;
        double expectedValue = 42.5;

        GameSaveAchievementCounter counter = createCounter(counterId, expectedValue);
        List<GameSaveAchievementCounter> counters = List.of(counter);

        MonthAchievementModel model = new MonthAchievementModel(
            mock(GameSave.class),
            List.of(),
            mock(GameSaveRankingHistory.class),
            List.of(),
            counters
        );

        // Act
        double result = model.getCounterValue(counterId);

        // Assert
        assertEquals(expectedValue, result);
    }

    @Test
    void getCounterValue_multipleCounters_returnsCorrectValue() {
        // Arrange
        int targetCounterId = 2;
        double expectedValue = 100.0;

        List<GameSaveAchievementCounter> counters = List.of(
            createCounter(1, 50.0),
            createCounter(targetCounterId, expectedValue),
            createCounter(3, 75.0)
        );

        MonthAchievementModel model = new MonthAchievementModel(
            mock(GameSave.class),
            List.of(),
            mock(GameSaveRankingHistory.class),
            List.of(),
            counters
        );

        // Act
        double result = model.getCounterValue(targetCounterId);

        // Assert
        assertEquals(expectedValue, result);
    }

    @Test
    void getCounterValue_nonExistingCounter_throwsNullPointerException() {
        // Arrange
        int nonExistingCounterId = 999;

        List<GameSaveAchievementCounter> counters = List.of(
            createCounter(1, 50.0),
            createCounter(2, 100.0)
        );

        MonthAchievementModel model = new MonthAchievementModel(
            mock(GameSave.class),
            List.of(),
            mock(GameSaveRankingHistory.class),
            List.of(),
            counters
        );

        // Act & Assert
        assertThrows(NullPointerException.class, () -> model.getCounterValue(nonExistingCounterId));
    }

    @Test
    void getCounterValue_emptyCountersList_throwsNullPointerException() {
        // Arrange
        MonthAchievementModel model = new MonthAchievementModel(
            mock(GameSave.class),
            List.of(),
            mock(GameSaveRankingHistory.class),
            List.of(),
            List.of()
        );

        // Act & Assert
        assertThrows(NullPointerException.class, () -> model.getCounterValue(1));
    }

    @Test
    void getCounterValue_zeroValue_returnsZero() {
        // Arrange
        int counterId = 1;
        double expectedValue = 0.0;

        GameSaveAchievementCounter counter = createCounter(counterId, expectedValue);
        List<GameSaveAchievementCounter> counters = List.of(counter);

        MonthAchievementModel model = new MonthAchievementModel(
            mock(GameSave.class),
            List.of(),
            mock(GameSaveRankingHistory.class),
            List.of(),
            counters
        );

        // Act
        double result = model.getCounterValue(counterId);

        // Assert
        assertEquals(expectedValue, result);
    }

    @Test
    void getCounterValue_negativeValue_returnsNegativeValue() {
        // Arrange
        int counterId = 1;
        double expectedValue = -15.5;

        GameSaveAchievementCounter counter = createCounter(counterId, expectedValue);
        List<GameSaveAchievementCounter> counters = List.of(counter);

        MonthAchievementModel model = new MonthAchievementModel(
            mock(GameSave.class),
            List.of(),
            mock(GameSaveRankingHistory.class),
            List.of(),
            counters
        );

        // Act
        double result = model.getCounterValue(counterId);

        // Assert
        assertEquals(expectedValue, result);
    }
}
