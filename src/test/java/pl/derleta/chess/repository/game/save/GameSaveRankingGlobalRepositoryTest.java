package pl.derleta.chess.repository.game.save;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingGlobalEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;


@ActiveProfiles("test")
@SpringBootTest
class GameSaveRankingGlobalRepositoryTest {

    @Autowired
    private GameSaveRankingGlobalRepository repository;

    private final UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

    @Test
    @Transactional
    void findPageByGameSaveId_validData_shouldReturnPaginatedResults() {
        // Arrange
        PageRequest firstPage = PageRequest.of(0, 5, Sort.by("position").ascending());
        PageRequest secondPage = PageRequest.of(1, 5, Sort.by("position").ascending());

        // Act
        Page<GameSaveRankingGlobalEntity> firstPageResult = repository.findPageByGameSaveId(gameSaveId, firstPage);
        Page<GameSaveRankingGlobalEntity> secondPageResult = repository.findPageByGameSaveId(gameSaveId, secondPage);

        // Assert
        assertThat(firstPageResult)
                .isNotNull()
                .hasSize(5);

        assertThat(secondPageResult)
                .isNotNull()
                .hasSize(5);

        assertThat(firstPageResult.getContent())
                .extracting(GameSaveRankingGlobalEntity::getPosition)
                .containsExactly(101, 102, 103, 104, 105);

        assertThat(secondPageResult.getContent())
                .extracting(GameSaveRankingGlobalEntity::getPosition)
                .containsExactly(106, 107, 108, 109, 110);

        assertThat(firstPageResult.getTotalElements()).isEqualTo(10);
        assertThat(firstPageResult.getTotalPages()).isEqualTo(2);
        assertThat(firstPageResult.getNumber()).isEqualTo(0);
        assertThat(secondPageResult.getNumber()).isEqualTo(1);
    }

    @Test
    @Transactional
    void findPageByGameSaveId_withCustomPageSize_shouldReturnCorrectResults() {
        // Arrange
        PageRequest pageRequest = PageRequest.of(0, 3, Sort.by("position").ascending());

        // Act
        Page<GameSaveRankingGlobalEntity> result = repository.findPageByGameSaveId(gameSaveId, pageRequest);

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(3);

        assertThat(result.getContent())
                .extracting(GameSaveRankingGlobalEntity::getPosition)
                .containsExactly(101, 102, 103);

        assertThat(result.getTotalElements()).isEqualTo(10);
        assertThat(result.getTotalPages()).isEqualTo(4);
    }

    @Test
    @Transactional
    void findPageByGameSaveId_withInvalidGameSaveId_returnsEmptyPage() {
        // Arrange
        UUID invalidGameSaveId = UUID.randomUUID();
        PageRequest pageRequest = PageRequest.of(0, 5);

        // Act
        Page<GameSaveRankingGlobalEntity> result = repository.findPageByGameSaveId(invalidGameSaveId, pageRequest);

        // Assert
        assertThat(result)
                .isNotNull()
                .isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }

    @Test
    @Transactional
    void findPageByGameSaveId_withDifferentSorting_returnsCorrectData() {
        // Arrange
        PageRequest byPoints = PageRequest.of(0, 5, Sort.by("points").descending());
        PageRequest byWinRatio = PageRequest.of(0, 5, Sort.by("winRatio").descending());
        PageRequest byWins = PageRequest.of(0, 5, Sort.by("wins").descending());

        // Act
        Page<GameSaveRankingGlobalEntity> pointsResult = repository.findPageByGameSaveId(gameSaveId, byPoints);
        Page<GameSaveRankingGlobalEntity> winRatioResult = repository.findPageByGameSaveId(gameSaveId, byWinRatio);
        Page<GameSaveRankingGlobalEntity> winsResult = repository.findPageByGameSaveId(gameSaveId, byWins);

        // Assert
        assertThat(pointsResult.getContent())
                .extracting(GameSaveRankingGlobalEntity::getPoints)
                .containsExactly(2100, 1900, 1700, 1600, 1500);

        assertThat(winRatioResult.getContent())
                .extracting(GameSaveRankingGlobalEntity::getWinRatio)
                .containsExactly(1.0f, 1.0f, 1.0f, 1.0f, 0.0f);

        assertThat(winsResult.getContent())
                .extracting(GameSaveRankingGlobalEntity::getWins)
                .containsExactly(10, 9, 8, 7, 6);
    }

