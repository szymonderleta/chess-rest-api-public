package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveAwardEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAward;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.factory.AwardTestFactory;
import pl.derleta.chess.mapper.game.save.GameSaveAwardMapper;
import pl.derleta.chess.repository.game.save.GameSaveAwardRepository;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.*;


@ExtendWith(MockitoExtension.class)
class GameSaveAwardProviderImplTest {

    @Mock
    private GameSaveAwardRepository repository;

    @Mock
    private GameSaveAwardMapper mapper;

    @InjectMocks
    private GameSaveAwardProviderImpl provider;

    private UUID gameSaveId;
    private UUID seasonId;
    private UUID gameSavePlayerId;
    private GameSaveAwardEntity entity;
    private GameSaveAward model;

    @BeforeEach
    void setUp() {
        UUID id = UUID.randomUUID();
        gameSaveId = UUID.randomUUID();
        seasonId = UUID.randomUUID();
        gameSavePlayerId = UUID.randomUUID();
        entity = AwardTestFactory.createGameSaveAwardEntity(id, gameSaveId, seasonId);
        model = AwardTestFactory.createGameSaveAward(id, gameSaveId, seasonId);
    }

    @Test
    void findByGameSaveIdAndSeasonId_dataExist_shouldReturnMappedList() {
        // Arrange
        when(repository.findByGameSaveIdAndSeasonId(gameSaveId, seasonId))
                .thenReturn(List.of(entity));
        when(mapper.toModel(any(GameSaveAwardEntity.class)))
                .thenReturn(model);

        // Act
        List<GameSaveAward> result = provider.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        // Assert
        assertThat(result)
                .isNotEmpty()
                .hasSize(1)
                .first()
                .satisfies(award -> {
                    assertThat(award.id()).isEqualTo(entity.getId());
                    assertThat(award.gameSaveId()).isEqualTo(entity.getGameSaveId());
                    assertThat(award.seasonId()).isEqualTo(entity.getSeasonId());
                    assertThat(award.award().name()).isEqualTo(entity.getAward().getName());
                    assertThat(award.bestPlayer().playerId()).isEqualTo(entity.getBestPlayer().getPlayerId());
                    assertThat(award.bestScore()).isEqualTo(entity.getBestScore());
                    assertThat(award.playerScore()).isEqualTo(entity.getPlayerScore());
                });
    }

    @Test
    void findByGameSaveIdAndSeasonId_noDataExist_shouldReturnEmptyList() {
        // Arrange
        when(repository.findByGameSaveIdAndSeasonId(gameSaveId, seasonId))
                .thenReturn(List.of());

        // Act
        List<GameSaveAward> result = provider.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void findByGameSaveIdAndSeasonId_gameSaveIdIsNull_shouldThrowException() {
        // Act & Assert
        InvalidQueryParameterException exception = assertThrows(InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndSeasonId(null, seasonId));

        assertThat(exception).hasMessage(NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findByGameSaveIdAndSeasonId_seasonIdIsNull_shouldThrowException() {
        // Act & Assert
        InvalidQueryParameterException exception = assertThrows(InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndSeasonId(gameSaveId, null));

        assertThat(exception).hasMessage(NULL_SEASON_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findUniqueByGameSaveIdAndPlayerId_dataExist_shouldReturnMappedList() {
        // Arrange
        when(repository.findUniqueByGameSaveIdAndPlayerId(gameSaveId, seasonId))
                .thenReturn(List.of(entity));
        when(mapper.toModel(any(GameSaveAwardEntity.class)))
                .thenReturn(model);

        // Act
        List<GameSaveAward> result = provider.findUniqueByGameSaveIdAndPlayerId(gameSaveId, seasonId);

        // Assert
        assertThat(result)
                .isNotEmpty()
                .hasSize(1)
                .first()
                .satisfies(award -> {
                    assertThat(award.id()).isEqualTo(entity.getId());
                    assertThat(award.gameSaveId()).isEqualTo(entity.getGameSaveId());
                    assertThat(award.award().name()).isEqualTo(entity.getAward().getName());
                    assertThat(award.bestPlayer().playerId()).isEqualTo(entity.getBestPlayer().getPlayerId());
                    assertThat(award.bestScore()).isEqualTo(entity.getBestScore());
                });
    }

    @Test
    void findUniqueByGameSaveIdAndPlayerId_noDataExist_shouldReturnEmptyList() {
        // Arrange
        when(repository.findUniqueByGameSaveIdAndPlayerId(gameSaveId, seasonId))
                .thenReturn(List.of());

        // Act
        List<GameSaveAward> result = provider.findUniqueByGameSaveIdAndPlayerId(gameSaveId, seasonId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void findUniqueByGameSaveIdAndPlayerId_gameSaveIdIsNull_shouldThrowException() {
        // Act & Assert
        InvalidQueryParameterException exception = assertThrows(InvalidQueryParameterException.class,
                () -> provider.findUniqueByGameSaveIdAndPlayerId(null, seasonId));

        assertThat(exception).hasMessage(NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findUniqueByGameSaveIdAndPlayerId_playerIdIsNull_shouldThrowException() {
        // Act & Assert
        InvalidQueryParameterException exception = assertThrows(InvalidQueryParameterException.class,
                () -> provider.findUniqueByGameSaveIdAndPlayerId(gameSaveId, null));

        assertThat(exception).hasMessage(NULL_PLAYER_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void countDistinctAwardId_shouldReturnValueFromRepository() {
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        when(repository.countDistinctAwardId(gameSaveId, playerId)).thenReturn(3);

        int result = provider.countDistinctAwardId(gameSaveId, playerId);

        assertThat(result).isEqualTo(3);
        verify(repository).countDistinctAwardId(gameSaveId, playerId);
    }

    @Test
    void countDistinctAwardId_shouldReturnZeroIfRepositoryReturnsZero() {
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        when(repository.countDistinctAwardId(gameSaveId, playerId)).thenReturn(0);

        int result = provider.countDistinctAwardId(gameSaveId, playerId);

        assertThat(result).isZero();
        verify(repository).countDistinctAwardId(gameSaveId, playerId);
    }

    @Test
    void countDistinctAwardId_gameSaveIdIsNull_shouldThrowException() {
        UUID playerId = UUID.randomUUID();

        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.countDistinctAwardId(null, playerId)
        );
        assertThat(exception).hasMessage(NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository);
    }

    @Test
    void countDistinctAwardId_playerIdIsNull_shouldThrowException() {
        UUID gameSaveId = UUID.randomUUID();

        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.countDistinctAwardId(gameSaveId, null)
        );
        assertThat(exception).hasMessage(NULL_GAME_SAVE_PLAYER_ID);
        verifyNoInteractions(repository);
    }

    @Test
    void findByGameSaveIdAndSeasonIdAndGameSavePlayerId_dataExists_shouldReturnMappedList() {
        when(repository.findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        List<GameSaveAward> result = provider.findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId);

        assertThat(result).containsExactly(model);
        verify(repository).findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findByGameSaveIdAndSeasonIdAndGameSavePlayerId_noDataExists_shouldReturnEmptyList() {
        when(repository.findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId))
                .thenReturn(List.of());

        List<GameSaveAward> result = provider.findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId);

        assertThat(result).isEmpty();
        verify(repository).findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByGameSaveIdAndSeasonIdAndGameSavePlayerId_gameSavePlayerIdIsNull_shouldThrowException() {
        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, null)
        );
        assertThat(exception).hasMessage(NULL_GAME_SAVE_PLAYER_ID);
        verifyNoInteractions(repository, mapper);
    }

}
