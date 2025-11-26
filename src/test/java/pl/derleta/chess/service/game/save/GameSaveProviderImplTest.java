package pl.derleta.chess.service.game.save;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import pl.derleta.chess.domain.entity.game.save.GameSaveEntity;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;
import pl.derleta.chess.repository.game.save.GameSaveRepository;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@SpringBootTest
class GameSaveProviderImplTest {

    @Autowired
    private GameSaveProviderImpl provider;

    @MockBean
    private GameSaveRepository repository;

    @MockBean
    private GameSaveMapper mapper;

    @Test
    @Transactional
    void getLatest_playerExists_shouldReturnLatestGameSave() {
        // Arrange
        long playerId = 1L;
        GameSaveEntity gameSaveEntity = new GameSaveEntity();
        gameSaveEntity.setId(UUID.randomUUID());
        gameSaveEntity.setPlayerId(playerId);
        gameSaveEntity.setName("Sample Save");
        gameSaveEntity.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        GameSave gameSave = new GameSave(
                gameSaveEntity.getId(),
                gameSaveEntity.getName(),
                gameSaveEntity.getGameSavePlayerId(),
                gameSaveEntity.getPlayerId(),
                null,
                new Date(System.currentTimeMillis()),
                2025,
                7,
                null,
                0.20f,
                new Timestamp(System.currentTimeMillis()),
                gameSaveEntity.getUpdatedAt()
        );

        when(repository.findFirstByPlayerIdOrderByUpdatedAtDesc(playerId)).thenReturn(Optional.of(gameSaveEntity));
        when(mapper.toModel(gameSaveEntity)).thenReturn(gameSave);

        // Act
        GameSave result = provider.getLatest(playerId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.playerId()).isEqualTo(playerId);
        assertThat(result.name()).isEqualTo("Sample Save");
        verify(repository, times(1)).findFirstByPlayerIdOrderByUpdatedAtDesc(playerId);
        verify(mapper, times(1)).toModel(gameSaveEntity);
    }

    @Test
    @Transactional
    void getLatest_playerHasNoSaves_shouldReturnNull() {
        // Arrange
        long playerId = 2L;
        when(repository.findFirstByPlayerIdOrderByUpdatedAtDesc(playerId)).thenReturn(Optional.empty());

        // Act
        GameSave result = provider.getLatest(playerId);

        // Assert
        assertThat(result).isNull();
        verify(repository, times(1)).findFirstByPlayerIdOrderByUpdatedAtDesc(playerId);
        verify(mapper, times(0)).toModel(any());
    }

    @Test
    @Transactional
    void getLatest_playerIdInvalid_shouldThrowIllegalArgumentException() {
        // Arrange
        long playerId = -1L;

        // Act & Assert
        IllegalArgumentException exception = null;
        try {
            provider.getLatest(playerId);
        } catch (IllegalArgumentException e) {
            exception = e;
        }

        assertThat(exception).isNotNull();
        verify(repository, times(0)).findFirstByPlayerIdOrderByUpdatedAtDesc(anyLong());
        verify(mapper, times(0)).toModel(any());
    }


    @Test
    void getById_validId_returnsGameSave() {
        UUID id = UUID.randomUUID();
        GameSaveEntity entity = mock(GameSaveEntity.class);
        GameSave gameSave = mock(GameSave.class);

        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(gameSave);

        GameSave result = provider.getById(id);

        assertThat(result).isEqualTo(gameSave);
        verify(repository).findById(id);
        verify(mapper).toModel(entity);
    }

    @Test
    void getById_notFound_returnsNull() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        GameSave result = provider.getById(id);

        assertThat(result).isNull();
        verify(repository).findById(id);
        verifyNoInteractions(mapper);
    }

    @Test
    void getById_nullId_throwsException() {
        assertThatThrownBy(() -> provider.getById(null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }


    @Test
    void findAllByUserId_validUserId_returnsMappedList() {
        Long userId = 1L;
        GameSaveEntity entity1 = mock(GameSaveEntity.class);
        GameSaveEntity entity2 = mock(GameSaveEntity.class);
        GameSave model1 = mock(GameSave.class);
        GameSave model2 = mock(GameSave.class);

        when(repository.findAllByPlayerIdOrderByUpdatedAtDesc(userId)).thenReturn(List.of(entity1, entity2));
        when(mapper.toModel(entity1)).thenReturn(model1);
        when(mapper.toModel(entity2)).thenReturn(model2);

        List<GameSave> result = provider.findAllByUserId(userId);

        assertThat(result).containsExactly(model1, model2);
        verify(repository).findAllByPlayerIdOrderByUpdatedAtDesc(userId);
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }

    @Test
    void findAllByUserId_noResults_returnsEmptyList() {
        Long userId = 2L;
        when(repository.findAllByPlayerIdOrderByUpdatedAtDesc(userId)).thenReturn(List.of());

        List<GameSave> result = provider.findAllByUserId(userId);

        assertThat(result).isEmpty();
        verify(repository).findAllByPlayerIdOrderByUpdatedAtDesc(userId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findAllByUserId_nullUserId_throwsException() {
        assertThatThrownBy(() -> provider.findAllByUserId(null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findById_validUuid_returnsGameSave() {
        // Arrange
        UUID uuid = UUID.randomUUID();
        GameSaveEntity entity = mock(GameSaveEntity.class);
        GameSave gameSave = mock(GameSave.class);

        when(repository.findById(uuid)).thenReturn(Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(gameSave);

        // Act
        GameSave result = provider.findById(uuid);

        // Assert
        assertThat(result).isEqualTo(gameSave);
        verify(repository).findById(uuid);
        verify(mapper).toModel(entity);
    }

    @Test
    void findById_notFound_returnsNull() {
        // Arrange
        UUID uuid = UUID.randomUUID();
        when(repository.findById(uuid)).thenReturn(Optional.empty());

        // Act
        GameSave result = provider.findById(uuid);

        // Assert
        assertThat(result).isNull();
        verify(repository).findById(uuid);
        verifyNoInteractions(mapper);
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void findById_nullUuid_returnsNull() {
        // Arrange
        when(repository.findById(null)).thenReturn(Optional.empty());

        // Act
        GameSave result = provider.findById(null);

        // Assert
        assertThat(result).isNull();
        verify(repository).findById(null);
        verifyNoInteractions(mapper);
    }

}
