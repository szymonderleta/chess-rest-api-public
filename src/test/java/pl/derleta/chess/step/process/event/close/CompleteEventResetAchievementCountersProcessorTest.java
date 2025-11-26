package pl.derleta.chess.step.process.event.close;

import jakarta.annotation.Nonnull;
import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementCounterEntity;
import pl.derleta.chess.domain.entity.game.save.id.GameSaveAchievementCounterId;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievementCounter;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementCounterMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveAchievementCounterProcessProvider;
import pl.derleta.chess.step.service.updater.game.GameSaveAchievementProcessUpdater;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.Timestamp;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;


class CompleteEventResetAchievementCountersProcessorTest {

    // Simple stub mapper to avoid MapStruct wiring
    static class StubCounterMapper implements GameSaveAchievementCounterMapper {
        @Nonnull
        @Override
        public GameSaveAchievementCounter toModel(@Nonnull GameSaveAchievementCounterEntity entity) {
            // Not used in these tests
            return new GameSaveAchievementCounter(
                    entity.getId().getAchievementId(),
                    entity.getId().getGameSaveId(),
                    entity.getValue(),
                    entity.getCreatedAt(),
                    entity.getUpdatedAt()
            );
        }

        @Nonnull
        @Override
        public GameSaveAchievementCounterEntity toEntity(@Nonnull GameSaveAchievementCounter model) {
            GameSaveAchievementCounterEntity entity = new GameSaveAchievementCounterEntity();
            GameSaveAchievementCounterId id = new GameSaveAchievementCounterId();
            id.setAchievementId(model.achievementId());
            id.setGameSaveId(model.gameSaveId());
            entity.setId(id);
            entity.setValue(model.value());
            entity.setCreatedAt(model.createdAt());
            entity.setUpdatedAt(model.updatedAt());
            return entity;
        }
    }

    // No-op updater to bypass DB layer
    @SuppressWarnings("ConstantConditions")
    static class NoopUpdater extends GameSaveAchievementProcessUpdater {
        public NoopUpdater() { super(null); }
        @Override
        public Object save(Object data) { return data; }
    }

    @SuppressWarnings("unchecked")
    private List<GameSaveAchievementCounterEntity> invokeProcessList(List<GameSaveAchievementCounter> counters) throws Exception {
        var processor = new CompleteEventResetAchievementCountersProcessor(new NoopUpdater(), new StubCounterMapper());

        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        dataMap.put(GameSaveAchievementCounterProcessProvider.class, counters);
        Map<Class<? extends StepProcessor>, Object> resultMap = new HashMap<>();

        Method m = CompleteEventResetAchievementCountersProcessor.class.getDeclaredMethod(
                "processList", Map.class, Map.class
        );
        m.setAccessible(true);
        try {
            return (List<GameSaveAchievementCounterEntity>) m.invoke(processor, dataMap, resultMap);
        } catch (InvocationTargetException ite) {
            Throwable cause = ite.getCause();
            if (cause instanceof Exception) throw (Exception) cause;
            throw ite;
        }
    }

    @Test
    void processList_countersPresent_resetsAndMapsEntitiesReturned() throws Exception {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());
        // Include: one valid reset (id=2, value>0), one invalid id (1), one valid id but zero value
        List<GameSaveAchievementCounter> counters = List.of(
                new GameSaveAchievementCounter(2, gameSaveId, 3.0, now, now),  // should reset
                new GameSaveAchievementCounter(1, gameSaveId, 5.0, now, now),  // not in the RESET list
                new GameSaveAchievementCounter(3, gameSaveId, 0.0, now, now)   // zero value, ignored
        );

        // Act
        List<GameSaveAchievementCounterEntity> entities = invokeProcessList(counters);

        // Assert
        assertNotNull(entities);
        assertEquals(1, entities.size());
        GameSaveAchievementCounterEntity e = entities.getFirst();
        assertEquals(2, e.getId().getAchievementId());
        assertEquals(gameSaveId, e.getId().getGameSaveId());
        assertEquals(0.0, e.getValue()); // reset to zero
    }

    @Test
    void processList_emptyCounters_throwsIllegalArgumentException() {
        // Arrange
        List<GameSaveAchievementCounter> counters = Collections.emptyList();

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> invokeProcessList(counters));
    }
}
