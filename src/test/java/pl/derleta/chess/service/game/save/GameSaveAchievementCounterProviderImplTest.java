package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementCounterEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementCounterMapper;
import pl.derleta.chess.repository.game.save.GameSaveAchievementCounterRepository;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_ACHIEVEMENT_ID;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;


@ExtendWith(MockitoExtension.class)
class GameSaveAchievementCounterProviderImplTest {

    @Mock
    private GameSaveAchievementCounterRepository repository;

    @Mock
    private GameSaveAchievementCounterMapper mapper;

    @InjectMocks
    private GameSaveAchievementCounterProviderImpl provider;

    private UUID gameSaveId;
    private Integer achievementId;
    private GameSaveAchievementCounter model;

    @BeforeEach
    void setUp() {
        gameSaveId = UUID.randomUUID();
        achievementId = 1;
        model = mock(GameSaveAchievementCounter.class);
    }

    @Test
    void findByGameSaveId_dataExists_shouldReturnMappedList() {
        var entity = mock(GameSaveAchievementCounterEntity.class);
        when(repository.findByGameSaveId(gameSaveId)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        List<GameSaveAchievementCounter> result = provider.findByGameSaveId(gameSaveId);

        assertThat(result).isNotEmpty().containsExactly(model);
        verify(repository).findByGameSaveId(gameSaveId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findByGameSaveId_noDataExists_shouldReturnEmptyList() {
        when(repository.findByGameSaveId(gameSaveId)).thenReturn(List.of());

        List<GameSaveAchievementCounter> result = provider.findByGameSaveId(gameSaveId);

        assertThat(result).isEmpty();
        verify(repository).findByGameSaveId(gameSaveId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByGameSaveId_gameSaveIdIsNull_shouldThrowException() {
        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findByGameSaveId(null)
        );
        assertThat(exception).hasMessage(NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findByGameSaveIdAndAchievementId_dataExists_shouldReturnMappedOptional() {
        when(repository.findByGameSaveIdAndTypeId(gameSaveId, achievementId)).thenReturn(Optional.of(mock()));
        when(mapper.toModel(any())).thenReturn(model);

        GameSaveAchievementCounter result = provider.findByGameSaveIdAndAchievementId(gameSaveId, achievementId);

        assertThat(result).isNotNull();
        verify(repository).findByGameSaveIdAndTypeId(gameSaveId, achievementId);
        verify(mapper).toModel(any());
    }

    @Test
    void findByGameSaveIdAndAchievementId_noDataExists_shouldReturnEmptyOptional() {
        when(repository.findByGameSaveIdAndTypeId(gameSaveId, achievementId)).thenReturn(Optional.empty());

        GameSaveAchievementCounter result = provider.findByGameSaveIdAndAchievementId(gameSaveId, achievementId);

        assertThat(result).isNull();
        verify(repository).findByGameSaveIdAndTypeId(gameSaveId, achievementId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByGameSaveIdAndAchievementId_gameSaveIdIsNull_shouldThrowException() {
        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndAchievementId(null, achievementId)
        );
        assertThat(exception).hasMessage(NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findByGameSaveIdAndAchievementId_achievementIdIsNull_shouldThrowException() {
        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndAchievementId(gameSaveId, null)
        );
        assertThat(exception).hasMessage(NULL_ACHIEVEMENT_ID);
        verifyNoInteractions(repository, mapper);
    }

}
