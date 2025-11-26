package pl.derleta.chess.mapper.game.save;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementCounterEntity;
import pl.derleta.chess.domain.entity.game.save.id.GameSaveAchievementCounterId;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;

import java.sql.Timestamp;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GameSaveAchievementCounterMapperTest {

    private final GameSaveAchievementCounterMapper mapper = new GameSaveAchievementCounterMapperImpl();

    @Test
    void toModel_validEntity_mapsCorrectly() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        int achievementId = 42;
        double value = 7;
        Timestamp createdAt = Timestamp.valueOf("2025-08-15 11:59:57");
        Timestamp updatedAt = Timestamp.valueOf("2025-08-15 11:59:57");

        GameSaveAchievementCounterId id = new GameSaveAchievementCounterId();
        id.setGameSaveId(gameSaveId);
        id.setAchievementId(achievementId);

        GameSaveAchievementCounterEntity entity = new GameSaveAchievementCounterEntity();
        entity.setId(id);
        entity.setValue(value);
        entity.setCreatedAt(createdAt);
        entity.setUpdatedAt(updatedAt);

        // Act
        GameSaveAchievementCounter model = mapper.toModel(entity);

        // Assert
        assertThat(model).isNotNull();
        assertThat(model.gameSaveId()).isEqualTo(gameSaveId);
        assertThat(model.achievementId()).isEqualTo(achievementId);
        assertThat(model.value()).isEqualTo(value);
        assertThat(model.createdAt()).isEqualTo(createdAt);
        assertThat(model.updatedAt()).isEqualTo(updatedAt);
    }

    @Test
    void toEntity_validModel_mapsCorrectly() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        int achievementId = 56;
        double value = 3;
        Timestamp createdAt = Timestamp.valueOf("2025-08-15 11:59:57");
        Timestamp updatedAt = Timestamp.valueOf("2025-08-15 11:59:57");

        GameSaveAchievementCounter model = new GameSaveAchievementCounter(
                achievementId,
                gameSaveId,
                value,
                createdAt,
                updatedAt
        );

        // Act
        GameSaveAchievementCounterEntity entity = mapper.toEntity(model);

        // Assert
        assertThat(entity).isNotNull();
        assertThat(entity.getId().getGameSaveId()).isEqualTo(gameSaveId);
        assertThat(entity.getId().getAchievementId()).isEqualTo(achievementId);
        assertThat(entity.getValue()).isEqualTo(value);
        assertThat(entity.getCreatedAt()).isEqualTo(createdAt);
        assertThat(entity.getUpdatedAt()).isEqualTo(updatedAt);
    }

}
