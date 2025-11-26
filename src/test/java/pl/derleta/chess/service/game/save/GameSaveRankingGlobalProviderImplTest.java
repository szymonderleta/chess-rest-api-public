package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingGlobalEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.exceptions.InvalidPaginationParametersException;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.game.save.GameSaveRankingGlobalMapper;
import pl.derleta.chess.repository.game.save.GameSaveRankingGlobalRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static pl.derleta.chess.exceptions.InvalidPaginationParametersException.*;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;


@ExtendWith(MockitoExtension.class)
class GameSaveRankingGlobalProviderImplTest {

    @Mock
    private GameSaveRankingGlobalRepository repository;

    @Mock
    private GameSaveRankingGlobalMapper mapper;

    @InjectMocks
    private GameSaveRankingGlobalProviderImpl provider;

    @Test
    void findPageByGameSaveId_withValidParameters_returnsExpectedPage() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        int page = 0;
        int size = 10;
        GameSaveRankingGlobalEntity entity = new GameSaveRankingGlobalEntity();
        GameSaveRankingGlobal model = mock(GameSaveRankingGlobal.class);
        Page<GameSaveRankingGlobalEntity> entityPage = new PageImpl<>(List.of(entity));

        when(repository.findPageByGameSaveId(eq(gameSaveId), any(PageRequest.class))).thenReturn(entityPage);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        Page<GameSaveRankingGlobal> result = provider.findPageByGameSaveId(gameSaveId, page, size);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getContent()).containsExactly(model);

        ArgumentCaptor<PageRequest> pageRequestCaptor = ArgumentCaptor.forClass(PageRequest.class);
        verify(repository).findPageByGameSaveId(eq(gameSaveId), pageRequestCaptor.capture());

        PageRequest capturedPageRequest = pageRequestCaptor.getValue();
        assertThat(capturedPageRequest.getPageNumber()).isEqualTo(page);
        assertThat(capturedPageRequest.getPageSize()).isEqualTo(size);
        assertThat(capturedPageRequest.getSort()).isEqualTo(
                Sort.by("position").ascending().and(Sort.by("points").descending())
        );
    }

    @Test
    void findPageByGameSaveId_whenGameSaveIdIsNull_throwsException() {
        // Act & Assert
        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findPageByGameSaveId(null, 0, 10)
        );

        assertThat(exception).hasMessage(NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPageByGameSaveId_whenPageIsNull_throwsException() {
        // Act & Assert
        InvalidPaginationParametersException exception = assertThrows(
                InvalidPaginationParametersException.class,
                () -> provider.findPageByGameSaveId(UUID.randomUUID(), null, 10)
        );

        assertThat(exception).hasMessage(NULL_PAGE);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPageByGameSaveId_whenSizeIsNull_throwsException() {
        // Act & Assert
        InvalidPaginationParametersException exception = assertThrows(
                InvalidPaginationParametersException.class,
                () -> provider.findPageByGameSaveId(UUID.randomUUID(), 0, null)
        );

        assertThat(exception).hasMessage(NULL_SIZE);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPageByGameSaveId_whenSizeIsLessThanOne_throwsException() {
        // Act & Assert
        InvalidPaginationParametersException exception = assertThrows(
                InvalidPaginationParametersException.class,
                () -> provider.findPageByGameSaveId(UUID.randomUUID(), 0, 0)
        );

        assertThat(exception).hasMessage(INVALID_SIZE);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPageByGameSaveId_whenRepositoryReturnsEmptyPage_returnsEmptyPage() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Page<GameSaveRankingGlobalEntity> emptyPage = Page.empty();
        when(repository.findPageByGameSaveId(eq(gameSaveId), any(PageRequest.class))).thenReturn(emptyPage);

        // Act
        Page<GameSaveRankingGlobal> result = provider.findPageByGameSaveId(gameSaveId, 0, 10);

        // Assert
        assertThat(result).isEmpty();
        verifyNoInteractions(mapper);
    }

    @Test
    void findByGameSaveIdAndPlayerId_withValidParameters_returnsModel() {
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        GameSaveRankingGlobalEntity entity = new GameSaveRankingGlobalEntity();
        GameSaveRankingGlobal model = mock(GameSaveRankingGlobal.class);

        when(repository.findByGameSaveIdAndPlayerId(gameSaveId, playerId)).thenReturn(Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        GameSaveRankingGlobal result = provider.findByGameSaveIdAndPlayerId(gameSaveId, playerId);

        assertThat(result).isEqualTo(model);
        verify(repository).findByGameSaveIdAndPlayerId(gameSaveId, playerId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findByGameSaveIdAndPlayerId_whenRepositoryReturnsEmpty_returnsNull() {
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        when(repository.findByGameSaveIdAndPlayerId(gameSaveId, playerId)).thenReturn(Optional.empty());

        GameSaveRankingGlobal result = provider.findByGameSaveIdAndPlayerId(gameSaveId, playerId);

        assertThat(result).isNull();
        verify(repository).findByGameSaveIdAndPlayerId(gameSaveId, playerId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByGameSaveIdAndPlayerId_whenGameSaveIdIsNull_throwsException() {
        UUID playerId = UUID.randomUUID();

        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndPlayerId(null, playerId)
        );

        assertThat(exception).hasMessageContaining("gameSaveId");
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findByGameSaveIdAndPlayerId_whenPlayerIdIsNull_throwsException() {
        UUID gameSaveId = UUID.randomUUID();

        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndPlayerId(gameSaveId, null)
        );

        assertThat(exception).hasMessageContaining("playerId");
        verifyNoInteractions(repository, mapper);
    }


    @Test
    void findAllByGameSaveId_entitiesExist_returnsMappedList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveRankingGlobalEntity entity = mock(GameSaveRankingGlobalEntity.class);
        GameSaveRankingGlobal model = mock(GameSaveRankingGlobal.class);
        when(repository.findAllByGameSaveId(gameSaveId)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<GameSaveRankingGlobal> result = provider.findAllByGameSaveId(gameSaveId);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findAllByGameSaveId(gameSaveId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findAllByGameSaveId_noEntities_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        when(repository.findAllByGameSaveId(gameSaveId)).thenReturn(List.of());

        // Act
        List<GameSaveRankingGlobal> result = provider.findAllByGameSaveId(gameSaveId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findAllByGameSaveId(gameSaveId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findAllByGameSaveId_nullGameSaveId_throwsException() {
        // Arrange

        // Act & Assert
        assertThatThrownBy(() -> provider.findAllByGameSaveId(null))
                .isInstanceOf(RuntimeException.class);
        verifyNoInteractions(repository, mapper);
    }

}
