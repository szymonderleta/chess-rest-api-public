package pl.derleta.chess.service.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.GameScoreEntity;
import pl.derleta.chess.domain.model.game.GameScore;
import pl.derleta.chess.mapper.game.GameScoreMapper;
import pl.derleta.chess.repository.game.GameScoreRepository;

import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameScoreUpdaterImplTest {

    @Mock
    private GameScoreRepository repository;

    @Mock
    private GameScoreMapper mapper;

    @InjectMocks
    private GameScoreUpdaterImpl updater;

    @Test
    void save_null_throwsNullPointerException() {
        // Act & Assert
        assertThatThrownBy(() -> updater.save(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("GameEntity cannot be null");
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void save_validEntity_returnsMappedModel() {
        // Arrange
        GameScoreEntity entity = mock(GameScoreEntity.class);
        GameScore mapped = mock(GameScore.class);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(mapped);

        // Act
        GameScore result = updater.save(entity);

        // Assert
        assertThat(result).isSameAs(mapped);
        verify(repository).save(entity);
        verify(mapper).toModel(entity);
        verifyNoMoreInteractions(repository, mapper);
    }

    @Test
    void saveAll_null_throwsNullPointerException() {
        // Act & Assert
        assertThatThrownBy(() -> updater.saveAll(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Collection of GameEntity cannot be null");
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void saveAll_emptyCollection_returnsEmptyList() {
        // Arrange
        List<GameScoreEntity> empty = List.of();
        when(repository.saveAll(empty)).thenReturn(List.of());

        // Act
        Collection<GameScore> result = updater.saveAll(empty);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).saveAll(empty);
        verifyNoInteractions(mapper);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void saveAll_multipleEntities_returnsMappedModels() {
        // Arrange
        GameScoreEntity e1 = mock(GameScoreEntity.class);
        GameScoreEntity e2 = mock(GameScoreEntity.class);
        List<GameScoreEntity> input = List.of(e1, e2);

        GameScore m1 = mock(GameScore.class);
        GameScore m2 = mock(GameScore.class);

        when(repository.saveAll(input)).thenReturn(input);
        when(mapper.toModel(e1)).thenReturn(m1);
        when(mapper.toModel(e2)).thenReturn(m2);

        // Act
        Collection<GameScore> result = updater.saveAll(input);

        // Assert
        assertThat(result).containsExactly(m1, m2);
        verify(repository).saveAll(input);
        verify(mapper).toModel(e1);
        verify(mapper).toModel(e2);
        verifyNoMoreInteractions(repository, mapper);
    }
}
