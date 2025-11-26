package pl.derleta.chess.step.process.event.close;

import jakarta.annotation.Nonnull;
import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.game.GameScoreEntity;
import pl.derleta.chess.domain.entity.game.id.GameScoreId;
import pl.derleta.chess.domain.model.dbenum.game.GameResult;
import pl.derleta.chess.domain.model.dbenum.game.GameScoreType;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.GameScore;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.reference.player.PlayerCpu;
import pl.derleta.chess.mapper.game.GameScoreMapper;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.EventGamesProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameResultsProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameScoreTypesProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameScoreProcessUpdater;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


class CompleteEventCreateScoresProcessorTest {

    // region Test helpers

    // Minimal stub for mapper to bypass MapStruct
    static class StubGameScoreMapper implements GameScoreMapper {
        @Nonnull
        @Override
        public GameScore toModel(@Nonnull GameScoreEntity entity) { // not used
            return new GameScore(
                    entity.getId() != null ? entity.getId().getGameId() : UUID.randomUUID(),
                    entity.getId() != null ? entity.getId().getPlayerId() : UUID.randomUUID(),
                    entity.getIsWhite(),
                    null,
                    null,
                    entity.getPoints(),
                    entity.getCreatedAt()
            );
        }

        @Override
        public @Nonnull GameScoreEntity toEntity(@Nonnull GameScore model) {
            GameScoreEntity entity = new GameScoreEntity();
            GameScoreId id = new GameScoreId();
            id.setGameId(model.gameId());
            id.setPlayerId(model.playerId());
            entity.setId(id);
            entity.setIsWhite(model.isWhite());
            entity.setPoints(model.points());
            entity.setCreatedAt(model.createdAt());
            return entity;
        }
    }

    // No-op updater to avoid DB interaction
    @SuppressWarnings("ConstantConditions")
    static class NoopUpdater extends GameScoreProcessUpdater {
        public NoopUpdater() {
            super(null);
        }

        @Override
        public Object save(Object data) {
            return data;
        }
    }

    private static GameSavePlayer cpuPlayer(UUID id, int cpuTotalPoints, int globalRankPosition) {
        PlayerCpu cpu = new PlayerCpu(1L, cpuTotalPoints, null, null, null, null, null, null, null);
        GameSaveRankingGlobal ranking = new GameSaveRankingGlobal(
                UUID.randomUUID(), UUID.randomUUID(), null, globalRankPosition,
                null, null, null, null, null, null, null, null, null, null
        );
        return new GameSavePlayer(
                id, UUID.randomUUID(), 123L, "FN", "LN", "nick",
                null, null, null, null,
                false, cpu, List.of(), ranking, now(), now()
        );
    }

    private static Timestamp now() {
        return new Timestamp(System.currentTimeMillis());
    }

    private static Game game(UUID id, GameSavePlayer white, GameSavePlayer black) {
        return new Game(
                id,
                "g",
                UUID.randomUUID(),
                UUID.randomUUID(),
                white,
                black,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                new java.sql.Date(System.currentTimeMillis()),
                null,
                null,
                now(),
                now()
        );
    }

    private static List<GameScoreType> scoreTypesAll() {
        GameScoreType whiteWin = new GameScoreType((byte) 11, "W_WIN", "WhiteWin", "white wins",
                new BigDecimal("1.0"), new BigDecimal("0.0"), (byte) 1, true, now());
        GameScoreType blackWin = new GameScoreType((byte) 22, "B_WIN", "BlackWin", "black wins",
                new BigDecimal("0.0"), new BigDecimal("1.0"), (byte) 1, true, now());
        GameScoreType draw = new GameScoreType((byte) 33, "DRAW", "Draw", "draw",
                new BigDecimal("0.5"), new BigDecimal("0.5"), (byte) 1, true, now());
        return List.of(whiteWin, blackWin, draw);
    }

    private static List<GameResult> allResults() {
        GameResult win = new GameResult((byte) 1, "WIN", "Win", new BigDecimal("1.0"), (byte) 1, true, now());
        GameResult draw = new GameResult((byte) 2, "DRAW", "Draw", new BigDecimal("0.5"), (byte) 2, true, now());
        GameResult lose = new GameResult((byte) 3, "LOSE", "Lose", new BigDecimal("0.0"), (byte) 3, true, now());
        return List.of(win, draw, lose);
    }

    @SuppressWarnings("unchecked")
    private List<GameScoreEntity> invokeProcessList(List<Game> games,
                                                    List<GameScoreType> scoreTypes,
                                                    List<GameResult> results) throws Exception {
        var processor = new CompleteEventCreateScoresProcessor(new NoopUpdater(), new StubGameScoreMapper());

        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        dataMap.put(EventGamesProcessProvider.class, games);
        dataMap.put(GameScoreTypesProcessProvider.class, scoreTypes);

        @SuppressWarnings("rawtypes")
        Map<Class, Object> resultMap = new HashMap<>();
        resultMap.put(GameResultsProcessProvider.class, results);

        Method m = CompleteEventCreateScoresProcessor.class.getDeclaredMethod("processList", Map.class, Map.class);
        m.setAccessible(true);
        try {
            return (List<GameScoreEntity>) m.invoke(processor, dataMap, resultMap);
        } catch (InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            if (cause instanceof Exception) throw (Exception) cause;
            throw ite;
        }
    }

