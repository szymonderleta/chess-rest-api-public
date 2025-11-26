package pl.derleta.chess.mapper.dbenum;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.dbenum.PieceTypeEntity;
import pl.derleta.chess.domain.model.dbenum.PieceType;
import pl.derleta.chess.factory.PieceTypeTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class PieceTypeMapperTest {

    private final PieceTypeMapper mapper = new PieceTypeMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        PieceTypeEntity entity = PieceTypeTestFactory.createPieceTypeEntity();

        // Act
        PieceType result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.code()).isEqualTo(entity.getCode());
                    assertThat(item.name()).isEqualTo(entity.getName());
                    assertThat(item.value()).isEqualTo(entity.getValue());
                    assertThat(item.sortOrder()).isEqualTo(entity.getSortOrder());
                });
    }

}
