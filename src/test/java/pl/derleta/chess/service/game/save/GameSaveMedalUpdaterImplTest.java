package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveMedalEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.mapper.game.save.GameSaveMedalMapper;
import pl.derleta.chess.repository.game.save.GameSaveMedalRepository;

import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class GameSaveMedalUpdaterImplTest {

    @Mock
    private GameSaveMedalRepository repository;

    @Mock
    private GameSaveMedalMapper mapper;

    @InjectMocks
    private GameSaveMedalUpdaterImpl updater;

    private GameSaveMedalEntity entity;
    private GameSaveMedal model;

    @BeforeEach
    void setUp() {
        entity = mock(GameSaveMedalEntity.class);
        model = mock(GameSaveMedal.class);
    }

    @Test
    void save_validData_shouldReturnMappedModel() {
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        GameSaveMedal result = updater.save(entity);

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
        Collection<GameSaveMedalEntity> entities = List.of(entity);
        when(repository.saveAll(entities)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        List<GameSaveMedal> result = updater.saveAll(entities);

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
        Collection<GameSaveMedalEntity> entities = List.of();
        when(repository.saveAll(entities)).thenReturn(List.of());

        List<GameSaveMedal> result = updater.saveAll(entities);

        assertThat(result).isEmpty();
        verify(repository).saveAll(entities);
        verifyNoInteractions(mapper);
    }

}
