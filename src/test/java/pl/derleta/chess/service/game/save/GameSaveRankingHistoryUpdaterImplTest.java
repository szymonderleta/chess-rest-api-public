package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingHistoryEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;
import pl.derleta.chess.factory.RankingTestFactory;
import pl.derleta.chess.mapper.game.save.GameSaveRankingHistoryMapper;
import pl.derleta.chess.repository.game.save.GameSaveRankingHistoryRepository;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


class GameSaveRankingHistoryUpdaterImplTest {

    @Mock
    private GameSaveRankingHistoryRepository repository;

    @Mock
    private GameSaveRankingHistoryMapper mapper;

    @InjectMocks
    private GameSaveRankingHistoryUpdaterImpl updater;

    @Captor
    private ArgumentCaptor<GameSaveRankingHistoryEntity> entityCaptor;

    private GameSaveRankingGlobal global;
    private GameSaveRankingHistoryEntity savedEntity;
    private GameSaveRankingHistory mappedHistory;
    private Date date;

    private GameSaveRankingHistoryEntity entity1;
    private GameSaveRankingHistoryEntity entity2;
    private GameSaveRankingHistory mapped1;
    private GameSaveRankingHistory mapped2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        global = RankingTestFactory.createGameSaveRankingGlobal();
        date = new Date(System.currentTimeMillis());
        savedEntity = new GameSaveRankingHistoryEntity();
        mappedHistory = mock(GameSaveRankingHistory.class);

        entity1 = new GameSaveRankingHistoryEntity();
        entity2 = new GameSaveRankingHistoryEntity();
        mapped1 = mock(GameSaveRankingHistory.class);
        mapped2 = mock(GameSaveRankingHistory.class);
    }


    @Test
    void save_validEntity_returnsMappedModel() {
        // Arrange
        when(repository.save(entity1)).thenReturn(entity1);
        when(mapper.toModel(entity1)).thenReturn(mapped1);

        // Act
        GameSaveRankingHistory result = updater.save(entity1);

        // Assert
        assertThat(result).isEqualTo(mapped1);
        verify(repository).save(entity1);
        verify(mapper).toModel(entity1);
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void save_repositoryReturnsNull_returnsNullModel() {
        // Arrange
        when(repository.save(entity1)).thenReturn(null);
        when(mapper.toModel(null)).thenReturn(null);

        // Act
        GameSaveRankingHistory result = updater.save(entity1);

        // Assert
        assertThat(result).isNull();
        verify(repository).save(entity1);
        verify(mapper).toModel(null);
    }

    @Test
    void saveAll_emptyCollection_returnsEmptyCollection() {
        // Arrange
        List<GameSaveRankingHistoryEntity> empty = List.of();
        when(repository.saveAll(empty)).thenReturn(List.of());

        // Act
        Collection<GameSaveRankingHistory> result = updater.saveAll(empty);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).saveAll(empty);
        verify(mapper, never()).toModel(any());
    }

    @Test
    void saveAll_nonEmpty_returnsMappedCollection() {
        // Arrange
        List<GameSaveRankingHistoryEntity> input = List.of(entity1, entity2);
        List<GameSaveRankingHistoryEntity> saved = List.of(entity1, entity2);
        when(repository.saveAll(input)).thenReturn(saved);
        when(mapper.toModel(entity1)).thenReturn(mapped1);
        when(mapper.toModel(entity2)).thenReturn(mapped2);

        // Act
        Collection<GameSaveRankingHistory> result = updater.saveAll(input);

        // Assert
        assertThat(result).hasSize(2).containsExactly(mapped1, mapped2);
        verify(repository).saveAll(input);
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void saveAll_null_returnsEmptyCollection() {
        // Arrange
        when(repository.saveAll(null)).thenReturn(List.of());

        // Act
        Collection<GameSaveRankingHistory> result = updater.saveAll(null);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).saveAll(null);
        verify(mapper, never()).toModel(any());
    }

    @Test
    void create_validInput_shouldMapAndSaveAndReturnModel() {
        // Arrange
        when(repository.save(any())).thenReturn(savedEntity);
        when(mapper.toModel(savedEntity)).thenReturn(mappedHistory);

        // Act
        GameSaveRankingHistory result = updater.create(global, date);

        // Assert
        assertThat(result).isEqualTo(mappedHistory);
        verify(repository).save(entityCaptor.capture());
        GameSaveRankingHistoryEntity entity = entityCaptor.getValue();
        assertThat(entity.getGameSaveId()).isEqualTo(global.gameSaveId());
        assertThat(entity.getPlayerId()).isEqualTo(global.gameSavePlayer().playerId());
        assertThat(entity.getDate()).isEqualTo(date);
        assertThat(entity.getPosition()).isEqualTo(global.position());
        assertThat(entity.getPoints()).isEqualTo(global.points());
        assertThat(entity.getWinRatio()).isEqualTo(global.winRatio());
        assertThat(entity.getWins()).isEqualTo(global.wins());
        assertThat(entity.getDraws()).isEqualTo(global.draws());
        assertThat(entity.getLoses()).isEqualTo(global.loses());
        assertThat(entity.getCreatedAt()).isInstanceOf(Timestamp.class);
        assertThat(entity.getUpdatedAt()).isInstanceOf(Timestamp.class);
        verify(mapper).toModel(savedEntity);
    }

    @Test
    void create_nullDate_shouldStillSaveAndReturnModel() {
        // Arrange
        when(repository.save(any())).thenReturn(savedEntity);
        when(mapper.toModel(savedEntity)).thenReturn(mappedHistory);

        // Act
        GameSaveRankingHistory result = updater.create(global, null);

        // Assert
        assertThat(result).isEqualTo(mappedHistory);
        verify(repository).save(any());
        verify(mapper).toModel(savedEntity);
    }

}
