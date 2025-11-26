package pl.derleta.chess.mapper.reference;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.RankingEntity;
import pl.derleta.chess.domain.model.reference.Ranking;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class RankingMapperTest {

    private final RankingMapper mapper = new RankingMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        RankingEntity entity = new RankingEntity();
        entity.setId(2025);
        entity.setName("2025 Season Ranking");

        // Act
        Ranking result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(status -> {
                    assertThat(status.id()).isEqualTo(entity.getId());
                    assertThat(status.name()).isEqualTo(entity.getName());
                });
    }

}
