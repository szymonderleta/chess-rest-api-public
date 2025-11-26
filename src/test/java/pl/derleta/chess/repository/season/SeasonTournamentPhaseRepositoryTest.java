package pl.derleta.chess.repository.season;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
class SeasonTournamentPhaseRepositoryTest {

    @Autowired
    private SeasonTournamentPhaseRepository repository;


    @Test
    @Transactional
    void findByTournamentId_returnsEmptyList_whenNoEntities() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();

        // Act
        List<SeasonTournamentPhaseEntity> result = repository.findByTournamentId(tournamentId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByTournamentId_returnsSortedEntities_whenEntitiesExist() {
        // Arrange
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        List<SeasonTournamentPhaseEntity> result = repository.findByTournamentId(tournamentId);

        // Assert
        assertThat(result).hasSize(5);
        assertThat(result).extracting(SeasonTournamentPhaseEntity::getPhaseId)
                .containsExactly(1, 2, 3, 4, 5);
        assertThat(result).extracting(SeasonTournamentPhaseEntity::getName)
                .containsExactly("TST Phase 1", "TST Phase 2", "TST Phase 3", "TST Phase 4", "TST Phase 5");
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndStatusContains_returnsEntitiesWithStatus1Or2_whenEntitiesExist() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int[] statusIds = {1, 2};
        List<String> expectedIds = List.of(
                "33069b90-8527-4c27-ba43-0ac2df6e226c",
                "33269b90-8527-4c27-ba43-0ac2df6e226c",
                "34269b90-8527-4c27-ba43-0ac2df6e226c",
                "35269b90-8527-4c27-ba43-0ac2df6e226c",
                "36269b90-8527-4c27-ba43-0ac2df6e226c"
        );

        // Act
        List<SeasonTournamentPhaseEntity> result = repository.findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, statusIds);

        // Assert
        assertThat(result).hasSize(5);
        assertThat(result).extracting(e -> e.getId().toString())
                .containsExactlyInAnyOrderElementsOf(expectedIds);
        assertThat(result).extracting(SeasonTournamentPhaseEntity::getName)
                .containsExactlyInAnyOrder("TST Phase 1", "TST Phase 2", "TST Phase 3", "TST Phase 4", "TST Phase 5");
        assertThat(result).allMatch(e -> e.getGameSave().getId().equals(gameSaveId)
                && e.getSeason().getId().equals(seasonId)
                && java.util.Arrays.stream(statusIds).anyMatch(id -> id == e.getStatus().getId()));
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndStatusContains_returnsEmptyList_whenNoMatchingStatus() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int[] statusIds = {99};

        // Act
        List<SeasonTournamentPhaseEntity> result = repository.findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, statusIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonId_returnsSortedEntities_whenEntitiesExist() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        List<String> expectedIds = List.of(
                "33069b90-8527-4c27-ba43-0ac2df6e226c",
                "33269b90-8527-4c27-ba43-0ac2df6e226c",
                "34269b90-8527-4c27-ba43-0ac2df6e226c",
                "35269b90-8527-4c27-ba43-0ac2df6e226c",
                "36269b90-8527-4c27-ba43-0ac2df6e226c"
        );

        // Act
        List<SeasonTournamentPhaseEntity> result = repository.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        // Assert
        assertThat(result).hasSize(5);
        assertThat(result).extracting(e -> e.getId().toString())
                .containsExactlyInAnyOrderElementsOf(expectedIds);
        assertThat(result).extracting(SeasonTournamentPhaseEntity::getName)
                .containsExactlyInAnyOrder("TST Phase 1", "TST Phase 2", "TST Phase 3", "TST Phase 4", "TST Phase 5");
        assertThat(result).isSortedAccordingTo((a, b) -> b.getUpdatedAt().compareTo(a.getUpdatedAt()));
    }

    @Test
    @Transactional
    void findPhasesStartsInMonth_returnsCorrectPhases_whenMonthMatches() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int month = 1; // ttp.start_month = 1

