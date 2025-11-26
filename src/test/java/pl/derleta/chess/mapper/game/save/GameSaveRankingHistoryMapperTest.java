package pl.derleta.chess.mapper.game.save;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingHistoryEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;
import pl.derleta.chess.domain.response.game.save.GameSaveRankingHistoryResponse;
import pl.derleta.chess.factory.RankingTestFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GameSaveRankingHistoryMapperTest {

    private final GameSaveRankingHistoryMapper mapper = new GameSaveRankingHistoryMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        GameSaveRankingHistoryEntity entity = RankingTestFactory.createGameSaveRankingHistoryEntity();

        // Act
        GameSaveRankingHistory result = mapper.toModel(entity);

        // Assert
        assertNotNull(result);
        assertEquals(entity.getId(), result.id());
        assertEquals(entity.getGameSaveId(), result.gameSaveId());
        assertEquals(entity.getPlayerId(), result.playerId());
        assertEquals(entity.getDate(), result.date());
        assertEquals(entity.getPosition(), result.position());
        assertEquals(entity.getPoints(), result.points());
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
        GameSaveRankingHistory model = RankingTestFactory.createGameSaveRankingHistory();

        // Act
        GameSaveRankingHistoryResponse result = mapper.toResponse(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertEquals(model.gameSaveId(), result.getGameSaveId());
        assertEquals(model.playerId(), result.getPlayerId());
        assertEquals(model.date(), result.getDate());
        assertEquals(model.position(), result.getPosition());
        assertEquals(model.points(), result.getPoints());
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
        GameSaveRankingHistory model = RankingTestFactory.createGameSaveRankingHistory();

        // Act
        GameSaveRankingHistoryEntity result = mapper.toEntity(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertEquals(model.gameSaveId(), result.getGameSaveId());
        assertEquals(model.playerId(), result.getPlayerId());
        assertEquals(model.date(), result.getDate());
        assertEquals(model.position(), result.getPosition());
        assertEquals(model.points(), result.getPoints());
        assertEquals(model.winRatio(), result.getWinRatio());
        assertEquals(model.wins(), result.getWins());
        assertEquals(model.draws(), result.getDraws());
        assertEquals(model.loses(), result.getLoses());
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

}
