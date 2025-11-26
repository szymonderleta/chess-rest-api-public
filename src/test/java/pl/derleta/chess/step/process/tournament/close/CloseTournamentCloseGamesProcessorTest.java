package pl.derleta.chess.step.process.tournament.close;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.mapper.game.GameMapper;
import pl.derleta.chess.step.base.factory.StatusFactory;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.UnfinishedTournamentGamesProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameProcessUpdater;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CloseTournamentCloseGamesProcessorTest {

    @Mock
    @SuppressWarnings("unused")
    private GameProcessUpdater updater;

    @Mock
    private GameMapper mapper;

    @InjectMocks
    private CloseTournamentCloseGamesProcessor processor;

    @Test
    void processList_withValidGames_mapsToEntitiesSetsClosedAndUpdatedAt() {
        // Arrange
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);
        GameEntity entity1 = new GameEntity();
        GameEntity entity2 = new GameEntity();
        when(mapper.toEntity(game1)).thenReturn(entity1);
        when(mapper.toEntity(game2)).thenReturn(entity2);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                UnfinishedTournamentGamesProcessProvider.class,
                List.of(game1, game2)
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        Timestamp before = new Timestamp(System.currentTimeMillis());

        // Act
        List<GameEntity> result = processor.processList(dataMap, resultMap);

        Timestamp after = new Timestamp(System.currentTimeMillis());

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isSameAs(entity1);
        assertThat(result.get(1)).isSameAs(entity2);

        verify(mapper).toEntity(game1);
        verify(mapper).toEntity(game2);

        // status should be CLOSED (id=5)
        assertThat(entity1.getStatus()).isNotNull();
        assertThat(entity1.getStatus().getId()).isEqualTo(StatusFactory.CLOSED.id());
        assertThat(entity2.getStatus()).isNotNull();
        assertThat(entity2.getStatus().getId()).isEqualTo(StatusFactory.CLOSED.id());

        // updatedAt should be set between before and after
        assertThat(entity1.getUpdatedAt()).isNotNull();
        assertThat(!entity1.getUpdatedAt().before(before) && !entity1.getUpdatedAt().after(after)).isTrue();

        assertThat(entity2.getUpdatedAt()).isNotNull();
        assertThat(!entity2.getUpdatedAt().before(before) && !entity2.getUpdatedAt().after(after)).isTrue();
    }

    @Test
    void processList_withEmptyList_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                UnfinishedTournamentGamesProcessProvider.class,
                List.of()
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("List<Game>");
    }

    @Test
    void processList_withWrongType_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                UnfinishedTournamentGamesProcessProvider.class,
                List.of("not-a-game")
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("List<Game>");
    }

    @Test
    void processList_withMissingKey_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("List<Game>");
    }
}
