package pl.derleta.chess.repository.season;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.season.SeasonPhaseGroupEntity;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;


@ActiveProfiles("test")
@SpringBootTest
class SeasonPhaseGroupRepositoryTest {

    @Autowired
    private SeasonPhaseGroupRepository repository;

    @Test
    @Transactional
    void findByPhaseId_returnsEmptyList_whenNoEntities() {
        // Arrange
        UUID phaseId = UUID.randomUUID();

        // Act
        List<SeasonPhaseGroupEntity> result = repository.findByPhaseId(phaseId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByPhaseId_returnsSortedEntities_whenEntitiesExist() {
        // Arrange
        UUID phaseId = UUID.fromString("33069b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        List<SeasonPhaseGroupEntity> result = repository.findByPhaseId(phaseId);

        // Assert
        assertThat(result).hasSize(8);
        assertThat(result).extracting(SeasonPhaseGroupEntity::getGroupId)
                .containsExactly(1, 2, 3, 4, 5, 6, 7, 8);
        assertThat(result).extracting(SeasonPhaseGroupEntity::getName)
                .containsExactly("Group A", "Group B", "Group C", "Group D", "Group E", "Group F", "Group G", "Group H");
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndStatusContains_returnsEmptyList_whenNoEntities() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        int[] statusIds = {1, 2};

        // Act
        List<SeasonPhaseGroupEntity> result = repository.findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, statusIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndStatusContains_returnsEntities_whenEntitiesExist() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int[] statusIds = {1, 2};
        List<String> expectedIds = List.of(
                "77769b90-8527-4c27-ba43-0ac2df6e226c",
                "77770b90-8527-4c27-ba43-0ac2df6e226c",
                "77771b90-8527-4c27-ba43-0ac2df6e226c",
                "77779b90-8527-4c27-ba43-0ac2df6e226c",
                "77789b90-8527-4c27-ba43-0ac2df6e226c",
                "77799b90-8527-4c27-ba43-0ac2df6e226c",
                "77869b90-8527-4c27-ba43-0ac2df6e226c",
                "77969b90-8527-4c27-ba43-0ac2df6e226c"
        );

        // Act
        List<SeasonPhaseGroupEntity> result = repository.findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, statusIds);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allMatch(e ->
                e.getGameSave().getId().equals(gameSaveId)
                        && e.getSeason().getId().equals(seasonId)
                        && java.util.Arrays.stream(statusIds).anyMatch(id -> id == e.getStatus().getId())
        );
        assertThat(result).extracting(e -> e.getId().toString())
                .containsExactlyInAnyOrderElementsOf(expectedIds);
    }

    @Test
    @Transactional
    void findGroupsStartsInMonth_noMatchingMonth_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int month = 99; // not existing month in a database

        // Act
        List<SeasonPhaseGroupEntity> result = repository.findGroupsStartsInMonth(gameSaveId, seasonId, month);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findGroupsStartsInMonth_matchingMonthAndFlags_returnsAllGroups() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int month = 1; // ttp.starting_month = 1, ttp.updated_at_month_start = true

        // Act
        List<SeasonPhaseGroupEntity> result = repository.findGroupsStartsInMonth(gameSaveId, seasonId, month);

        // Assert
        assertThat(result).hasSize(8);
        assertThat(result).extracting(SeasonPhaseGroupEntity::getName)
                .containsExactlyInAnyOrder("Group A", "Group B", "Group C", "Group D", "Group E", "Group F", "Group G", "Group H");
    }

    @Test
    @Transactional
    void findGroupsStartsInMonth_wrongGameSaveId_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID(); // not existing gameSaveId
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int month = 1;

        // Act
        List<SeasonPhaseGroupEntity> result = repository.findGroupsStartsInMonth(gameSaveId, seasonId, month);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findGroupsStartsInMonth_wrongSeasonId_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.randomUUID(); // not existing seasonId
        int month = 1;

        // Act
        List<SeasonPhaseGroupEntity> result = repository.findGroupsStartsInMonth(gameSaveId, seasonId, month);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findGroupsStartsInMonth_updatedAtMonthStartFalse_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        int month = 2; // for month=2 not has ttp.updated_at_month_start = true

        // Act
        List<SeasonPhaseGroupEntity> result = repository.findGroupsStartsInMonth(gameSaveId, seasonId, month);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_returnsMatchingEntities_whenEntitiesExist() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        int[] statusIds = {1};
        List<String> expectedIds = List.of(
                "77769b90-8527-4c27-ba43-0ac2df6e226c",
                "77770b90-8527-4c27-ba43-0ac2df6e226c",
                "77771b90-8527-4c27-ba43-0ac2df6e226c",
                "77779b90-8527-4c27-ba43-0ac2df6e226c",
                "77789b90-8527-4c27-ba43-0ac2df6e226c",
                "77799b90-8527-4c27-ba43-0ac2df6e226c",
                "77869b90-8527-4c27-ba43-0ac2df6e226c",
                "77969b90-8527-4c27-ba43-0ac2df6e226c"
        );

        // Act
        List<SeasonPhaseGroupEntity> result = repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, statusIds);

        // Assert
        assertThat(result).hasSize(8);
        assertThat(result).extracting(e -> e.getId().toString())
                .containsExactlyInAnyOrderElementsOf(expectedIds);
        assertThat(result).allMatch(e -> e.getGameSave().getId().equals(gameSaveId)
                && e.getTournament().getId().equals(tournamentId)
                && java.util.Arrays.stream(statusIds).anyMatch(id -> id == e.getStatus().getId()));
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_returnsEmptyList_whenNoMatchingStatus() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        int[] statusIds = {99};

        // Act
        List<SeasonPhaseGroupEntity> result = repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, statusIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_returnsEmptyList_whenNonExistingGameSave() {
        // Arrange
        UUID gameSaveId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        int[] statusIds = {1};

        // Act
        List<SeasonPhaseGroupEntity> result = repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, statusIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_returnsEmptyList_whenNonExistingTournament() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID tournamentId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        int[] statusIds = {1};

        // Act
        List<SeasonPhaseGroupEntity> result = repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, statusIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_returnsSortedByUpdatedAtDesc_whenMultipleEntities() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        int[] statusIds = {1};

        // Act
        List<SeasonPhaseGroupEntity> result = repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, statusIds);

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
        List<SeasonPhaseGroupEntity> result = repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, statusIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndTournamentIdAndStatusContains_returnsFilteredByMultipleStatus_whenMultipleStatusRequested() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        int[] statusIds = {1, 2};

        // Act
        List<SeasonPhaseGroupEntity> result = repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, statusIds);

        // Assert
        assertThat(result).hasSize(8);
        assertThat(result).allMatch(e ->
                java.util.Arrays.stream(statusIds).anyMatch(id -> id == e.getStatus().getId()));
    }


}
