package pl.derleta.chess.mapper.game.save;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingSeasonEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.response.game.save.GameSaveRankingSeasonResponse;
import pl.derleta.chess.factory.RankingTestFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GameSaveRankingSeasonMapperTest {

    private final GameSaveRankingSeasonMapper mapper = new GameSaveRankingSeasonMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        GameSaveRankingSeasonEntity entity = RankingTestFactory.createGameSaveRankingSeasonEntity();

        // Act
        GameSaveRankingSeason result = mapper.toModel(entity);

        // Assert
        assertNotNull(result);
        assertEquals(entity.getId(), result.id());
        assertEquals(entity.getGameSaveId(), result.gameSaveId());
        assertEquals(entity.getRankingId(), result.rankingId());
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
        GameSaveRankingSeason model = RankingTestFactory.createGameSaveRankingSeason();

        // Act
        GameSaveRankingSeasonResponse result = mapper.toResponse(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertEquals(model.gameSaveId(), result.getGameSaveId());
        assertEquals(model.rankingId(), result.getRankingId());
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
    void toEntity_validModel_returnsEntity() {
        // Arrange
        GameSaveRankingSeason model = RankingTestFactory.createGameSaveRankingSeason();

        // Act
        GameSaveRankingSeasonEntity result = mapper.toEntity(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertEquals(model.gameSaveId(), result.getGameSaveId());
        assertEquals(model.rankingId(), result.getRankingId());
        assertThat(result.getGameSavePlayer())
                .isNotNull()
                .satisfies(player -> {
                    assertEquals(model.gameSavePlayer().id(), player.getId());
                    assertEquals(model.gameSavePlayer().gameSaveId(), player.getGameSaveId());
                    assertEquals(model.gameSavePlayer().playerId(), player.getPlayerId());
                    assertEquals(model.gameSavePlayer().firstName(), player.getFirstName());
                    assertEquals(model.gameSavePlayer().lastName(), player.getLastName());
                    assertEquals(model.gameSavePlayer().nickName(), player.getNickName());
                });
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
