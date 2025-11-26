package pl.derleta.chess.mapper.dbenum.game;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.dbenum.game.GameResultEntity;
import pl.derleta.chess.domain.model.dbenum.game.GameResult;
import pl.derleta.chess.factory.GameTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class GameResultMapperTest {

    private final GameResultMapper mapper = new GameResultMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        GameResultEntity entity = GameTestFactory.createGameResultWinEntity();

        // Act
        GameResult result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.code()).isEqualTo(entity.getCode());
                    assertThat(item.name()).isEqualTo(entity.getName());
                    assertThat(item.points()).isEqualTo(entity.getPoints());
                    assertThat(item.sortOrder()).isEqualTo(entity.getSortOrder());
                    assertThat(item.isActive()).isEqualTo(entity.getIsActive());
                    assertThat(item.createdAt()).isEqualTo(entity.getCreatedAt());
                });
    }

}
