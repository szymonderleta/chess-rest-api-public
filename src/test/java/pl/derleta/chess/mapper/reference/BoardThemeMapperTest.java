package pl.derleta.chess.mapper.reference;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.BoardThemeEntity;
import pl.derleta.chess.domain.model.reference.BoardTheme;
import pl.derleta.chess.factory.BoardThemeTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class BoardThemeMapperTest {

    private final BoardThemeMapper mapper = new BoardThemeMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        BoardThemeEntity entity = BoardThemeTestFactory.createBoardThemeEntity();

        // Act
        BoardTheme result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.name()).isEqualTo(entity.getName());
                    assertThat(item.whiteField()).isEqualTo(entity.getWhiteField());
                    assertThat(item.whiteFieldSelected()).isEqualTo(entity.getWhiteFieldSelected());
                    assertThat(item.whiteFieldPossible()).isEqualTo(entity.getWhiteFieldPossible());
                    assertThat(item.whiteFieldLastMove()).isEqualTo(entity.getWhiteFieldLastMove());
                    assertThat(item.whiteFieldBestMove()).isEqualTo(entity.getWhiteFieldBestMove());
                    assertThat(item.blackField()).isEqualTo(entity.getBlackField());
                    assertThat(item.blackFieldSelected()).isEqualTo(entity.getBlackFieldSelected());
                    assertThat(item.blackFieldPossible()).isEqualTo(entity.getBlackFieldPossible());
                    assertThat(item.blackFieldLastMove()).isEqualTo(entity.getBlackFieldLastMove());
                    assertThat(item.blackFieldBestMove()).isEqualTo(entity.getBlackFieldBestMove());
                    assertThat(item.borderColor()).isEqualTo(entity.getBorderColor());
                    assertThat(item.iconsCatalog()).isEqualTo(entity.getIconsCatalog());
                });
    }

}
