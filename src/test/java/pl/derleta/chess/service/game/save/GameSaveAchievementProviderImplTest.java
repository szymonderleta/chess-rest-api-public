package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementEntity;
import pl.derleta.chess.domain.entity.view.VAchievementProgressEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.domain.model.view.VAchievementProgress;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.factory.AchievementTestFactory;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementMapper;
import pl.derleta.chess.mapper.view.VAchievementProgressMapper;
import pl.derleta.chess.repository.game.save.GameSaveAchievementRepository;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_ACHIEVEMENT_TYPE_ID;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;


@ExtendWith(MockitoExtension.class)
class GameSaveAchievementProviderImplTest {

    @Mock
    private GameSaveAchievementRepository repository;

    @Mock
    private GameSaveAchievementMapper mapper;

    @Mock
    private VAchievementProgressMapper progressMapper;

    @InjectMocks
    private GameSaveAchievementProviderImpl provider;

    private UUID gameSaveId;
    private Integer typeId;
    private GameSaveAchievementEntity entity;
    private GameSaveAchievement model;
    private VAchievementProgressEntity progressEntity;
    private VAchievementProgress progressModel;

    @BeforeEach
    void setUp() {
        gameSaveId = UUID.randomUUID();
        typeId = 1;
        entity = AchievementTestFactory.createGameSaveAchievementEntity();
        model = new GameSaveAchievement(
                gameSaveId,
                null,
                100.0,
                1,
                50.0,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
        progressEntity = AchievementTestFactory.createVAchievementProgressEntity();
        progressModel = AchievementTestFactory.createVAchievementProgress();
    }

    @Test
    void findByGameSaveIdAndTypeId_dataExist_shouldReturnMappedList() {
        // Arrange
        when(repository.findByGameSaveIdAndTypeId(gameSaveId, typeId))
                .thenReturn(List.of(entity));
        when(mapper.toModel(any(GameSaveAchievementEntity.class)))
                .thenReturn(model);

        // Act
        List<GameSaveAchievement> result = provider.findByGameSaveIdAndTypeId(gameSaveId, typeId);

        // Assert
        assertThat(result)
                .isNotEmpty()
                .hasSize(1)
                .first()
                .satisfies(achievement -> {
                    assertThat(achievement.score()).isEqualTo(100.0);
                    assertThat(achievement.level()).isEqualTo(1);
                    assertThat(achievement.toNextLevel()).isEqualTo(50.0);
                });
    }

    @Test
    void findByGameSaveIdAndTypeId_noDataExist_shouldReturnEmptyList() {
        // Arrange
        when(repository.findByGameSaveIdAndTypeId(gameSaveId, typeId))
                .thenReturn(List.of());

        // Act
        List<GameSaveAchievement> result = provider.findByGameSaveIdAndTypeId(gameSaveId, typeId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void findByGameSaveIdAndTypeId_gameSaveIdIsNull_shouldThrowException() {
        // Act & Assert
        InvalidQueryParameterException exception = assertThrows(InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndTypeId(null, typeId));

        assertThat(exception).hasMessage(NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findByGameSaveIdAndTypeId_typeIdIsNull_shouldThrowException() {
        // Act & Assert
        InvalidQueryParameterException exception = assertThrows(InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndTypeId(gameSaveId, null));

        assertThat(exception).hasMessage(NULL_ACHIEVEMENT_TYPE_ID);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findProgressByGameSaveId_dataExists_shouldReturnMappedProgress() {
        // Arrange
        when(repository.findProgressByGameSaveId(gameSaveId)).thenReturn(progressEntity);
        when(progressMapper.toModel(progressEntity)).thenReturn(progressModel);

        // Act
        VAchievementProgress result = provider.findProgressByGameSaveId(gameSaveId);

        // Assert
        assertThat(result).isNotNull()
                .satisfies(progress -> {
                    assertThat(progress.gameSaveId()).isEqualTo(progressModel.gameSaveId());
                    assertThat(progress.totalPoints()).isEqualTo(progressModel.totalPoints());
                    assertThat(progress.totalAchievements()).isEqualTo(progressModel.totalAchievements());
                    assertThat(progress.calculatedProgress()).isEqualByComparingTo(progressModel.calculatedProgress());
                });

        verify(repository).findProgressByGameSaveId(gameSaveId);
        verify(progressMapper).toModel(progressEntity);
    }

    @Test
    void findProgressByGameSaveId_noDataExists_shouldReturnNull() {
        // Arrange
        when(repository.findProgressByGameSaveId(gameSaveId)).thenReturn(null);

        // Act
        VAchievementProgress result = provider.findProgressByGameSaveId(gameSaveId);

        // Assert
        assertThat(result).isNull();

        verify(repository).findProgressByGameSaveId(gameSaveId);
        verifyNoInteractions(progressMapper);
    }

    @Test
    void findProgressByGameSaveId_gameSaveIdIsNull_shouldThrowException() {
        // Act & Assert
        InvalidQueryParameterException exception = assertThrows(InvalidQueryParameterException.class,
                () -> provider.findProgressByGameSaveId(null));

        assertThat(exception).hasMessage(NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, progressMapper);
    }

    @Test
    void findByGameSaveId_dataExists_shouldReturnMappedList() {
        when(repository.findAllByGameSaveId(gameSaveId)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        List<GameSaveAchievement> result = provider.findByGameSaveId(gameSaveId);

        assertThat(result).isNotEmpty().hasSize(1).containsExactly(model);
        verify(repository).findAllByGameSaveId(gameSaveId);
        verify(mapper).toModel(entity);
    }

    @Test
    void findByGameSaveId_noDataExists_shouldReturnEmptyList() {
        when(repository.findAllByGameSaveId(gameSaveId)).thenReturn(List.of());

        List<GameSaveAchievement> result = provider.findByGameSaveId(gameSaveId);

        assertThat(result).isEmpty();
        verify(repository).findAllByGameSaveId(gameSaveId);
        verifyNoInteractions(mapper);
    }

    @Test
    void findByGameSaveId_gameSaveIdIsNull_shouldThrowException() {
        InvalidQueryParameterException exception = assertThrows(
                InvalidQueryParameterException.class,
                () -> provider.findByGameSaveId(null)
        );
        assertThat(exception).hasMessageContaining("gameSaveId");
        verifyNoInteractions(repository, mapper);
    }

}
