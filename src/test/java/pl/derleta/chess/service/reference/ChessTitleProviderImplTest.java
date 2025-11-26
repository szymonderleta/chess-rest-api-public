package pl.derleta.chess.service.reference;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.reference.ChessTitle;
import pl.derleta.chess.mapper.reference.ChessTitleMapper;
import pl.derleta.chess.repository.reference.ChessTitleRepository;
import pl.derleta.chess.domain.entity.reference.ChessTitleEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class ChessTitleProviderImplTest {

    @Mock
    private ChessTitleRepository repository;

    @Mock
    private ChessTitleMapper mapper;

    @InjectMocks
    private ChessTitleProviderImpl provider;

    @Test
    void getAll_repositoryReturnsEntities_mappedModelsReturned() {
        // Arrange
        var entity1 = mock(ChessTitleEntity.class);
        var entity2 = mock(ChessTitleEntity.class);
        var model1 = mock(ChessTitle.class);
        var model2 = mock(ChessTitle.class);
        when(repository.findAll()).thenReturn(List.of(entity1, entity2));
        when(mapper.toModel(entity1)).thenReturn(model1);
        when(mapper.toModel(entity2)).thenReturn(model2);

        // Act
        List<ChessTitle> result = provider.getAll();

        // Assert
        assertThat(result).containsExactly(model1, model2);
        verify(repository).findAll();
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
        verifyNoMoreInteractions(repository, mapper);
    }

    @Test
    void getAll_repositoryReturnsEmptyList_emptyListReturned() {
        // Arrange
        when(repository.findAll()).thenReturn(List.of());

        // Act
        List<ChessTitle> result = provider.getAll();

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findAll();
        verifyNoInteractions(mapper);
    }
}
