package pl.derleta.chess.repository.temp;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.temp.TempTournamentPhaseEntity;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
class TempTournamentPhaseRepositoryTest {

    @Autowired
    private TempTournamentPhaseRepository repository;

    @Test
    @Transactional
    void findByTournamentIdAndPhaseId_ExistingData_ReturnsPhase() {
        // Arrange
        UUID seasonTournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        UUID seasonTournamentPhaseId = UUID.fromString("33069b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        Optional<TempTournamentPhaseEntity> result = repository.findByTournamentIdAndPhaseId(
                seasonTournamentId, seasonTournamentPhaseId);

        // Assert
        assertThat(result).isPresent();
        TempTournamentPhaseEntity phase = result.get();
        assertThat(phase.getPhaseId()).isEqualTo(1);
        assertThat(phase.getTournament().getId()).isEqualTo(1);
        // Fix: Make sure this method matches the entity property name
        assertThat(phase.getName()).isEqualTo("Master Division");
    }

    @Test
    @Transactional
    void findByTournamentIdAndPhaseId_NonMatchingTournament_ReturnsEmpty() {
        // Arrange
        UUID seasonTournamentId = UUID.fromString("22469b90-8527-4c27-ba43-0ac2df6e226c");
        UUID seasonTournamentPhaseId = UUID.fromString("33069b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        Optional<TempTournamentPhaseEntity> result = repository.findByTournamentIdAndPhaseId(
                seasonTournamentId, seasonTournamentPhaseId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByTournamentIdAndPhaseId_NonMatchingPhase_ReturnsEmpty() {
        // Arrange
        UUID seasonTournamentId = UUID.fromString("22469b90-8527-4c27-ba43-0ac2df6e226c");
        UUID seasonTournamentPhaseId = UUID.fromString("35269b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        Optional<TempTournamentPhaseEntity> result = repository.findByTournamentIdAndPhaseId(
                seasonTournamentId, seasonTournamentPhaseId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByTournamentIdAndPhaseId_NonExistingIds_ReturnsEmpty() {
        // Arrange
        UUID nonExistingTournamentId = UUID.randomUUID();
        UUID nonExistingPhaseId = UUID.randomUUID();

        // Act
        Optional<TempTournamentPhaseEntity> result = repository.findByTournamentIdAndPhaseId(
                nonExistingTournamentId, nonExistingPhaseId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByTournamentIdAndPhaseId_NullIds_ReturnsEmpty() {
        // Arrange & Act
        Optional<TempTournamentPhaseEntity> result = repository.findByTournamentIdAndPhaseId(null, null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByTournamentIdAndPhaseId_MultipleMatchingPhases_ReturnsFirstResult() {
        // Arrange
        UUID seasonTournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        UUID seasonTournamentPhaseId = UUID.fromString("33069b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        Optional<TempTournamentPhaseEntity> result = repository.findByTournamentIdAndPhaseId(
                seasonTournamentId, seasonTournamentPhaseId);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getTournament().getId()).isEqualTo(1);
        assertThat(result.get().getPhaseId()).isEqualTo(1);
    }


    @Test
    @Transactional
    void findPreviousByTournamentIdAndPhaseId_ExistingPhaseWithPreviousPhase_ReturnsPreviousPhase() {
        // Arrange
        UUID seasonTournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        UUID seasonTournamentPhaseId = UUID.fromString("33269b90-8527-4c27-ba43-0ac2df6e226c"); // phaseId = 2

        // Act
        Optional<TempTournamentPhaseEntity> result = repository.findPreviousByTournamentIdAndPhaseId(
                seasonTournamentId, seasonTournamentPhaseId);

        // Assert
        assertThat(result).isPresent();
        TempTournamentPhaseEntity phase = result.get();
        assertThat(phase.getPhaseId()).isEqualTo(1); // The previous phase has phaseId = 1
        assertThat(phase.getTournament().getId()).isEqualTo(1);
        assertThat(phase.getName()).isEqualTo("Master Division");
    }

    @Test
    @Transactional
    void findPreviousByTournamentIdAndPhaseId_FirstPhase_ReturnsEmpty() {
        // Arrange
        UUID seasonTournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        UUID seasonTournamentPhaseId = UUID.fromString("33069b90-8527-4c27-ba43-0ac2df6e226c"); // First phase (phaseId = 1)

        // Act
        Optional<TempTournamentPhaseEntity> result = repository.findPreviousByTournamentIdAndPhaseId(
                seasonTournamentId, seasonTournamentPhaseId);

        // Assert
        assertThat(result).isEmpty(); // the previous phase does not exist (phaseId = 1)
    }

    @Test
    @Transactional
    void findPreviousByTournamentIdAndPhaseId_NonMatchingTournament_ReturnsEmpty() {
        // Arrange
        UUID nonExistingTournamentId = UUID.fromString("22469b90-8527-4c27-ba43-0ac2df6e226c"); // Other Tournament
        UUID seasonTournamentPhaseId = UUID.fromString("33269b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        Optional<TempTournamentPhaseEntity> result = repository.findPreviousByTournamentIdAndPhaseId(
                nonExistingTournamentId, seasonTournamentPhaseId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPreviousByTournamentIdAndPhaseId_NonExistingPhase_ReturnsEmpty() {
        // Arrange
        UUID seasonTournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        UUID nonExistingPhaseId = UUID.randomUUID();

        // Act
        Optional<TempTournamentPhaseEntity> result = repository.findPreviousByTournamentIdAndPhaseId(
                seasonTournamentId, nonExistingPhaseId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPreviousByTournamentIdAndPhaseId_NonConsecutivePhases_ReturnsEmpty() {
        // Arrange
        UUID seasonTournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        UUID seasonTournamentPhaseId = UUID.fromString("34269b90-8527-4c27-ba43-0ac2df6e226c"); // phaseId = 3

        // Act
        Optional<TempTournamentPhaseEntity> result = repository.findPreviousByTournamentIdAndPhaseId(
                seasonTournamentId, seasonTournamentPhaseId);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getPhaseId()).isEqualTo(2); // previous phase ma phaseId = 2
    }

    @Test
    @Transactional
    void findPreviousByTournamentIdAndPhaseId_NullIds_ReturnsEmpty() {
        // Act
        Optional<TempTournamentPhaseEntity> result = repository.findPreviousByTournamentIdAndPhaseId(null, null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findPreviousByTournamentIdAndPhaseId_LastPhase_ReturnsPreviousPhase() {
        // Arrange
        UUID seasonTournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        UUID seasonTournamentPhaseId = UUID.fromString("36269b90-8527-4c27-ba43-0ac2df6e226c"); // last phase (phaseId = 5)

        // Act
        Optional<TempTournamentPhaseEntity> result = repository.findPreviousByTournamentIdAndPhaseId(
                seasonTournamentId, seasonTournamentPhaseId);

        // Assert
        assertThat(result).isPresent();
        TempTournamentPhaseEntity phase = result.get();
        assertThat(phase.getPhaseId()).isEqualTo(4); // the previous phase is phaseId = 4
    }

}
