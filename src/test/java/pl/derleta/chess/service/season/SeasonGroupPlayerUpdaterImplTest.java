package pl.derleta.chess.service.season;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.mapper.season.SeasonGroupPlayerMapper;
import pl.derleta.chess.repository.season.SeasonGroupPlayerRepository;

import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class SeasonGroupPlayerUpdaterImplTest {

    @Mock
    private SeasonGroupPlayerRepository repository;
    @Mock
    private SeasonGroupPlayerMapper mapper;

    @InjectMocks
    private SeasonGroupPlayerUpdaterImpl updater;

    @Test
    void save_givenValidEntity_returnsMappedModel() {
        // Arrange
        SeasonGroupPlayerEntity entity = new SeasonGroupPlayerEntity();
        SeasonGroupPlayer model = mock(SeasonGroupPlayer.class);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        SeasonGroupPlayer result = updater.save(entity);

        // Assert
        assertThat(result).isEqualTo(model);
        verify(repository).save(entity);
        verify(mapper).toModel(entity);
        verifyNoMoreInteractions(repository, mapper);
    }

    @Test
    void save_givenNull_throwsException() {
        // Act & Assert
        assertThatThrownBy(() -> updater.save(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("SeasonPhaseGroupEntity cannot be null");
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void saveAll_givenValidCollection_returnsMappedModels() {
        // Arrange
        SeasonGroupPlayerEntity entity = new SeasonGroupPlayerEntity();
        List<SeasonGroupPlayerEntity> input = List.of(entity);
        SeasonGroupPlayer model = mock(SeasonGroupPlayer.class);
        when(repository.saveAll(input)).thenReturn(input);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        Collection<SeasonGroupPlayer> result = updater.saveAll(input);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).saveAll(input);
        verify(mapper).toModel(entity);
        verifyNoMoreInteractions(repository, mapper);
    }

    @Test
    void saveAll_givenEmptyCollection_returnsEmptyList() {
        // Arrange
        List<SeasonGroupPlayerEntity> empty = List.of();

        // Act
        Collection<SeasonGroupPlayer> result = updater.saveAll(empty);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).saveAll(empty);
        verifyNoInteractions(mapper);
    }

    @Test
    void saveAll_givenNull_throwsException() {
        // Act & Assert
        assertThatThrownBy(() -> updater.saveAll(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Collection of SeasonPhaseGroupEntity cannot be null");
        verifyNoInteractions(repository, mapper);
    }
}