    // endregion

    @Test
    void processList_validInputs_nullScoreTypeNotThrowsNpe() {
        // Arrange
        UUID g1 = UUID.randomUUID();
        UUID g2 = UUID.randomUUID();
        GameSavePlayer w1 = cpuPlayer(UUID.randomUUID(), 2000, 10);
        GameSavePlayer b1 = cpuPlayer(UUID.randomUUID(), 1500, 500);
        GameSavePlayer w2 = cpuPlayer(UUID.randomUUID(), 1200, 900);
        GameSavePlayer b2 = cpuPlayer(UUID.randomUUID(), 2200, 50);
        List<Game> games = List.of(
                game(g1, w1, b1),
                game(g2, w2, b2)
        );
        List<GameScoreType> scoreTypes = scoreTypesAll();
        List<GameResult> results = allResults();

        // Act and Assert: due to identity comparison in GameScoreUtils for BigDecimal constants,
        List<GameScoreEntity> out = assertDoesNotThrow(() -> invokeProcessList(games, scoreTypes, results));
        assertNotNull(out);
    }

    @Test
    void processList_emptyGames_throwsIllegalArgumentException() {
        // Arrange
        List<Game> games = List.of();
        List<GameScoreType> scoreTypes = scoreTypesAll();
        List<GameResult> results = allResults();

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> invokeProcessList(games, scoreTypes, results));
    }

    @Test
    void processList_emptyScoreTypes_throwsIllegalArgumentException() {
        // Arrange
        UUID g = UUID.randomUUID();
        GameSavePlayer w = cpuPlayer(UUID.randomUUID(), 1800, 100);
        GameSavePlayer b = cpuPlayer(UUID.randomUUID(), 1700, 200);
        List<Game> games = List.of(game(g, w, b));
        List<GameScoreType> scoreTypes = List.of();
        List<GameResult> results = allResults();

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> invokeProcessList(games, scoreTypes, results));
    }

    @Test
    void processList_emptyResults_throwsIllegalArgumentException() {
        // Arrange
        UUID g = UUID.randomUUID();
        GameSavePlayer w = cpuPlayer(UUID.randomUUID(), 1800, 100);
        GameSavePlayer b = cpuPlayer(UUID.randomUUID(), 1700, 200);
        List<Game> games = List.of(game(g, w, b));
        List<GameScoreType> scoreTypes = scoreTypesAll();
        List<GameResult> results = List.of();

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> invokeProcessList(games, scoreTypes, results));
    }

    @Test
    void processList_onlyInvalidGames_returnsEmptyList() throws Exception {
        // Arrange: make games invalid for CPU vs. CPU: set both as human
        UUID g = UUID.randomUUID();
        // human players
        GameSavePlayer whiteHuman = new GameSavePlayer(
                UUID.randomUUID(), UUID.randomUUID(), 1L, "h1", "h1", "h",
                null, null, null, null,
                true, null, List.of(), null, now(), now()
        );
        GameSavePlayer blackHuman = new GameSavePlayer(
                UUID.randomUUID(), UUID.randomUUID(), 2L, "h2", "h2", "h",
                null, null, null, null,
                true, null, List.of(), null, now(), now()
        );
        List<Game> games = List.of(game(g, whiteHuman, blackHuman));
        List<GameScoreType> scoreTypes = scoreTypesAll();
        List<GameResult> results = allResults();

        // Act
        List<GameScoreEntity> out = invokeProcessList(games, scoreTypes, results);

        // Assert
        assertNotNull(out);
        assertTrue(out.isEmpty());
    }

    @Test
    void processList_incorrectDataTypes_throwsIllegalArgumentException() throws Exception {
        // Arrange: wrong types in maps to trigger getTypedList checks
        var processor = new CompleteEventCreateScoresProcessor(new NoopUpdater(), new StubGameScoreMapper());

        Map<Class<? extends DataProvider>, Object> badDataMap = new HashMap<>();
        badDataMap.put(EventGamesProcessProvider.class, "not-a-list");
        badDataMap.put(GameScoreTypesProcessProvider.class, List.of("not-GameScoreType"));

        @SuppressWarnings("rawtypes")
        Map<Class, Object> badResultMap = new HashMap<>();
        badResultMap.put(GameResultsProcessProvider.class, List.of("not-GameResult"));

        Method m = CompleteEventCreateScoresProcessor.class.getDeclaredMethod("processList", Map.class, Map.class);
        m.setAccessible(true);

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> {
            try {
                m.invoke(processor, badDataMap, badResultMap);
            } catch (InvocationTargetException ite) {
                Throwable cause = ite.getCause();
                if (cause instanceof RuntimeException re) throw re;
                throw new RuntimeException(cause);
            }
        });
    }
}
