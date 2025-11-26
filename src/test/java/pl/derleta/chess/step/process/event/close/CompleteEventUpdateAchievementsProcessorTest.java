
package pl.derleta.chess.step.process.event.close;

import jakarta.annotation.Nonnull;
import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementEntity;
// no direct GameResult usage
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.reference.achievement.Achievement;
import pl.derleta.chess.domain.model.reference.achievement.AchievementType;
import pl.derleta.chess.factory.GameTestFactory;
import pl.derleta.chess.factory.PlayerTestFactory;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.EventPlayerGamesProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveAchievementCounterProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveAchievementProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameSavePlayerProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveAchievementProcessUpdater;
import pl.derleta.chess.util.GameSaveAchievementUtil;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.Timestamp;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;


class CompleteEventUpdateAchievementsProcessorTest {

    // Builds a minimal Achievement model with the given id for testing
    private static Achievement makeAchievement() {
        return new Achievement(
                GameSaveAchievementUtil.VICTOR_ACHIEVEMENT_ID,
                "Test",
                "desc",
                new AchievementType(1, "type", "desc"),
                "icon.png",
                true,
                Set.of()
        );
    }

    // Helper stub for mapper to bypass MapStruct
    static class StubGameSaveAchievementMapper implements GameSaveAchievementMapper {

        @Nonnull
        @Override
        public pl.derleta.chess.domain.model.game.save.GameSaveAchievement toModel(@Nonnull GameSaveAchievementEntity entity) {
            // Not used in these tests; minimal stub
            return new pl.derleta.chess.domain.model.game.save.GameSaveAchievement(
                    entity.getId() != null ? entity.getId().getGameSaveId() : UUID.randomUUID(),
                    makeAchievement(),
                    entity.getScore(),
                    entity.getLevel(),
                    entity.getToNextLevel(),
                    entity.getCreatedAt(),
                    entity.getUpdatedAt()
            );
        }

        @Nonnull
        @Override
        public pl.derleta.chess.domain.response.game.save.GameSaveAchievementResponse toResponse(@Nonnull pl.derleta.chess.domain.model.game.save.GameSaveAchievement model) {
            // Not used in these tests; minimal stub
            return new pl.derleta.chess.domain.response.game.save.GameSaveAchievementResponse(
                    model.gameSaveId(),
                    model.achievement(),
                    model.score(),
                    model.level(),
                    model.toNextLevel(),
                    model.createdAt(),
                    model.updatedAt()
            );
        }

        @Nonnull
        @Override
        public GameSaveAchievementEntity toEntity(@Nonnull pl.derleta.chess.domain.model.game.save.GameSaveAchievement model) {
            GameSaveAchievementEntity entity = new GameSaveAchievementEntity();
            pl.derleta.chess.domain.entity.game.save.id.GameSaveAchievementId id = new pl.derleta.chess.domain.entity.game.save.id.GameSaveAchievementId();
            id.setGameSaveId(model.gameSaveId());
            id.setAchievementId(model.achievement().id());
            entity.setId(id);
            pl.derleta.chess.domain.entity.reference.achievement.AchievementEntity achievementEntity = new pl.derleta.chess.domain.entity.reference.achievement.AchievementEntity();
            achievementEntity.setId(model.achievement().id());
            entity.setAchievement(achievementEntity);
            entity.setScore(model.score());
            entity.setLevel(model.level());
            entity.setToNextLevel(model.toNextLevel());
            entity.setCreatedAt(model.createdAt());
            entity.setUpdatedAt(model.updatedAt());
            return entity;
        }
    }

    // Helper stub for updater to avoid database interaction
    @SuppressWarnings("ConstantConditions")
    static class NoopUpdater extends GameSaveAchievementProcessUpdater {
        public NoopUpdater() { super(null); }
        @Override
        public Object save(Object data) { return data; }
    }

    @SuppressWarnings("unchecked")
    private List<GameSaveAchievementEntity> invokeProcessList(
            List<GameSaveAchievement> achievements,
            List<GameSaveAchievementCounter> counters,
            GameSavePlayer player,
            List<Game> games
    ) throws Exception {
        var processor = new CompleteEventUpdateAchievementsProcessor(new NoopUpdater(), new StubGameSaveAchievementMapper());

        // Build data map as expected by the processor
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        dataMap.put(GameSaveAchievementProcessProvider.class, achievements);
        dataMap.put(GameSaveAchievementCounterProcessProvider.class, counters);
        dataMap.put(GameSavePlayerProcessProvider.class, player);
        dataMap.put(EventPlayerGamesProcessProvider.class, games);

        Map<Class<? extends StepProcessor>, Object> resultMap = new HashMap<>();

        Method m = CompleteEventUpdateAchievementsProcessor.class.getDeclaredMethod(
                "processList", Map.class, Map.class
        );
        m.setAccessible(true);
        try {
            return (List<GameSaveAchievementEntity>) m.invoke(processor, dataMap, resultMap);
        } catch (InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            if (cause instanceof Exception) throw (Exception) cause;
            throw ite;
        }
    }

    @Test
    void processList_gamesPresent_resultMappedEntitiesReturned() throws Exception {
        // Arrange
        UUID playerId = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());
        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(UUID.randomUUID(), makeAchievement(), 0.0, 0, 0.0, now, now)
        ));
        List<GameSaveAchievementCounter> counters = List.of(
                new GameSaveAchievementCounter(1, UUID.randomUUID(), 0.0, now, now)
        );
        GameSavePlayer player = PlayerTestFactory.createGameSavePlayerWithRanking(playerId, 15L, 8);
        List<Game> games = List.of(
                GameTestFactory.createWinCheckmateGameAsWhite(playerId),
                GameTestFactory.createGameAsBlackAndWin(playerId)
        );

        // Act
        List<GameSaveAchievementEntity> entities = invokeProcessList(achievements, counters, player, games);

        // Assert
        assertNotNull(entities);
        assertFalse(entities.isEmpty());
        assertTrue(entities.stream().anyMatch(e -> e.getAchievement().getId() == GameSaveAchievementUtil.VICTOR_ACHIEVEMENT_ID));
    }

    @Test
    void processList_emptyGames_throwsIllegalArgumentException() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());
        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(UUID.randomUUID(), makeAchievement(), 0.0, 0, 0.0, now, now)
        ));
        List<GameSaveAchievementCounter> counters = List.of(
                new GameSaveAchievementCounter(1, UUID.randomUUID(), 0.0, now, now)
        );
        GameSavePlayer player = PlayerTestFactory.createGameSavePlayerWithRanking(playerId, 10L, 5);
        List<Game> games = Collections.emptyList();

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> invokeProcessList(achievements, counters, player, games));
    }

    @Test
    void processList_nullPlayer_throwsNullPointerException() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());
        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(UUID.randomUUID(), makeAchievement(), 0.0, 0, 0.0, now, now)
        ));
        List<GameSaveAchievementCounter> counters = Collections.emptyList();
        List<Game> games = List.of(GameTestFactory.createWinCheckmateGameAsWhite(playerId));

        // Act + Assert
        assertThrows(Exception.class, () -> invokeProcessList(achievements, counters, null, games));
    }
}
