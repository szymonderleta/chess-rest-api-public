package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.game.save.GameSavePlayerMapper;
import pl.derleta.chess.repository.game.save.GameSavePlayerRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameSavePlayerProviderImplTest {
    @Mock
    private GameSavePlayerRepository repository;

    @Mock
    private GameSavePlayerMapper mapper;

    @InjectMocks
    private GameSavePlayerProviderImpl provider;


    @Test
    void findByGameSave_givenExistingPlayers_returnsMappedList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSavePlayerEntity entity = mock(GameSavePlayerEntity.class);
        GameSavePlayer model = mock(GameSavePlayer.class);
        when(repository.findAllByGameSaveId(gameSaveId)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<GameSavePlayer> result = provider.findByGameSave(gameSaveId);

        // Assert
        assertThat(result).hasSize(1).containsExactly(model);
        verify(repository).findAllByGameSaveId(gameSaveId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findByGameSave_givenNoPlayers_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        when(repository.findAllByGameSaveId(gameSaveId)).thenReturn(List.of());

        // Act
        List<GameSavePlayer> result = provider.findByGameSave(gameSaveId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findAllByGameSaveId(gameSaveId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByGameSave_givenNull_throwsException() {
        // Arrange
        // No setup needed

        // Act & Assert
        assertThrows(InvalidQueryParameterException.class, () -> provider.findByGameSave(null));
        verifyNoInteractions(repository);
        verifyNoInteractions(mapper);
    }


    @Test
    void findByGameSaveAndPlayerId_givenValidIds_returnsMappedPlayer() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        GameSavePlayerEntity entity = mock(GameSavePlayerEntity.class);
        GameSavePlayer model = mock(GameSavePlayer.class);
        when(repository.findByGameSaveIdAndPlayerId(gameSaveId, playerId)).thenReturn(Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        GameSavePlayer result = provider.findByGameSaveAndPlayerId(gameSaveId, playerId);

        // Assert
        assertThat(result).isEqualTo(model);
        verify(repository).findByGameSaveIdAndPlayerId(gameSaveId, playerId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findByGameSaveAndPlayerId_givenMissingPlayer_returnsNull() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        when(repository.findByGameSaveIdAndPlayerId(gameSaveId, playerId)).thenReturn(Optional.empty());

        // Act
        GameSavePlayer result = provider.findByGameSaveAndPlayerId(gameSaveId, playerId);

        // Assert
        assertThat(result).isNull();
        verify(repository).findByGameSaveIdAndPlayerId(gameSaveId, playerId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByGameSaveAndPlayerId_givenNullGameSaveId_throwsException() {
        // Arrange
        UUID playerId = UUID.randomUUID();

        // Act & Assert
        assertThrows(RuntimeException.class, () -> provider.findByGameSaveAndPlayerId(null, playerId));
        verifyNoInteractions(repository);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByGameSaveAndPlayerId_givenNullPlayerId_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThrows(RuntimeException.class, () -> provider.findByGameSaveAndPlayerId(gameSaveId, null));
        verifyNoInteractions(repository);
        verifyNoInteractions(mapper);
    }

}
