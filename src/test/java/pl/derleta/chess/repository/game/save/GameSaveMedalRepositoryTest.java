package pl.derleta.chess.repository.game.save;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.game.save.GameSaveMedalEntity;

import java.sql.Timestamp;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
class GameSaveMedalRepositoryTest {

    @Autowired
    private GameSaveMedalRepository repository;

    private final UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private final UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private final UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");
    private final int year = 2024;
    private final Timestamp timestamp = Timestamp.valueOf("2025-07-19 14:05:26");

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndPlayerId_verifyUUIDHandling() {
        // Arrange
        UUID testSeasonId = UUID.randomUUID();

        // Act
        List<GameSaveMedalEntity> result = repository.findByGameSaveIdAndSeasonIdAndPlayerId(
                gameSaveId, testSeasonId, playerId);

        // Assert
        assertThat(result).isEmpty();
    }


    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndPlayerId_existingRecords_returnsMedals() {
        // Act
        List<GameSaveMedalEntity> result = repository.findByGameSaveIdAndSeasonIdAndPlayerId(gameSaveId, seasonId, playerId);

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(9)
                .allSatisfy(medal -> {
                    assertThat(medal.getGameSaveId()).isEqualTo(gameSaveId);
                    assertThat(medal.getSeasonId()).isEqualTo(seasonId);
                    assertThat(medal.getGameSavePlayer().getId()).isEqualTo(playerId);
                    assertThat(medal.getTrophy()).isNotNull();
                    assertThat(medal.getTrophy().getId()).isBetween(1, 3);
                    assertThat(medal.getPosition()).isBetween(1, 3);
                    assertThat(medal.getCreatedAt())
                            .isNotNull()
                            .isEqualTo(timestamp);
                    assertThat(medal.getUpdatedAt())
                            .isNotNull()
                            .isEqualTo(timestamp);
                });
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndPlayerId_nonExistingGameSave_returnsEmptyList() {
        // Arrange
        UUID nonExistentGameSaveId = UUID.randomUUID();

        // Act
        List<GameSaveMedalEntity> result = repository.findByGameSaveIdAndSeasonIdAndPlayerId(nonExistentGameSaveId, seasonId, playerId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndPlayerId_nonExistingSeason_returnsEmptyList() {
        // Arrange
        UUID nonExistentSeasonId = UUID.randomUUID();

        // Act
        List<GameSaveMedalEntity> result = repository.findByGameSaveIdAndSeasonIdAndPlayerId(gameSaveId, nonExistentSeasonId, playerId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndPlayerId_nonExistingPlayer_returnsEmptyList() {
        // Arrange
        UUID nonExistentPlayerId = UUID.fromString("00000000-0000-0000-0000-000000000000");

        // Act
        List<GameSaveMedalEntity> result = repository.findByGameSaveIdAndSeasonIdAndPlayerId(gameSaveId, seasonId, nonExistentPlayerId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndPlayerId_verifyOrderingByTrophyId_medalsSortedByTrophyId() {
        // Act
        List<GameSaveMedalEntity> result = repository.findByGameSaveIdAndSeasonIdAndPlayerId(gameSaveId, seasonId, playerId);

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(9);

        // Verify ordering
        List<Integer> trophyIds = result.stream()
                .map(medal -> medal.getTrophy().getId())
                .toList();
        assertThat(trophyIds).isSorted();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndPlayerId_verifyPositions_correctPositionsForEachTrophy() {
        // Act
        List<GameSaveMedalEntity> result = repository.findByGameSaveIdAndSeasonIdAndPlayerId(gameSaveId, seasonId, playerId);

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(9);

        for (int trophyId = 1; trophyId <= 3; trophyId++) {
            final int currentTrophyId = trophyId;
            List<GameSaveMedalEntity> medalsForTrophy = result.stream()
                    .filter(medal -> medal.getTrophy().getId() == currentTrophyId)
                    .toList();

            assertThat(medalsForTrophy)
                    .hasSize(3)
                    .extracting(GameSaveMedalEntity::getPosition)
                    .containsExactly(1, 2, 3);
        }
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndPlayerId_nullParameters_returnsEmptyList() {
        // Act & Assert
        assertThat(repository.findByGameSaveIdAndSeasonIdAndPlayerId(null, seasonId, playerId)).isEmpty();
        assertThat(repository.findByGameSaveIdAndSeasonIdAndPlayerId(gameSaveId, null, playerId)).isEmpty();
        assertThat(repository.findByGameSaveIdAndSeasonIdAndPlayerId(gameSaveId, seasonId, null)).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndTournamentIds_ExistingTournaments_ReturnsCorrectMedals() {
        // Arrange
        Set<Integer> tournamentIds = Set.of(1, 2);

        // Act
        List<GameSaveMedalEntity> result = repository.findByGameSaveIdAndSeasonIdAndTournamentIds(
                gameSaveId, seasonId, tournamentIds);

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(6)
                .allSatisfy(medal -> {
                    assertThat(medal.getGameSaveId()).isEqualTo(gameSaveId);
                    assertThat(medal.getSeasonId()).isEqualTo(seasonId);
                    assertThat(tournamentIds).contains(medal.getTrophy().getId());
                    assertThat(medal.getCreatedAt()).isEqualTo(timestamp);
                    assertThat(medal.getUpdatedAt()).isEqualTo(timestamp);
                });
        // Should be sorted by trophy id
        assertThat(result)
                .extracting(m -> m.getTrophy().getId())
                .isSorted();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndTournamentIds_SingleTournament_ReturnsMedalsForThatTournament() {
        // Arrange
        Set<Integer> tournamentIds = Set.of(3);

        // Act
        List<GameSaveMedalEntity> result = repository.findByGameSaveIdAndSeasonIdAndTournamentIds(
                gameSaveId, seasonId, tournamentIds);

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(3)
                .allSatisfy(medal -> assertThat(medal.getTrophy().getId()).isEqualTo(3));
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndTournamentIds_EmptyTournamentIds_ReturnsEmptyList() {
        // Arrange
        Set<Integer> tournamentIds = Set.of();

        // Act
        List<GameSaveMedalEntity> result = repository.findByGameSaveIdAndSeasonIdAndTournamentIds(
                gameSaveId, seasonId, tournamentIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndTournamentIds_NonExistingTournamentIds_ReturnsEmptyList() {
        // Arrange
        Set<Integer> tournamentIds = Set.of(99, 100);

        // Act
        List<GameSaveMedalEntity> result = repository.findByGameSaveIdAndSeasonIdAndTournamentIds(
                gameSaveId, seasonId, tournamentIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndTournamentIds_NonExistingGameSaveId_ReturnsEmptyList() {
        // Arrange
        UUID nonExistentGameSaveId = UUID.randomUUID();
        Set<Integer> tournamentIds = Set.of(1, 2, 3);

        // Act
        List<GameSaveMedalEntity> result = repository.findByGameSaveIdAndSeasonIdAndTournamentIds(
                nonExistentGameSaveId, seasonId, tournamentIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndTournamentIds_NonExistingSeasonId_ReturnsEmptyList() {
        // Arrange
        UUID nonExistentSeasonId = UUID.randomUUID();
        Set<Integer> tournamentIds = Set.of(1, 2, 3);

        // Act
        List<GameSaveMedalEntity> result = repository.findByGameSaveIdAndSeasonIdAndTournamentIds(
                gameSaveId, nonExistentSeasonId, tournamentIds);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndSeasonIdAndTournamentIds_NullParameters_ReturnsEmptyList() {
        // Act & Assert
        assertThat(repository.findByGameSaveIdAndSeasonIdAndTournamentIds(null, seasonId, Set.of(1))).isEmpty();
        assertThat(repository.findByGameSaveIdAndSeasonIdAndTournamentIds(gameSaveId, null, Set.of(1))).isEmpty();
        assertThat(repository.findByGameSaveIdAndSeasonIdAndTournamentIds(gameSaveId, seasonId, null)).isEmpty();
    }


    @Test
    @Transactional
    void findByGameSaveIdAndPlayerIdAndYear_existingRecords_returnsMedals() {
        // Act
        List<GameSaveMedalEntity> result = repository.findByGameSaveIdAndPlayerIdAndYear(gameSaveId, playerId, year);

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(9)
                .allSatisfy(medal -> {
                    assertThat(medal.getGameSaveId()).isEqualTo(gameSaveId);
                    assertThat(medal.getGameSavePlayer().getId()).isEqualTo(playerId);
                    assertThat(medal.getCreatedAt()).isEqualTo(timestamp);
                    assertThat(medal.getUpdatedAt()).isEqualTo(timestamp);
                });
        // Should be sorted by trophy id
        assertThat(result)
                .extracting(m -> m.getTrophy().getId())
                .isSorted();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerIdAndYear_wrongYear_returnsEmptyList() {
        // Arrange
        int wrongYear = 2023;

        // Act
        List<GameSaveMedalEntity> result = repository.findByGameSaveIdAndPlayerIdAndYear(gameSaveId, playerId, wrongYear);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerIdAndYear_wrongGameSaveId_returnsEmptyList() {
        // Arrange
        UUID wrongGameSaveId = UUID.randomUUID();

        // Act
        List<GameSaveMedalEntity> result = repository.findByGameSaveIdAndPlayerIdAndYear(wrongGameSaveId, playerId, year);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerIdAndYear_wrongPlayerId_returnsEmptyList() {
        // Arrange
        UUID wrongPlayerId = UUID.randomUUID();

        // Act
        List<GameSaveMedalEntity> result = repository.findByGameSaveIdAndPlayerIdAndYear(gameSaveId, wrongPlayerId, year);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerIdAndYear_nullParameters_returnsEmptyList() {
        // Act & Assert
        assertThat(repository.findByGameSaveIdAndPlayerIdAndYear(null, playerId, year)).isEmpty();
        assertThat(repository.findByGameSaveIdAndPlayerIdAndYear(gameSaveId, null, year)).isEmpty();
        assertThat(repository.findByGameSaveIdAndPlayerIdAndYear(gameSaveId, playerId, 0)).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerIdAndYear_verifyPositionsAndTrophyIds_correctMapping() {
        // Act
        List<GameSaveMedalEntity> result = repository.findByGameSaveIdAndPlayerIdAndYear(gameSaveId, playerId, year);

        // Assert
        assertThat(result).hasSize(9);
        for (int trophyId = 1; trophyId <= 3; trophyId++) {
            final int currentTrophyId = trophyId;
            List<GameSaveMedalEntity> medalsForTrophy = result.stream()
                    .filter(medal -> medal.getTrophy().getId() == currentTrophyId)
                    .toList();

            assertThat(medalsForTrophy)
                    .hasSize(3)
                    .extracting(GameSaveMedalEntity::getPosition)
                    .containsExactly(1, 2, 3);
        }
    }

    @Test
    @Transactional
    void findAllMedalsFromTopMedalOwnersInSeason_singlePlayerWithGoldMedals_returnsAllTheirMedals() {
        // Arrange
        Integer goldTrophyId = 1;

        // Act
        List<GameSaveMedalEntity> result = repository.findAllMedalsFromTopMedalOwnersInSeason(
                gameSaveId, seasonId, goldTrophyId);

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(9) // All medals for the player with gold medals
                .allSatisfy(medal -> {
                    assertThat(medal.getGameSaveId()).isEqualTo(gameSaveId);
                    assertThat(medal.getSeasonId()).isEqualTo(seasonId);
                    assertThat(medal.getGameSavePlayer().getId()).isEqualTo(playerId);
                });

        // Verify ordering by trophy_id
        assertThat(result)
                .extracting(m -> m.getTrophy().getId())
                .containsExactly(1, 1, 1, 2, 2, 2, 3, 3, 3)
                .isSorted();
    }

    @Test
    @Transactional
    void findAllMedalsFromTopMedalOwnersInSeason_noGoldMedalsExist_returnsEmptyList() {
        // Arrange
        Integer nonExistentGoldTrophyId = 99;

        // Act
        List<GameSaveMedalEntity> result = repository.findAllMedalsFromTopMedalOwnersInSeason(
                gameSaveId, seasonId, nonExistentGoldTrophyId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllMedalsFromTopMedalOwnersInSeason_nonExistentGameSave_returnsEmptyList() {
        // Arrange
        UUID nonExistentGameSaveId = UUID.randomUUID();
        Integer goldTrophyId = 1;

        // Act
        List<GameSaveMedalEntity> result = repository.findAllMedalsFromTopMedalOwnersInSeason(
                nonExistentGameSaveId, seasonId, goldTrophyId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllMedalsFromTopMedalOwnersInSeason_nonExistentSeason_returnsEmptyList() {
        // Arrange
        UUID nonExistentSeasonId = UUID.randomUUID();
        Integer goldTrophyId = 1;

        // Act
        List<GameSaveMedalEntity> result = repository.findAllMedalsFromTopMedalOwnersInSeason(
                gameSaveId, nonExistentSeasonId, goldTrophyId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllMedalsFromTopMedalOwnersInSeason_silverTrophyAsGold_returnsAllMedalsFromSilverWinners() {
        // Arrange
        Integer silverTrophyId = 2; // Using silver trophy as "gold" parameter

        // Act
        List<GameSaveMedalEntity> result = repository.findAllMedalsFromTopMedalOwnersInSeason(
                gameSaveId, seasonId, silverTrophyId);

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(9) // All medals for players who have silver medals (same player in test data)
                .allSatisfy(medal -> {
                    assertThat(medal.getGameSaveId()).isEqualTo(gameSaveId);
                    assertThat(medal.getSeasonId()).isEqualTo(seasonId);
                    assertThat(medal.getGameSavePlayer().getId()).isEqualTo(playerId);
                });
    }

    @Test
    @Transactional
    void findAllMedalsFromTopMedalOwnersInSeason_nullParameters_returnsEmptyList() {
        // Arrange
        Integer goldTrophyId = 1;

        // Act & Assert
        assertThat(repository.findAllMedalsFromTopMedalOwnersInSeason(null, seasonId, goldTrophyId)).isEmpty();
        assertThat(repository.findAllMedalsFromTopMedalOwnersInSeason(gameSaveId, null, goldTrophyId)).isEmpty();
        assertThat(repository.findAllMedalsFromTopMedalOwnersInSeason(gameSaveId, seasonId, null)).isEmpty();
    }

}
