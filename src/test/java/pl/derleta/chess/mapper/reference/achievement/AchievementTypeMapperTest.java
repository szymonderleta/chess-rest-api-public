package pl.derleta.chess.mapper.reference.achievement;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.achievement.AchievementTypeEntity;
import pl.derleta.chess.domain.model.reference.achievement.AchievementType;
import pl.derleta.chess.domain.response.reference.AchievementTypeResponse;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class AchievementTypeMapperTest {

    private final AchievementTypeMapper mapper = new AchievementTypeMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        AchievementTypeEntity entity = new AchievementTypeEntity();
        entity.setId(1);
        entity.setName("Not started");
        entity.setDescription("Used to mark not started items");

        // Act
        AchievementType result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.name()).isEqualTo(entity.getName());
                    assertThat(item.description())
                            .contains(entity.getDescription());
                });
    }

    @Test
    void toResponse_validEntity_returnsResponseObject() {
        // Arrange
        AchievementType model = new AchievementType(
                1,
                "Not started",
                "Used to mark not started items"
        );

        // Act
        AchievementTypeResponse result = mapper.toResponse(model);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(response -> {
                    assertThat(response.getId()).isEqualTo(model.id());
                    assertThat(response.getName()).isEqualTo(model.name());
                    assertThat(response.getDescription()).isEqualTo(model.description());
                });
    }

}
