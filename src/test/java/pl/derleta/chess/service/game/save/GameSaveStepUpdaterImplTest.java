package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.mapper.game.save.GameSaveStepMapper;
import pl.derleta.chess.repository.game.save.GameSaveStepRepository;

import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;


@ExtendWith(MockitoExtension.class)
class GameSaveStepUpdaterImplTest {

    @Mock
    private GameSaveStepRepository repository;

    @Mock
    private GameSaveStepMapper mapper;

    @InjectMocks
    private GameSaveStepUpdaterImpl updater;

    private GameSaveStepEntity entity1;
    private GameSaveStepEntity entity2;
    private GameSaveStep model1;
    private GameSaveStep model2;

    @BeforeEach
    void setUp() {
        entity1 = mock(GameSaveStepEntity.class);
        entity2 = mock(GameSaveStepEntity.class);
        model1 = mock(GameSaveStep.class);
        model2 = mock(GameSaveStep.class);
    }

    @Test
    void save_nullData_shouldThrowNullPointerException() {
        // Arrange / Act
        NullPointerException ex = assertThrows(
                NullPointerException.class,
                () -> updater.save(null)
        );

        // Assert
        assertThat(ex).hasMessage("GameSaveMedalEntity cannot be null");
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void save_validEntity_shouldReturnMappedModel() {
        // Arrange
        when(repository.save(entity1)).thenReturn(entity1);
        when(mapper.toModel(entity1)).thenReturn(model1);

        // Act
        GameSaveStep result = updater.save(entity1);

        // Assert
        assertThat(result).isSameAs(model1);
        verify(repository).save(entity1);
        verify(mapper).toModel(entity1);
    }

    @Test
    void saveAll_nullCollection_shouldThrowNullPointerException() {
        // Arrange / Act
        NullPointerException ex = assertThrows(
                NullPointerException.class,
                () -> updater.saveAll(null)
        );

        // Assert
        assertThat(ex).hasMessage("Collection of GameSaveMedalEntity cannot be null");
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void saveAll_emptyCollection_shouldReturnEmptyListAndNotCallMapper() {
        // Arrange
        Collection<GameSaveStepEntity> input = List.of();
        when(repository.saveAll(input)).thenReturn(List.of());

        // Act
        List<GameSaveStep> result = updater.saveAll(input);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).saveAll(input);
        verifyNoInteractions(mapper);
    }

    @Test
    void saveAll_validCollection_shouldReturnMappedList() {
        // Arrange
        Collection<GameSaveStepEntity> input = List.of(entity1, entity2);
        List<GameSaveStepEntity> savedEntities = List.of(entity1, entity2);
        when(repository.saveAll(input)).thenReturn(savedEntities);
        when(mapper.toModel(entity1)).thenReturn(model1);
        when(mapper.toModel(entity2)).thenReturn(model2);

        // Act
        List<GameSaveStep> result = updater.saveAll(input);

        // Assert
        assertThat(result).containsExactly(model1, model2);
        verify(repository).saveAll(input);
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }
}
