package pl.derleta.chess.mapper.dbenum;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.dbenum.KeypassEntity;
import pl.derleta.chess.domain.model.dbenum.Keypass;
import pl.derleta.chess.factory.KeypassTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class KeypassMapperTest {

    private final KeypassMapper mapper = new KeypassMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        KeypassEntity entity = KeypassTestFactory.createKeypassEntity();

        // Act
        Keypass result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.code()).isEqualTo(entity.getCode());
                    assertThat(item.name()).isEqualTo(entity.getName());
                    assertThat(item.description()).isEqualTo(entity.getDescription());
                    assertThat(item.createdAt()).isEqualTo(entity.getCreatedAt());
                });
    }

}
