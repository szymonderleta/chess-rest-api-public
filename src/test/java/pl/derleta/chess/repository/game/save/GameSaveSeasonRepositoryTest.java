package pl.derleta.chess.repository.game.save;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.game.save.GameSaveSeasonEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;


@ActiveProfiles("test")
@SpringBootTest
class GameSaveSeasonRepositoryTest {

    @Autowired
    private GameSaveSeasonRepository repository;

    private final UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

    @Test
    @Transactional
    void findLastTenByGameSaveId_shouldReturnOrderedResults() {
        // Act
        List<GameSaveSeasonEntity> results = repository.findLastTenByGameSaveId(gameSaveId);

        // Assert
        assertThat(results)
                .isNotEmpty()
                .hasSize(2)
                .extracting(GameSaveSeasonEntity::getYear)
                .containsExactly(2024, 2023);
    }

    @Test
    @Transactional
    void findLastTenByGameSaveId_withInvalidId_shouldReturnEmptyList() {
        // Arrange
        UUID invalidId = UUID.randomUUID();

        // Act
        List<GameSaveSeasonEntity> results = repository.findLastTenByGameSaveId(invalidId);

        // Assert
        assertThat(results).isEmpty();
    }

    @Test
    @Transactional
    void findLastTenByGameSaveId_withNullId_shouldReturnEmptyList() {
        // Act
        List<GameSaveSeasonEntity> results = repository.findLastTenByGameSaveId(null);

        // Assert
        assertThat(results).isEmpty();
    }

    @Test
    @Transactional
    void findLastTenByGameSaveId_shouldReturnCorrectData() {
        // Act
        List<GameSaveSeasonEntity> results = repository.findLastTenByGameSaveId(gameSaveId);

        // Assert
        assertThat(results)
                .isNotEmpty()
                .allSatisfy(entity -> {
                    assertThat(entity.getGameSave().getId()).isEqualTo(gameSaveId);
                    assertThat(entity.getName()).contains("Season");
                    assertThat(entity.getCreatedAt()).isNotNull();
                    assertThat(entity.getUpdatedAt()).isNotNull();
                });
    }

    @Test
    @Transactional
    void findLastTenByGameSaveId_shouldLimitToTenResults() {
        // Act
        List<GameSaveSeasonEntity> results = repository.findLastTenByGameSaveId(gameSaveId);

        // Assert
        assertThat(results)
                .isNotEmpty()
                .hasSizeLessThanOrEqualTo(10);
    }

    @Test
    @Transactional
    void findSeasonIdByGameSaveIdAndRankingId_validParameters_returnsCorrectUUID() {
        // Arrange
        UUID expectedSeasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        Integer rankingId = 2024;

        // Act
        UUID result = repository.findSeasonIdByGameSaveIdAndRankingId(gameSaveId, rankingId);

        // Assert
        assertThat(result).isEqualTo(expectedSeasonId);
    }

    @Test
    @Transactional
    void findSeasonIdByGameSaveIdAndRankingId_invalidGameSaveId_returnsNull() {
        // Arrange
        UUID invalidGameSaveId = UUID.randomUUID();
        Integer rankingId = 1;

        // Act
        UUID result = repository.findSeasonIdByGameSaveIdAndRankingId(invalidGameSaveId, rankingId);

        // Assert
        assertThat(result).isNull();
    }

    @Test
    @Transactional
    void findSeasonIdByGameSaveIdAndRankingId_invalidRankingId_returnsNull() {
        // Arrange
        Integer nonExistentRankingId = 999;

        // Act
        UUID result = repository.findSeasonIdByGameSaveIdAndRankingId(gameSaveId, nonExistentRankingId);

        // Assert
        assertThat(result).isNull();
    }

    @Test
    @Transactional
    void findSeasonIdByGameSaveIdAndRankingId_nullGameSaveId_returnsNull() {
        // Arrange
        Integer rankingId = 1;

        // Act
        UUID result = repository.findSeasonIdByGameSaveIdAndRankingId(null, rankingId);

        // Assert
        assertThat(result).isNull();
    }

