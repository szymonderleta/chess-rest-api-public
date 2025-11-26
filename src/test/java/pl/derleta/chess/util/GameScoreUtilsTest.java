package pl.derleta.chess.util;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.dbenum.game.GameResult;
import pl.derleta.chess.domain.model.dbenum.game.GameScoreType;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.GameScore;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.reference.player.PlayerCpu;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class GameScoreUtilsTest {

    // region Helpers

    private GameSavePlayer cpuPlayer(UUID id, int cpuTotalPoints, int globalRankPosition, boolean isHuman) {
        // Arrange: build minimal PlayerCpu and RankingGlobal used by GameScoreUtils
        PlayerCpu cpu = new PlayerCpu(1L, cpuTotalPoints, null, null, null, null, null, null, null);
        GameSaveRankingGlobal ranking = new GameSaveRankingGlobal(
                UUID.randomUUID(), UUID.randomUUID(), null, globalRankPosition,
                null, null, null, null, null, null, null, null, null, null
        );
        return new GameSavePlayer(
                id, UUID.randomUUID(), 123L, "FN", "LN", "nick",
                null, null, null, null,
                isHuman, cpu, List.of(), ranking, new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis())
        );
    }

    private Game game(UUID id, GameSavePlayer white, GameSavePlayer black) {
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
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );
    }

    private Map<Integer, List<GameScoreType>> scoreTypesMap() {
        // Arrange: create three distinct lists for white win, black win, and draw
        GameScoreType whiteWin = new GameScoreType((byte) 11, "W_WIN", "WhiteWin", "white wins",
                new BigDecimal("1.0"), new BigDecimal("0.0"), (byte) 1, true, new Timestamp(System.currentTimeMillis()));
        GameScoreType blackWin = new GameScoreType((byte) 22, "B_WIN", "BlackWin", "black wins",
                new BigDecimal("0.0"), new BigDecimal("1.0"), (byte) 1, true, new Timestamp(System.currentTimeMillis()));
        GameScoreType draw = new GameScoreType((byte) 33, "DRAW", "Draw", "draw",
                new BigDecimal("0.5"), new BigDecimal("0.5"), (byte) 1, true, new Timestamp(System.currentTimeMillis()));

        Map<Integer, List<GameScoreType>> map = new HashMap<>();
        map.put(1, List.of(whiteWin)); // WHITE_WIN_GROUP_ID
        map.put(2, List.of(blackWin)); // BLACK_WIN_GROUP_ID
        map.put(3, List.of(draw));     // DRAW_GROUP_ID
        return map;
    }

    private Map<Byte, List<GameResult>> resultsMap() {
        GameResult win = new GameResult((byte) 1, "WIN", "Win", new BigDecimal("1.0"), (byte) 1, true, new Timestamp(System.currentTimeMillis()));
        GameResult draw = new GameResult((byte) 2, "DRAW", "Draw", new BigDecimal("0.5"), (byte) 2, true, new Timestamp(System.currentTimeMillis()));
        GameResult lose = new GameResult((byte) 3, "LOSE", "Lose", new BigDecimal("0.0"), (byte) 3, true, new Timestamp(System.currentTimeMillis()));
        Map<Byte, List<GameResult>> map = new HashMap<>();
        map.put((byte) 1, List.of(win));
        map.put((byte) 2, List.of(draw));
        map.put((byte) 3, List.of(lose));
        return map;
    }

    private static GameScore scoreFor(UUID playerId, List<GameScore> scores) {
        return scores.stream().filter(s -> s.playerId().equals(playerId)).findFirst().orElseThrow();
    }

    // endregion Helpers

    @Test
    void buildCpuVsCpuGameScores_nullGames_empty() {
        // Arrange

        // Act
        List<GameScore> out = GameScoreUtils.buildCpuVsCpuGameScores(null, List.of(), List.of());

        // Assert
        assertNotNull(out);
        assertTrue(out.isEmpty());
    }

    @Test
    void buildCpuVsCpuGameScores_emptyGames_empty() {
        // Arrange
        List<Game> input = List.of();

        // Act
        List<GameScore> out = GameScoreUtils.buildCpuVsCpuGameScores(input, List.of(), List.of());

        // Assert
        assertNotNull(out);
        assertTrue(out.isEmpty());
    }

    @Test
    void buildCpuVsCpuGameScores_allInvalid_empty() {
        // Arrange: games that should be filtered out (humans, null ids, BYE)
        GameSavePlayer human = cpuPlayer(UUID.randomUUID(), 1000, 100, true);
        GameSavePlayer cpu = cpuPlayer(UUID.randomUUID(), 1000, 100, false);
        GameSavePlayer noId = cpuPlayer(null, 1000, 100, false);

        List<Game> games = List.of(
                game(UUID.randomUUID(), human, cpu),             // white is human
                game(UUID.randomUUID(), cpu, human),             // black is human
                game(UUID.randomUUID(), noId, cpu),              // white id null
                game(UUID.randomUUID(), cpu, noId)               // black id null
        );

        // Act
        List<GameScore> out = GameScoreUtils.buildCpuVsCpuGameScores(games, List.of(), List.of());

        // Assert
        assertNotNull(out);
        assertTrue(out.isEmpty(), "No valid CPU vs CPU games should produce no scores");
    }

    @Test
    void buildGameScores_whiteStronger_whiteWin() {
        // Arrange: create a single CPU vs. CPU game where white is much stronger
        UUID whiteId = UUID.randomUUID();
        UUID blackId = UUID.randomUUID();
        GameSavePlayer white = cpuPlayer(whiteId, 100_000, 1, false); // very strong
        GameSavePlayer black = cpuPlayer(blackId, 100, 3000, false);  // very weak
        Game g = game(UUID.randomUUID(), white, black);

        Map<Integer, List<GameScoreType>> st = scoreTypesMap();
        Map<Byte, List<GameResult>> rm = resultsMap();

        // Act
        List<GameScore> scores = GameScoreUtils.buildGameScores(List.of(g), st, rm);

        // Assert: two scores created
        assertEquals(2, scores.size());
        // Assert: correct players mapped
        assertTrue(scores.stream().anyMatch(s -> s.playerId().equals(whiteId)));
        assertTrue(scores.stream().anyMatch(s -> s.playerId().equals(blackId)));
        // Assert: result mapping based on strength
        assertEquals((byte) 1, scoreFor(whiteId, scores).result().id()); // WIN_ID
        assertEquals((byte) 3, scoreFor(blackId, scores).result().id()); // LOSS_ID
        // Assert: score type chosen from WHITE_WIN group
        GameScoreType usedType = scoreFor(whiteId, scores).type();
        assertTrue(st.get(1).contains(usedType), "Type must be from WHITE_WIN group");
    }

    @Test
    void buildGameScores_blackStronger_blackWin() {
        // Arrange: black much stronger than white
        UUID whiteId = UUID.randomUUID();
        UUID blackId = UUID.randomUUID();
        GameSavePlayer white = cpuPlayer(whiteId, 100, 3000, false); // very weak
        GameSavePlayer black = cpuPlayer(blackId, 100_000, 1, false); // very strong
        Game g = game(UUID.randomUUID(), white, black);

        Map<Integer, List<GameScoreType>> st = scoreTypesMap();
        Map<Byte, List<GameResult>> rm = resultsMap();

        // Act
        List<GameScore> scores = GameScoreUtils.buildGameScores(List.of(g), st, rm);

        // Assert
        assertEquals(2, scores.size());
        assertEquals((byte) 3, scoreFor(whiteId, scores).result().id()); // LOSS_ID
        assertEquals((byte) 1, scoreFor(blackId, scores).result().id()); // WIN_ID
        GameScoreType usedType = scoreFor(blackId, scores).type();
        assertTrue(st.get(2).contains(usedType), "Type must be from BLACK_WIN group");
    }

    @Test
    void buildGameScores_equalStrength_draw() {
        // Arrange: both have zero base strength to ensure draw within tolerance regardless of randomness
        UUID whiteId = UUID.randomUUID();
        UUID blackId = UUID.randomUUID();
        GameSavePlayer white = cpuPlayer(whiteId, 0, 0, false);
        GameSavePlayer black = cpuPlayer(blackId, 0, 0, false);
        Game g = game(UUID.randomUUID(), white, black);

        Map<Integer, List<GameScoreType>> st = scoreTypesMap();
        Map<Byte, List<GameResult>> rm = resultsMap();

        // Act
        List<GameScore> scores = GameScoreUtils.buildGameScores(List.of(g), st, rm);

        // Assert
        assertEquals(2, scores.size());
        assertEquals((byte) 2, scoreFor(whiteId, scores).result().id()); // DRAW_ID
        assertEquals((byte) 2, scoreFor(blackId, scores).result().id()); // DRAW_ID
        GameScoreType usedType = scoreFor(whiteId, scores).type();
        assertTrue(st.get(3).contains(usedType), "Type must be from DRAW group");
    }

    @Test
    void calculateMatchPoints_reasonableInput_withinRandomnessBounds() {
        // Arrange: pick a player with base > 0 to validate randomness envelope [0.8, 1.2]
        GameSavePlayer p = cpuPlayer(UUID.randomUUID(), 10_000, 100, false);
        double basePoints = (p.cpu().totalPoints() / 500.0) * 0.6 + (p.rankingGlobal().position() / 1000.0) * 0.2;
        double minExpected = basePoints * 0.8;
        double maxExpected = basePoints * 1.2;

        // Act
        double value = GameScoreUtils.calculateMatchPoints(p);

        // Assert
        assertTrue(value >= minExpected && value <= maxExpected,
                String.format("Value %.6f must be within [%.6f, %.6f]", value, minExpected, maxExpected));
    }

    @Test
    @SuppressWarnings({"unchecked", "ConstantConditions"})
    void sortScoreTypes_nullOnly_returnsEmptyMap() throws Exception {
        // Arrange
        List<GameScoreType> input = Collections.singletonList(null);

        // Act
        Method m = GameScoreUtils.class.getDeclaredMethod("sortScoreTypes", List.class);
        m.setAccessible(true);
        Map<Integer, List<GameScoreType>> out = (Map<Integer, List<GameScoreType>>) m.invoke(null, input);

        // Assert
        assertNotNull(out);
        assertTrue(out.isEmpty(), "When only null score types are provided the result map should be empty");
    }

    @Test
    @SuppressWarnings({"unchecked", "ConstantConditions"})
    void sortScoreTypes_mixedTypes_groupsAggregated() throws Exception {
        // Arrange
        GameScoreType whiteWin1 = new GameScoreType((byte) 11, "W1", "W1", "white1",
                new BigDecimal("1.0"), new BigDecimal("0.0"), (byte) 1, true, new java.sql.Timestamp(System.currentTimeMillis()));
        GameScoreType blackWin = new GameScoreType((byte) 22, "B1", "B1", "black1",
                new BigDecimal("0.0"), new BigDecimal("1.0"), (byte) 1, true, new java.sql.Timestamp(System.currentTimeMillis()));
        GameScoreType draw = new GameScoreType((byte) 33, "D1", "D1", "draw1",
                new BigDecimal("0.5"), new BigDecimal("0.5"), (byte) 1, true, new java.sql.Timestamp(System.currentTimeMillis()));
        GameScoreType whiteWin2 = new GameScoreType((byte) 44, "W2", "W2", "white2",
                new BigDecimal("1.0"), new BigDecimal("0.0"), (byte) 1, true, new java.sql.Timestamp(System.currentTimeMillis()));

        List<GameScoreType> input = Arrays.asList(whiteWin1, null, blackWin, draw, whiteWin2);

        // Act
        Method m = GameScoreUtils.class.getDeclaredMethod("sortScoreTypes", List.class);
        m.setAccessible(true);
        Map<Integer, List<GameScoreType>> out = (Map<Integer, List<GameScoreType>>) m.invoke(null, input);

        // Assert
        assertNotNull(out);
        // White win group should contain both whiteWin1 and whiteWin2
        assertTrue(out.containsKey(1), "Result must contain WHITE_WIN_GROUP_ID");
        assertTrue(out.get(1).contains(whiteWin1), "WHITE group must contain first white-win type");
        assertTrue(out.get(1).contains(whiteWin2), "WHITE group must contain second white-win type");

        // Black win group should contain the black win type
        assertTrue(out.containsKey(2), "Result must contain BLACK_WIN_GROUP_ID");
        assertTrue(out.get(2).contains(blackWin), "BLACK group must contain black-win type");

        // Draw group should contain the draw type
        assertTrue(out.containsKey(3), "Result must contain DRAW_GROUP_ID");
        assertTrue(out.get(3).contains(draw), "DRAW group must contain draw type");

        // Null entries must not appear in any group
        assertFalse(out.values().stream().flatMap(List::stream).anyMatch(Objects::isNull),
                "No null elements should be present in grouped lists");
    }

}