    @Test
    @Transactional
    void findPageByGameSaveId_withMultipleSortCriteria_returnsCorrectData() {
        // Arrange
        Sort multiSort = Sort.by("points").descending()
                .and(Sort.by("winRatio").descending());
        PageRequest pageRequest = PageRequest.of(0, 5, multiSort);

        // Act
        Page<GameSaveRankingGlobalEntity> result = repository.findPageByGameSaveId(gameSaveId, pageRequest);

        // Assert
        assertThat(result.getContent())
                .hasSize(5)
                .satisfies(content -> {
                    for (int i = 1; i < content.size(); i++) {
                        GameSaveRankingGlobalEntity previous = content.get(i - 1);
                        GameSaveRankingGlobalEntity current = content.get(i);

                        if (!previous.getPoints().equals(current.getPoints())) {
                            assertThat(previous.getPoints()).isGreaterThan(current.getPoints());
                        } else {
                            assertThat(previous.getWinRatio()).isGreaterThanOrEqualTo(current.getWinRatio());
                        }
                    }
                });
    }

    @Test
    @Transactional
    void findPageByGameSaveId_withPageSizeLargerThanTotalElements_returnsAllElements() {
        // Arrange
        PageRequest pageRequest = PageRequest.of(0, 20);

        // Act
        Page<GameSaveRankingGlobalEntity> result = repository.findPageByGameSaveId(gameSaveId, pageRequest);

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(10);
        assertThat(result.getTotalElements()).isEqualTo(10);
        assertThat(result.getTotalPages()).isEqualTo(1);
    }

    @Test
    @Transactional
    void findPageByGameSaveId_whenGameSaveIdIsNull_returnsEmptyPage() {
        // Arrange
        PageRequest pageRequest = PageRequest.of(0, 5);

        // Act
        Page<GameSaveRankingGlobalEntity> result = repository.findPageByGameSaveId(null, pageRequest);

        // Assert
        assertThat(result)
                .isNotNull()
                .isEmpty();
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.getTotalPages()).isZero();
    }

    @Test
    @Transactional
    void findPageByGameSaveId_whenSortIsNull_usesDefaultSort() {
        // Arrange
        PageRequest pageRequest = PageRequest.of(0, 5);

        // Act
        Page<GameSaveRankingGlobalEntity> result = repository.findPageByGameSaveId(gameSaveId, pageRequest);

        // Assert
        assertThat(result)
                .isNotNull()
                .isNotEmpty();

        assertThat(result.getContent())
                .extracting(GameSaveRankingGlobalEntity::getPosition)
                .isSorted();
    }

    @Test
    @Transactional
    void findPageByGameSaveId_whenPageSizeIsZero_throwsIllegalArgumentException() {
        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> PageRequest.of(0, 0),
                "Page size must not be less than one"
        );
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerId_validData_shouldReturnEntity() {
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");

        Optional<GameSaveRankingGlobalEntity> result = repository.findByGameSaveIdAndPlayerId(gameSaveId, playerId);

        assertThat(result)
                .isPresent()
                .get()
                .extracting(e -> e.getGameSavePlayer().getId())
                .isEqualTo(playerId);
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerId_invalidGameSaveId_shouldReturnEmpty() {
        UUID invalidGameSaveId = UUID.randomUUID();
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");

        Optional<GameSaveRankingGlobalEntity> result = repository.findByGameSaveIdAndPlayerId(invalidGameSaveId, playerId);

        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerId_invalidPlayerId_shouldReturnEmpty() {
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID invalidPlayerId = UUID.randomUUID();

        Optional<GameSaveRankingGlobalEntity> result = repository.findByGameSaveIdAndPlayerId(gameSaveId, invalidPlayerId);

        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerId_nullParameters_shouldReturnEmpty() {
        Optional<GameSaveRankingGlobalEntity> result = repository.findByGameSaveIdAndPlayerId(null, null);

        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllByGameSaveId_existingId_returnsEntityList() {
        // Arrange
        UUID existingGameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

        // Act
        List<GameSaveRankingGlobalEntity> result = repository.findAllByGameSaveId(existingGameSaveId);

        // Assert
        assertThat(result)
                .isNotNull()
                .isNotEmpty();
        assertThat(result)
                .extracting(GameSaveRankingGlobalEntity::getGameSaveId)
                .containsOnly(existingGameSaveId);
    }

    @Test
    @Transactional
    void findAllByGameSaveId_nonExistingId_returnsEmptyList() {
        // Arrange
        UUID nonExistingId = UUID.randomUUID();

        // Act
        List<GameSaveRankingGlobalEntity> result = repository.findAllByGameSaveId(nonExistingId);

        // Assert
        assertThat(result).isEmpty();
    }

}
