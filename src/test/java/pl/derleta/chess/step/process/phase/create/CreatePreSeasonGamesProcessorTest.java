package pl.derleta.chess.step.process.phase.create;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.reference.GameType;
import pl.derleta.chess.domain.model.reference.Rules;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.temp.TempCalendarEvent;
import pl.derleta.chess.mapper.game.GameMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.reference.GameTypeProcessProvider;
import pl.derleta.chess.step.service.provider.reference.RulesProcessProvider;
import pl.derleta.chess.step.service.provider.template.TempCalendarEventProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameProcessUpdater;
import pl.derleta.chess.util.GameUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


class CreatePreSeasonGamesProcessorTest {

    private final GameProcessUpdater updater = mock(GameProcessUpdater.class);
    private final GameMapper mapper = mock(GameMapper.class);

    private final CreatePreSeasonGamesProcessor processor = new CreatePreSeasonGamesProcessor(updater, mapper);

    @Test
    void processList_validInputs_mapsGamesToEntities() {
        // Arrange
        List<SeasonGroupPlayer> groupPlayers = List.of(mock(SeasonGroupPlayer.class));
        List<GameType> gameTypes = List.of(new GameType(1, "type", null));
        List<Rules> rules = List.of(new Rules(1, "rules", 60, 5));
        List<TempCalendarEvent> tempCalendar = List.of(mock(TempCalendarEvent.class));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                TempCalendarEventProcessProvider.class, tempCalendar,
                RulesProcessProvider.class, rules,
                GameTypeProcessProvider.class, gameTypes
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CreatePreSeasonGroupPlayersProcessor.class, groupPlayers
        );

        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);
        GameEntity entity1 = mock(GameEntity.class);
        GameEntity entity2 = mock(GameEntity.class);

        try (var utilities = Mockito.mockStatic(GameUtils.class)) {
            utilities.when(() -> GameUtils.buildGamesFromData(groupPlayers, gameTypes, rules, tempCalendar))
                    .thenReturn(List.of(game1, game2));
            when(mapper.toEntity(game1)).thenReturn(entity1);
            when(mapper.toEntity(game2)).thenReturn(entity2);

            // Act
            List<GameEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(2, result.size());
            assertEquals(entity1, result.get(0));
            assertEquals(entity2, result.get(1));
            verify(mapper, times(1)).toEntity(game1);
            verify(mapper, times(1)).toEntity(game2);
        }
    }

    @Test
    void processList_emptyTempCalendar_throwsIllegalArgumentException() {
        // Arrange
        List<SeasonGroupPlayer> groupPlayers = List.of(mock(SeasonGroupPlayer.class));
        List<GameType> gameTypes = List.of(new GameType(1, "type", null));
        List<Rules> rules = List.of(new Rules(1, "rules", 60, 5));
        List<TempCalendarEvent> tempCalendar = List.of();

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                TempCalendarEventProcessProvider.class, tempCalendar,
                RulesProcessProvider.class, rules,
                GameTypeProcessProvider.class, gameTypes
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CreatePreSeasonGroupPlayersProcessor.class, groupPlayers
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    void processList_missingRules_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                GameTypeProcessProvider.class, List.of(new GameType(1, "type", null)),
                TempCalendarEventProcessProvider.class, List.of(mock(TempCalendarEvent.class))
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CreatePreSeasonGroupPlayersProcessor.class, List.of(mock(SeasonGroupPlayer.class))
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    void processList_missingGameTypes_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                RulesProcessProvider.class, List.of(new Rules(1, "rules", 60, 5)),
                TempCalendarEventProcessProvider.class, List.of(mock(TempCalendarEvent.class))
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                CreatePreSeasonGroupPlayersProcessor.class, List.of(mock(SeasonGroupPlayer.class))
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    void processList_missingGroupPlayers_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                RulesProcessProvider.class, List.of(new Rules(1, "rules", 60, 5)),
                GameTypeProcessProvider.class, List.of(new GameType(1, "type", null)),
                TempCalendarEventProcessProvider.class, List.of(mock(TempCalendarEvent.class))
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }
}
