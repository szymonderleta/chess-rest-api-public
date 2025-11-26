package pl.derleta.chess.mapper.reference;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.GenderEntity;
import pl.derleta.chess.domain.model.reference.Gender;
import pl.derleta.chess.factory.PlayerTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class GenderMapperTest {
    private final GenderMapper mapper = new GenderMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        GenderEntity entity = PlayerTestFactory.createGenderEntity();

        // Act
        Gender result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(status -> {
                    assertThat(status.id()).isEqualTo(entity.getId());
                    assertThat(status.name()).isEqualTo(entity.getName());
                });
    }

    @Test
    void toEntity_validEntity_returnsModelObject() {
        // Arrange
        Gender entity = PlayerTestFactory.createGender();

        // Act
        GenderEntity result = mapper.toEntity(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(status -> {
                    assertThat(status.getId()).isEqualTo(entity.id());
                    assertThat(status.getName()).isEqualTo(entity.name());
                });
    }

}
