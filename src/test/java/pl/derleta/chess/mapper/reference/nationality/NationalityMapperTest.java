package pl.derleta.chess.mapper.reference.nationality;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.nationality.NationalityEntity;
import pl.derleta.chess.domain.model.reference.nationality.Nationality;
import pl.derleta.chess.factory.NationalityTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class NationalityMapperTest {

    private final NationalityMapper mapper = new NationalityMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        NationalityEntity entity = NationalityTestFactory.createNationalityEntity();

        // Act
        Nationality result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(status -> {
                    assertThat(status.id()).isEqualTo(entity.getId());
                    assertThat(status.name()).isEqualTo(entity.getName());
                    assertThat(status.region()).isNotNull()
                            .satisfies(region -> {
                                assertThat(region.id()).isEqualTo(entity.getRegion().getId());
                                assertThat(region.name()).isEqualTo(entity.getRegion().getName());
                            });
                });
    }

    @Test
    void toEntity_validEntity_returnsModelObject() {
        // Arrange
        Nationality entity = NationalityTestFactory.createNationality();

        // Act
        NationalityEntity result = mapper.toEntity(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(status -> {
                    assertThat(status.getId()).isEqualTo(entity.id());
                    assertThat(status.getName()).isEqualTo(entity.name());
                    assertThat(status.getRegion()).isNotNull()
                            .satisfies(region -> {
                                assertThat(region.getId()).isEqualTo(entity.region().id());
                                assertThat(region.getName()).isEqualTo(entity.region().name());
                            });
                });
    }

}