    @Test
    @Transactional
    void findSeasonIdByGameSaveIdAndRankingId_nullRankingId_returnsNull() {
        // Act
        UUID result = repository.findSeasonIdByGameSaveIdAndRankingId(gameSaveId, null);

        // Assert
        assertThat(result).isNull();
    }

    @Test
    @Transactional
    void findLastByGameSaveId_shouldReturnLatestSeason() {
        // Act
        GameSaveSeasonEntity result = repository.findLastByGameSaveId(gameSaveId).orElse(null);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(UUID.fromString("550e8400-e29b-41d4-a716-446655440000"));
        assertThat(result.getYear()).isEqualTo(2024);
        assertThat(result.getName()).isEqualTo("TEST 2024 Season");
    }

    @Test
    @Transactional
    void findLastByGameSaveId_withInvalidId_shouldReturnNull() {
        // Arrange
        UUID invalidId = UUID.randomUUID();

        // Act
        GameSaveSeasonEntity result = repository.findLastByGameSaveId(invalidId).orElse(null);

        // Assert
        assertThat(result).isNull();
    }

    @Test
    @Transactional
    void findLastByGameSaveId_withNullId_shouldReturnNull() {
        // Act
        GameSaveSeasonEntity result = repository.findLastByGameSaveId(null).orElse(null);

        // Assert
        assertThat(result).isNull();
    }

    @Test
    @Transactional
    void findLastByGameSaveIdAndStatus_shouldReturnLatestFinishedSeason() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        int finishedStatusId = 1;

        // Act
        Optional<GameSaveSeasonEntity> result = repository.findLastByGameSaveIdAndStatus(gameSaveId, finishedStatusId);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getYear()).isEqualTo(2024);
        assertThat(result.get().getStatus().getId()).isEqualTo(finishedStatusId);
    }

    @Test
    @Transactional
    void findLastByGameSaveIdAndStatus_withNoMatchingSeason_shouldReturnEmpty() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        int nonExistentStatusId = 999;

        // Act
        Optional<GameSaveSeasonEntity> result = repository.findLastByGameSaveIdAndStatus(gameSaveId, nonExistentStatusId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findLastByGameSaveIdAndStatus_withInvalidGameSaveId_shouldReturnEmpty() {
        // Arrange
        UUID invalidGameSaveId = UUID.randomUUID();
        int finishedStatusId = 1;

        // Act
        Optional<GameSaveSeasonEntity> result = repository.findLastByGameSaveIdAndStatus(invalidGameSaveId, finishedStatusId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findLastByGameSaveIdAndStatus_withNullGameSaveId_shouldReturnEmpty() {
        // Act
        Optional<GameSaveSeasonEntity> result = repository.findLastByGameSaveIdAndStatus(null, 1);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void countByGameSaveIdAndStatus_shouldReturnCorrectCount() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        int statusId = 1;

        // Act
        int count = repository.countByGameSaveIdAndStatus(gameSaveId, statusId);

        // Assert
        assertThat(count).isEqualTo(2);
    }

    @Test
    @Transactional
    void countByGameSaveIdAndStatus_withInvalidGameSaveId_shouldReturnZero() {
        // Arrange
        UUID invalidGameSaveId = UUID.randomUUID();
        int statusId = 1;

        // Act
        int count = repository.countByGameSaveIdAndStatus(invalidGameSaveId, statusId);

        // Assert
        assertThat(count).isZero();
    }

    @Test
    @Transactional
    void countByGameSaveIdAndStatus_withInvalidStatusId_shouldReturnZero() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        int invalidStatusId = 999;

        // Act
        int count = repository.countByGameSaveIdAndStatus(gameSaveId, invalidStatusId);

        // Assert
        assertThat(count).isZero();
    }

    @Test
    @Transactional
    void countByGameSaveIdAndStatus_withNullGameSaveId_shouldReturnZero() {
        // Act
        int count = repository.countByGameSaveIdAndStatus(null, 1);

        // Assert
        assertThat(count).isZero();
    }

}
