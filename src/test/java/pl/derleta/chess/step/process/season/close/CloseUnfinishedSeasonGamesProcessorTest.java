package pl.derleta.chess.step.process.season.close;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.entity.reference.StatusEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.mapper.game.GameMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.UnfinishedSeasonGameProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameProcessUpdater;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CloseUnfinishedSeasonGamesProcessorTest {

    private final GameMapper mapper = mock(GameMapper.class);
    private final GameProcessUpdater updater = mock(GameProcessUpdater.class);

    private final CloseUnfinishedSeasonGamesProcessor processor =
            new CloseUnfinishedSeasonGamesProcessor(updater, mapper);

    @Test
    void processList_withGames_setsClosedStatusAndMapsEntities() {
        // Arrange
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);
        GameEntity entity1 = new GameEntity();
        GameEntity entity2 = new GameEntity();

        when(mapper.toEntity(game1)).thenReturn(entity1);
        when(mapper.toEntity(game2)).thenReturn(entity2);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                UnfinishedSeasonGameProcessProvider.class, List.of(game1, game2)
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act
        List<GameEntity> result = processor.processList(dataMap, resultMap);

        // Assert
        assertEquals(2, result.size());
        assertSame(entity1, result.get(0));
        assertSame(entity2, result.get(1));
        // Ensure CLOSED status is assigned
        StatusEntity expected = pl.derleta.chess.step.base.factory.StatusFactory.CLOSED_ENTITY;
        assertSame(expected, entity1.getStatus());
        assertSame(expected, entity2.getStatus());
        verify(mapper, times(1)).toEntity(game1);
        verify(mapper, times(1)).toEntity(game2);
    }

    @Test
    void processList_emptyList_returnsEmpty() {
        // Arrange
        GameMapper mapper = mock(GameMapper.class);
        GameProcessUpdater updater = mock(GameProcessUpdater.class);
        CloseUnfinishedSeasonGamesProcessor processor = new CloseUnfinishedSeasonGamesProcessor(updater, mapper);

        // Create a dataMap with an empty list
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                UnfinishedSeasonGameProcessProvider.class, List.of()
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act
        List<GameEntity> result = processor.processList(dataMap, resultMap);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }


    @Test
    void processList_missingProvider_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }
}
