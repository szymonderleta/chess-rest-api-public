package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveTrophyEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;
import pl.derleta.chess.mapper.game.save.GameSaveTrophyMapper;
import pl.derleta.chess.repository.game.save.GameSaveTrophyRepository;

import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameSaveTrophyUpdaterImplTest {

    @Mock
    GameSaveTrophyRepository repository;

    @Mock
    GameSaveTrophyMapper mapper;

    @InjectMocks
    GameSaveTrophyUpdaterImpl updater;

    @Test
    void save_validData_shouldReturnMappedModel() {
        var entity = mock(GameSaveTrophyEntity.class);
        var model = mock(GameSaveTrophy.class);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        GameSaveTrophy result = updater.save(entity);

        assertThat(result).isEqualTo(model);
        verify(repository).save(entity);
        verify(mapper).toModel(entity);
    }

    @Test
    void save_nullData_shouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> updater.save(null));
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void saveAll_validData_shouldReturnMappedModelList() {
        var entity = mock(GameSaveTrophyEntity.class);
        var model = mock(GameSaveTrophy.class);
        Collection<GameSaveTrophyEntity> entities = List.of(entity);
        when(repository.saveAll(entities)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        List<GameSaveTrophy> result = updater.saveAll(entities);

        assertThat(result).containsExactly(model);
        verify(repository).saveAll(entities);
        verify(mapper).toModel(entity);
    }

    @Test
    void saveAll_nullData_shouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> updater.saveAll(null));
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void saveAll_emptyCollection_shouldReturnEmptyList() {
        Collection<GameSaveTrophyEntity> entities = List.of();
        when(repository.saveAll(entities)).thenReturn(List.of());

        List<GameSaveTrophy> result = updater.saveAll(entities);

        assertThat(result).isEmpty();
        verify(repository).saveAll(entities);
        verifyNoInteractions(mapper);
    }

}
