package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveSeasonEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;
import pl.derleta.chess.repository.game.save.GameSaveSeasonRepository;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;
import static pl.derleta.chess.util.StatusUtils.FINISHED_STATUS_ID;


@ExtendWith(MockitoExtension.class)
class GameSaveSeasonProviderImplTest {

    @Mock
    private GameSaveSeasonRepository repository;

    @Mock
    private GameSaveSeasonMapper mapper;

    @InjectMocks
    private GameSaveSeasonProviderImpl provider;

    @Test
    void findLastTenByGameSaveId_whenValidId_returnsResults() {
        // Arrange
        UUID validId = UUID.randomUUID();
        List<GameSaveSeasonEntity> entities = List.of(new GameSaveSeasonEntity());
        List<GameSaveSeason> expectedSeasons = List.of(SeasonTestFactory.createGameSaveSeason());

        when(repository.findLastTenByGameSaveId(validId)).thenReturn(entities);
        when(mapper.toModel(any(GameSaveSeasonEntity.class))).thenReturn(expectedSeasons.getFirst());

        // Act
        List<GameSaveSeason> result = provider.findLastTenByGameSaveId(validId);

        // Assert
        assertThat(result)
                .isNotNull()
                .isEqualTo(expectedSeasons);
        verify(repository).findLastTenByGameSaveId(validId);
        verify(mapper).toModel(entities.getFirst());
    }

    @Test
    void findLastTenByGameSaveId_whenNoResults_returnsEmptyList() {
        // Arrange
        UUID validId = UUID.randomUUID();
        when(repository.findLastTenByGameSaveId(validId)).thenReturn(List.of());

        // Act
        List<GameSaveSeason> result = provider.findLastTenByGameSaveId(validId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findLastTenByGameSaveId(validId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findLastTenByGameSaveId_whenMapperThrowsException_propagatesException() {
        // Arrange
        UUID validId = UUID.randomUUID();
        List<GameSaveSeasonEntity> entities = List.of(new GameSaveSeasonEntity());
        RuntimeException expectedException = new RuntimeException("Mapping error");

        when(repository.findLastTenByGameSaveId(validId)).thenReturn(entities);
        when(mapper.toModel(any(GameSaveSeasonEntity.class))).thenThrow(expectedException);

        // Act & Assert
        assertThatThrownBy(() -> provider.findLastTenByGameSaveId(validId))
                .isEqualTo(expectedException);
        verify(repository).findLastTenByGameSaveId(validId);
        verify(mapper).toModel(entities.getFirst());
    }

    @Test
    void findLastTenByGameSaveId_whenSizeIsNull_throwsException() {
        // Act & Assert
        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findLastTenByGameSaveId(null)
        );

        assertThat(exception).hasMessage(NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findLastByGameSaveId_whenValidId_returnsResult() {
        // Arrange
        UUID validId = UUID.randomUUID();
        GameSaveSeasonEntity entity = new GameSaveSeasonEntity();
        GameSaveSeason expected = mock(GameSaveSeason.class);

        when(repository.findLastByGameSaveId(validId)).thenReturn(java.util.Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(expected);

        // Act
        GameSaveSeason result = provider.findLastByGameSaveId(validId);

        // Assert
        assertThat(result).isEqualTo(expected);
        verify(repository).findLastByGameSaveId(validId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findLastByGameSaveId_whenNoResult_throwsException() {
        // Arrange
        UUID validId = UUID.randomUUID();
        when(repository.findLastByGameSaveId(validId)).thenReturn(java.util.Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> provider.findLastByGameSaveId(validId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(validId.toString());
        verify(repository).findLastByGameSaveId(validId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findLastByGameSaveId_whenIdIsNull_throwsException() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findLastByGameSaveId(null))
                .isInstanceOf(pl.derleta.chess.exceptions.InvalidQueryParameterException.class)
                .hasMessage(NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void countFinishedByGameSaveId_whenValidId_returnsCount() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        int expectedCount = 5;
        when(repository.countByGameSaveIdAndStatus(gameSaveId, FINISHED_STATUS_ID)).thenReturn(expectedCount);

        // Act
        int result = provider.countFinishedByGameSaveId(gameSaveId);

        // Assert
        assertThat(result).isEqualTo(expectedCount);
        verify(repository).countByGameSaveIdAndStatus(gameSaveId, FINISHED_STATUS_ID);
    }

    @Test
    void countFinishedByGameSaveId_whenNoResults_returnsZero() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        when(repository.countByGameSaveIdAndStatus(gameSaveId, FINISHED_STATUS_ID)).thenReturn(0);

        // Act
        int result = provider.countFinishedByGameSaveId(gameSaveId);

        // Assert
        assertThat(result).isZero();
        verify(repository).countByGameSaveIdAndStatus(gameSaveId, FINISHED_STATUS_ID);
    }

    @Test
    void countFinishedByGameSaveId_whenIdIsNull_throwsException() {
        // Act & Assert
        assertThrows(
                pl.derleta.chess.exceptions.InvalidQueryParameterException.class,
                () -> provider.countFinishedByGameSaveId(null)
        );
        verifyNoInteractions(repository);
    }

    @Test
    void findPreviousByGameSaveId_whenValidId_returnsResult() {
        // Arrange
        UUID validId = UUID.randomUUID();
        GameSaveSeasonEntity entity = new GameSaveSeasonEntity();
        GameSaveSeason expected = mock(GameSaveSeason.class);

        when(repository.findLastByGameSaveIdAndStatus(validId, FINISHED_STATUS_ID)).thenReturn(java.util.Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(expected);

        // Act
        GameSaveSeason result = provider.findPreviousByGameSaveId(validId);

        // Assert
        assertThat(result).isEqualTo(expected);
        verify(repository).findLastByGameSaveIdAndStatus(validId, FINISHED_STATUS_ID);
        verify(mapper).toModel(entity);
    }

    @Test
    void findPreviousByGameSaveId_whenNoResult_throwsException() {
        // Arrange
        UUID validId = UUID.randomUUID();
        when(repository.findLastByGameSaveIdAndStatus(validId, FINISHED_STATUS_ID)).thenReturn(java.util.Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> provider.findPreviousByGameSaveId(validId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(validId.toString());
        verify(repository).findLastByGameSaveIdAndStatus(validId, FINISHED_STATUS_ID);
        verifyNoInteractions(mapper);
    }

    @Test
    void findPreviousByGameSaveId_whenIdIsNull_throwsException() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findPreviousByGameSaveId(null))
                .isInstanceOf(pl.derleta.chess.exceptions.InvalidQueryParameterException.class)
                .hasMessage(NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, mapper);
    }

}
