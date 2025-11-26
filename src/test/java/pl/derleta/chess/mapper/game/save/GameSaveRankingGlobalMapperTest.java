package pl.derleta.chess.mapper.game.save;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingGlobalEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.response.game.save.GameSaveRankingGlobalResponse;
import pl.derleta.chess.factory.RankingTestFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GameSaveRankingGlobalMapperTest {

    private final GameSaveRankingGlobalMapper mapper = new GameSaveRankingGlobalMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        GameSaveRankingGlobalEntity entity = RankingTestFactory.createGameSaveRankingGlobalEntity();

        // Act
        GameSaveRankingGlobal result = mapper.toModel(entity);

        // Assert
        assertNotNull(result);
        assertEquals(entity.getId(), result.id());
        assertEquals(entity.getGameSaveId(), result.gameSaveId());
        assertThat(result.gameSavePlayer())
                .isNotNull()
                .satisfies(player -> {
                    assertEquals(entity.getGameSavePlayer().getId(), player.id());
                    assertEquals(entity.getGameSavePlayer().getGameSaveId(), player.gameSaveId());
                    assertEquals(entity.getGameSavePlayer().getPlayerId(), player.playerId());
                    assertEquals(entity.getGameSavePlayer().getFirstName(), player.firstName());
                    assertEquals(entity.getGameSavePlayer().getLastName(), player.lastName());
                    assertEquals(entity.getGameSavePlayer().getNickName(), player.nickName());
                });
        assertEquals(entity.getPosition(), result.position());
        assertEquals(entity.getDifference(), result.difference());
        assertEquals(entity.getPoints(), result.points());
        assertEquals(entity.getActualWinInRow(), result.actualWinInRow());
        assertEquals(entity.getBestWinInRow(), result.bestWinInRow());
        assertEquals(entity.getWinRatio(), result.winRatio());
        assertEquals(entity.getWins(), result.wins());
        assertEquals(entity.getDraws(), result.draws());
        assertEquals(entity.getLoses(), result.loses());
        assertEquals(entity.getCreatedAt(), result.createdAt());
        assertEquals(entity.getUpdatedAt(), result.updatedAt());
    }

    @Test
    void toResponse_validEntity_returnsModelObject() {
        // Arrange
        GameSaveRankingGlobal model = RankingTestFactory.createGameSaveRankingGlobal();

        // Act
        GameSaveRankingGlobalResponse result = mapper.toResponse(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertEquals(model.gameSaveId(), result.getGameSaveId());
        assertNotNull(result.getGameSavePlayer());
        assertEquals(model.gameSavePlayer(), result.getGameSavePlayer());
        assertEquals(model.position(), result.getPosition());
        assertEquals(model.difference(), result.getDifference());
        assertEquals(model.points(), result.getPoints());
        assertEquals(model.actualWinInRow(), result.getActualWinInRow());
        assertEquals(model.bestWinInRow(), result.getBestWinInRow());
        assertEquals(model.winRatio(), result.getWinRatio());
        assertEquals(model.wins(), result.getWins());
        assertEquals(model.draws(), result.getDraws());
        assertEquals(model.loses(), result.getLoses());
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

    @Test
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        GameSaveRankingGlobal model = RankingTestFactory.createGameSaveRankingGlobal();

        // Act
        GameSaveRankingGlobalEntity result = mapper.toEntity(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertEquals(model.gameSaveId(), result.getGameSaveId());
        assertNotNull(result.getGameSavePlayer());
        assertEquals(model.gameSavePlayer().id(), result.getGameSavePlayer().getId());
        assertEquals(model.gameSavePlayer().gameSaveId(), result.getGameSavePlayer().getGameSaveId());
        assertEquals(model.gameSavePlayer().playerId(), result.getGameSavePlayer().getPlayerId());
        assertEquals(model.gameSavePlayer().firstName(), result.getGameSavePlayer().getFirstName());
        assertEquals(model.gameSavePlayer().lastName(), result.getGameSavePlayer().getLastName());
        assertEquals(model.gameSavePlayer().nickName(), result.getGameSavePlayer().getNickName());
        assertEquals(model.position(), result.getPosition());
        assertEquals(model.difference(), result.getDifference());
        assertEquals(model.points(), result.getPoints());
        assertEquals(model.actualWinInRow(), result.getActualWinInRow());
        assertEquals(model.bestWinInRow(), result.getBestWinInRow());
        assertEquals(model.winRatio(), result.getWinRatio());
        assertEquals(model.wins(), result.getWins());
        assertEquals(model.draws(), result.getDraws());
        assertEquals(model.loses(), result.getLoses());
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

}
