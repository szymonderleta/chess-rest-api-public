package pl.derleta.chess.repository.temp;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.temp.TempCalendarEventEntity;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
class TempCalendarEventRepositoryTest {

    @Autowired
    private TempCalendarEventRepository repository;

    @Test
    @Transactional
    void findByUUIDs_ExistingMatchingData_ReturnsListOfEvents() {
        // Arrange
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        UUID phaseId = UUID.fromString("33069b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        List<TempCalendarEventEntity> result = repository.findByUUIDs(tournamentId, phaseId);

        // Assert
        assertThat(result).hasSize(23);
        assertThat(result).allMatch(e -> e.getTournamentId() == 1 && e.getPhaseId() == 1);
    }

    @Test
    @Transactional
    void findByUUIDs_NonMatchingTournamentIdWithPhaseId_ReturnsEmptyList() {
        // Arrange
        // Corresponds to season_tournament with tournament.id = 3
        UUID tournamentId = UUID.fromString("22469b90-8527-4c27-ba43-0ac2df6e226c");
        // Corresponds to season_tournament_phase with phaseId = 1 but tournament.id = 1
        UUID phaseId = UUID.fromString("33069b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        List<TempCalendarEventEntity> result = repository.findByUUIDs(tournamentId, phaseId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByUUIDs_NonExistentTournamentId_ReturnsEmptyList() {
        // Arrange
        UUID nonExistentTournamentId = UUID.randomUUID();
        UUID phaseId = UUID.fromString("33069b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        List<TempCalendarEventEntity> result = repository.findByUUIDs(nonExistentTournamentId, phaseId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByUUIDs_NonExistentPhaseId_ReturnsEmptyList() {
        // Arrange
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        UUID nonExistentPhaseId = UUID.randomUUID();

        // Act
        List<TempCalendarEventEntity> result = repository.findByUUIDs(tournamentId, nonExistentPhaseId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByUUIDs_NullParameters_ReturnsEmptyList() {
        // Arrange
        // Spring Data JPA handles null parameters gracefully in queries, typically resulting in no match.

        // Act
        List<TempCalendarEventEntity> resultWithNullTournament = repository.findByUUIDs(null, UUID.fromString("33069b90-8527-4c27-ba43-0ac2df6e226c"));
        List<TempCalendarEventEntity> resultWithNullPhase = repository.findByUUIDs(UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c"), null);
        List<TempCalendarEventEntity> resultWithAllNull = repository.findByUUIDs(null, null);

        // Assert
        assertThat(resultWithNullTournament).isEmpty();
        assertThat(resultWithNullPhase).isEmpty();
        assertThat(resultWithAllNull).isEmpty();
    }
}
