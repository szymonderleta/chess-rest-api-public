package pl.derleta.chess.service.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.mapper.game.GameMapper;
import pl.derleta.chess.repository.game.GameRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


class GameUpdaterImplTest {

    @Mock
    private GameRepository repository;
    @Mock
    private GameMapper mapper;
    @InjectMocks
    private GameUpdaterImpl updater;

    private GameEntity entity;
    private Game model;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        entity = mock(GameEntity.class);
        model = mock(Game.class);
    }

    @Test
    void save_givenEntity_returnsMappedModel() {
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        Game result = updater.save(entity);

        assertThat(result).isEqualTo(model);
        verify(repository).save(entity);
        verify(mapper).toModel(entity);
    }

    @Test
    void save_givenNull_throwsException() {
        assertThatThrownBy(() -> updater.save(null))
                .isInstanceOf(NullPointerException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void saveAll_givenEntities_returnsMappedModels() {
        List<GameEntity> entities = List.of(entity);
        when(repository.saveAll(entities)).thenReturn(entities);
        when(mapper.toModel(entity)).thenReturn(model);

        List<Game> result = updater.saveAll(entities);

        assertThat(result).containsExactly(model);
        verify(repository).saveAll(entities);
        verify(mapper).toModel(entity);
    }

    @Test
    void saveAll_givenEmptyList_returnsEmptyList() {
        List<Game> result = updater.saveAll(List.of());

        assertThat(result).isEmpty();
        verify(repository).saveAll(List.of());
        verifyNoInteractions(mapper);
    }

    @Test
    void saveAll_givenNull_throwsException() {
        assertThatThrownBy(() -> updater.saveAll(null))
                .isInstanceOf(NullPointerException.class);
        verifyNoInteractions(repository, mapper);
    }

}
