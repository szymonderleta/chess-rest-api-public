package pl.derleta.chess.mapper.game;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.game.GameEntity;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.response.game.GameResponse;
import pl.derleta.chess.factory.GameTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ActiveProfiles("test")
@SpringBootTest
class GameMapperTest {

    @Autowired
    private GameMapper mapper;

    @Test
    @Transactional
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        GameEntity entity = GameTestFactory.createGameEntity();

        // Act
        Game result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(gameSave -> {
                    assertThat(gameSave.id()).isEqualTo(entity.getId());
                    assertThat(gameSave.name()).isEqualTo(entity.getName());
                    assertThat(gameSave.gameSaveId()).isEqualTo(entity.getGameSaveId());
                    assertThat(gameSave.seasonId()).isEqualTo(entity.getSeasonId());
                    assertThat(gameSave.whitePlayer())
                            .isNotNull()
                            .satisfies(whitePlayer -> {
                                assertThat(whitePlayer.id()).isEqualTo(entity.getWhitePlayer().getId());
                                assertThat(whitePlayer.firstName()).isEqualTo(entity.getWhitePlayer().getFirstName());
                                assertThat(whitePlayer.lastName()).isEqualTo(entity.getWhitePlayer().getLastName());
                                assertThat(whitePlayer.birthDate()).isEqualTo(entity.getWhitePlayer().getBirthDate());
                            });
                    assertThat(gameSave.blackPlayer())
                            .isNotNull()
                            .satisfies(blackPlayer -> {
                                assertThat(blackPlayer.id()).isEqualTo(entity.getBlackPlayer().getId());
                                assertThat(blackPlayer.firstName()).isEqualTo(entity.getBlackPlayer().getFirstName());
                                assertThat(blackPlayer.lastName()).isEqualTo(entity.getBlackPlayer().getLastName());
                                assertThat(blackPlayer.birthDate()).isEqualTo(entity.getBlackPlayer().getBirthDate());
                            });
                    assertThat(gameSave.status())
                            .isNotNull()
                            .satisfies(status -> {
                                assertThat(status.id()).isEqualTo(entity.getStatus().getId());
                                assertThat(status.name()).isEqualTo(entity.getStatus().getName());
                            });
                    assertThat(gameSave.rules())
                            .isNotNull()
                            .satisfies(rules -> {
                                assertThat(rules.id()).isEqualTo(entity.getRules().getId());
                                assertThat(rules.name()).isEqualTo(entity.getRules().getName());
                            });
                    assertThat(gameSave.gameType())
                            .isNotNull()
                            .satisfies(gameType -> {
                                assertThat(gameType.id()).isEqualTo(entity.getGameType().getId());
                                assertThat(gameType.name()).isEqualTo(entity.getGameType().getName());
                            });
                    assertThat(gameSave.tournament())
                            .isNotNull()
                            .satisfies(tournament -> {
                                assertThat(tournament.id()).isEqualTo(entity.getTournament().getId());
                                assertThat(tournament.name()).isEqualTo(entity.getTournament().getName());
                            });
                    assertThat(gameSave.phaseId()).isEqualTo(entity.getPhaseId());
                    assertThat(gameSave.groupId()).isEqualTo(entity.getGroupId());
                    assertThat(gameSave.date()).isEqualTo(entity.getDate());

                    assertThat(gameSave.whitePlayerScore())
                            .isNotNull()
                            .satisfies(whitePlayerScore -> {
                                assertThat(whitePlayerScore.gameId()).isEqualTo(entity.getWhitePlayerScore().getId().getGameId());
                                assertThat(whitePlayerScore.playerId()).isEqualTo(entity.getWhitePlayerScore().getId().getPlayerId());
                                assertThat(whitePlayerScore.isWhite()).isEqualTo(entity.getWhitePlayerScore().getIsWhite());
                                assertThat(whitePlayerScore.type())
                                        .isNotNull()
                                        .satisfies(type -> {
                                            assertThat(type.id()).isEqualTo(entity.getWhitePlayerScore().getType().getId());
                                            assertThat(type.name()).isEqualTo(entity.getWhitePlayerScore().getType().getName());
                                        });
                                assertThat(whitePlayerScore.result())
                                        .isNotNull()
                                        .satisfies(gameResult -> {
                                            assertThat(gameResult.id()).isEqualTo(entity.getWhitePlayerScore().getResult().getId());
                                            assertThat(gameResult.name()).isEqualTo(entity.getWhitePlayerScore().getResult().getName());
                                        });
                                assertThat(whitePlayerScore.points()).isEqualTo(entity.getWhitePlayerScore().getPoints());
                            });
                    assertThat(gameSave.blackPlayerScore())
                            .isNotNull()
                            .satisfies(blackPlayerScore -> {
                                assertThat(blackPlayerScore.gameId()).isEqualTo(entity.getBlackPlayerScore().getId().getGameId());
                                assertThat(blackPlayerScore.playerId()).isEqualTo(entity.getBlackPlayerScore().getId().getPlayerId());
                                assertThat(blackPlayerScore.isWhite()).isEqualTo(entity.getBlackPlayerScore().getIsWhite());
                                assertThat(blackPlayerScore.type())
                                        .isNotNull()
                                        .satisfies(type -> {
                                            assertThat(type.id()).isEqualTo(entity.getBlackPlayerScore().getType().getId());
                                            assertThat(type.name()).isEqualTo(entity.getBlackPlayerScore().getType().getName());
                                        });
                                assertThat(blackPlayerScore.result())
                                        .isNotNull()
                                        .satisfies(gameResult -> {
                                            assertThat(gameResult.id()).isEqualTo(entity.getBlackPlayerScore().getResult().getId());
                                            assertThat(gameResult.name()).isEqualTo(entity.getBlackPlayerScore().getResult().getName());
                                        });
                                assertThat(blackPlayerScore.points()).isEqualTo(entity.getBlackPlayerScore().getPoints());
                            });

                    assertThat(gameSave.updatedAt()).isEqualTo(entity.getUpdatedAt());
                    assertThat(gameSave.createdAt()).isEqualTo(entity.getCreatedAt());
                });
    }

    @Test
    @Transactional
    void toResponse_validEntity_returnsResponseObject() {
        // Arrange
        Game model = GameTestFactory.createGame();

        // Act
        GameResponse result = mapper.toResponse(model);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(response -> {
                    assertThat(response.getId()).isEqualTo(model.id());
                    assertThat(response.getName()).isEqualTo(model.name());
                    assertThat(response.getGameSaveId()).isEqualTo(model.gameSaveId());
                    assertThat(response.getSeasonId()).isEqualTo(model.seasonId());
                    assertThat(response.getWhitePlayer())
                            .isNotNull()
                            .satisfies(whitePlayer -> {
                                assertThat(whitePlayer.getId()).isEqualTo(model.whitePlayer().id());
                                assertThat(whitePlayer.getFirstName()).isEqualTo(model.whitePlayer().firstName());
                                assertThat(whitePlayer.getLastName()).isEqualTo(model.whitePlayer().lastName());
                                assertThat(whitePlayer.getBirthDate()).isEqualTo(model.whitePlayer().birthDate());
                            });
                    assertThat(response.getBlackPlayer())
                            .isNotNull()
                            .satisfies(blackPlayer -> {
                                assertThat(blackPlayer.getId()).isEqualTo(model.blackPlayer().id());
                                assertThat(blackPlayer.getFirstName()).isEqualTo(model.blackPlayer().firstName());
                                assertThat(blackPlayer.getLastName()).isEqualTo(model.blackPlayer().lastName());
                                assertThat(blackPlayer.getBirthDate()).isEqualTo(model.blackPlayer().birthDate());
                            });
                    assertThat(response.getStatus())
                            .isNotNull()
                            .satisfies(status -> {
                                assertThat(status.getId()).isEqualTo(model.status().id());
                                assertThat(status.getName()).isEqualTo(model.status().name());
                            });
                    assertThat(response.getRules())
                            .isNotNull()
                            .satisfies(rules -> {
                                assertThat(rules.getId()).isEqualTo(model.rules().id());
                                assertThat(rules.getName()).isEqualTo(model.rules().name());
                            });
                    assertThat(response.getGameType())
                            .isNotNull()
                            .satisfies(gameType -> {
                                assertThat(gameType.getId()).isEqualTo(model.gameType().id());
                                assertThat(gameType.getName()).isEqualTo(model.gameType().name());
                            });
                    assertThat(response.getTournament())
                            .isNotNull()
                            .satisfies(tournament -> {
                                assertThat(tournament.getId()).isEqualTo(model.tournament().id());
                                assertThat(tournament.getName()).isEqualTo(model.tournament().name());
                            });
                    assertThat(response.getPhaseId()).isEqualTo(model.phaseId());
                    assertThat(response.getGroupId()).isEqualTo(model.groupId());
                    assertThat(response.getDate()).isEqualTo(model.date());

                    assertThat(response.getWhitePlayerScore())
                            .isNotNull()
                            .satisfies(whitePlayerScore -> {
                                assertThat(whitePlayerScore.gameId()).isEqualTo(model.whitePlayerScore().gameId());
                                assertThat(whitePlayerScore.playerId()).isEqualTo(model.whitePlayerScore().playerId());
                                assertThat(whitePlayerScore.isWhite()).isEqualTo(model.whitePlayerScore().isWhite());
                                assertThat(whitePlayerScore.type()).isEqualTo(model.whitePlayerScore().type());
                                assertThat(whitePlayerScore.result()).isEqualTo(model.whitePlayerScore().result());
                                assertThat(whitePlayerScore.points()).isEqualTo(model.whitePlayerScore().points());
                            });
                    assertThat(response.getBlackPlayerScore())
                            .isNotNull()
                            .satisfies(blackPlayerScore -> {
                                assertThat(blackPlayerScore.gameId()).isEqualTo(model.blackPlayerScore().gameId());
                                assertThat(blackPlayerScore.playerId()).isEqualTo(model.blackPlayerScore().playerId());
                                assertThat(blackPlayerScore.isWhite()).isEqualTo(model.blackPlayerScore().isWhite());
                                assertThat(blackPlayerScore.type()).isEqualTo(model.blackPlayerScore().type());
                                assertThat(blackPlayerScore.result()).isEqualTo(model.blackPlayerScore().result());
                                assertThat(blackPlayerScore.points()).isEqualTo(model.blackPlayerScore().points());
                            });

                    assertThat(response.getCreatedAt()).isEqualTo(model.createdAt());
                    assertThat(response.getUpdatedAt()).isEqualTo(model.updatedAt());
                });
    }

    @Test
    @Transactional
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        Game model = GameTestFactory.createGame();

        // Act
        GameEntity entity = mapper.toEntity(model);

        // Assert
        assertThat(entity)
                .isNotNull()
                .satisfies(gameEntity -> {
                    assertThat(gameEntity.getId()).isEqualTo(model.id());
                    assertThat(gameEntity.getName()).isEqualTo(model.name());
                    assertThat(gameEntity.getGameSaveId()).isEqualTo(model.gameSaveId());
                    assertThat(gameEntity.getSeasonId()).isEqualTo(model.seasonId());
                    assertThat(gameEntity.getWhitePlayer())
                            .isNotNull()
                            .satisfies(whitePlayer -> {
                                assertThat(whitePlayer.getId()).isEqualTo(model.whitePlayer().id());
                                assertThat(whitePlayer.getFirstName()).isEqualTo(model.whitePlayer().firstName());
                                assertThat(whitePlayer.getLastName()).isEqualTo(model.whitePlayer().lastName());
                                assertThat(whitePlayer.getBirthDate()).isEqualTo(model.whitePlayer().birthDate());
                            });
                    assertThat(gameEntity.getBlackPlayer())
                            .isNotNull()
                            .satisfies(blackPlayer -> {
                                assertThat(blackPlayer.getId()).isEqualTo(model.blackPlayer().id());
                                assertThat(blackPlayer.getFirstName()).isEqualTo(model.blackPlayer().firstName());
                                assertThat(blackPlayer.getLastName()).isEqualTo(model.blackPlayer().lastName());
                                assertThat(blackPlayer.getBirthDate()).isEqualTo(model.blackPlayer().birthDate());
                            });
                    assertThat(gameEntity.getStatus())
                            .isNotNull()
                            .satisfies(status -> {
                                assertThat(status.getId()).isEqualTo(model.status().id());
                                assertThat(status.getName()).isEqualTo(model.status().name());
                            });
                    assertThat(gameEntity.getRules())
                            .isNotNull()
                            .satisfies(rules -> {
                                assertThat(rules.getId()).isEqualTo(model.rules().id());
                                assertThat(rules.getName()).isEqualTo(model.rules().name());
                            });
                    assertThat(gameEntity.getGameType())
                            .isNotNull()
                            .satisfies(gameType -> {
                                assertThat(gameType.getId()).isEqualTo(model.gameType().id());
                                assertThat(gameType.getName()).isEqualTo(model.gameType().name());
                            });
                    assertThat(gameEntity.getTournament())
                            .isNotNull()
                            .satisfies(tournament -> {
                                assertThat(tournament.getId()).isEqualTo(model.tournament().id());
                                assertThat(tournament.getName()).isEqualTo(model.tournament().name());
                            });
                    assertThat(gameEntity.getPhaseId()).isEqualTo(model.phaseId());
                    assertThat(gameEntity.getGroupId()).isEqualTo(model.groupId());
                    assertThat(gameEntity.getDate()).isEqualTo(model.date());

                    assertThat(gameEntity.getWhitePlayerScore())
                            .isNotNull()
                            .satisfies(whitePlayerScore -> {
                                assertThat(whitePlayerScore.getId().getGameId()).isEqualTo(model.whitePlayerScore().gameId());
                                assertThat(whitePlayerScore.getId().getPlayerId()).isEqualTo(model.whitePlayerScore().playerId());
                                assertThat(whitePlayerScore.getIsWhite()).isEqualTo(model.whitePlayerScore().isWhite());
                                assertThat(whitePlayerScore.getType().getId()).isEqualTo(model.whitePlayerScore().type().id());
                                assertThat(whitePlayerScore.getType().getName()).isEqualTo(model.whitePlayerScore().type().name());
                                assertThat(whitePlayerScore.getResult().getId()).isEqualTo(model.whitePlayerScore().result().id());
                                assertThat(whitePlayerScore.getResult().getName()).isEqualTo(model.whitePlayerScore().result().name());
                                assertThat(whitePlayerScore.getPoints()).isEqualTo(model.whitePlayerScore().points());
                            });
                    assertThat(gameEntity.getBlackPlayerScore())
                            .isNotNull()
                            .satisfies(blackPlayerScore -> {
                                assertThat(blackPlayerScore.getId().getGameId()).isEqualTo(model.blackPlayerScore().gameId());
                                assertThat(blackPlayerScore.getId().getPlayerId()).isEqualTo(model.blackPlayerScore().playerId());
                                assertThat(blackPlayerScore.getIsWhite()).isEqualTo(model.blackPlayerScore().isWhite());
                                assertThat(blackPlayerScore.getType().getId()).isEqualTo(model.blackPlayerScore().type().id());
                                assertThat(blackPlayerScore.getType().getName()).isEqualTo(model.blackPlayerScore().type().name());
                                assertThat(blackPlayerScore.getResult().getId()).isEqualTo(model.blackPlayerScore().result().id());
                                assertThat(blackPlayerScore.getResult().getName()).isEqualTo(model.blackPlayerScore().result().name());
                                assertThat(blackPlayerScore.getPoints()).isEqualTo(model.blackPlayerScore().points());
                            });

                    assertThat(gameEntity.getCreatedAt()).isEqualTo(model.createdAt());
                    assertThat(gameEntity.getUpdatedAt()).isEqualTo(model.updatedAt());
                });
    }

}
