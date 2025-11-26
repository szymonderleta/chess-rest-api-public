package pl.derleta.chess.step.process.event.close;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.entity.game.GameScoreEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.GameScore;
import pl.derleta.chess.mapper.game.GameMapper;
import pl.derleta.chess.mapper.game.GameScoreMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.EventGamesProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameProcessUpdater;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CompleteEventUpdateGamesProcessorTest {

    @Mock
    @SuppressWarnings("unused")
    private GameProcessUpdater dataUpdater;

    @Mock
    private GameMapper gameMapper;

    @Mock
    private GameScoreMapper gameScoreMapper;

    @InjectMocks
    private CompleteEventUpdateGamesProcessor processor;

    @BeforeEach
    void setUp() {
        // No special setup needed; using @InjectMocks to construct the processor with mocks
    }

    @Test
    void processList_missingGames_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        Map<Class<? extends StepProcessor>, Object> resultMap = new HashMap<>();
        resultMap.put(CompleteEventCreateScoresProcessor.class, List.of(new GameScoreEntity()));

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    void processList_emptyGames_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        Map<Class<? extends StepProcessor>, Object> resultMap = new HashMap<>();
        dataMap.put(EventGamesProcessProvider.class, List.of());
        resultMap.put(CompleteEventCreateScoresProcessor.class, List.of(new GameScoreEntity()));

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    void processList_missingScores_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        Map<Class<? extends StepProcessor>, Object> resultMap = new HashMap<>();
        dataMap.put(EventGamesProcessProvider.class, List.of(minimalGame(UUID.randomUUID())));

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    void processList_emptyScores_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        Map<Class<? extends StepProcessor>, Object> resultMap = new HashMap<>();
        dataMap.put(EventGamesProcessProvider.class, List.of(minimalGame(UUID.randomUUID())));
        resultMap.put(CompleteEventCreateScoresProcessor.class, List.of());

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    void processList_validGamesAndScores_updatesModelsAndMapsToEntities_orderPreserved() {
        // Arrange
        UUID g1 = UUID.randomUUID();
        UUID g2 = UUID.randomUUID();
        UUID pWhite = UUID.randomUUID();
        UUID pBlack = UUID.randomUUID();
        UUID pOther = UUID.randomUUID();

        List<Game> games = List.of(
                minimalGame(g1),
                minimalGame(g2)
        );
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(EventGamesProcessProvider.class, games);

        // score entities (content not important as we stub mapper)
        GameScoreEntity s1 = new GameScoreEntity(); // g1 white
        GameScoreEntity s2 = new GameScoreEntity(); // g1 black
        GameScoreEntity s3 = new GameScoreEntity(); // g2 white
        GameScoreEntity s4 = new GameScoreEntity(); // unrelated game (should be ignored)
        List<GameScoreEntity> scoreEntities = List.of(s1, s2, s3, s4);
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(CompleteEventCreateScoresProcessor.class, scoreEntities);

        // Map score entities -> score models with appropriate attributes
        when(gameScoreMapper.toModel(s1)).thenReturn(minimalScore(g1, pWhite, true));
        when(gameScoreMapper.toModel(s2)).thenReturn(minimalScore(g1, pBlack, false));
        when(gameScoreMapper.toModel(s3)).thenReturn(minimalScore(g2, pWhite, true));
        when(gameScoreMapper.toModel(s4)).thenReturn(minimalScore(UUID.randomUUID(), pOther, true));

        // Map updated game models -> entities, keep order tracking using captor
        ArgumentCaptor<Game> gameCaptor = ArgumentCaptor.forClass(Game.class);
        when(gameMapper.toEntity(any(Game.class))).thenAnswer(_ -> new GameEntity());

        // Act
        List<GameEntity> result = processor.processList(dataMap, resultMap);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size(), "Should return same number of entities as input games");

        verify(gameMapper, times(2)).toEntity(gameCaptor.capture());
        List<Game> updatedGames = gameCaptor.getAllValues();

        // Check order preserved
        assertEquals(g1, updatedGames.get(0).id());
        assertEquals(g2, updatedGames.get(1).id());

        // Check scores applied correctly
        Game ug1 = updatedGames.get(0);
        Game ug2 = updatedGames.get(1);

        assertNotNull(ug1.whitePlayerScore(), "g1 white score should be set");
        assertEquals(Boolean.TRUE, ug1.whitePlayerScore().isWhite(), "g1 white score must be white");
        assertEquals(g1, ug1.whitePlayerScore().gameId());
        assertNotNull(ug1.blackPlayerScore(), "g1 black score should be set");
        assertNotEquals(Boolean.TRUE, ug1.blackPlayerScore().isWhite(), "g1 black score must be black");
        assertEquals(g1, ug1.blackPlayerScore().gameId());

        assertNotNull(ug2.whitePlayerScore(), "g2 has white score set");
        assertNull(ug2.blackPlayerScore(), "g2 has no black score provided → should remain null");
    }

    // Helpers

    private static Game minimalGame(UUID id) {
        // Only required fields for logic are id and the white/black scores which GameUtils will set
        return new Game(
                id,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );
    }

    private static GameScore minimalScore(UUID gameId, UUID playerId, boolean isWhite) {
        return new GameScore(
                gameId,
                playerId,
                isWhite,
                null,
                null,
                null,
                null
        );
    }
}
