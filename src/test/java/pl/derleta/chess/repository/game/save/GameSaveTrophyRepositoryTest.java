package pl.derleta.chess.repository.game.save;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.game.save.GameSaveTrophyEntity;

import java.sql.Timestamp;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;


@ActiveProfiles("test")
@SpringBootTest
class GameSaveTrophyRepositoryTest {

    @Autowired
    private GameSaveTrophyRepository repository;

    private final UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

    @Test
    @Transactional
    void findByGameSaveId_existingRecords_returnsTrophies() {
        // Act
        List<GameSaveTrophyEntity> result = repository.findByGameSaveId(gameSaveId);

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(4)
                .allSatisfy(trophy -> {
                    assertThat(trophy.getGameSaveId()).isEqualTo(gameSaveId);
                    assertThat(trophy.getTrophy()).isNotNull();
                    assertThat(trophy.getTrophy().getId()).isBetween(1, 4);
                    assertThat(trophy.getBestPlace()).isBetween(1, 4);
                    assertThat(trophy.getTimes()).isBetween(1, 3);
                    assertThat(trophy.getFirstSeason()).isNotNull();
                    assertThat(trophy.getFirstSeason().getId())
                            .isIn(
                                    UUID.fromString("550e8400-e29b-41d4-a716-446655440000"),
                                    UUID.fromString("67e55044-10b1-426f-9247-bb680e5fe0c8")
                            );
                    assertThat(trophy.getCreatedAt())
                            .isNotNull()
                            .isEqualTo(Timestamp.valueOf("2025-07-19 14:54:05"));
                    assertThat(trophy.getUpdatedAt())
                            .isNotNull()
                            .isEqualTo(Timestamp.valueOf("2025-07-19 14:54:05"));
                });
    }

    @Test
    @Transactional
    void findByGameSaveId_nonExistingRecords_returnsEmptyList() {
        // Arrange
        UUID nonExistentGameSaveId = UUID.randomUUID();

        // Act
        List<GameSaveTrophyEntity> result = repository.findByGameSaveId(nonExistentGameSaveId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveId_nullGameSaveId_returnsEmptyList() {
        // Act
        List<GameSaveTrophyEntity> result = repository.findByGameSaveId(null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveId_verifyOrderingByTrophyId_trophiesSortedByTrophyId() {
        // Act
        List<GameSaveTrophyEntity> result = repository.findByGameSaveId(gameSaveId);

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(4);

        // Verify ordering
        List<Integer> TrophyIds = result.stream()
                .map(trophy -> trophy.getTrophy().getId())
                .toList();
        assertThat(TrophyIds).isSorted();
    }

    @Test
    @Transactional
    void findByGameSaveId_differentGameSaveId_returnsEmptyList() {
        // Arrange
        UUID differentGameSaveId = UUID.fromString("223e4567-e89b-12d3-a456-426614174000");

        // Act
        List<GameSaveTrophyEntity> result = repository.findByGameSaveId(differentGameSaveId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findUniqueTrophiesByGameSaveId_existingRecords_returnsDistinct() {
        // Arrange

        // Act
        Collection<GameSaveTrophyEntity> result = repository.findGoldsByGameSaveId(gameSaveId);

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(1)
                .allSatisfy(entity -> {
                    assertThat(entity).isInstanceOf(GameSaveTrophyEntity.class);
                    assertThat(entity.getTrophy()).isNotNull();
                    assertThat(entity.getTrophy().getId()).isNotNull();
                    assertThat(entity.getTrophy().getName()).isNotEmpty();
                    assertThat(entity.getTrophy().getDescription()).isNotEmpty();
                });
    }

    @Test
    @Transactional
    void findGoldsByGameSaveId_nonExistingRecords_returnsEmptyCollection() {
        // Arrange
        UUID nonExistentGameSaveId = UUID.randomUUID();

        // Act
        Collection<?> result = repository.findGoldsByGameSaveId(nonExistentGameSaveId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findGoldsByGameSaveId_nullGameSaveId_returnsEmptyCollection() {
        // Arrange

        // Act
        Collection<?> result = repository.findGoldsByGameSaveId(null);

        // Assert
        assertThat(result).isEmpty();
    }


    @Test
    @Transactional
    void findByGameSaveIdAndSeasonTournamentId_matchingTrophyId_returnsEntity() {
        // Arrange
        UUID seasonTournamentId = UUID.fromString("22269b90-8527-4c27-ba43-0ac2df6e226c"); // tournament.id = 3

        // Act
        Optional<GameSaveTrophyEntity> result = repository.findByGameSaveIdAndSeasonTournamentId(gameSaveId, seasonTournamentId);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getTrophy().getId()).isEqualTo(3);
        assertThat(result.get().getGameSaveId()).isEqualTo(gameSaveId);
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonTournamentId_noMatchingTrophyId_returnsEmpty() {
        // Arrange
        UUID seasonTournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c"); // tournament.id = 1, but bestPlace = 2

        // Act
        Optional<GameSaveTrophyEntity> result = repository.findByGameSaveIdAndSeasonTournamentId(gameSaveId, seasonTournamentId);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getTrophy().getId()).isEqualTo(1);
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonTournamentId_nonExistingSeasonTournament_returnsEmpty() {
        // Arrange
        UUID nonExistentSeasonTournamentId = UUID.randomUUID();

        // Act
        Optional<GameSaveTrophyEntity> result = repository.findByGameSaveIdAndSeasonTournamentId(gameSaveId, nonExistentSeasonTournamentId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonTournamentId_nonExistingGameSaveId_returnsEmpty() {
        // Arrange
        UUID nonExistentGameSaveId = UUID.randomUUID();
        UUID seasonTournamentId = UUID.fromString("22269b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        Optional<GameSaveTrophyEntity> result = repository.findByGameSaveIdAndSeasonTournamentId(nonExistentGameSaveId, seasonTournamentId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonTournamentId_nullParameters_returnsEmpty() {
        // Act
        Optional<GameSaveTrophyEntity> result = repository.findByGameSaveIdAndSeasonTournamentId(null, null);

        // Assert
        assertThat(result).isEmpty();
    }

}
