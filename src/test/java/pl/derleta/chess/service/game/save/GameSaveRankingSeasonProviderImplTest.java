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
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingSeasonEntity;
import pl.derleta.chess.domain.entity.reference.nationality.NationalityEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.exceptions.InvalidPaginationParametersException;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.game.save.GameSaveRankingSeasonMapper;
import pl.derleta.chess.repository.game.save.GameSaveRankingSeasonRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static pl.derleta.chess.exceptions.InvalidPaginationParametersException.*;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.*;


@ExtendWith(MockitoExtension.class)
class GameSaveRankingSeasonProviderImplTest {

    @Mock
    private GameSaveRankingSeasonRepository repository;

    @Mock
    private GameSaveRankingSeasonMapper mapper;

    @InjectMocks
    private GameSaveRankingSeasonProviderImpl provider;

    @Test
    void findPageByGameSaveIdAndRankingId_withValidParameters_returnsExpectedPage() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Integer rankingId = 2025;
        int page = 0;
        int size = 10;
        GameSaveRankingSeasonEntity entity = new GameSaveRankingSeasonEntity();
        GameSaveRankingSeason model = mock(GameSaveRankingSeason.class);
        Page<GameSaveRankingSeasonEntity> entityPage = new PageImpl<>(List.of(entity));

