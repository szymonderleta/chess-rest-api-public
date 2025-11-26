package pl.derleta.chess.repository.game.save;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.game.save.GameSaveEntity;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;


@ActiveProfiles("test")
@SpringBootTest
class GameSaveRepositoryTest {

    @Autowired
    private GameSaveRepository gameSaveRepository;

    @Test
    @Transactional
    void findFirstByPlayerIdOrderByUpdatedAtDesc_noSavesForPlayer_returnsEmptyOptional() {
        // Arrange
        final Long playerId = 10L;

        // Act
        final Optional<GameSaveEntity> result = gameSaveRepository
                .findFirstByPlayerIdOrderByUpdatedAtDesc(playerId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findFirstByPlayerIdOrderByUpdatedAtDesc_playerHasMultipleSaves_returnsLatestSave() {
        // Arrange
        Timestamp now = Timestamp.from(Instant.now());
        Timestamp dayAgo = Timestamp.from(Instant.now().minus(1, ChronoUnit.DAYS));
        final Long playerId = 1L;
        UUID gameSavePlayerId = UUID.randomUUID();
        final GameSaveEntity oldSave = createGameSave(playerId, gameSavePlayerId, dayAgo);
        final GameSaveEntity latestSave = createGameSave(playerId, gameSavePlayerId, now);
        final GameSaveEntity otherPlayerSave = createGameSave(2L, UUID.randomUUID(), now);

        gameSaveRepository.save(oldSave);
        gameSaveRepository.save(latestSave);
        gameSaveRepository.save(otherPlayerSave);
        gameSaveRepository.flush();

        // Act
        final Optional<GameSaveEntity> result = gameSaveRepository
                .findFirstByPlayerIdOrderByUpdatedAtDesc(playerId);

        // Assert
        assertThat(result)
                .isPresent()
                .hasValueSatisfying(save -> {
                    assertThat(save.getId()).isEqualTo(latestSave.getId());
                    assertThat(save.getPlayerId()).isEqualTo(playerId);
                    assertThat(save.getUpdatedAt()).isEqualTo(latestSave.getUpdatedAt());
                });
    }

    @Test
    @Transactional
    void findFirstByPlayerIdOrderByUpdatedAtDesc_playerIdIsNull_returnsEmptyOptional() {
        // Arrange

        // Act
        final Optional<GameSaveEntity> result = gameSaveRepository
                .findFirstByPlayerIdOrderByUpdatedAtDesc(null);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllByPlayerIdOrderByUpdatedAtDesc_noSaves_returnsEmptyList() {
        // given
        Long playerId = 123L;

        // when
        List<GameSaveEntity> result = gameSaveRepository.findAllByPlayerIdOrderByUpdatedAtDesc(playerId);

        // then
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findAllByPlayerIdOrderByUpdatedAtDesc_returnsAllInCorrectOrder() {
        // given
        Long playerId = 42L;
        UUID gameSavePlayerId = UUID.randomUUID();
        Timestamp now = Timestamp.from(Instant.now());
        Timestamp earlier = Timestamp.from(Instant.now().minus(2, ChronoUnit.DAYS));
        Timestamp middle = Timestamp.from(Instant.now().minus(1, ChronoUnit.DAYS));

        GameSaveEntity save1 = createGameSave(playerId, gameSavePlayerId, now);
        GameSaveEntity save2 = createGameSave(playerId, gameSavePlayerId, middle);
        GameSaveEntity save3 = createGameSave(playerId, gameSavePlayerId, earlier);
        GameSaveEntity otherPlayerSave = createGameSave(99L, UUID.randomUUID(), now);

        gameSaveRepository.save(save1);
        gameSaveRepository.save(save2);
        gameSaveRepository.save(save3);
        gameSaveRepository.save(otherPlayerSave);
        gameSaveRepository.flush();

        // when
        List<GameSaveEntity> result = gameSaveRepository.findAllByPlayerIdOrderByUpdatedAtDesc(playerId);

        // then
        assertThat(result)
                .hasSize(3)
                .extracting(GameSaveEntity::getId)
                .containsExactly(save1.getId(), save2.getId(), save3.getId());
    }

    @Test
    @Transactional
    void findAllByPlayerIdOrderByUpdatedAtDesc_nullPlayerId_returnsEmptyList() {
        // when
        List<GameSaveEntity> result = gameSaveRepository.findAllByPlayerIdOrderByUpdatedAtDesc(null);

        // then
        assertThat(result).isEmpty();
    }

    private GameSaveEntity createGameSave(Long playerId, UUID gameSavePlayerId, Timestamp updatedAt) {
        Date currentGameDate = Date.valueOf("2021-01-01");
        var name = String.format("%s %s", "Test Save", UUID.randomUUID());
        GameSaveEntity save = new GameSaveEntity();
        save.setGameSavePlayerId(gameSavePlayerId);
        save.setPlayerId(playerId);
        save.setName(name);
        save.setCurrentGameDate(currentGameDate);
        save.setAchievementProgress(0.20f);
        save.setCreatedAt(updatedAt);
        save.setUpdatedAt(updatedAt);
        return save;
    }

}
