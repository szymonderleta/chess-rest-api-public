package pl.derleta.chess.step.process.phase.update;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.mapper.game.GameMapper;
import pl.derleta.chess.mapper.game.save.GameSaveStepMapper;
import pl.derleta.chess.mapper.season.SeasonGroupPlayerMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveStepProcessUpdater;
import pl.derleta.chess.util.GameSaveStepUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class UpdatePhaseBuildGameSaveStepsProcessorTest {

    private final GameSaveStepProcessUpdater updater = mock(GameSaveStepProcessUpdater.class);
    private final GameSaveStepMapper mapper = mock(GameSaveStepMapper.class);
    private final GameMapper gameMapper = mock(GameMapper.class);
    private final SeasonGroupPlayerMapper seasonGroupPlayerMapper = mock(SeasonGroupPlayerMapper.class);

    private final UpdatePhaseBuildGameSaveStepsProcessor processor = new UpdatePhaseBuildGameSaveStepsProcessor(
            updater, mapper, gameMapper, seasonGroupPlayerMapper
    );

    @Test
    void processList_validInputs_returnsMappedEntities() {
        // Arrange
        List<GameEntity> gameEntities = List.of(mock(GameEntity.class));
        List<SeasonGroupPlayerEntity> groupPlayerEntities = List.of(mock(SeasonGroupPlayerEntity.class));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                UpdatePhaseCreateGamesProcessor.class, gameEntities,
                UpdatePhaseCreateGroupPlayersProcessor.class, groupPlayerEntities
        );

        Game game = mock(Game.class);
        SeasonGroupPlayer groupPlayer = mock(SeasonGroupPlayer.class);
        GameSaveStep step = mock(GameSaveStep.class);
        GameSaveStepEntity stepEntity = mock(GameSaveStepEntity.class);

        when(gameMapper.toModel(gameEntities.getFirst())).thenReturn(game);
        when(seasonGroupPlayerMapper.toModel(groupPlayerEntities.getFirst())).thenReturn(groupPlayer);
        when(mapper.toEntity(step)).thenReturn(stepEntity);

        try (var utilities = Mockito.mockStatic(GameSaveStepUtils.class)) {
            utilities.when(() -> GameSaveStepUtils.buildEventSteps(List.of(groupPlayer), List.of(game)))
                    .thenReturn(List.of(step));

            // Act
            List<GameSaveStepEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(1, result.size());
            assertEquals(stepEntity, result.getFirst());
            verify(gameMapper, times(1)).toModel(gameEntities.getFirst());
            verify(seasonGroupPlayerMapper, times(1)).toModel(groupPlayerEntities.getFirst());
            verify(mapper, times(1)).toEntity(step);
        }
    }

    @Test
    void processList_multipleGamesAndPlayers_processesAll() {
        // Arrange
        List<GameEntity> gameEntities = List.of(mock(GameEntity.class), mock(GameEntity.class));
        List<SeasonGroupPlayerEntity> groupPlayerEntities = List.of(mock(SeasonGroupPlayerEntity.class), mock(SeasonGroupPlayerEntity.class));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                UpdatePhaseCreateGamesProcessor.class, gameEntities,
                UpdatePhaseCreateGroupPlayersProcessor.class, groupPlayerEntities
        );

        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);
        SeasonGroupPlayer player1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer player2 = mock(SeasonGroupPlayer.class);
        GameSaveStep step1 = mock(GameSaveStep.class);
        GameSaveStep step2 = mock(GameSaveStep.class);
        GameSaveStepEntity stepEntity1 = mock(GameSaveStepEntity.class);
        GameSaveStepEntity stepEntity2 = mock(GameSaveStepEntity.class);

        when(gameMapper.toModel(gameEntities.get(0))).thenReturn(game1);
        when(gameMapper.toModel(gameEntities.get(1))).thenReturn(game2);
        when(seasonGroupPlayerMapper.toModel(groupPlayerEntities.get(0))).thenReturn(player1);
        when(seasonGroupPlayerMapper.toModel(groupPlayerEntities.get(1))).thenReturn(player2);
        when(mapper.toEntity(step1)).thenReturn(stepEntity1);
        when(mapper.toEntity(step2)).thenReturn(stepEntity2);

        try (var utilities = Mockito.mockStatic(GameSaveStepUtils.class)) {
            utilities.when(() -> GameSaveStepUtils.buildEventSteps(List.of(player1, player2), List.of(game1, game2)))
                    .thenReturn(List.of(step1, step2));

            // Act
            List<GameSaveStepEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(2, result.size());
            assertEquals(stepEntity1, result.get(0));
            assertEquals(stepEntity2, result.get(1));
        }
    }

    @Test
    void processList_emptyGamesList_throwsIllegalArgumentException() {
        // Arrange
        List<SeasonGroupPlayerEntity> groupPlayerEntities = List.of(mock(SeasonGroupPlayerEntity.class));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                UpdatePhaseCreateGamesProcessor.class, new ArrayList<GameEntity>(),
                UpdatePhaseCreateGroupPlayersProcessor.class, groupPlayerEntities
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    void processList_utilsReturnsEmpty_returnsEmptyList() {
        // Arrange
        List<GameEntity> gameEntities = List.of(mock(GameEntity.class));
        List<SeasonGroupPlayerEntity> groupPlayerEntities = List.of(mock(SeasonGroupPlayerEntity.class));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                UpdatePhaseCreateGamesProcessor.class, gameEntities,
                UpdatePhaseCreateGroupPlayersProcessor.class, groupPlayerEntities
        );

        Game game = mock(Game.class);
        SeasonGroupPlayer groupPlayer = mock(SeasonGroupPlayer.class);

        when(gameMapper.toModel(gameEntities.getFirst())).thenReturn(game);
        when(seasonGroupPlayerMapper.toModel(groupPlayerEntities.getFirst())).thenReturn(groupPlayer);

        try (var utilities = Mockito.mockStatic(GameSaveStepUtils.class)) {
            utilities.when(() -> GameSaveStepUtils.buildEventSteps(List.of(groupPlayer), List.of(game)))
                    .thenReturn(List.of());

            // Act
            List<GameSaveStepEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(0, result.size());
            verifyNoInteractions(mapper);
        }
    }

    @Test
    void processList_utilsThrowsException_propagates() {
        // Arrange
        List<GameEntity> gameEntities = List.of(mock(GameEntity.class));
        List<SeasonGroupPlayerEntity> groupPlayerEntities = List.of(mock(SeasonGroupPlayerEntity.class));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                UpdatePhaseCreateGamesProcessor.class, gameEntities,
                UpdatePhaseCreateGroupPlayersProcessor.class, groupPlayerEntities
        );

        Game game = mock(Game.class);
        SeasonGroupPlayer groupPlayer = mock(SeasonGroupPlayer.class);

        when(gameMapper.toModel(gameEntities.getFirst())).thenReturn(game);
        when(seasonGroupPlayerMapper.toModel(groupPlayerEntities.getFirst())).thenReturn(groupPlayer);

        try (var utilities = Mockito.mockStatic(GameSaveStepUtils.class)) {
            utilities.when(() -> GameSaveStepUtils.buildEventSteps(List.of(groupPlayer), List.of(game)))
                    .thenThrow(new IllegalStateException("Utils failure"));

            // Act & Assert
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> processor.processList(dataMap, resultMap));
            assertEquals("Utils failure", ex.getMessage());
            verifyNoInteractions(mapper);
        }
    }

    @Test
    void processList_mapperThrowsException_propagates() {
        // Arrange
        List<GameEntity> gameEntities = List.of(mock(GameEntity.class));
        List<SeasonGroupPlayerEntity> groupPlayerEntities = List.of(mock(SeasonGroupPlayerEntity.class));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                UpdatePhaseCreateGamesProcessor.class, gameEntities,
                UpdatePhaseCreateGroupPlayersProcessor.class, groupPlayerEntities
        );

        Game game = mock(Game.class);
        SeasonGroupPlayer groupPlayer = mock(SeasonGroupPlayer.class);
        GameSaveStep step = mock(GameSaveStep.class);

        when(gameMapper.toModel(gameEntities.getFirst())).thenReturn(game);
        when(seasonGroupPlayerMapper.toModel(groupPlayerEntities.getFirst())).thenReturn(groupPlayer);
        when(mapper.toEntity(step)).thenThrow(new RuntimeException("Mapper failure"));

        try (var utilities = Mockito.mockStatic(GameSaveStepUtils.class)) {
            utilities.when(() -> GameSaveStepUtils.buildEventSteps(List.of(groupPlayer), List.of(game)))
                    .thenReturn(List.of(step));

            // Act & Assert
            RuntimeException ex = assertThrows(RuntimeException.class, () -> processor.processList(dataMap, resultMap));
            assertEquals("Mapper failure", ex.getMessage());
        }
    }

    @Test
    void processList_nullGameEntities_throwsIllegalArgumentException() {
        // Arrange
        List<SeasonGroupPlayerEntity> groupPlayerEntities = List.of(mock(SeasonGroupPlayerEntity.class));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                UpdatePhaseCreateGroupPlayersProcessor.class, groupPlayerEntities
        );

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
        assertEquals("Data must contain List<GameEntity>", ex.getMessage());
    }

    @Test
    void processList_nullGroupPlayerEntities_throwsIllegalArgumentException() {
        // Arrange
        List<GameEntity> gameEntities = List.of(mock(GameEntity.class));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                UpdatePhaseCreateGamesProcessor.class, gameEntities
        );

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
        assertEquals("Data must contain List<SeasonGroupPlayerEntity>", ex.getMessage());
    }
}