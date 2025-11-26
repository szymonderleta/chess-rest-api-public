package pl.derleta.chess.service.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.dbenum.game.GameResultEntity;
import pl.derleta.chess.domain.model.dbenum.game.GameResult;
import pl.derleta.chess.mapper.dbenum.game.GameResultMapper;
import pl.derleta.chess.repository.game.GameResultRepository;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameResultProviderImplTest {

    @Mock
    private GameResultRepository repository;

    @Mock
    private GameResultMapper mapper;

    @InjectMocks
    private GameResultProviderImpl provider;

    @Test
    void findAll_validData_returnsMappedResults() {
        // Arrange
        GameResultEntity entity1 = mock(GameResultEntity.class);
        GameResultEntity entity2 = mock(GameResultEntity.class);
        GameResultEntity entity3 = mock(GameResultEntity.class);
        GameResult model1 = mock(GameResult.class);
        GameResult model2 = mock(GameResult.class);
        GameResult model3 = mock(GameResult.class);

        when(repository.findAll()).thenReturn(List.of(entity1, entity2, entity3));
        when(mapper.toModel(entity1)).thenReturn(model1);
        when(mapper.toModel(entity2)).thenReturn(model2);
        when(mapper.toModel(entity3)).thenReturn(model3);

        // Act
        List<GameResult> result = provider.findAll();

        // Assert
        assertThat(result).containsExactly(model1, model2, model3);
        verify(repository).findAll();
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
        verify(mapper).toModel(entity3);
    }

    @Test
    void findAll_noData_returnsEmptyList() {
        // Arrange
        when(repository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<GameResult> result = provider.findAll();

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findAll();
        verifyNoInteractions(mapper);
    }

    @Test
    void findAll_singleResult_returnsSingleMappedResult() {
        // Arrange
        GameResultEntity entity = mock(GameResultEntity.class);
        GameResult model = mock(GameResult.class);

        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<GameResult> result = provider.findAll();

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(model);
        verify(repository).findAll();
        verify(mapper).toModel(entity);
    }
}
