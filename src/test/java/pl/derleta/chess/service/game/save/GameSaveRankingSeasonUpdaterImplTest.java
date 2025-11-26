package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingSeasonEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.mapper.game.save.GameSaveRankingSeasonMapper;
import pl.derleta.chess.repository.game.save.GameSaveRankingSeasonRepository;

import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameSaveRankingSeasonUpdaterImplSaveTest {

    @Mock
    private GameSaveRankingSeasonRepository repository;

    @Mock
    private GameSaveRankingSeasonMapper mapper;

    @InjectMocks
    private GameSaveRankingSeasonUpdaterImpl updater;

    @Test
    void save_validEntity_returnsMappedModel() {
        // Arrange
        var entity = new GameSaveRankingSeasonEntity();
        var saved = new GameSaveRankingSeasonEntity();
        var model = mock(GameSaveRankingSeason.class);

        when(repository.save(entity)).thenReturn(saved);
        when(mapper.toModel(saved)).thenReturn(model);

        // Act
        GameSaveRankingSeason result = updater.save(entity);

        // Assert
        assertThat(result).isEqualTo(model);
        verify(repository).save(entity);
        verify(mapper).toModel(saved);
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void save_repositoryReturnsNull_returnsNullModel() {
        // Arrange
        var entity = new GameSaveRankingSeasonEntity();
        when(repository.save(entity)).thenReturn(null);
        when(mapper.toModel(null)).thenReturn(null);

        // Act
        GameSaveRankingSeason result = updater.save(entity);

        // Assert
        assertThat(result).isNull();
        verify(repository).save(entity);
        verify(mapper).toModel(null);
    }

    @Test
    void saveAll_emptyCollection_returnsEmptyCollection() {
        // Arrange
        List<GameSaveRankingSeasonEntity> empty = List.of();
        when(repository.saveAll(empty)).thenReturn(List.of());

        // Act
        Collection<GameSaveRankingSeason> result = updater.saveAll(empty);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).saveAll(empty);
        verify(mapper, never()).toModel(any());
    }

    @Test
    void saveAll_nonEmpty_returnsMappedCollection() {
        // Arrange
        var e1 = new GameSaveRankingSeasonEntity();
        var e2 = new GameSaveRankingSeasonEntity();
        var saved = List.of(e1, e2);
        var m1 = mock(GameSaveRankingSeason.class);
        var m2 = mock(GameSaveRankingSeason.class);

        when(repository.saveAll(saved)).thenReturn(saved);
        when(mapper.toModel(e1)).thenReturn(m1);
        when(mapper.toModel(e2)).thenReturn(m2);

        // Act
        Collection<GameSaveRankingSeason> result = updater.saveAll(saved);

        // Assert
        assertThat(result).hasSize(2).containsExactly(m1, m2);
        verify(repository).saveAll(saved);
        verify(mapper).toModel(e1);
        verify(mapper).toModel(e2);
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void saveAll_null_returnsEmptyCollection() {
        // Arrange
        when(repository.saveAll(null)).thenReturn(List.of());

        // Act
        Collection<GameSaveRankingSeason> result = updater.saveAll(null);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).saveAll(null);
        verify(mapper, never()).toModel(any());
    }
}
