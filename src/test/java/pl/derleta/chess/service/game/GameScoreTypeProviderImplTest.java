package pl.derleta.chess.service.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.dbenum.game.GameScoreTypeEntity;
import pl.derleta.chess.domain.model.dbenum.game.GameScoreType;
import pl.derleta.chess.mapper.dbenum.game.GameScoreTypeMapper;
import pl.derleta.chess.repository.game.GameScoreTypeRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameScoreTypeProviderImplTest {

    @Mock
    private GameScoreTypeRepository repository;

    @Mock
    private GameScoreTypeMapper mapper;

    @InjectMocks
    private GameScoreTypeProviderImpl provider;

    @Test
    void findAll_multipleScoreTypes_returnsMappedList() {
        // Arrange
        GameScoreTypeEntity entity1 = mock(GameScoreTypeEntity.class);
        GameScoreTypeEntity entity2 = mock(GameScoreTypeEntity.class);
        GameScoreTypeEntity entity3 = mock(GameScoreTypeEntity.class);
        GameScoreType model1 = mock(GameScoreType.class);
        GameScoreType model2 = mock(GameScoreType.class);
        GameScoreType model3 = mock(GameScoreType.class);

        when(repository.findAll()).thenReturn(List.of(entity1, entity2, entity3));
        when(mapper.toModel(entity1)).thenReturn(model1);
        when(mapper.toModel(entity2)).thenReturn(model2);
        when(mapper.toModel(entity3)).thenReturn(model3);

        // Act
        List<GameScoreType> result = provider.findAll();

        // Assert
        assertThat(result).containsExactly(model1, model2, model3);
        verify(repository).findAll();
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
        verify(mapper).toModel(entity3);
    }

    @Test
    void findAll_emptyRepository_returnsEmptyList() {
        // Arrange
        when(repository.findAll()).thenReturn(List.of());

        // Act
        List<GameScoreType> result = provider.findAll();

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findAll();
        verifyNoInteractions(mapper);
    }

    @Test
    void findAll_singleScoreType_returnsSingleElementList() {
        // Arrange
        GameScoreTypeEntity entity = mock(GameScoreTypeEntity.class);
        GameScoreType model = mock(GameScoreType.class);

        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<GameScoreType> result = provider.findAll();

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result).containsExactly(model);
        verify(repository).findAll();
        verify(mapper).toModel(entity);
    }

    @Test
    void findAll_calledMultipleTimes_callsRepositoryEachTime() {
        // Arrange
        when(repository.findAll()).thenReturn(List.of());

        // Act
        provider.findAll();
        provider.findAll();

        // Assert
        verify(repository, times(2)).findAll();
    }
}
