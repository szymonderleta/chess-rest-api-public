package pl.derleta.chess.mapper.reference.achievement;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.achievement.AchievementEntity;
import pl.derleta.chess.domain.model.reference.achievement.Achievement;
import pl.derleta.chess.factory.AchievementTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class AchievementMapperTest {

    private final AchievementMapper mapper = new AchievementMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        AchievementEntity entity = AchievementTestFactory.createAchievementEntity();

        // Act
        Achievement result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.name()).isEqualTo(entity.getName());
                    assertThat(item.description()).isEqualTo(entity.getDescription());
                    assertThat(item.iconUrl()).isEqualTo(entity.getIconUrl());
                    assertThat(item.isIncreasing()).isEqualTo(entity.getIsIncreasing());
                    assertThat(item.type().id()).isEqualTo(entity.getType().getId());
                    assertThat(item.type().name()).isEqualTo(entity.getType().getName());
                    assertThat(item.levels().size()).isEqualTo(entity.getLevels().size());
                    item.levels().forEach(level -> {
                        assertThat(level.achievementId()).isEqualTo(1);
                        assertThat(level.value()).isBetween(111, 555);
                    });
                });
    }

}
