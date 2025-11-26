package pl.derleta.chess.mapper.reference;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.ChessTitleEntity;
import pl.derleta.chess.domain.model.reference.ChessTitle;
import pl.derleta.chess.factory.PlayerTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class ChessTitleMapperTest {

    private final ChessTitleMapper mapper = new ChessTitleMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        ChessTitleEntity entity = PlayerTestFactory.createChessTitleEntity();

        // Act
        ChessTitle result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(status -> {
                    assertThat(status.id()).isEqualTo(entity.getId());
                    assertThat(status.name()).isEqualTo(entity.getName());
                });
    }

}
