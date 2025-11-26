package pl.derleta.chess.repository.game.save;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;


@ActiveProfiles("test")
@SpringBootTest
class GameSavePlayerRepositoryTest {


    @Autowired
    private GameSavePlayerRepository repository;

    @Test
    @Transactional
    void findAllByGameSaveId_givenExistingGameSaveId_returnsAllPlayers() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");


        // Act
        List<GameSavePlayerEntity> result = repository.findAllByGameSaveId(gameSaveId);

        // Assert
        assertThat(result).hasSize(10);
        assertThat(result).extracting(GameSavePlayerEntity::getId).containsExactlyInAnyOrder(
                UUID.fromString("713e4567-e89b-12d3-a456-426614174000"),
                UUID.fromString("723e4567-e89b-12d3-a456-426614174000"),
                UUID.fromString("733e4567-e89b-12d3-a456-426614174000"),
                UUID.fromString("743e4567-e89b-12d3-a456-426614174000"),
                UUID.fromString("753e4567-e89b-12d3-a456-426614174000"),
                UUID.fromString("763e4567-e89b-12d3-a456-426614174000"),
                UUID.fromString("773e4567-e89b-12d3-a456-426614174000"),
                UUID.fromString("783e4567-e89b-12d3-a456-426614174000"),
                UUID.fromString("793e4567-e89b-12d3-a456-426614174000"),
                UUID.fromString("7a3e4567-e89b-12d3-a456-426614174000")
        );
        assertThat(result).extracting(GameSavePlayerEntity::getFirstName).containsExactlyInAnyOrder(
                "Zollie", "Karlee", "Ky", "Darnell", "Lindon", "Gilberto", "Zora", "Anne-corinne", "Carola", "Phebe"
        );
    }

    @Test
    @Transactional
    void findAllByGameSaveId_givenNonExistingGameSaveId_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.fromString("999e4567-e89b-12d3-a456-426614174000");

        // Act
        List<GameSavePlayerEntity> result = repository.findAllByGameSaveId(gameSaveId);

        // Assert
        assertThat(result).isEmpty();
    }


    @Test
    @Transactional
    void findByGameSaveIdAndPlayerId_givenExistingIds_returnsPlayer() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");

        // Act
        Optional<GameSavePlayerEntity> result = repository.findByGameSaveIdAndPlayerId(gameSaveId, playerId);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(playerId);
        assertThat(result.get().getGameSaveId()).isEqualTo(gameSaveId);
        assertThat(result.get().getFirstName()).isEqualTo("Zollie");
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerId_givenNonExistingPlayerId_returnsEmpty() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("999e4567-e89b-12d3-a456-426614174000");

        // Act
        Optional<GameSavePlayerEntity> result = repository.findByGameSaveIdAndPlayerId(gameSaveId, playerId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerId_givenNonExistingGameSaveId_returnsEmpty() {
        // Arrange
        UUID gameSaveId = UUID.fromString("999e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");

        // Act
        Optional<GameSavePlayerEntity> result = repository.findByGameSaveIdAndPlayerId(gameSaveId, playerId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveIdAndPlayerId_givenBothIdsNonExisting_returnsEmpty() {
        // Arrange
        UUID gameSaveId = UUID.fromString("999e4567-e89b-12d3-a456-426614174000");
        UUID playerId = UUID.fromString("999e4567-e89b-12d3-a456-426614174000");

        // Act
        Optional<GameSavePlayerEntity> result = repository.findByGameSaveIdAndPlayerId(gameSaveId, playerId);

        // Assert
        assertThat(result).isEmpty();
    }

}
