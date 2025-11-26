package pl.derleta.chess.repository.game.save;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingSeasonEntity;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;


@ActiveProfiles("test")
@SpringBootTest
class GameSaveRankingSeasonRepositoryTest {

    @Autowired
    private GameSaveRankingSeasonRepository repository;

    private final UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private final Integer rankingId = 2025;

    @Test
    @Transactional
    void findPageByGameSaveIdAndRankingId_validData_shouldReturnPaginatedResults() {
        // Arrange
        PageRequest firstPage = PageRequest.of(0, 5, Sort.by("position").ascending());
        PageRequest secondPage = PageRequest.of(1, 5, Sort.by("position").ascending());

        // Act
        Page<GameSaveRankingSeasonEntity> firstPageResult = repository.findPageByGameSaveIdAndRankingId(gameSaveId, rankingId, firstPage);
        Page<GameSaveRankingSeasonEntity> secondPageResult = repository.findPageByGameSaveIdAndRankingId(gameSaveId, rankingId, secondPage);

        // Assert
        assertThat(firstPageResult)
                .isNotNull()
                .hasSize(5);

        assertThat(secondPageResult)
                .isNotNull()
                .hasSize(5);

        assertThat(firstPageResult.getContent())
                .extracting(GameSaveRankingSeasonEntity::getPosition)
                .containsExactly(101, 102, 103, 104, 105);

        assertThat(secondPageResult.getContent())
                .extracting(GameSaveRankingSeasonEntity::getPosition)
                .containsExactly(106, 107, 108, 109, 110);

        assertThat(firstPageResult.getTotalElements()).isEqualTo(10);
        assertThat(firstPageResult.getTotalPages()).isEqualTo(2);
        assertThat(firstPageResult.getNumber()).isEqualTo(0);
        assertThat(secondPageResult.getNumber()).isEqualTo(1);
    }

    @Test
    @Transactional
    void findPageByGameSaveIdAndRankingId_withCustomPageSize_shouldReturnCorrectResults() {
        // Arrange
        PageRequest pageRequest = PageRequest.of(0, 3, Sort.by("position").ascending());

        // Act
        Page<GameSaveRankingSeasonEntity> result = repository.findPageByGameSaveIdAndRankingId(gameSaveId, rankingId, pageRequest);

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(3);

        assertThat(result.getContent())
                .extracting(GameSaveRankingSeasonEntity::getPosition)
                .containsExactly(101, 102, 103);

        assertThat(result.getTotalElements()).isEqualTo(10);
        assertThat(result.getTotalPages()).isEqualTo(4);
    }

    @Test
    @Transactional
    void findPageByGameSaveIdAndRankingId_withInvalidGameSaveId_returnsEmptyPage() {
        // Arrange
        UUID invalidGameSaveId = UUID.randomUUID();
        PageRequest pageRequest = PageRequest.of(0, 5);

        // Act
        Page<GameSaveRankingSeasonEntity> result = repository.findPageByGameSaveIdAndRankingId(invalidGameSaveId, rankingId, pageRequest);

        // Assert
        assertThat(result)
                .isNotNull()
                .isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }

    @Test
    @Transactional
    void findPageByGameSaveIdAndRankingId_withDifferentSorting_returnsCorrectData() {
        // Arrange
        PageRequest byPoints = PageRequest.of(0, 5, Sort.by("points").descending());
        PageRequest byWinRatio = PageRequest.of(0, 5, Sort.by("winRatio").descending());
        PageRequest byWins = PageRequest.of(0, 5, Sort.by("wins").descending());

        // Act
        Page<GameSaveRankingSeasonEntity> pointsResult = repository.findPageByGameSaveIdAndRankingId(gameSaveId, rankingId, byPoints);
        Page<GameSaveRankingSeasonEntity> winRatioResult = repository.findPageByGameSaveIdAndRankingId(gameSaveId, rankingId, byWinRatio);
        Page<GameSaveRankingSeasonEntity> winsResult = repository.findPageByGameSaveIdAndRankingId(gameSaveId, rankingId, byWins);

        // Assert
        assertThat(pointsResult.getContent())
                .extracting(GameSaveRankingSeasonEntity::getPoints)
                .containsExactly(2100, 1900, 1700, 1600, 1500);

        assertThat(winRatioResult.getContent())
                .extracting(GameSaveRankingSeasonEntity::getWinRatio)
                .containsExactly(1.0f, 1.0f, 1.0f, 1.0f, 0.0f);

        assertThat(winsResult.getContent())
                .extracting(GameSaveRankingSeasonEntity::getWins)
                .containsExactly(10, 9, 8, 7, 6);
    }