        // Act
        List<SeasonTournamentPhaseEntity> result = repository.findPhasesStartsInMonth(gameSaveId, seasonId, month);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result).extracting(e -> e.getId().toString())
                .containsExactlyInAnyOrder(
                        "33069b90-8527-4c27-ba43-0ac2df6e226c"
                );
        assertThat(result).extracting(SeasonTournamentPhaseEntity::getName)
                .containsExactlyInAnyOrder("TST Phase 1");
    }

    @Test
    @Transactional
    void findPhasesStartsInMonth_returnsEmptyList_whenNoPhasesForMonth() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int month = 99; // No ttp.start_month = 99

        // Act
        List<SeasonTournamentPhaseEntity> result = repository.findPhasesStartsInMonth(gameSaveId, seasonId, month);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPreviousPhase_MiddlePhase_ReturnsPreviousPhase() {
        // Arrange
        // current: phaseId = 3
        UUID currentPhaseId = UUID.fromString("34269b90-8527-4c27-ba43-0ac2df6e226c");
        UUID expectedPreviousId = UUID.fromString("33269b90-8527-4c27-ba43-0ac2df6e226c"); // phaseId = 2

        // Act
        Optional<SeasonTournamentPhaseEntity> result = repository.findPreviousPhase(currentPhaseId);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(expectedPreviousId);
        assertThat(result.get().getPhaseId()).isEqualTo(2);
        assertThat(result.get().getName()).isEqualTo("TST Phase 2");

        // Extra Assert: ensure the same group (gameSave/season/tournament) as current
        SeasonTournamentPhaseEntity current = repository.findById(currentPhaseId).orElseThrow();
        assertThat(result.get().getGameSave().getId()).isEqualTo(current.getGameSave().getId());
        assertThat(result.get().getSeason().getId()).isEqualTo(current.getSeason().getId());
        assertThat(result.get().getTournament().getId()).isEqualTo(current.getTournament().getId());
        assertThat(result.get().getPhaseId()).isEqualTo(current.getPhaseId() - 1);
    }

    @Test
    @Transactional
    void findPreviousPhase_FirstPhase_ReturnsEmpty() {
        // Arrange
        // current: phaseId = 1 (first), so there is no previous
        UUID firstPhaseId = UUID.fromString("33069b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        Optional<SeasonTournamentPhaseEntity> result = repository.findPreviousPhase(firstPhaseId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPreviousPhase_NonExistingCurrent_ReturnsEmpty() {
        // Arrange
        // current does not exist in DB
        UUID nonExisting = UUID.fromString("00000000-0000-0000-0000-000000000001");

        // Act
        Optional<SeasonTournamentPhaseEntity> result = repository.findPreviousPhase(nonExisting);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_returnsMatchingEntities_whenEntitiesExist() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        int[] statusIds = {1, 2};
        List<String> expectedIds = List.of(
                "33069b90-8527-4c27-ba43-0ac2df6e226c",
                "33269b90-8527-4c27-ba43-0ac2df6e226c",
                "34269b90-8527-4c27-ba43-0ac2df6e226c",
                "35269b90-8527-4c27-ba43-0ac2df6e226c",
                "36269b90-8527-4c27-ba43-0ac2df6e226c"
        );

        // Act
        List<SeasonTournamentPhaseEntity> result = repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, statusIds);

        // Assert
        assertThat(result).hasSize(5);
        assertThat(result).extracting(e -> e.getId().toString())
                .containsExactlyInAnyOrderElementsOf(expectedIds);
        assertThat(result).allMatch(e -> e.getGameSave().getId().equals(gameSaveId)
                && e.getTournament().getId().equals(tournamentId)
                && java.util.Arrays.stream(statusIds).anyMatch(id -> id == e.getStatus().getId()));
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_returnsFilteredByStatus_whenSpecificStatusRequested() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        int[] statusIds = {1};
        List<String> expectedIds = List.of(
                "33069b90-8527-4c27-ba43-0ac2df6e226c",
                "33269b90-8527-4c27-ba43-0ac2df6e226c",
                "34269b90-8527-4c27-ba43-0ac2df6e226c"
        );

        // Act
        List<SeasonTournamentPhaseEntity> result = repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, statusIds);

        // Assert
        assertThat(result).hasSize(3);
        assertThat(result).extracting(e -> e.getId().toString())
                .containsExactlyInAnyOrderElementsOf(expectedIds);
        assertThat(result).allMatch(e -> e.getStatus().getId() == 1);
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_returnsEmptyList_whenNoMatchingStatus() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        int[] statusIds = {99};

        // Act
        List<SeasonTournamentPhaseEntity> result = repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, statusIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_returnsEmptyList_whenNonExistingGameSave() {
        // Arrange
        UUID gameSaveId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        int[] statusIds = {1, 2};

        // Act
        List<SeasonTournamentPhaseEntity> result = repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, statusIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_returnsEmptyList_whenNonExistingTournament() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID tournamentId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        int[] statusIds = {1, 2};

        // Act
        List<SeasonTournamentPhaseEntity> result = repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, statusIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_returnsSortedByUpdatedAtDesc_whenMultipleEntities() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        int[] statusIds = {1, 2};

        // Act
        List<SeasonTournamentPhaseEntity> result = repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, statusIds);

        // Assert
        assertThat(result).isSortedAccordingTo((a, b) -> b.getUpdatedAt().compareTo(a.getUpdatedAt()));
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_returnsEmptyList_whenEmptyStatusArray() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        int[] statusIds = {};

        // Act
        List<SeasonTournamentPhaseEntity> result = repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, statusIds);

        // Assert
        assertThat(result).isEmpty();
    }

}
