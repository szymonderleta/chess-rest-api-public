package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.reference.achievement.AchievementEntity;
import pl.derleta.chess.domain.entity.reference.achievement.AchievementLevelEntity;
import pl.derleta.chess.domain.entity.reference.achievement.AchievementTypeEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementEntity;
import pl.derleta.chess.domain.entity.game.save.id.GameSaveAchievementId;
import pl.derleta.chess.domain.entity.view.VAchievementProgressEntity;
import pl.derleta.chess.domain.model.reference.achievement.Achievement;
import pl.derleta.chess.domain.model.reference.achievement.AchievementLevel;
import pl.derleta.chess.domain.model.reference.achievement.AchievementType;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.domain.model.view.VAchievementProgress;
import pl.derleta.chess.domain.response.game.save.GameSaveAchievementResponse;
import pl.derleta.chess.domain.response.view.VAchievementProgressResponse;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class AchievementTestFactory {

    private static final UUID GAME_SAVE_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

    public static AchievementEntity createAchievementEntity() {
        Set<AchievementLevelEntity> entityLevels = createAchievementLevelEntities();

        AchievementTypeEntity typeEntity = new AchievementTypeEntity();
        typeEntity.setId(1);
        typeEntity.setName("Not started");
        typeEntity.setDescription("Used to mark not started items");

        AchievementEntity entity = new AchievementEntity();
        entity.setId(1);
        entity.setName("Test Achievement");
        entity.setDescription("This is a test achievement.");
        entity.setType(typeEntity);
        entity.setIconUrl("http://example.com/icon.png");
        entity.setIsIncreasing(true);
        entity.setLevels(entityLevels);

        return entity;
    }

    public static Set<AchievementLevelEntity> createAchievementLevelEntities() {
        Set<AchievementLevelEntity> entityLevels = new HashSet<>();

        for (int i = 1; i <= 5; i++) {
            AchievementLevelEntity entityLevel = new AchievementLevelEntity();
            entityLevel.setId(100 + i);
            entityLevel.setAchievementId(1);
            entityLevel.setLevel(i);
            entityLevel.setValue(111 * i);
            entityLevels.add(entityLevel);
        }

        return entityLevels;
    }


    public static Achievement createAchievement() {
        Set<AchievementLevel> entityLevels = createAchievementLevels();

        AchievementType type = new AchievementType(
                1,
                "Not started",
                "Used to mark not started items"
        );

        return new Achievement(
                1,
                "Test Achievement",
                "This is a test achievement.",
                type,
                "http://example.com/icon.png",
                true,
                entityLevels
        );
    }

    public static Set<AchievementLevel> createAchievementLevels() {
        Set<AchievementLevel> levelSet = new HashSet<>();

        for (int i = 1; i <= 5; i++) {
            AchievementLevel achievementLevel = new AchievementLevel(
                    100 + i,
                    1,
                    i,
                    111 * i
            );
            levelSet.add(achievementLevel);
        }
        return levelSet;
    }

    public static GameSaveAchievementEntity createGameSaveAchievementEntity() {
        Timestamp timestamp = Timestamp.valueOf("2021-01-01 00:00:00");

        GameSaveAchievementId id = new GameSaveAchievementId();
        id.setAchievementId(12);
        id.setGameSaveId(UUID.randomUUID());

        AchievementEntity achievementEntity = createAchievementEntity();

        GameSaveAchievementEntity entity = new GameSaveAchievementEntity();
        entity.setId(id);
        entity.setAchievement(achievementEntity);
        entity.setScore(100.0);
        entity.setLevel(1);
        entity.setToNextLevel(50.0);
        entity.setCreatedAt(timestamp);
        entity.setUpdatedAt(timestamp);

        return entity;
    }

    public static GameSaveAchievement createGameSaveAchievement() {
        Timestamp timestamp = Timestamp.valueOf("2021-01-01 00:00:00");
        UUID gameSaveId = UUID.randomUUID();

        Achievement achievement = createAchievement();

        return new GameSaveAchievement(
                gameSaveId,
                achievement,
                100.0,
                1,
                50.0,
                timestamp,
                timestamp
        );
    }


    public static GameSaveAchievementResponse createGameSaveAchievementResponse() {
        Timestamp timestamp = Timestamp.valueOf("2021-01-01 00:00:00");
        UUID gameSaveId = UUID.randomUUID();

        Achievement achievement = createAchievement();

        return new GameSaveAchievementResponse(
                gameSaveId,
                achievement,
                100.0,
                1,
                50.0,
                timestamp,
                timestamp
        );
    }

    public static VAchievementProgressEntity createVAchievementProgressEntity() {
        VAchievementProgressEntity entity = new VAchievementProgressEntity();
        entity.setGameSaveId(GAME_SAVE_ID);
        entity.setTotalPoints(223);
        entity.setTotalAchievements(100);
        entity.setCalculatedProgress(new BigDecimal("44.60"));
        return entity;
    }

    public static VAchievementProgress createVAchievementProgress() {
        return new VAchievementProgress(
                GAME_SAVE_ID,
                223,
                100,
                new BigDecimal("44.60")
        );
    }

    public static VAchievementProgressResponse createVAchievementProgressResponse() {
        return new VAchievementProgressResponse(
                GAME_SAVE_ID,
                223,
                100,
                new BigDecimal("44.60")
        );
    }

}
