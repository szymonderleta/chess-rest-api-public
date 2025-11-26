package pl.derleta.chess.repository.season;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.season.SeasonTournamentEntity;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
class SeasonTournamentRepositoryTest {

    @Autowired
    private SeasonTournamentRepository repository;

    @Test
    @Transactional
    void findBySeasonId_returnsEmptyList_whenNoEntities() {
        // Arrange
        UUID seasonId = UUID.randomUUID();

        // Act
        List<SeasonTournamentEntity> result = repository.findBySeasonId(seasonId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findBySeasonId_returnsSortedEntities_whenEntitiesExist() {
        // Arrange
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        // Act
        List<SeasonTournamentEntity> result = repository.findBySeasonId(seasonId);

        // Assert
        assertThat(result).hasSize(3);
        assertThat(result).extracting(SeasonTournamentEntity::getName)
                .containsExactly("Test Tournament 2", "TEst Tournament 3", "Test Tournament 1");
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndStatusContains_returnsEntities_whenMatchingStatusExists() {
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int[] statusIds = {1, 2};

        List<SeasonTournamentEntity> result = repository.findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, statusIds);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(SeasonTournamentEntity::getId)
                .containsExactlyInAnyOrder(
                        UUID.fromString("22269b90-8527-4c27-ba43-0ac2df6e226c"),
                        UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c")
                );
        assertThat(result).extracting(SeasonTournamentEntity::getName)
                .containsExactlyInAnyOrder("Test Tournament 1", "Test Tournament 2");
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndStatusContains_returnsEmptyList_whenNoMatchingStatus() {
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int[] statusIds = {99};

        List<SeasonTournamentEntity> result = repository.findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, statusIds);

        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonId_returnsSortedEntities_whenEntitiesExist() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        // Act
        List<SeasonTournamentEntity> result = repository.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        // Assert
        assertThat(result).hasSize(3);
        assertThat(result).extracting(SeasonTournamentEntity::getId)
                .containsExactlyInAnyOrder(
                        UUID.fromString("22269b90-8527-4c27-ba43-0ac2df6e226c"),
                        UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c"),
                        UUID.fromString("22469b90-8527-4c27-ba43-0ac2df6e226c")
                );
        assertThat(result).extracting(SeasonTournamentEntity::getName)
                .containsExactlyInAnyOrder("Test Tournament 1", "Test Tournament 2", "TEst Tournament 3");
    }

    @Test
    @Transactional
    void findBySeasonIdAndTournamentId_noMatchingTournaments_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int[] tournamentIds = {99};

        // Act
        List<SeasonTournamentEntity> result = repository.findBySeasonIdAndTournamentId(gameSaveId, seasonId, tournamentIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findBySeasonIdAndTournamentId_singleMatchingTournament_returnsSingleEntity() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int[] tournamentIds = {3};

        // Act
        List<SeasonTournamentEntity> result = repository.findBySeasonIdAndTournamentId(gameSaveId, seasonId, tournamentIds);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getId()).isEqualTo(UUID.fromString("22269b90-8527-4c27-ba43-0ac2df6e226c"));
        assertThat(result.getFirst().getName()).isEqualTo("Test Tournament 1");
    }

    @Test
    @Transactional
    void findBySeasonIdAndTournamentId_multipleMatchingTournaments_returnsAllEntitiesSorted() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int[] tournamentIds = {1, 3};

        // Act
        List<SeasonTournamentEntity> result = repository.findBySeasonIdAndTournamentId(gameSaveId, seasonId, tournamentIds);

        // Assert
        assertThat(result).hasSize(3);
        assertThat(result).extracting(SeasonTournamentEntity::getId)
                .containsExactlyInAnyOrder(
                        UUID.fromString("22269b90-8527-4c27-ba43-0ac2df6e226c"),
                        UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c"),
                        UUID.fromString("22469b90-8527-4c27-ba43-0ac2df6e226c")
                );
        assertThat(result).extracting(SeasonTournamentEntity::getName)
                .containsExactlyInAnyOrder("Test Tournament 1", "Test Tournament 2", "TEst Tournament 3");
    }

    @Test
    @Transactional
    void findBySeasonIdAndTournamentId_allTournaments_returnsAllEntitiesSortedByUpdatedAtDesc() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int[] tournamentIds = {1, 3, 4};

        // Act
        List<SeasonTournamentEntity> result = repository.findBySeasonIdAndTournamentId(gameSaveId, seasonId, tournamentIds);

        // Assert
        assertThat(result).hasSize(3);
        assertThat(result).extracting(SeasonTournamentEntity::getId)
                .containsExactlyInAnyOrder(
                        UUID.fromString("22269b90-8527-4c27-ba43-0ac2df6e226c"),
                        UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c"),
                        UUID.fromString("22469b90-8527-4c27-ba43-0ac2df6e226c")
                );
        assertThat(result).extracting(SeasonTournamentEntity::getName)
                .containsExactlyInAnyOrder("Test Tournament 1", "Test Tournament 2", "TEst Tournament 3");
    }

}
