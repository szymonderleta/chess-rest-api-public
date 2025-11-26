package pl.derleta.chess.mapper.reference;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.DifficultyEntity;
import pl.derleta.chess.domain.model.reference.Difficulty;
import pl.derleta.chess.factory.SettingsTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class DifficultyMapperTest {

    private final DifficultyMapper mapper = new DifficultyMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        DifficultyEntity entity = SettingsTestFactory.createDifficultyEntity();

        // Act
        Difficulty result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.name()).isEqualTo(entity.getName());
                    assertThat(item.description()).isEqualTo(entity.getDescription());
                    assertThat(item.bestMoveRequests()).isEqualTo(entity.getBestMoveRequests());
                    assertThat(item.statsMultiplier()).isEqualTo(entity.getStatsMultiplier());
                });
    }

    @Test
    void toEntity_validEntity_returnsModelObject() {
        // Arrange
        Difficulty model = SettingsTestFactory.createDifficulty();

        // Act
        DifficultyEntity result = mapper.toEntity(model);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.getId()).isEqualTo(model.id());
                    assertThat(item.getName()).isEqualTo(model.name());
                    assertThat(item.getDescription()).isEqualTo(model.description());
                    assertThat(item.getBestMoveRequests()).isEqualTo(model.bestMoveRequests());
                    assertThat(item.getStatsMultiplier()).isEqualTo(model.statsMultiplier());
                });
    }

}
