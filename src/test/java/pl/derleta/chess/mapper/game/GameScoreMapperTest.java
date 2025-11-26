package pl.derleta.chess.mapper.game;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.game.GameScoreEntity;
import pl.derleta.chess.domain.model.game.GameScore;
import pl.derleta.chess.factory.GameTestFactory;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class GameScoreMapperTest {

    private final GameScoreMapper mapper = new GameScoreMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        GameScoreEntity entity = GameTestFactory.createGameScoreWinEntity();

        // Act
        GameScore result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.gameId()).isEqualTo(entity.getId().getGameId());
                    assertThat(item.playerId()).isEqualTo(entity.getId().getPlayerId());
                    assertThat(item.isWhite()).isEqualTo(entity.getIsWhite());
                    assertThat(item.type())
                            .isNotNull()
                            .satisfies(type -> {
                                assertThat(type.id()).isEqualTo(entity.getType().getId());
                                assertThat(type.code()).isEqualTo(entity.getType().getCode());
                                assertThat(type.name()).isEqualTo(entity.getType().getName());
                                assertThat(type.description()).isEqualTo(entity.getType().getDescription());
                                assertThat(type.pointsWhite()).isEqualTo(entity.getType().getPointsWhite());
                                assertThat(type.pointsBlack()).isEqualTo(entity.getType().getPointsBlack());
                                assertThat(type.sortOrder()).isEqualTo(entity.getType().getSortOrder());
                                assertThat(type.isActive()).isEqualTo(entity.getType().getIsActive());
                                assertThat(type.createdAt()).isEqualTo(entity.getType().getCreatedAt());
                            });
                    assertThat(item.result())
                            .isNotNull()
                            .satisfies(resultItem -> {
                                assertThat(resultItem.id()).isEqualTo(entity.getResult().getId());
                                assertThat(resultItem.code()).isEqualTo(entity.getResult().getCode());
                                assertThat(resultItem.name()).isEqualTo(entity.getResult().getName());
                                assertThat(resultItem.points()).isEqualTo(entity.getResult().getPoints());
                                assertThat(resultItem.sortOrder()).isEqualTo(entity.getResult().getSortOrder());
                                assertThat(resultItem.isActive()).isEqualTo(entity.getResult().getIsActive());
                                assertThat(resultItem.createdAt()).isEqualTo(entity.getResult().getCreatedAt());
                            });
                    assertThat(item.points()).isEqualTo(entity.getPoints());
                    assertThat(item.createdAt()).isEqualTo(entity.getCreatedAt());
                });
    }

    @Test
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        GameScore model = GameTestFactory.createGameScoreWin(gameId, playerId);

        // Act
        GameScoreEntity result = mapper.toEntity(model);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(entity -> {
                    assertThat(entity.getId().getGameId()).isEqualTo(model.gameId());
                    assertThat(entity.getId().getPlayerId()).isEqualTo(model.playerId());
                    assertThat(entity.getIsWhite()).isEqualTo(model.isWhite());
                    assertThat(entity.getType())
                            .isNotNull()
                            .satisfies(type -> {
                                assertThat(type.getId()).isEqualTo(model.type().id());
                                assertThat(type.getCode()).isEqualTo(model.type().code());
                                assertThat(type.getName()).isEqualTo(model.type().name());
                                assertThat(type.getDescription()).isEqualTo(model.type().description());
                                assertThat(type.getPointsWhite()).isEqualTo(model.type().pointsWhite());
                                assertThat(type.getPointsBlack()).isEqualTo(model.type().pointsBlack());
                                assertThat(type.getSortOrder()).isEqualTo(model.type().sortOrder());
                                assertThat(type.getIsActive()).isEqualTo(model.type().isActive());
                                assertThat(type.getCreatedAt()).isEqualTo(model.type().createdAt());
                            });
                    assertThat(entity.getResult())
                            .isNotNull()
                            .satisfies(resultItem -> {
                                assertThat(resultItem.getId()).isEqualTo(model.result().id());
                                assertThat(resultItem.getCode()).isEqualTo(model.result().code());
                                assertThat(resultItem.getName()).isEqualTo(model.result().name());
                                assertThat(resultItem.getPoints()).isEqualTo(model.result().points());
                                assertThat(resultItem.getSortOrder()).isEqualTo(model.result().sortOrder());
                                assertThat(resultItem.getIsActive()).isEqualTo(model.result().isActive());
                                assertThat(resultItem.getCreatedAt()).isEqualTo(model.result().createdAt());
                            });
                    assertThat(entity.getPoints()).isEqualTo(model.points());
                    assertThat(entity.getCreatedAt()).isEqualTo(model.createdAt());
                });
    }

}
