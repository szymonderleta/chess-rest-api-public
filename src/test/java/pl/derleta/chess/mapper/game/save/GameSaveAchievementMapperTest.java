package pl.derleta.chess.mapper.game.save;


import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.domain.model.reference.achievement.Achievement;
import pl.derleta.chess.domain.response.game.save.GameSaveAchievementResponse;
import pl.derleta.chess.factory.AchievementTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class GameSaveAchievementMapperTest {

    private final GameSaveAchievementMapper mapper = new GameSaveAchievementMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        GameSaveAchievementEntity entity = AchievementTestFactory.createGameSaveAchievementEntity();

        // Act
        GameSaveAchievement result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.gameSaveId()).isEqualTo(entity.getId().getGameSaveId());
                    assertThat(item.achievement())
                            .isNotNull()
                            .satisfies(achievement -> {
                                assertThat(achievement).isInstanceOf(Achievement.class);
                                assertThat(achievement.id()).isEqualTo(entity.getAchievement().getId());
                                assertThat(achievement.name()).isEqualTo(entity.getAchievement().getName());
                                assertThat(achievement.description()).isEqualTo(entity.getAchievement().getDescription());
                                assertThat(achievement.iconUrl()).isEqualTo(entity.getAchievement().getIconUrl());
                                assertThat(achievement.isIncreasing()).isEqualTo(entity.getAchievement().getIsIncreasing());
                                assertThat(achievement.type().id()).isEqualTo(entity.getAchievement().getType().getId());
                                assertThat(achievement.type().name()).isEqualTo(entity.getAchievement().getType().getName());
                            });
                    assertThat(item.level()).isEqualTo(entity.getLevel());
                    assertThat(item.score()).isEqualTo(entity.getScore());
                    assertThat(item.toNextLevel()).isEqualTo(entity.getToNextLevel());
                    assertThat(item.createdAt()).isEqualTo(entity.getCreatedAt());
                    assertThat(item.updatedAt()).isEqualTo(entity.getUpdatedAt());
                });
    }

    @Test
    void toResponse_validEntity_returnsModelObject() {
        // Arrange
        GameSaveAchievement model = AchievementTestFactory.createGameSaveAchievement();

        // Act
        GameSaveAchievementResponse result = mapper.toResponse(model);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.getGameSaveId()).isEqualTo(model.gameSaveId());
                    assertThat(item.getAchievement())
                            .isNotNull()
                            .satisfies(achievement -> {
                                assertThat(achievement).isInstanceOf(Achievement.class);
                                assertThat(achievement.id()).isEqualTo(model.achievement().id());
                                assertThat(achievement.name()).isEqualTo(model.achievement().name());
                                assertThat(achievement.description()).isEqualTo(model.achievement().description());
                                assertThat(achievement.iconUrl()).isEqualTo(model.achievement().iconUrl());
                                assertThat(achievement.isIncreasing()).isEqualTo(model.achievement().isIncreasing());
                                assertThat(achievement.type().id()).isEqualTo(model.achievement().type().id());
                                assertThat(achievement.type().name()).isEqualTo(model.achievement().type().name());
                            });
                    assertThat(item.getLevel()).isEqualTo(model.level());
                    assertThat(item.getScore()).isEqualTo(model.score());
                    assertThat(item.getToNextLevel()).isEqualTo(model.toNextLevel());
                    assertThat(item.getCreatedAt()).isEqualTo(model.createdAt());
                    assertThat(item.getUpdatedAt()).isEqualTo(model.updatedAt());
                });
    }

    @Test
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        GameSaveAchievement model = AchievementTestFactory.createGameSaveAchievement();

        // Act
        GameSaveAchievementEntity result = mapper.toEntity(model);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(entity -> {
                    assertThat(entity.getId().getGameSaveId()).isEqualTo(model.gameSaveId());
                    assertThat(entity.getId().getAchievementId()).isEqualTo(model.achievement().id());
                    assertThat(entity.getAchievement())
                            .isNotNull()
                            .satisfies(achievement -> {
                                assertThat(achievement.getId()).isEqualTo(model.achievement().id());
                                assertThat(achievement.getName()).isEqualTo(model.achievement().name());
                                assertThat(achievement.getDescription()).isEqualTo(model.achievement().description());
                                assertThat(achievement.getIconUrl()).isEqualTo(model.achievement().iconUrl());
                                assertThat(achievement.getIsIncreasing()).isEqualTo(model.achievement().isIncreasing());
                                assertThat(achievement.getType().getId()).isEqualTo(model.achievement().type().id());
                                assertThat(achievement.getType().getName()).isEqualTo(model.achievement().type().name());
                            });
                    assertThat(entity.getLevel()).isEqualTo(model.level());
                    assertThat(entity.getScore()).isEqualTo(model.score());
                    assertThat(entity.getToNextLevel()).isEqualTo(model.toNextLevel());
                    assertThat(entity.getCreatedAt()).isEqualTo(model.createdAt());
                    assertThat(entity.getUpdatedAt()).isEqualTo(model.updatedAt());
                });
    }

}
