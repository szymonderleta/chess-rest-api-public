package pl.derleta.chess.step.process.phase.update;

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
import pl.derleta.chess.step.service.provider.season.OnlyForProgressivePreviousPhasePlayersProcessProvider;
import pl.derleta.chess.step.service.provider.template.CurrentPhaseTempCalendarEventProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameProcessUpdater;
import pl.derleta.chess.util.GameUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class UpdatePhaseCreateGamesProcessorTest {

    private final GameProcessUpdater updater = mock(GameProcessUpdater.class);
    private final GameMapper mapper = mock(GameMapper.class);

    private final UpdatePhaseCreateGamesProcessor processor = new UpdatePhaseCreateGamesProcessor(updater, mapper);

    @Test
    @SuppressWarnings("unchecked")
    void processList_validInputs_returnsMappedEntities() {
        // Arrange
        List<GameType> gameTypes = List.of(mock(GameType.class));
        List<Rules> rules = List.of(mock(Rules.class));
        List<TempCalendarEvent> tempCalendar = List.of(mock(TempCalendarEvent.class));
        List<SeasonGroupPlayer> groupPlayers = List.of(mock(SeasonGroupPlayer.class));
        List<SeasonGroupPlayer> prevProgressivePlayers = List.of(mock(SeasonGroupPlayer.class));

        Game g1 = mock(Game.class);
        Game g2 = mock(Game.class);
        List<Game> builtGames = List.of(g1, g2);
        GameEntity e1 = mock(GameEntity.class);
        GameEntity e2 = mock(GameEntity.class);

        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        @SuppressWarnings("rawtypes")
        Map rawDataMap = dataMap;
        rawDataMap.put(GameTypeProcessProvider.class, gameTypes);
        rawDataMap.put(RulesProcessProvider.class, rules);
        rawDataMap.put(CurrentPhaseTempCalendarEventProcessProvider.class, tempCalendar);

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        @SuppressWarnings("rawtypes")
        Map rawResultMap = resultMap;
        rawResultMap.put(UpdatePhaseCreateGroupPlayersProcessor.class, groupPlayers);
        rawResultMap.put(OnlyForProgressivePreviousPhasePlayersProcessProvider.class, prevProgressivePlayers);

        try (var utils = Mockito.mockStatic(GameUtils.class)) {
            utils.when(() -> GameUtils.buildPhaseGames(groupPlayers, gameTypes, rules, tempCalendar, prevProgressivePlayers))
                    .thenReturn(builtGames);
            when(mapper.toEntity(g1)).thenReturn(e1);
            when(mapper.toEntity(g2)).thenReturn(e2);

            // Act
            List<GameEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(2, result.size());
            assertSame(e1, result.get(0));
            assertSame(e2, result.get(1));
            utils.verify(() -> GameUtils.buildPhaseGames(groupPlayers, gameTypes, rules, tempCalendar, prevProgressivePlayers), times(1));
            verify(mapper, times(1)).toEntity(g1);
            verify(mapper, times(1)).toEntity(g2);
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void processList_emptyGameUtilsResult_returnsEmptyList() {
        // Arrange
        List<GameType> gameTypes = List.of(mock(GameType.class));
        List<Rules> rules = List.of(mock(Rules.class));
        List<TempCalendarEvent> tempCalendar = List.of(mock(TempCalendarEvent.class));
        List<SeasonGroupPlayer> groupPlayers = List.of(mock(SeasonGroupPlayer.class));
        List<SeasonGroupPlayer> prevProgressivePlayers = List.of(mock(SeasonGroupPlayer.class));

        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        @SuppressWarnings("rawtypes")
        Map rawDataMap = dataMap;
        rawDataMap.put(GameTypeProcessProvider.class, gameTypes);
        rawDataMap.put(RulesProcessProvider.class, rules);
        rawDataMap.put(CurrentPhaseTempCalendarEventProcessProvider.class, tempCalendar);

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        @SuppressWarnings("rawtypes")
        Map rawResultMap = resultMap;
        rawResultMap.put(UpdatePhaseCreateGroupPlayersProcessor.class, groupPlayers);
        rawResultMap.put(OnlyForProgressivePreviousPhasePlayersProcessProvider.class, prevProgressivePlayers);

        try (var utils = Mockito.mockStatic(GameUtils.class)) {
            utils.when(() -> GameUtils.buildPhaseGames(groupPlayers, gameTypes, rules, tempCalendar, prevProgressivePlayers))
                    .thenReturn(List.of());

            // Act
            List<GameEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertNotNull(result);
            assertTrue(result.isEmpty());
            verifyNoInteractions(mapper);
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void processList_nullGameTypes_throwsIllegalArgumentException() {
        // Arrange
        List<Rules> rules = List.of(mock(Rules.class));
        List<TempCalendarEvent> tempCalendar = List.of(mock(TempCalendarEvent.class));
        List<SeasonGroupPlayer> groupPlayers = List.of(mock(SeasonGroupPlayer.class));
        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        @SuppressWarnings("rawtypes")
        Map rawDataMap = dataMap;
        rawDataMap.put(RulesProcessProvider.class, rules);
        rawDataMap.put(CurrentPhaseTempCalendarEventProcessProvider.class, tempCalendar);

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        @SuppressWarnings("rawtypes")
        Map rawResultMap = resultMap;
        rawResultMap.put(UpdatePhaseCreateGroupPlayersProcessor.class, groupPlayers);

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
        assertEquals("Data must contain List<GameType>", ex.getMessage());
    }

    @Test
    @SuppressWarnings("unchecked")
    void processList_nullRules_throwsIllegalArgumentException() {
        // Arrange
        List<GameType> gameTypes = List.of(mock(GameType.class));
        List<TempCalendarEvent> tempCalendar = List.of(mock(TempCalendarEvent.class));
        List<SeasonGroupPlayer> groupPlayers = List.of(mock(SeasonGroupPlayer.class));
        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        @SuppressWarnings("rawtypes")
        Map rawDataMap = dataMap;
        rawDataMap.put(GameTypeProcessProvider.class, gameTypes);
        rawDataMap.put(CurrentPhaseTempCalendarEventProcessProvider.class, tempCalendar);

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        @SuppressWarnings("rawtypes")
        Map rawResultMap = resultMap;
        rawResultMap.put(UpdatePhaseCreateGroupPlayersProcessor.class, groupPlayers);

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
        assertEquals("Data must contain List<Rules>", ex.getMessage());
    }

    @Test
    @SuppressWarnings("unchecked")
    void processList_nullTempCalendar_throwsIllegalArgumentException() {
        // Arrange
        List<GameType> gameTypes = List.of(mock(GameType.class));
        List<Rules> rules = List.of(mock(Rules.class));
        List<SeasonGroupPlayer> groupPlayers = List.of(mock(SeasonGroupPlayer.class));
        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        @SuppressWarnings("rawtypes")
        Map rawDataMap = dataMap;
        rawDataMap.put(GameTypeProcessProvider.class, gameTypes);
        rawDataMap.put(RulesProcessProvider.class, rules);

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        @SuppressWarnings("rawtypes")
        Map rawResultMap = resultMap;
        rawResultMap.put(UpdatePhaseCreateGroupPlayersProcessor.class, groupPlayers);

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
        assertEquals("Data must contain List<TempCalendarEvent>", ex.getMessage());
    }

    @Test
    @SuppressWarnings("unchecked")
    void processList_nullGroupPlayers_throwsIllegalArgumentException() {
        // Arrange
        List<GameType> gameTypes = List.of(mock(GameType.class));
        List<Rules> rules = List.of(mock(Rules.class));
        List<TempCalendarEvent> tempCalendar = List.of(mock(TempCalendarEvent.class));
        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        @SuppressWarnings("rawtypes")
        Map rawDataMap = dataMap;
        rawDataMap.put(GameTypeProcessProvider.class, gameTypes);
        rawDataMap.put(RulesProcessProvider.class, rules);
        rawDataMap.put(CurrentPhaseTempCalendarEventProcessProvider.class, tempCalendar);

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
        assertEquals("Data must contain List<SeasonGroupPlayer>", ex.getMessage());
    }

    @Test
    @SuppressWarnings("unchecked")
    void processList_gameUtilsThrows_propagates() {
        // Arrange
        List<GameType> gameTypes = List.of(mock(GameType.class));
        List<Rules> rules = List.of(mock(Rules.class));
        List<TempCalendarEvent> tempCalendar = List.of(mock(TempCalendarEvent.class));
        List<SeasonGroupPlayer> groupPlayers = List.of(mock(SeasonGroupPlayer.class));

        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        @SuppressWarnings("rawtypes")
        Map rawDataMap = dataMap;
        rawDataMap.put(GameTypeProcessProvider.class, gameTypes);
        rawDataMap.put(RulesProcessProvider.class, rules);
        rawDataMap.put(CurrentPhaseTempCalendarEventProcessProvider.class, tempCalendar);

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        @SuppressWarnings("rawtypes")
        Map rawResultMap = resultMap;
        rawResultMap.put(UpdatePhaseCreateGroupPlayersProcessor.class, groupPlayers);
        List<SeasonGroupPlayer> prevProgressivePlayers = List.of(mock(SeasonGroupPlayer.class));
        rawResultMap.put(OnlyForProgressivePreviousPhasePlayersProcessProvider.class, prevProgressivePlayers);

        try (var utils = Mockito.mockStatic(GameUtils.class)) {
            utils.when(() -> GameUtils.buildPhaseGames(groupPlayers, gameTypes, rules, tempCalendar, prevProgressivePlayers))
                    .thenThrow(new IllegalStateException("Util failure"));

            // Act & Assert
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> processor.processList(dataMap, resultMap));
            assertEquals("Util failure", ex.getMessage());
            verifyNoInteractions(mapper);
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void processList_mapperThrows_propagates() {
        // Arrange
        List<GameType> gameTypes = List.of(mock(GameType.class));
        List<Rules> rules = List.of(mock(Rules.class));
        List<TempCalendarEvent> tempCalendar = List.of(mock(TempCalendarEvent.class));
        List<SeasonGroupPlayer> groupPlayers = List.of(mock(SeasonGroupPlayer.class));

        Game g1 = mock(Game.class);
        List<Game> builtGames = List.of(g1);

        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        @SuppressWarnings("rawtypes")
        Map rawDataMap = dataMap;
        rawDataMap.put(GameTypeProcessProvider.class, gameTypes);
        rawDataMap.put(RulesProcessProvider.class, rules);
        rawDataMap.put(CurrentPhaseTempCalendarEventProcessProvider.class, tempCalendar);

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        @SuppressWarnings("rawtypes")
        Map rawResultMap = resultMap;
        rawResultMap.put(UpdatePhaseCreateGroupPlayersProcessor.class, groupPlayers);
        List<SeasonGroupPlayer> prevProgressivePlayers = List.of(mock(SeasonGroupPlayer.class));
        rawResultMap.put(OnlyForProgressivePreviousPhasePlayersProcessProvider.class, prevProgressivePlayers);

        try (var utils = Mockito.mockStatic(GameUtils.class)) {
            utils.when(() -> GameUtils.buildPhaseGames(groupPlayers, gameTypes, rules, tempCalendar, prevProgressivePlayers))
                    .thenReturn(builtGames);
            when(mapper.toEntity(g1)).thenThrow(new RuntimeException("Mapper failure"));

            // Act & Assert
            RuntimeException ex = assertThrows(RuntimeException.class, () -> processor.processList(dataMap, resultMap));
            assertEquals("Mapper failure", ex.getMessage());
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void processList_previousProgressivePlayersProvided_usedInCall() {
        // Arrange
        List<GameType> gameTypes = List.of(mock(GameType.class));
        List<Rules> rules = List.of(mock(Rules.class));
        List<TempCalendarEvent> tempCalendar = List.of(mock(TempCalendarEvent.class));
        List<SeasonGroupPlayer> groupPlayers = List.of(mock(SeasonGroupPlayer.class));

        Game g = mock(Game.class);
        List<Game> builtGames = List.of(g);
        GameEntity e = mock(GameEntity.class);

        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        @SuppressWarnings("rawtypes")
        Map rawDataMap = dataMap;
        rawDataMap.put(GameTypeProcessProvider.class, gameTypes);
        rawDataMap.put(RulesProcessProvider.class, rules);
        rawDataMap.put(CurrentPhaseTempCalendarEventProcessProvider.class, tempCalendar);

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        @SuppressWarnings("rawtypes")
        Map rawResultMap = resultMap;
        rawResultMap.put(UpdatePhaseCreateGroupPlayersProcessor.class, groupPlayers);
        List<SeasonGroupPlayer> prevProgressivePlayers = List.of(mock(SeasonGroupPlayer.class));
        rawResultMap.put(OnlyForProgressivePreviousPhasePlayersProcessProvider.class, prevProgressivePlayers);

        try (var utils = Mockito.mockStatic(GameUtils.class)) {
            utils.when(() -> GameUtils.buildPhaseGames(groupPlayers, gameTypes, rules, tempCalendar, prevProgressivePlayers))
                    .thenReturn(builtGames);
            when(mapper.toEntity(g)).thenReturn(e);

            // Act
            List<GameEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(1, result.size());
            assertSame(e, result.getFirst());
            utils.verify(() -> GameUtils.buildPhaseGames(groupPlayers, gameTypes, rules, tempCalendar, prevProgressivePlayers), times(1));
        }
    }
}