    @Test
    @Transactional
    void findPageByGameSaveIdAndRankingId_withMultipleSortCriteria_returnsCorrectData() {
        // Arrange
        Sort multiSort = Sort.by("points").descending()
                .and(Sort.by("winRatio").descending());
        PageRequest pageRequest = PageRequest.of(0, 5, multiSort);

        // Act
        Page<GameSaveRankingSeasonEntity> result = repository.findPageByGameSaveIdAndRankingId(gameSaveId, rankingId, pageRequest);

        // Assert
        assertThat(result.getContent())
                .hasSize(5)
                .satisfies(content -> {
                    for (int i = 1; i < content.size(); i++) {
                        GameSaveRankingSeasonEntity previous = content.get(i - 1);
                        GameSaveRankingSeasonEntity current = content.get(i);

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
    void findPageByGameSaveIdAndRankingId_withPageSizeLargerThanTotalElements_returnsAllElements() {
        // Arrange
        PageRequest pageRequest = PageRequest.of(0, 20);

        // Act
        Page<GameSaveRankingSeasonEntity> result = repository.findPageByGameSaveIdAndRankingId(gameSaveId, rankingId, pageRequest);

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(10);
        assertThat(result.getTotalElements()).isEqualTo(10);
        assertThat(result.getTotalPages()).isEqualTo(1);
    }

    @Test
    @Transactional
    void findPageByGameSaveIdAndRankingId_whenGameSaveIdIsNull_returnsEmptyPage() {
        // Arrange
        PageRequest pageRequest = PageRequest.of(0, 5);

        // Act
        Page<GameSaveRankingSeasonEntity> result = repository.findPageByGameSaveIdAndRankingId(null, rankingId, pageRequest);

        // Assert
        assertThat(result)
                .isNotNull()
                .isEmpty();
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.getTotalPages()).isZero();
    }

    @Test
    @Transactional
    void findPageByGameSaveIdAndRankingId_whenSortIsNull_usesDefaultSort() {
        // Arrange
        PageRequest pageRequest = PageRequest.of(0, 5);

        // Act
        Page<GameSaveRankingSeasonEntity> result = repository.findPageByGameSaveIdAndRankingId(gameSaveId, rankingId, pageRequest);

        // Assert
        assertThat(result)
                .isNotNull()
                .isNotEmpty();

        assertThat(result.getContent())
                .extracting(GameSaveRankingSeasonEntity::getPosition)
                .isSorted();
    }

    @Test
    @Transactional
    void findPageByGameSaveIdAndRankingId_whenPageSizeIsZero_throwsIllegalArgumentException() {
        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> PageRequest.of(0, 0),
                "Page size must not be less than one"
        );
    }

    @Test
    @Transactional
    void findPageByGameSaveIdAndPlayerId_validData_shouldReturnPaginatedResults() {
        // Arrange
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        PageRequest firstPage = PageRequest.of(0, 5);
        PageRequest secondPage = PageRequest.of(1, 1);

        // Act
        Page<GameSaveRankingSeasonEntity> firstPageResult = repository.findPageByGameSaveIdAndPlayerId(gameSaveId, playerId, firstPage);
        Page<GameSaveRankingSeasonEntity> secondPageResult = repository.findPageByGameSaveIdAndPlayerId(gameSaveId, playerId, secondPage);

        // Assert
        assertThat(firstPageResult)
                .isNotNull()
                .hasSize(2);

        assertThat(secondPageResult)
                .isNotNull()
                .hasSize(1);

        assertThat(firstPageResult.getContent())
                .extracting(entity -> entity.getGameSavePlayer().getId())
                .containsOnly(playerId);

        assertThat(firstPageResult.getContent())
                .extracting(GameSaveRankingSeasonEntity::getRankingId)
                .isSortedAccordingTo(Comparator.reverseOrder());

        assertThat(firstPageResult.getTotalElements()).isEqualTo(2);
        assertThat(firstPageResult.getTotalPages()).isEqualTo(1);
        assertThat(firstPageResult.getNumber()).isZero();
        assertThat(secondPageResult.getNumber()).isEqualTo(1);
    }

    @Test
    @Transactional
    void findPageByGameSaveIdAndPlayerId_withInvalidGameSaveId_returnsEmptyPage() {
        // Arrange
        UUID invalidGameSaveId = UUID.randomUUID();
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        PageRequest pageRequest = PageRequest.of(0, 5);

        // Act
        Page<GameSaveRankingSeasonEntity> result = repository.findPageByGameSaveIdAndPlayerId(invalidGameSaveId, playerId, pageRequest);

        // Assert
        assertThat(result)
                .isNotNull()
                .isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }

    @Test
    @Transactional
    void findPageByGameSaveIdAndPlayerId_withInvalidPlayerId_returnsEmptyPage() {
        // Arrange
        UUID invalidPlayerId = UUID.fromString("000e4567-e89b-12d3-a456-426614174000");
        PageRequest pageRequest = PageRequest.of(0, 5);

        // Act
        Page<GameSaveRankingSeasonEntity> result = repository.findPageByGameSaveIdAndPlayerId(gameSaveId, invalidPlayerId, pageRequest);

        // Assert
        assertThat(result)
                .isNotNull()
                .isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }

    @Test
    @Transactional
    void findPageByGameSaveIdAndPlayerId_valiData_verifyDescendingRankingIdOrder() {
        // Arrange
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        PageRequest pageRequest = PageRequest.of(0, 10);

        // Act
        Page<GameSaveRankingSeasonEntity> result = repository.findPageByGameSaveIdAndPlayerId(gameSaveId, playerId, pageRequest);

        // Assert
        assertThat(result.getContent())
                .isNotEmpty()
                .extracting(GameSaveRankingSeasonEntity::getRankingId)
                .isSortedAccordingTo(Comparator.reverseOrder());
    }

    @Test
    @Transactional
    void findPageByGameSaveIdAndPlayerId_whenGameSaveIdIsNull_returnsEmptyPage() {
        // Arrange
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        PageRequest pageRequest = PageRequest.of(0, 5);

        // Act
        Page<GameSaveRankingSeasonEntity> result = repository.findPageByGameSaveIdAndPlayerId(null, playerId, pageRequest);

        // Assert
        assertThat(result)
                .isNotNull()
                .isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }

    @Test
    @Transactional
    void findPageByGameSaveIdAndPlayerId_whenPlayerIdIsNull_returnsEmptyPage() {
        // Arrange
        PageRequest pageRequest = PageRequest.of(0, 5);

        // Act
        Page<GameSaveRankingSeasonEntity> result = repository.findPageByGameSaveIdAndPlayerId(gameSaveId, null, pageRequest);

        // Assert
        assertThat(result)
                .isNotNull()
                .isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }

    @Test
    @Transactional
    void findPageByGameSaveIdAndPlayerId_withLargePageSize_returnsAllResults() {
        // Arrange
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        PageRequest pageRequest = PageRequest.of(0, 100);

        // Act
        Page<GameSaveRankingSeasonEntity> result = repository.findPageByGameSaveIdAndPlayerId(gameSaveId, playerId, pageRequest);

        // Assert
        assertThat(result)
                .isNotNull()
                .isNotEmpty();
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getTotalPages()).isEqualTo(1);
    }

    @Test
    @Transactional
    void findLastByGameSaveIdAndPlayerId_validData_shouldReturnLastRankingSeason() {
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");

        Optional<GameSaveRankingSeasonEntity> result = repository.findLastByGameSaveIdAndPlayerId(gameSaveId, playerId);

        assertThat(result)
                .isPresent()
                .get()
                .extracting(GameSaveRankingSeasonEntity::getGameSavePlayer)
                .extracting(GameSavePlayerEntity::getId)
                .isEqualTo(playerId);
    }

    @Test
    @Transactional
    void findLastByGameSaveIdAndPlayerId_invalidGameSaveId_shouldReturnEmpty() {
        UUID invalidGameSaveId = UUID.randomUUID();
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");

        Optional<GameSaveRankingSeasonEntity> result = repository.findLastByGameSaveIdAndPlayerId(invalidGameSaveId, playerId);

        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findLastByGameSaveIdAndPlayerId_invalidPlayerId_shouldReturnEmpty() {
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID invalidPlayerId = UUID.randomUUID();

        Optional<GameSaveRankingSeasonEntity> result = repository.findLastByGameSaveIdAndPlayerId(gameSaveId, invalidPlayerId);

        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findLastByGameSaveIdAndPlayerId_nullParameters_shouldReturnEmpty() {
        Optional<GameSaveRankingSeasonEntity> result = repository.findLastByGameSaveIdAndPlayerId(null, null);

        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndRankingIdAndMinPosition_shouldReturnAllWithPositionLE105() {
        List<GameSaveRankingSeasonEntity> result = repository.findByGameSaveIdAndRankingIdAndMinPosition(gameSaveId, rankingId, 105);

        assertThat(result)
                .hasSize(5)
                .extracting(GameSaveRankingSeasonEntity::getPosition)
                .containsExactly(101, 102, 103, 104, 105);
    }

    @Test
    @Transactional
    void findByGameSaveIdAndRankingIdAndMinPosition_shouldReturnAllWithPositionLE110() {
        List<GameSaveRankingSeasonEntity> result = repository.findByGameSaveIdAndRankingIdAndMinPosition(gameSaveId, rankingId, 110);

        assertThat(result)
                .hasSize(10)
                .extracting(GameSaveRankingSeasonEntity::getPosition)
                .containsExactly(101, 102, 103, 104, 105, 106, 107, 108, 109, 110);
    }

    @Test
    @Transactional
    void findByGameSaveIdAndRankingIdAndMinPosition_shouldReturnEmptyForPositionBelow101() {
        List<GameSaveRankingSeasonEntity> result = repository.findByGameSaveIdAndRankingIdAndMinPosition(gameSaveId, rankingId, 100);

        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndRankingIdAndMinPosition_shouldReturnEmptyForInvalidGameSaveId() {
        List<GameSaveRankingSeasonEntity> result = repository.findByGameSaveIdAndRankingIdAndMinPosition(UUID.randomUUID(), rankingId, 105);

        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndRankingIdAndMinPosition_shouldReturnEmptyForInvalidRankingId() {
        List<GameSaveRankingSeasonEntity> result = repository.findByGameSaveIdAndRankingIdAndMinPosition(gameSaveId, 9999, 105);

        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerRankingByGameSaveIdAndRankingId_existingPlayer_shouldReturnEntity() {
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        Integer rankingId = 2025;
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");

        Optional<GameSaveRankingSeasonEntity> result = repository.findPlayerRankingByGameSaveIdAndRankingId(gameSaveId, rankingId, playerId);

        assertThat(result)
                .isPresent()
                .get()
                .extracting(GameSaveRankingSeasonEntity::getGameSavePlayer)
                .extracting(GameSavePlayerEntity::getId)
                .isEqualTo(playerId);
    }

    @Test
    @Transactional
    void findPlayerRankingByGameSaveIdAndRankingId_nonExistingPlayer_shouldReturnEmpty() {
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        Integer rankingId = 2025;
        UUID playerId = UUID.fromString("00000000-0000-0000-0000-000000000000");

        Optional<GameSaveRankingSeasonEntity> result = repository.findPlayerRankingByGameSaveIdAndRankingId(gameSaveId, rankingId, playerId);

        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPlayerRankingByGameSaveIdAndRankingId_nullParams_shouldReturnEmpty() {
        Optional<GameSaveRankingSeasonEntity> result = repository.findPlayerRankingByGameSaveIdAndRankingId(null, null, null);

        assertThat(result).isEmpty();
    }


    @Test
    @Transactional
    void findAllByGameSaveIdAndRankingIdOrderByNationalityAndPosition_ValidData_ReturnsOrderedList() {
        // Arrange

        // Act
        List<GameSaveRankingSeasonEntity> result = repository.findAllByGameSaveIdAndRankingIdOrderByNationalityAndPosition(gameSaveId, rankingId);

        // Assert
        assertThat(result).hasSize(10);
        // Check order by nationality.id, then position, then points
        for (int i = 1; i < result.size(); i++) {
            var prev = result.get(i - 1);
            var curr = result.get(i);
            int cmp = prev.getGameSavePlayer().getNationality().getId().compareTo(curr.getGameSavePlayer().getNationality().getId());
            if (cmp == 0) {
                assertThat(prev.getPosition()).isLessThan(curr.getPosition());
            } else {
                assertThat(cmp).isLessThan(0);
            }
        }
    }

    @Test
    @Transactional
    void findAllByGameSaveIdAndRankingIdOrderByNationalityAndPosition_OtherRankingId_ReturnsOtherRankingList() {
        // Arrange
        Integer otherRankingId = 2023;

        // Act
        List<GameSaveRankingSeasonEntity> result = repository.findAllByGameSaveIdAndRankingIdOrderByNationalityAndPosition(gameSaveId, otherRankingId);

        // Assert
        assertThat(result).hasSize(10);
        assertThat(result)
                .extracting(GameSaveRankingSeasonEntity::getRankingId)
                .containsOnly(otherRankingId);
    }

    @Test
    @Transactional
    void findAllByGameSaveIdAndRankingIdOrderByNationalityAndPosition_InvalidGameSaveId_ReturnsEmptyList() {
        // Arrange
        UUID invalidGameSaveId = UUID.randomUUID();

        // Act
        List<GameSaveRankingSeasonEntity> result = repository.findAllByGameSaveIdAndRankingIdOrderByNationalityAndPosition(invalidGameSaveId, rankingId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllByGameSaveIdAndRankingIdOrderByNationalityAndPosition_InvalidRankingId_ReturnsEmptyList() {
        // Arrange
        Integer invalidRankingId = 9999;

        // Act
        List<GameSaveRankingSeasonEntity> result = repository.findAllByGameSaveIdAndRankingIdOrderByNationalityAndPosition(gameSaveId, invalidRankingId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllByGameSaveIdAndRankingIdOrderByNationalityAndPosition_NullParameters_ReturnsEmptyList() {
        // Arrange

        // Act
        List<GameSaveRankingSeasonEntity> result1 = repository.findAllByGameSaveIdAndRankingIdOrderByNationalityAndPosition(null, rankingId);
        List<GameSaveRankingSeasonEntity> result2 = repository.findAllByGameSaveIdAndRankingIdOrderByNationalityAndPosition(gameSaveId, null);

        // Assert
        assertThat(result1).isEmpty();
        assertThat(result2).isEmpty();
    }


    @Test
    @Transactional
    void findAllByGameSaveId_existingGameSave_returnsOrderedList() {
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

        // Use seeded data only
        List<GameSaveRankingSeasonEntity> results = repository.findAllByGameSaveId(gameSaveId);

        // There is already data in the DB; just assert ordering rules rather than exact size
        assertThat(results).isNotEmpty();

        // positions must be in ascending order
        assertThat(results)
                .extracting(GameSaveRankingSeasonEntity::getPosition)
                .isSorted();

        // For entries that share the same position, points must be in descending order
        java.util.Map<Integer, List<GameSaveRankingSeasonEntity>> groupedByPosition = results.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        GameSaveRankingSeasonEntity::getPosition,
                        java.util.LinkedHashMap::new,
                        java.util.stream.Collectors.toList()
                ));

        for (List<GameSaveRankingSeasonEntity> group : groupedByPosition.values()) {
            if (group.size() > 1) {
                List<Integer> pointsList = group.stream()
                        .map(GameSaveRankingSeasonEntity::getPoints)
                        .collect(java.util.stream.Collectors.toList());
                assertThat(pointsList).isSortedAccordingTo(java.util.Comparator.reverseOrder());
            }
        }
    }

    @Test
    @Transactional
    void findAllByGameSaveId_noEntries_returnsEmptyList() {
        // Arrange
        UUID notExistingGameSaveId = UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff");

        // Act
        List<GameSaveRankingSeasonEntity> results = repository.findAllByGameSaveId(notExistingGameSaveId);

        // Assert
        assertThat(results).isEmpty();
    }
}
