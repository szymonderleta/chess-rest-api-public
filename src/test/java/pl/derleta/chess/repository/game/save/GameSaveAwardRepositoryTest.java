package pl.derleta.chess.repository.game.save;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.game.save.GameSaveAwardEntity;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;

import java.sql.Timestamp;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;


@ActiveProfiles("test")
@SpringBootTest
class GameSaveAwardRepositoryTest {

    @Autowired
    private GameSaveAwardRepository repository;

    private final UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private final UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonId_existingRecord_returnsAwards() {
        // Act
        List<GameSaveAwardEntity> result = repository.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(10)
                .allSatisfy(award -> {
                    assertThat(award.getGameSaveId()).isEqualTo(gameSaveId);
                    assertThat(award.getSeasonId()).isEqualTo(seasonId);
                    assertThat(award.getAward()).isNotNull();
                    assertThat(award.getBestPlayer()).isNotNull();
                    assertThat(award.getBestScore()).isBetween(85.0, 98.0);
                    assertThat(award.getPlayerScore()).isBetween(80.0, 95.0);
                    assertThat(award.getBestPlayer().getTitles()).isNotNull().size().isEqualTo(2);
                    assertThat(award.getCreatedAt())
                            .isNotNull()
                            .isEqualTo(Timestamp.valueOf("2025-07-11 09:35:00"));
                    assertThat(award.getUpdatedAt())
                            .isNotNull()
                            .isEqualTo(Timestamp.valueOf("2025-07-11 09:35:00"));
                });
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonId_verifyGlobalRankingData_returnsGlobalRankingData() {
        // Act
        List<GameSaveAwardEntity> result = repository.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        // Assert
        assertThat(result)
                .isNotNull()
                .allSatisfy(award -> {
                    GameSavePlayerEntity bestPlayer = award.getBestPlayer();
                    assertThat(bestPlayer).isNotNull();
                    assertThat(bestPlayer.getRankingGlobal()).isNotNull()
                            .satisfies(globalRanking -> {
                                assertThat(globalRanking.getId()).isNotNull();
                                assertThat(globalRanking.getGameSaveId()).isEqualTo(award.getGameSaveId());
                                assertThat(globalRanking.getPosition()).isBetween(100, 200);
                                assertThat(globalRanking.getPoints()).isBetween(1000, 2500);
                            });
                });
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonId_nonExistingRecord_returnsEmptyList() {
        // Arrange
        UUID nonExistentGameSaveId = UUID.randomUUID();
        UUID nonExistentSeasonId = UUID.randomUUID();

        // Act
        List<GameSaveAwardEntity> result = repository.findByGameSaveIdAndSeasonId(nonExistentGameSaveId, nonExistentSeasonId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonId_nullGameSaveId_returnsEmptyList() {
        // Act
        List<GameSaveAwardEntity> result = repository.findByGameSaveIdAndSeasonId(null, seasonId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonId_nullSeasonId_returnsEmptyList() {
        // Act
        List<GameSaveAwardEntity> result = repository.findByGameSaveIdAndSeasonId(gameSaveId, null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonId_verifyOrderingByAwardId_awardsSortedByAwardId() {
        // Act
        List<GameSaveAwardEntity> result = repository.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(10);

        // Verify ordering
        List<Integer> awardIds = result.stream()
                .map(award -> award.getAward().getId())
                .toList();
        assertThat(awardIds).isSorted();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonId_verifyBestPlayerAssociation_bestPlayerHasValidAssociation() {
        // Act
        List<GameSaveAwardEntity> result = repository.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        // Assert
        assertThat(result)
                .isNotNull()
                .allSatisfy(award -> {
                    GameSavePlayerEntity bestPlayer = award.getBestPlayer();
                    assertThat(bestPlayer).isNotNull();
                    assertThat(bestPlayer.getGameSaveId()).isEqualTo(award.getGameSaveId());
                    assertThat(bestPlayer.getPlayerId()).isNotNull();
                });
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonId_verifySpecificAwardDetails_specificAwardHasCorrectDetails() {
        // Act
        List<GameSaveAwardEntity> result = repository.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        Optional<GameSaveAwardEntity> specificAward = result.stream()
                .filter(a -> a.getId().equals(UUID.fromString("f47ac10b-58cc-4372-a567-0e02b2c3d479")))
                .findFirst();

        // Assert
        assertThat(specificAward)
                .isPresent()
                .hasValueSatisfying(award -> {
                    assertThat(award.getBestScore()).isEqualTo(95.5);
                    assertThat(award.getPlayerScore()).isEqualTo(87.3);
                    assertThat(award.getBestPlayer().getPlayerId()).isEqualTo(101L);
                    assertThat(award.getBestPlayer().getFirstName()).isEqualTo("Zollie");
                    assertThat(award.getBestPlayer().getLastName()).isEqualTo("Stutte");
                });
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonId_differentGameSaveId_returnsEmptyList() {
        // Arrange
        UUID differentGameSaveId = UUID.fromString("223e4567-e89b-12d3-a456-426614174000");

        // Act
        List<GameSaveAwardEntity> result = repository.findByGameSaveIdAndSeasonId(differentGameSaveId, seasonId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findUniqueByGameSaveIdAndPlayerId_existingRecords_returnsUniqueAwards() {
        // Act
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Collection<GameSaveAwardEntity> result = repository.findUniqueByGameSaveIdAndPlayerId(gameSaveId, playerId);

        // Assert
        assertThat(result)
                .isNotNull()
                .allSatisfy(award -> {
                    assertThat(award.getGameSaveId()).isEqualTo(gameSaveId);
                    assertThat(award.getBestPlayer()).isNotNull();
                    assertThat(award.getBestPlayer().getId()).isEqualTo(playerId);
                    assertThat(award.getAward()).isNotNull();
                });

        List<Integer> awardIds = result.stream()
                .map(a -> a.getAward().getId())
                .toList();
        assertThat(awardIds).doesNotHaveDuplicates();
    }

    @Test
    @Transactional
    void findUniqueByGameSaveIdAndPlayerId_noRecords_returnsEmptyList() {
        // Act
        UUID playerId = UUID.fromString("000e4567-e89b-12d3-a456-426614174000");
        Collection<GameSaveAwardEntity> result = repository.findUniqueByGameSaveIdAndPlayerId(UUID.randomUUID(), playerId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findUniqueByGameSaveIdAndPlayerId_nullGameSaveId_returnsEmptyList() {
        // Act
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        Collection<GameSaveAwardEntity> result = repository.findUniqueByGameSaveIdAndPlayerId(null, playerId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findUniqueByGameSaveIdAndPlayerId_nullPlayerId_returnsEmptyList() {
        // Act
        Collection<GameSaveAwardEntity> result = repository.findUniqueByGameSaveIdAndPlayerId(gameSaveId, null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findUniqueByGameSaveIdAndPlayerId_verifyOrdering_awardsAreSortedByAwardIdAndBestScore() {
        // Act
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        List<GameSaveAwardEntity> result = new ArrayList<>(repository.findUniqueByGameSaveIdAndPlayerId(gameSaveId, playerId));

        // Assert
        List<Integer> awardIds = result.stream().map(a -> a.getAward().getId()).toList();
        assertThat(awardIds).isSorted();

    }

    @Test
    @Transactional
    void countDistinctAwardId_forExistingPlayer_returnsOne() {
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        int count = repository.countDistinctAwardId(gameSaveId, playerId);
        assertThat(count).isEqualTo(1);
    }

    @Test
    @Transactional
    void countDistinctAwardId_forPlayerWithNoAwards_returnsZero() {
        UUID playerId = UUID.fromString("000e4567-e89b-12d3-a456-426614174000");
        int count = repository.countDistinctAwardId(gameSaveId, playerId);
        assertThat(count).isZero();
    }

    @Test
    @Transactional
    void countDistinctAwardId_forNonExistingGameSaveId_returnsZero() {
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
        int count = repository.countDistinctAwardId(UUID.randomUUID(), playerId);
        assertThat(count).isZero();
    }

    @Test
    @Transactional
    void countDistinctAwardId_forNullPlayerId_returnsZero() {
        int count = repository.countDistinctAwardId(gameSaveId, null);
        assertThat(count).isZero();
    }

    @Test
    void findByGameSaveIdAndSeasonIdAndGameSavePlayerId_existing_returnsAward() {
        UUID gameSavePlayerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");

        List<GameSaveAwardEntity> result = repository.findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getId()).isEqualTo(UUID.fromString("f47ac10b-58cc-4372-a567-0e02b2c3d479"));
        assertThat(result.getFirst().getBestPlayer().getId()).isEqualTo(gameSavePlayerId);
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndGameSavePlayerId_nonExisting_returnsEmptyList() {
        UUID nonExistentPlayerId = UUID.randomUUID();

        List<GameSaveAwardEntity> result = repository.findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, nonExistentPlayerId);

        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndGameSavePlayerId_null_returnsEmptyList() {
        List<GameSaveAwardEntity> result = repository.findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, null);

        assertThat(result).isEmpty();
    }

}
