package pl.derleta.chess.repository.game.save;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementCounterEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


@ActiveProfiles("test")
@SpringBootTest
class GameSaveAchievementCounterRepositoryTest {

    @Autowired
    private GameSaveAchievementCounterRepository repository;

    @Test
    @Transactional
    void findByGameSaveIdAndTypeId_entityExists_returnsEntity() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        Integer achievementId = 56;

        // Act
        Optional<GameSaveAchievementCounterEntity> result = repository.findByGameSaveIdAndTypeId(gameSaveId, achievementId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(3, result.get().getValue());
        assertEquals(gameSaveId, result.get().getId().getGameSaveId());
        assertEquals(achievementId, result.get().getId().getAchievementId());
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTypeId_entityDoesNotExist_returnsEmpty() {
        // Act
        Optional<GameSaveAchievementCounterEntity> result = repository.findByGameSaveIdAndTypeId(
                UUID.randomUUID(), 999);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    @Transactional
    void findByGameSaveId_entitiesExist_returnsList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

        // Act
        List<GameSaveAchievementCounterEntity> result = repository.findByGameSaveId(gameSaveId);

        // Assert
        assertEquals(3, result.size());
        assertEquals(1, result.get(0).getId().getAchievementId());
        assertEquals(2, result.get(1).getId().getAchievementId());
    }

    @Test
    @Transactional
    void findByGameSaveId_noEntities_returnsEmptyList() {
        // Act
        List<GameSaveAchievementCounterEntity> result = repository.findByGameSaveId(UUID.randomUUID());

        // Assert
        assertTrue(result.isEmpty());
    }

}
