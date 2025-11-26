package pl.derleta.chess.mapper.reference.nationality;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.nationality.RegionEntity;
import pl.derleta.chess.domain.model.reference.nationality.Region;
import pl.derleta.chess.factory.NationalityTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class RegionMapperTest {

    private final RegionMapper mapper = new RegionMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        RegionEntity entity = NationalityTestFactory.createRegionEntity();

        // Act
        Region result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(status -> {
                    assertThat(status.id()).isEqualTo(entity.getId());
                    assertThat(status.name()).isEqualTo(entity.getName());
                });
    }

}
