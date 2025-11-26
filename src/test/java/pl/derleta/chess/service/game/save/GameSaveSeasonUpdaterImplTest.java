package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveSeasonEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;
import pl.derleta.chess.repository.game.save.GameSaveSeasonRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameSaveSeasonUpdaterImplTest {

    @Mock
    private GameSaveSeasonRepository repository;
    @Mock
    private GameSaveSeasonMapper mapper;

    @InjectMocks
    private GameSaveSeasonUpdaterImpl updater;

    @Test
    void save_givenEntity_returnsMappedModel() {
        // Arrange
        GameSaveSeasonEntity entity = new GameSaveSeasonEntity();
        GameSaveSeason model = mock(GameSaveSeason.class);

        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        GameSaveSeason result = updater.save(entity);

        // Assert
        assertThat(result).isEqualTo(model);
        verify(repository).save(entity);
        verify(mapper).toModel(entity);
    }

    @Test
    void saveAll_givenEntities_returnsMappedModels() {
        // Arrange
        GameSaveSeasonEntity entity1 = new GameSaveSeasonEntity();
        GameSaveSeasonEntity entity2 = new GameSaveSeasonEntity();
        GameSaveSeason model1 = mock(GameSaveSeason.class);
        GameSaveSeason model2 = mock(GameSaveSeason.class);

        List<GameSaveSeasonEntity> entities = List.of(entity1, entity2);
        List<GameSaveSeason> models = List.of(model1, model2);

        when(repository.saveAll(entities)).thenReturn(entities);
        when(mapper.toModel(entity1)).thenReturn(model1);
        when(mapper.toModel(entity2)).thenReturn(model2);

        // Act
        List<GameSaveSeason> result = updater.saveAll(entities);

        // Assert
        assertThat(result).containsExactlyElementsOf(models);
        verify(repository).saveAll(entities);
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }

    @Test
    void saveAll_givenEmptyCollection_returnsEmptyList() {
        // Act
        List<GameSaveSeason> result = updater.saveAll(List.of());

        // Assert
        assertThat(result).isEmpty();
        verify(repository).saveAll(List.of());
        verifyNoInteractions(mapper);
    }

}
