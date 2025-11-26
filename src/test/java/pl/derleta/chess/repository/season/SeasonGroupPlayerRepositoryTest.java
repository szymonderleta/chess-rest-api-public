package pl.derleta.chess.repository.season;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;


@ActiveProfiles("test")
@SpringBootTest
class SeasonGroupPlayerRepositoryTest {

    @Autowired
    private SeasonGroupPlayerRepository repository;

    @Test
    @Transactional
    void findByGroupId_returnsEmptyList_whenNoEntities() {
        // Arrange
        UUID groupId = UUID.randomUUID();

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findByGroupId(groupId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGroupId_returnsSortedEntities_whenEntitiesExist() {
        // Arrange
        UUID groupId = UUID.fromString("77769b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findByGroupId(groupId);

        // Assert
        assertThat(result).hasSize(4);
        assertThat(result).extracting(SeasonGroupPlayerEntity::getPosition)
                .containsExactly(1, 2, 3, 4);
        assertThat(result).extracting(e -> e.getGameSavePlayer().getId())
                .containsExactly(
                        UUID.fromString("713e4567-e89b-12d3-a456-426614174000"),
                        UUID.fromString("723e4567-e89b-12d3-a456-426614174000"),
                        UUID.fromString("733e4567-e89b-12d3-a456-426614174000"),
                        UUID.fromString("743e4567-e89b-12d3-a456-426614174000")
                );
    }

    @Test
    @Transactional
    void findAllByGameSaveIdAndSeasonIdAndTournamentId_returnsEntities_whenEntitiesExist() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        Integer tournamentId = 1;

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findAllByGameSaveIdAndSeasonIdAndTournamentId(
                gameSaveId, seasonId, tournamentId);

        // Assert
        assertThat(result).hasSize(4);
        assertThat(result).extracting(SeasonGroupPlayerEntity::getPosition)
                .containsExactly(4, 3, 2, 1);
        assertThat(result).extracting(e -> e.getGameSavePlayer().getId())
                .containsExactly(
                        UUID.fromString("743e4567-e89b-12d3-a456-426614174000"),
                        UUID.fromString("733e4567-e89b-12d3-a456-426614174000"),
                        UUID.fromString("723e4567-e89b-12d3-a456-426614174000"),
                        UUID.fromString("713e4567-e89b-12d3-a456-426614174000")
                );
    }

    @Test
    @Transactional
    void findAllByGameSaveIdAndSeasonIdAndTournamentId_returnsEmptyList_whenNoEntities() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Integer tournamentId = 999;

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findAllByGameSaveIdAndSeasonIdAndTournamentId(
                gameSaveId, seasonId, tournamentId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllByParamsWithPhaseIds_returnsEntities_whenEntitiesExist() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
        Integer tournamentId = 1;
        List<Integer> phaseIds = List.of(1, 10);

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findAllByParamsWithPhaseIds(
                gameSaveId, seasonId, tournamentId, phaseIds);

        // Assert
        assertThat(result).isNotNull().isNotEmpty();
        assertThat(result).allMatch(e -> phaseIds.contains(e.getPhase().getPhaseId()));
    }

    @Test
    @Transactional
    void findAllByParamsWithPhaseIds_returnsEmptyList_whenNoEntities() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Integer tournamentId = 999;
        List<Integer> phaseIds = List.of(999, 888);

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findAllByParamsWithPhaseIds(
                gameSaveId, seasonId, tournamentId, phaseIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllByPhaseId_PhaseHasPlayers_ReturnsOrderedByGroupAndPositionDesc() {
        // Arrange
        UUID phaseId = UUID.fromString("33069b90-8527-4c27-ba43-0ac2df6e226c"); // data existing in seed
        UUID groupId = UUID.fromString("77769b90-8527-4c27-ba43-0ac2df6e226c");
        List<UUID> expectedOrder = List.of(
                UUID.fromString("643e4567-e89b-12d3-a456-426614174000"), // position = 4
                UUID.fromString("633e4567-e89b-12d3-a456-426614174000"), // position = 3
                UUID.fromString("623e4567-e89b-12d3-a456-426614174000"), // position = 2
                UUID.fromString("613e4567-e89b-12d3-a456-426614174000")  // position = 1
        );

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findAllByPhaseId(phaseId);

        // Assert
        assertThat(result).hasSize(4);
        assertThat(result).extracting(SeasonGroupPlayerEntity::getId)
                .containsExactlyElementsOf(expectedOrder);
        assertThat(result).extracting(e -> e.getGroup().getId())
                .containsOnly(groupId);
        assertThat(result).extracting(SeasonGroupPlayerEntity::getPosition)
                .containsExactly(4, 3, 2, 1);
        assertThat(result).allMatch(e -> e.getPhase().getId().equals(phaseId));
    }

    @Test
    @Transactional
    void findAllByPhaseId_PhaseHasNoPlayers_ReturnsEmpty() {
        // Arrange
        UUID phaseIdWithoutPlayers = UUID.fromString("33269b90-8527-4c27-ba43-0ac2df6e226c"); // no rows in seed

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findAllByPhaseId(phaseIdWithoutPlayers);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllByPhaseId_NullPhaseId_ReturnsEmpty() {
        // Arrange

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findAllByPhaseId(null);

        // Assert
        // For equality with NULL, a database returns no rows; ensure the method is null-safe and returns an empty list
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByTournamentIdAndContainsPhaseIds_validTournamentAndPhaseIds_returnsMatchingEntities() {
        // Arrange
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        int[] phaseIds = {1};

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findByTournamentIdAndContainsPhaseIds(tournamentId, phaseIds);

        // Assert
        assertThat(result).hasSize(4);
        assertThat(result).extracting(SeasonGroupPlayerEntity::getId)
                .containsExactlyInAnyOrder(
                        UUID.fromString("613e4567-e89b-12d3-a456-426614174000"),
                        UUID.fromString("623e4567-e89b-12d3-a456-426614174000"),
                        UUID.fromString("633e4567-e89b-12d3-a456-426614174000"),
                        UUID.fromString("643e4567-e89b-12d3-a456-426614174000")
                );
        assertThat(result).allMatch(e -> e.getTournament().getId().equals(tournamentId));
        assertThat(result).allMatch(e -> Objects.equals(1, e.getPhase().getPhaseId()));
    }

    @Test
    @Transactional
    void findByTournamentIdAndContainsPhaseIds_invalidTournamentId_returnsEmptyList() {
        // Arrange
        UUID tournamentId = UUID.fromString("99999b90-8527-4c27-ba43-0ac2df6e226c");
        int[] phaseIds = {1};

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findByTournamentIdAndContainsPhaseIds(tournamentId, phaseIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByTournamentIdAndContainsPhaseIds_emptyPhaseIds_returnsEmptyList() {
        // Arrange
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        int[] phaseIds = {};

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findByTournamentIdAndContainsPhaseIds(tournamentId, phaseIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByTournamentIdAndContainsPhaseIds_nullPhaseIds_returnsEmptyList() {
        // Arrange
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findByTournamentIdAndContainsPhaseIds(tournamentId, null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByTournamentIdAndContainsPhaseIds_nullTournamentId_returnsEmptyList() {
        // Arrange
        int[] phaseIds = {1, 2, 3};

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findByTournamentIdAndContainsPhaseIds(null, phaseIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findTournamentResultForPlayer_validTournamentAndPlayerId_returnsEntity() {
        // Arrange
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");

        // Act
        Optional<SeasonGroupPlayerEntity> result = repository.findTournamentResultForPlayer(tournamentId, playerId);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(UUID.fromString("613e4567-e89b-12d3-a456-426614174000"));
        assertThat(result.get().getTournament().getId()).isEqualTo(tournamentId);
        assertThat(result.get().getGameSavePlayer().getId()).isEqualTo(playerId);
    }

    @Test
    @Transactional
    void findTournamentResultForPlayer_invalidTournamentId_returnsEmpty() {
        // Arrange
        UUID tournamentId = UUID.fromString("99999b90-8527-4c27-ba43-0ac2df6e226c");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");

        // Act
        Optional<SeasonGroupPlayerEntity> result = repository.findTournamentResultForPlayer(tournamentId, playerId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findTournamentResultForPlayer_invalidPlayerId_returnsEmpty() {
        // Arrange
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");
        UUID playerId = UUID.fromString("999e4567-e89b-12d3-a456-426614174000");

        // Act
        Optional<SeasonGroupPlayerEntity> result = repository.findTournamentResultForPlayer(tournamentId, playerId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findTournamentResultForPlayer_nullTournamentId_returnsEmpty() {
        // Arrange
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");

        // Act
        Optional<SeasonGroupPlayerEntity> result = repository.findTournamentResultForPlayer(null, playerId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findTournamentResultForPlayer_nullPlayerId_returnsEmpty() {
        // Arrange
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        Optional<SeasonGroupPlayerEntity> result = repository.findTournamentResultForPlayer(tournamentId, null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllByTournamentId_validTournamentId_returnsEntities() {
        // Arrange
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findAllByTournamentId(tournamentId);

        // Assert
        assertThat(result).hasSize(4);
        assertThat(result).extracting(SeasonGroupPlayerEntity::getId)
                .containsExactlyInAnyOrder(
                        UUID.fromString("613e4567-e89b-12d3-a456-426614174000"),
                        UUID.fromString("623e4567-e89b-12d3-a456-426614174000"),
                        UUID.fromString("633e4567-e89b-12d3-a456-426614174000"),
                        UUID.fromString("643e4567-e89b-12d3-a456-426614174000")
                );
        assertThat(result).allMatch(e -> e.getTournament().getId().equals(tournamentId));
    }

    @Test
    @Transactional
    void findAllByTournamentId_invalidTournamentId_returnsEmptyList() {
        // Arrange
        UUID tournamentId = UUID.fromString("99999b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findAllByTournamentId(tournamentId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllByTournamentId_nullTournamentId_returnsEmptyList() {
        // Arrange

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findAllByTournamentId(null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findSwissWinners_validTournamentId_returnsEntitiesWithPositionOne() {
        // Arrange
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findSwissWinners(tournamentId);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getId()).isEqualTo(UUID.fromString("613e4567-e89b-12d3-a456-426614174000"));
        assertThat(result.getFirst().getPosition()).isEqualTo(1);
        assertThat(result.getFirst().getTournament().getId()).isEqualTo(tournamentId);
    }

    @Test
    @Transactional
    void findSwissWinners_invalidTournamentId_returnsEmptyList() {
        // Arrange
        UUID tournamentId = UUID.fromString("99999b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findSwissWinners(tournamentId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findSwissWinners_nullTournamentId_returnsEmptyList() {
        // Arrange

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findSwissWinners(null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findSwissWinners_tournamentIdWithNoPositionOne_returnsEmptyList() {
        // Arrange
        UUID tournamentId = UUID.fromString("33069b90-8527-4c27-ba43-0ac2df6e226c"); // assuming no position=1 for this tournament

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findSwissWinners(tournamentId);

        // Assert
        assertThat(result).isEmpty();
    }


    @Test
    @Transactional
    void findTopPlayerWithHighestPhase_validTournament_returnsEntitiesWithHighestPhaseId() {
        // Arrange
        UUID tournamentId = UUID.fromString("22369b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findTopPlayerWithHighestPhase(tournamentId);

        // Assert
        assertThat(result).isNotEmpty();
        int maxPhaseId = result.getFirst().getPhase().getPhaseId();
        assertThat(result).allMatch(e -> e.getPhase().getPhaseId() == maxPhaseId);
        assertThat(result).allMatch(e -> e.getPosition() == 1);
        assertThat(result).allMatch(e -> e.getTournament().getId().equals(tournamentId));
    }

    @Test
    @Transactional
    void findTopPlayerWithHighestPhase_invalidTournament_returnsEmptyList() {
        // Arrange
        UUID tournamentId = UUID.fromString("99999b90-8527-4c27-ba43-0ac2df6e226c");

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findTopPlayerWithHighestPhase(tournamentId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findTopPlayerWithHighestPhase_nullTournament_returnsEmptyList() {
        // Arrange

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findTopPlayerWithHighestPhase(null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findTopPlayerWithHighestPhase_noPositionOne_returnsEmptyList() {
        // Arrange
        UUID tournamentId = UUID.fromString("33069b90-8527-4c27-ba43-0ac2df6e226c"); // assuming no position=1 for the highest phase

        // Act
        List<SeasonGroupPlayerEntity> result = repository.findTopPlayerWithHighestPhase(tournamentId);

        // Assert
        assertThat(result).isEmpty();
    }
}
