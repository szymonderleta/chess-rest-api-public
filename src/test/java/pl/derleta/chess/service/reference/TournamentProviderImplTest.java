package pl.derleta.chess.service.reference;

import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import pl.derleta.chess.domain.entity.reference.tournament.TournamentEntity;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;
import pl.derleta.chess.mapper.reference.tournament.TournamentMapper;
import pl.derleta.chess.repository.reference.TournamentRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


class TournamentProviderImplTest {

    @Mock
    private TournamentRepository repository;

    @Mock
    private TournamentMapper mapper;

    @InjectMocks
    private TournamentProviderImpl provider;

    public TournamentProviderImplTest() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAll_repositoryReturnsEntities_returnsMappedModels() {
        // Arrange
        TournamentEntity entity1 = mock(TournamentEntity.class);
        TournamentEntity entity2 = mock(TournamentEntity.class);
        Tournament model1 = mock(Tournament.class);
        Tournament model2 = mock(Tournament.class);

        when(repository.findAll()).thenReturn(List.of(entity1, entity2));
        when(mapper.toModel(entity1)).thenReturn(model1);
        when(mapper.toModel(entity2)).thenReturn(model2);

        // Act
        List<Tournament> result = provider.getAll();

        // Assert
        assertThat(result).containsExactly(model1, model2);
        verify(repository).findAll();
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }

    @Test
    void getAll_repositoryReturnsEmpty_returnsEmptyList() {
        // Arrange
        when(repository.findAll()).thenReturn(List.of());

        // Act
        List<Tournament> result = provider.getAll();

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findAll();
        verifyNoInteractions(mapper);
    }

}
