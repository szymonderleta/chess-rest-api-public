package pl.derleta.chess.mapper.reference.achievement;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.achievement.AchievementLevelEntity;
import pl.derleta.chess.domain.model.reference.achievement.AchievementLevel;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class AchievementLevelMapperTest {

    private final AchievementLevelMapper mapper = new AchievementLevelMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        AchievementLevelEntity entity = new AchievementLevelEntity();
        entity.setId(1);
        entity.setAchievementId(1);
        entity.setLevel(5);
        entity.setValue(123);

        // Act
        AchievementLevel result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.achievementId()).isEqualTo(entity.getAchievementId());
                    assertThat(item.value()).isEqualTo(entity.getValue());
                    assertThat(item.level()).isEqualTo(entity.getLevel());
                });
    }

}
