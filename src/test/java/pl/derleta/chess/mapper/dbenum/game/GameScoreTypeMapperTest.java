package pl.derleta.chess.mapper.dbenum.game;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.dbenum.game.GameScoreTypeEntity;
import pl.derleta.chess.domain.model.dbenum.game.GameScoreType;
import pl.derleta.chess.factory.GameTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class GameScoreTypeMapperTest {

    private final GameScoreTypeMapper mapper = new GameScoreTypeMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        GameScoreTypeEntity entity = GameTestFactory.createGameScoreTypeWinEntity();

        // Act
        GameScoreType result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.code()).isEqualTo(entity.getCode());
                    assertThat(item.name()).isEqualTo(entity.getName());
                    assertThat(item.description()).isEqualTo(entity.getDescription());
                    assertThat(item.pointsWhite()).isEqualTo(entity.getPointsWhite());
                    assertThat(item.pointsBlack()).isEqualTo(entity.getPointsBlack());
                    assertThat(item.sortOrder()).isEqualTo(entity.getSortOrder());
                    assertThat(item.isActive()).isEqualTo(entity.getIsActive());
                    assertThat(item.createdAt()).isEqualTo(entity.getCreatedAt());
                });
    }


}