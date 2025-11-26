package pl.derleta.chess.domain.entity.game.save;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.id.GameSaveAchievementCounterId;

import java.sql.Timestamp;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class GameSaveAchievementCounterEntityTests {

    @Test
    void entity_withValidData_shouldHaveCorrectValues() {
        // Arrange
        GameSaveAchievementCounterId id = new GameSaveAchievementCounterId();
        id.setAchievementId(1);
        id.setGameSaveId(UUID.randomUUID());
        Double value = 10.5;
        Timestamp now = new Timestamp(System.currentTimeMillis());

        // Act
        GameSaveAchievementCounterEntity entity = new GameSaveAchievementCounterEntity();
        entity.setId(id);
        entity.setValue(value);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        // Assert
        Assertions.assertEquals(id, entity.getId());
        Assertions.assertEquals(value, entity.getValue());
        Assertions.assertEquals(now, entity.getCreatedAt());
        Assertions.assertEquals(now, entity.getUpdatedAt());
    }

    @Test
    void entity_withNullId_shouldAllowNullId() {
        // Arrange
        GameSaveAchievementCounterEntity entity = new GameSaveAchievementCounterEntity();

        // Act & Assert
        Assertions.assertNull(entity.getId());
    }

    @Test
    void entity_withNullValue_shouldAllowNullValue() {
        // Arrange
        GameSaveAchievementCounterEntity entity = new GameSaveAchievementCounterEntity();

        // Act & Assert
        Assertions.assertNull(entity.getValue());
    }

    @Test
    void entity_withNullTimestamps_shouldAllowNull() {
        // Arrange
        GameSaveAchievementCounterEntity entity = new GameSaveAchievementCounterEntity();

        // Act
        entity.setCreatedAt(null);
        entity.setUpdatedAt(null);

        // Assert
        Assertions.assertNull(entity.getCreatedAt());
        Assertions.assertNull(entity.getUpdatedAt());
    }
}
