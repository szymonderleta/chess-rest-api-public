package pl.derleta.chess.repository.game.save;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementEntity;
import pl.derleta.chess.domain.entity.view.VAchievementProgressEntity;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;


@ActiveProfiles("test")
@SpringBootTest
class GameSaveAchievementRepositoryTest {

    @Autowired
    private GameSaveAchievementRepository repository;

    private final UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private final Integer typeId = 1;

    @Test
    @Transactional
    void getByGameSaveIdAndTypeId_existingRecord_returnsAchievements() {
        // Arrange

        // Act
        List<GameSaveAchievementEntity> result = repository.findByGameSaveIdAndTypeId(gameSaveId, typeId);

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(10)
                .allSatisfy(achievement -> {
                    assertThat(achievement.getId()).isNotNull();
                    assertThat(achievement.getId().getGameSaveId())
                            .isEqualTo(gameSaveId);
                    assertThat(achievement.getScore()).isNotNull();
                    assertThat(achievement.getLevel()).isPositive();
                    assertThat(achievement.getToNextLevel()).isNotNull();
                    assertThat(achievement.getCreatedAt()).isNotNull();
                    assertThat(achievement.getUpdatedAt()).isNotNull();
                });

        assertThat(result)
                .extracting(GameSaveAchievementEntity::getScore)
                .containsExactlyInAnyOrder(
                        45.23, 78.91, 12.34, 156.78, 230.45,
                        67.89, 189.12, 34.56, 278.34, 92.67
                );

        assertThat(result)
                .extracting(GameSaveAchievementEntity::getLevel)
                .containsExactlyInAnyOrder(2, 3, 1, 4, 5, 2, 4, 1, 5, 3);

        assertThat(result)
                .extracting(GameSaveAchievementEntity::getToNextLevel)
                .containsExactlyInAnyOrder(
                        120.5, 85.75, 200.0, 42.3, 0.0,
                        110.25, 35.75, 180.9, 0.0, 75.4
                );
    }

    @Test
    @Transactional
    void getByGameSaveIdAndTypeId_verifyMaxScore() {
        // Act
        List<GameSaveAchievementEntity> result = repository.findByGameSaveIdAndTypeId(gameSaveId, typeId);

        // Assert
        assertThat(result)
                .isNotEmpty()
                .extracting(GameSaveAchievementEntity::getScore)
                .contains(278.34);
    }

    @Test
    @Transactional
    void getByGameSaveIdAndTypeId_verifyMaxLevel() {
        // Act
        List<GameSaveAchievementEntity> result = repository.findByGameSaveIdAndTypeId(gameSaveId, typeId);

        // Assert
        assertThat(result)
                .isNotEmpty()
                .extracting(GameSaveAchievementEntity::getLevel)
                .contains(5);
    }

    @Test
    @Transactional
    void getByGameSaveIdAndTypeId_verifyZeroToNextLevel() {
        // Act
        List<GameSaveAchievementEntity> result = repository.findByGameSaveIdAndTypeId(gameSaveId, typeId);

        // Assert
        assertThat(result)
                .filteredOn(achievement -> achievement.getToNextLevel() == 0.0)
                .hasSize(2);
    }

    @Test
    @Transactional
    void getByGameSaveIdAndTypeId_nonExistingRecord_returnsEmptyList() {
        // Arrange
        UUID nonExistentGameSaveId = UUID.randomUUID();
        Integer nonExistentTypeId = 999;

        // Act
        List<GameSaveAchievementEntity> result = repository.findByGameSaveIdAndTypeId(nonExistentGameSaveId, nonExistentTypeId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void getByGameSaveIdAndTypeId_nullGameSaveId_returnsEmptyList() {
        // Act
        List<GameSaveAchievementEntity> result = repository.findByGameSaveIdAndTypeId(null, typeId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void getByGameSaveIdAndTypeId_nullTypeId_returnsEmptyList() {
        // Act
        List<GameSaveAchievementEntity> result = repository.findByGameSaveIdAndTypeId(gameSaveId, null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findProgressByGameSaveId_existingGameSave_returnsProgress() {
        // Act
        VAchievementProgressEntity result = repository.findProgressByGameSaveId(gameSaveId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getGameSaveId()).isEqualTo(gameSaveId);
        assertThat(result.getTotalPoints()).isEqualTo(30);
        assertThat(result.getTotalAchievements()).isEqualTo(100);
        assertThat(result.getCalculatedProgress()).isEqualByComparingTo(new BigDecimal("6.00"));
    }

    @Test
    @Transactional
    void findProgressByGameSaveId_nonExistingGameSave_returnsNull() {
        // Arrange
        final UUID nonExistingId = UUID.randomUUID();

        // Act
        VAchievementProgressEntity result = repository.findProgressByGameSaveId(nonExistingId);

        // Assert
        assertThat(result).isNull();
    }

    @Test
    @Transactional
    void findProgressByGameSaveId_nullGameSaveId_returnsNull() {
        // Act
        VAchievementProgressEntity result = repository.findProgressByGameSaveId(null);

        // Assert
        assertThat(result).isNull();
    }

    @Test
    void findAllByGameSaveId_existingId_returnsSortedAchievements() {
        // Act
        List<GameSaveAchievementEntity> result = repository.findAllByGameSaveId(gameSaveId);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).isSortedAccordingTo(
                Comparator.comparing(a -> a.getAchievement().getId())
        );
        assertThat(result).allSatisfy(achievement ->
                assertThat(achievement.getId().getGameSaveId()).isEqualTo(gameSaveId)
        );
    }

    @Test
    void findAllByGameSaveId_nonExistingId_returnsEmptyList() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();

        // Act
        List<GameSaveAchievementEntity> result = repository.findAllByGameSaveId(nonExistentId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void findAllByGameSaveId_nullId_returnsEmptyList() {
        // Act
        List<GameSaveAchievementEntity> result = repository.findAllByGameSaveId(null);

        // Assert
        assertThat(result).isEmpty();
    }

}
