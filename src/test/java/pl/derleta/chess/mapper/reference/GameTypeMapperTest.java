package pl.derleta.chess.mapper.reference;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.GameTypeEntity;
import pl.derleta.chess.domain.model.reference.GameType;
import pl.derleta.chess.factory.GameTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class GameTypeMapperTest {

    private final GameTypeMapper mapper = new GameTypeMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        GameTypeEntity entity = GameTestFactory.createGameTypeEntity();

        // Act
        GameType result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.name()).isEqualTo(entity.getName());
                    assertThat(item.boardTheme())
                            .isNotNull()
                            .satisfies(theme -> {
                                assertThat(theme.id()).isEqualTo(entity.getBoardTheme().getId());
                                assertThat(theme.name()).isEqualTo(entity.getBoardTheme().getName());
                                assertThat(theme.whiteField()).isEqualTo(entity.getBoardTheme().getWhiteField());
                                assertThat(theme.whiteFieldSelected()).isEqualTo(entity.getBoardTheme().getWhiteFieldSelected());
                                assertThat(theme.whiteFieldPossible()).isEqualTo(entity.getBoardTheme().getWhiteFieldPossible());
                                assertThat(theme.whiteFieldLastMove()).isEqualTo(entity.getBoardTheme().getWhiteFieldLastMove());
                                assertThat(theme.whiteFieldBestMove()).isEqualTo(entity.getBoardTheme().getWhiteFieldBestMove());
                                assertThat(theme.blackField()).isEqualTo(entity.getBoardTheme().getBlackField());
                                assertThat(theme.blackFieldSelected()).isEqualTo(entity.getBoardTheme().getBlackFieldSelected());
                                assertThat(theme.blackFieldPossible()).isEqualTo(entity.getBoardTheme().getBlackFieldPossible());
                                assertThat(theme.blackFieldLastMove()).isEqualTo(entity.getBoardTheme().getBlackFieldLastMove());
                                assertThat(theme.blackFieldBestMove()).isEqualTo(entity.getBoardTheme().getBlackFieldBestMove());
                                assertThat(theme.borderColor()).isEqualTo(entity.getBoardTheme().getBorderColor());
                                assertThat(theme.iconsCatalog()).isEqualTo(entity.getBoardTheme().getIconsCatalog());
                            });
                });
    }

    @Test
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        GameType model = GameTestFactory.createGameType();

        // Act
        GameTypeEntity result = mapper.toEntity(model);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(entity -> {
                    assertThat(entity.getId()).isEqualTo(model.id());
                    assertThat(entity.getName()).isEqualTo(model.name());
                    assertThat(entity.getBoardTheme())
                            .isNotNull()
                            .satisfies(theme -> {
                                assertThat(theme.getId()).isEqualTo(model.boardTheme().id());
                                assertThat(theme.getName()).isEqualTo(model.boardTheme().name());
                                assertThat(theme.getWhiteField()).isEqualTo(model.boardTheme().whiteField());
                                assertThat(theme.getWhiteFieldSelected()).isEqualTo(model.boardTheme().whiteFieldSelected());
                                assertThat(theme.getWhiteFieldPossible()).isEqualTo(model.boardTheme().whiteFieldPossible());
                                assertThat(theme.getWhiteFieldLastMove()).isEqualTo(model.boardTheme().whiteFieldLastMove());
                                assertThat(theme.getWhiteFieldBestMove()).isEqualTo(model.boardTheme().whiteFieldBestMove());
                                assertThat(theme.getBlackField()).isEqualTo(model.boardTheme().blackField());
                                assertThat(theme.getBlackFieldSelected()).isEqualTo(model.boardTheme().blackFieldSelected());
                                assertThat(theme.getBlackFieldPossible()).isEqualTo(model.boardTheme().blackFieldPossible());
                                assertThat(theme.getBlackFieldLastMove()).isEqualTo(model.boardTheme().blackFieldLastMove());
                                assertThat(theme.getBlackFieldBestMove()).isEqualTo(model.boardTheme().blackFieldBestMove());
                                assertThat(theme.getBorderColor()).isEqualTo(model.boardTheme().borderColor());
                                assertThat(theme.getIconsCatalog()).isEqualTo(model.boardTheme().iconsCatalog());
                            });
                });
    }

}
