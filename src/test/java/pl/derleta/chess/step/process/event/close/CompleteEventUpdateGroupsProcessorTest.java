package pl.derleta.chess.step.process.event.close;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.mapper.season.SeasonGroupPlayerMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.EventGamesProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonGroupPlayerProcessUpdater;
import pl.derleta.chess.util.tournament.GroupPlayerUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CompleteEventUpdateGroupsProcessorTest {

    private final SeasonGroupPlayerMapper mapper = mock(SeasonGroupPlayerMapper.class);
    private final SeasonGroupPlayerProcessUpdater updater = mock(SeasonGroupPlayerProcessUpdater.class);

    private final CompleteEventUpdateGroupsProcessor processor = new CompleteEventUpdateGroupsProcessor(updater, mapper);

    @Test
    @SuppressWarnings("unchecked")
    void processList_ValidData_MapsAllToEntities() {
        // Arrange
        SeasonGroupPlayer gp1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer gp2 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayerEntity e1 = mock(SeasonGroupPlayerEntity.class);
        SeasonGroupPlayerEntity e2 = mock(SeasonGroupPlayerEntity.class);

        Game g1 = mock(Game.class);
        Game g2 = mock(Game.class);

        // Important: According to implementation, group players are read from dataMap using CompleteEventUpdateGamesProcessor.class as the key
        @SuppressWarnings("rawtypes")
        Map dataMap = new java.util.HashMap();
        // Games provider entry
        dataMap.put(EventGamesProcessProvider.class, List.of(g1, g2));
        // Although unusual, the processor reads group players using CompleteEventUpdateGamesProcessor.class as the key on dataMap
        // so we provide them under that key to match the current implementation
        dataMap.put(CompleteEventUpdateGamesProcessor.class, List.of(gp1, gp2));

        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        try (var utilities = Mockito.mockStatic(GroupPlayerUtils.class)) {
            // Act
            utilities.when(() -> GroupPlayerUtils.updateGroupPlayers(List.of(gp1, gp2), List.of(g1, g2)))
                    .thenReturn(List.of(gp1, gp2));
            when(mapper.toEntity(gp1)).thenReturn(e1);
            when(mapper.toEntity(gp2)).thenReturn(e2);

            List<SeasonGroupPlayerEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(2, result.size());
            assertSame(e1, result.get(0));
            assertSame(e2, result.get(1));
            utilities.verify(() -> GroupPlayerUtils.updateGroupPlayers(List.of(gp1, gp2), List.of(g1, g2)), times(1));
            verify(mapper, times(1)).toEntity(gp1);
            verify(mapper, times(1)).toEntity(gp2);
        }
    }

    @Test
    void processList_MissingGroupPlayers_ThrowsIllegalArgumentException() {
        // Arrange
        Game g1 = mock(Game.class);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                EventGamesProcessProvider.class, List.of(g1)
                // No group players provided
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
        verifyNoInteractions(mapper);
    }

    @Test
    @SuppressWarnings("unchecked")
    void processList_MissingGames_ThrowsIllegalArgumentException() {
        // Arrange
        SeasonGroupPlayer gp = mock(SeasonGroupPlayer.class);
        @SuppressWarnings("rawtypes")
        Map dataMap = new java.util.HashMap();
        // Provide group players under the class key used by the implementation
        dataMap.put(CompleteEventUpdateGamesProcessor.class, List.of(gp));
        // No games provided
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
        verifyNoInteractions(mapper);
    }

    @Test
    @SuppressWarnings("unchecked")
    void processList_GroupPlayerUtilsThrows_PropagatesException() {
        // Arrange
        SeasonGroupPlayer gp = mock(SeasonGroupPlayer.class);
        Game game = mock(Game.class);
        @SuppressWarnings("rawtypes")
        Map dataMap = new java.util.HashMap();
        dataMap.put(EventGamesProcessProvider.class, List.of(game));
        dataMap.put(CompleteEventUpdateGamesProcessor.class, List.of(gp));
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        try (var utilities = Mockito.mockStatic(GroupPlayerUtils.class)) {
            utilities.when(() -> GroupPlayerUtils.updateGroupPlayers(List.of(gp), List.of(game)))
                    .thenThrow(new IllegalStateException("Failed to update players"));

            // Act & Assert
            assertThrows(IllegalStateException.class, () -> processor.processList(dataMap, resultMap));
            verifyNoInteractions(mapper);
        }
    }
}