        when(repository.findPageByGameSaveIdAndRankingId(eq(gameSaveId), eq(rankingId), any(PageRequest.class))).thenReturn(entityPage);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        Page<GameSaveRankingSeason> result = provider.findPageByGameSaveIdAndRankingId(gameSaveId, rankingId, page, size);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getContent()).containsExactly(model);

        ArgumentCaptor<PageRequest> pageRequestCaptor = ArgumentCaptor.forClass(PageRequest.class);
        verify(repository).findPageByGameSaveIdAndRankingId(eq(gameSaveId), eq(rankingId), pageRequestCaptor.capture());

        PageRequest capturedPageRequest = pageRequestCaptor.getValue();
        assertThat(capturedPageRequest.getPageNumber()).isEqualTo(page);
        assertThat(capturedPageRequest.getPageSize()).isEqualTo(size);
        assertThat(capturedPageRequest.getSort()).isEqualTo(
                Sort.by("position").ascending().and(Sort.by("points").descending())
        );
    }

    @Test
    void findPageByGameSaveIdAndRankingId_whenGameSaveIdIsNull_throwsException() {
        // Act & Assert
        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findPageByGameSaveIdAndRankingId(null, 2025, 0, 10)
        );

        assertThat(exception).hasMessage(NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPageByGameSaveIdAndRankingId_whenRankingIdIsNull_throwsException() {
        // Act & Assert
        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findPageByGameSaveIdAndRankingId(UUID.randomUUID(), null, 0, 10)
        );

        assertThat(exception).hasMessage(NULL_RANKING_ID);
        verifyNoInteractions(repository, mapper);
    }


    @Test
    void findPageByGameSaveIdAndRankingId_whenPageIsNull_throwsException() {
        // Act & Assert
        InvalidPaginationParametersException exception = assertThrows(
                InvalidPaginationParametersException.class,
                () -> provider.findPageByGameSaveIdAndRankingId(UUID.randomUUID(), 2025, null, 10)
        );

        assertThat(exception).hasMessage(NULL_PAGE);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPageByGameSaveIdAndRankingId_whenSizeIsNull_throwsException() {
        // Act & Assert
        InvalidPaginationParametersException exception = assertThrows(
                InvalidPaginationParametersException.class,
                () -> provider.findPageByGameSaveIdAndRankingId(UUID.randomUUID(), 2025, 0, null)
        );

        assertThat(exception).hasMessage(NULL_SIZE);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPageByGameSaveIdAndRankingId_whenSizeIsLessThanOne_throwsException() {
        // Act & Assert
        InvalidPaginationParametersException exception = assertThrows(
                InvalidPaginationParametersException.class,
                () -> provider.findPageByGameSaveIdAndRankingId(UUID.randomUUID(), 2025, 0, 0)
        );

        assertThat(exception).hasMessage(INVALID_SIZE);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPageByGameSaveIdAndRankingId_whenRepositoryReturnsEmptyPage_returnsEmptyPage() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Integer rankingId = 2025;
        Page<GameSaveRankingSeasonEntity> emptyPage = Page.empty();
        when(repository.findPageByGameSaveIdAndRankingId(eq(gameSaveId), eq(rankingId), any(PageRequest.class))).thenReturn(emptyPage);

        // Act
        Page<GameSaveRankingSeason> result = provider.findPageByGameSaveIdAndRankingId(gameSaveId, rankingId, 0, 10);

        // Assert
        assertThat(result).isEmpty();
        verifyNoInteractions(mapper);
    }

    @Test
    void findLastByGameSaveIdAndPlayerId_withValidParameters_returnsModel() {
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        GameSaveRankingSeasonEntity entity = new GameSaveRankingSeasonEntity();
        GameSaveRankingSeason model = mock(GameSaveRankingSeason.class);

        when(repository.findLastByGameSaveIdAndPlayerId(gameSaveId, playerId)).thenReturn(Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        GameSaveRankingSeason result = provider.findLastByGameSaveIdAndPlayerId(gameSaveId, playerId);

        assertThat(result).isEqualTo(model);
        verify(repository).findLastByGameSaveIdAndPlayerId(gameSaveId, playerId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findLastByGameSaveIdAndPlayerId_whenNoEntityFound_returnsNull() {
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        when(repository.findLastByGameSaveIdAndPlayerId(gameSaveId, playerId)).thenReturn(Optional.empty());

        GameSaveRankingSeason result = provider.findLastByGameSaveIdAndPlayerId(gameSaveId, playerId);

        assertThat(result).isNull();
        verify(repository).findLastByGameSaveIdAndPlayerId(gameSaveId, playerId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findLastByGameSaveIdAndPlayerId_whenGameSaveIdIsNull_throwsException() {
        UUID playerId = UUID.randomUUID();

        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findLastByGameSaveIdAndPlayerId(null, playerId)
        );
        assertThat(exception).hasMessage(NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findLastByGameSaveIdAndPlayerId_whenPlayerIdIsNull_throwsException() {
        UUID gameSaveId = UUID.randomUUID();

        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findLastByGameSaveIdAndPlayerId(gameSaveId, null)
        );
        assertThat(exception).hasMessage(NULL_PLAYER_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findTopPlayers_withValidParameters_returnsMappedList() {
        UUID gameSaveId = UUID.randomUUID();
        Integer rankingId = 2025;
        Integer position = 105;

        GameSaveRankingSeasonEntity entity = new GameSaveRankingSeasonEntity();
        GameSaveRankingSeason model = mock(GameSaveRankingSeason.class);

        when(repository.findByGameSaveIdAndRankingIdAndMinPosition(gameSaveId, rankingId, position))
                .thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        List<GameSaveRankingSeason> result = provider.findTopPlayers(gameSaveId, rankingId, position);

        assertThat(result).containsExactly(model);
        verify(repository).findByGameSaveIdAndRankingIdAndMinPosition(gameSaveId, rankingId, position);
        verify(mapper).toModel(entity);
    }

    @Test
    void findTopPlayers_withEmptyResult_returnsEmptyList() {
        UUID gameSaveId = UUID.randomUUID();
        Integer rankingId = 2025;
        Integer position = 105;

        when(repository.findByGameSaveIdAndRankingIdAndMinPosition(gameSaveId, rankingId, position))
                .thenReturn(List.of());

        List<GameSaveRankingSeason> result = provider.findTopPlayers(gameSaveId, rankingId, position);

        assertThat(result).isEmpty();
        verify(repository).findByGameSaveIdAndRankingIdAndMinPosition(gameSaveId, rankingId, position);
        verifyNoInteractions(mapper);
    }

    @Test
    void findTopPlayers_withNullGameSaveId_throwsException() {
        Integer rankingId = 2025;
        Integer position = 105;

        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findTopPlayers(null, rankingId, position)
        );
        assertThat(exception).hasMessage(pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findTopPlayers_withNullRankingId_throwsException() {
        UUID gameSaveId = UUID.randomUUID();
        Integer position = 105;

        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findTopPlayers(gameSaveId, null, position)
        );
        assertThat(exception).hasMessage(pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_RANKING_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findTopPlayers_withNullPosition_throwsException() {
        UUID gameSaveId = UUID.randomUUID();
        Integer rankingId = 2025;

        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findTopPlayers(gameSaveId, rankingId, null)
        );
        assertThat(exception).hasMessage(pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_POSITION);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPlayerRankingByGameSaveIdAndRankingId_shouldReturnModel() {
        UUID gameSaveId = UUID.randomUUID();
        Integer rankingId = 2025;
        UUID playerId = UUID.randomUUID();
        GameSaveRankingSeasonEntity entity = new GameSaveRankingSeasonEntity();
        GameSaveRankingSeason model = mock(GameSaveRankingSeason.class);

        when(repository.findPlayerRankingByGameSaveIdAndRankingId(gameSaveId, rankingId, playerId))
                .thenReturn(Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        GameSaveRankingSeason result = provider.findPlayerRankingByGameSaveIdAndRankingId(gameSaveId, rankingId, playerId);

        assertThat(result).isEqualTo(model);
        verify(repository).findPlayerRankingByGameSaveIdAndRankingId(gameSaveId, rankingId, playerId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findPlayerRankingByGameSaveIdAndRankingId_whenNoEntityFound_shouldThrowException() {
        UUID gameSaveId = UUID.randomUUID();
        Integer rankingId = 2025;
        UUID playerId = UUID.randomUUID();

        when(repository.findPlayerRankingByGameSaveIdAndRankingId(gameSaveId, rankingId, playerId))
                .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () ->
                provider.findPlayerRankingByGameSaveIdAndRankingId(gameSaveId, rankingId, playerId)
        );
        verify(repository).findPlayerRankingByGameSaveIdAndRankingId(gameSaveId, rankingId, playerId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findPlayerRankingByGameSaveIdAndRankingId_whenGameSaveIdIsNull_shouldThrowException() {
        Integer rankingId = 2025;
        UUID playerId = UUID.randomUUID();

        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findPlayerRankingByGameSaveIdAndRankingId(null, rankingId, playerId)
        );
        assertThat(exception).hasMessage(NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPlayerRankingByGameSaveIdAndRankingId_whenPlayerIdIsNull_shouldThrowException() {
        UUID gameSaveId = UUID.randomUUID();
        Integer rankingId = 2025;

        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findPlayerRankingByGameSaveIdAndRankingId(gameSaveId, rankingId, null)
        );
        assertThat(exception).hasMessage(NULL_PLAYER_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findPlayerRankingByGameSaveIdAndRankingId_whenRankingIdIsNull_shouldThrowException() {
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findPlayerRankingByGameSaveIdAndRankingId(gameSaveId, null, playerId)
        );
        assertThat(exception).hasMessage(NULL_RANKING_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findBestNationalityPlayers_ValidData_ReturnsBestPlayersForEachNationality() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Integer rankingId = 2025;
        int nationalitiesCount = 3;

        GameSaveRankingSeasonEntity entity1 = mock(GameSaveRankingSeasonEntity.class);
        GameSavePlayerEntity player1 = mock(GameSavePlayerEntity.class);
        NationalityEntity nationality1 = mock(NationalityEntity.class);
        when(entity1.getGameSavePlayer()).thenReturn(player1);
        when(player1.getNationality()).thenReturn(nationality1);
        when(nationality1.getId()).thenReturn(1);

        GameSaveRankingSeasonEntity entity2 = mock(GameSaveRankingSeasonEntity.class);
        GameSavePlayerEntity player2 = mock(GameSavePlayerEntity.class);
        NationalityEntity nationality2 = mock(NationalityEntity.class);
        when(entity2.getGameSavePlayer()).thenReturn(player2);
        when(player2.getNationality()).thenReturn(nationality2);
        when(nationality2.getId()).thenReturn(2);

        GameSaveRankingSeasonEntity entity3 = mock(GameSaveRankingSeasonEntity.class);
        GameSavePlayerEntity player3 = mock(GameSavePlayerEntity.class);
        NationalityEntity nationality3 = mock(NationalityEntity.class);
        when(entity3.getGameSavePlayer()).thenReturn(player3);
        when(player3.getNationality()).thenReturn(nationality3);
        when(nationality3.getId()).thenReturn(1);

        when(repository.findAllByGameSaveIdAndRankingIdOrderByNationalityAndPosition(gameSaveId, rankingId))
                .thenReturn(List.of(entity1, entity2, entity3));

        GameSaveRankingSeason model1 = mock(GameSaveRankingSeason.class);
        GameSaveRankingSeason model2 = mock(GameSaveRankingSeason.class);

        when(mapper.toModel(entity1)).thenReturn(model1);
        when(mapper.toModel(entity2)).thenReturn(model2);

        // Act
        List<GameSaveRankingSeason> result = provider.findBestNationalityPlayers(gameSaveId, rankingId, nationalitiesCount);

        // Assert
        assertThat(result).containsExactly(model1, model2);
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
        verifyNoMoreInteractions(mapper);
    }

    @Test
    void findBestNationalityPlayers_LessEntitiesThanNationalitiesCount_ReturnsAll() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Integer rankingId = 2025;
        int nationalitiesCount = 5;

        GameSaveRankingSeasonEntity entity1 = mock(GameSaveRankingSeasonEntity.class);
        GameSavePlayerEntity player = mock(GameSavePlayerEntity.class);
        NationalityEntity nationality = mock(NationalityEntity.class);

        when(entity1.getGameSavePlayer()).thenReturn(player);
        when(player.getNationality()).thenReturn(nationality);
        when(nationality.getId()).thenReturn(1);

        when(repository.findAllByGameSaveIdAndRankingIdOrderByNationalityAndPosition(gameSaveId, rankingId))
                .thenReturn(List.of(entity1));

        GameSaveRankingSeason model1 = mock(GameSaveRankingSeason.class);
        when(mapper.toModel(entity1)).thenReturn(model1);

        // Act
        List<GameSaveRankingSeason> result = provider.findBestNationalityPlayers(gameSaveId, rankingId, nationalitiesCount);

        // Assert
        assertThat(result).containsExactly(model1);
    }

    @Test
    void findBestNationalityPlayers_NoEntities_ReturnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Integer rankingId = 2025;
        int nationalitiesCount = 3;

        when(repository.findAllByGameSaveIdAndRankingIdOrderByNationalityAndPosition(gameSaveId, rankingId))
                .thenReturn(List.of());

        // Act
        List<GameSaveRankingSeason> result = provider.findBestNationalityPlayers(gameSaveId, rankingId, nationalitiesCount);

        // Assert
        assertThat(result).isEmpty();
        verifyNoInteractions(mapper);
    }

    @Test
    void findBestNationalityPlayers_InvalidParameters_ThrowsException() {
        // Arrange
        Integer rankingId = 2025;
        int nationalitiesCount = 2;

        // Act & Assert
        assertThrows(InvalidQueryParameterException.class, () ->
                provider.findBestNationalityPlayers(null, rankingId, nationalitiesCount)
        );
        verifyNoInteractions(repository, mapper);
    }


    @Test
    void findAllByGameSaveId_validGameSaveId_returnsMappedList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveRankingSeasonEntity entity = new GameSaveRankingSeasonEntity();
        GameSaveRankingSeason model = mock(GameSaveRankingSeason.class);

        when(repository.findAllByGameSaveId(gameSaveId)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<GameSaveRankingSeason> result = provider.findAllByGameSaveId(gameSaveId);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).findAllByGameSaveId(gameSaveId);
        verify(mapper).toModel(entity);
        verifyNoMoreInteractions(repository, mapper);
    }

    @Test
    void findAllByGameSaveId_noEntries_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        when(repository.findAllByGameSaveId(gameSaveId)).thenReturn(List.of());

        // Act
        List<GameSaveRankingSeason> result = provider.findAllByGameSaveId(gameSaveId);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findAllByGameSaveId(gameSaveId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findAllByGameSaveId_nullGameSaveId_throwsException() {
        // Arrange

        // Act & Assert
        InvalidQueryParameterException ex = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findAllByGameSaveId(null)
        );
        assertThat(ex).hasMessage(pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, mapper);
    }

}
