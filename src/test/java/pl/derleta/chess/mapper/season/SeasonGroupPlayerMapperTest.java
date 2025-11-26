package pl.derleta.chess.mapper.season;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.response.season.SeasonGroupPlayerResponse;
import pl.derleta.chess.factory.SeasonTestFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SeasonGroupPlayerMapperTest {

    private final SeasonGroupPlayerMapper mapper = Mappers.getMapper(SeasonGroupPlayerMapper.class);

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        SeasonGroupPlayerEntity entity = SeasonTestFactory.createSeasonGroupPlayerEntity();

        // Act
        SeasonGroupPlayer result = mapper.toModel(entity);

        // Assert
        assertNotNull(result);
        assertEquals(entity.getId(), result.id());
        assertEquals(entity.getGameSave().getId(), result.gameSave().id());
        assertEquals(entity.getSeason().getId(), result.season().id());
        assertEquals(entity.getTournament().getId(), result.tournament().id());
        assertEquals(entity.getPhase().getId(), result.phase().id());
        assertEquals(entity.getGroup().getGroupId(), result.group().groupId());
        assertEquals(entity.getGameSavePlayer().getPlayerId(), result.gameSavePlayer().playerId());
        assertEquals(entity.getPlayerId(), result.playerId());
        assertEquals(entity.getPosition(), result.position());
        assertEquals(entity.getPoints(), result.points());
        assertEquals(entity.getWins(), result.wins());
        assertEquals(entity.getDraws(), result.draws());
        assertEquals(entity.getLoses(), result.loses());
        assertEquals(entity.getMatches(), result.matches());
        assertEquals(entity.getPairId(), result.pairId());
        assertEquals(entity.getCreatedAt(), result.createdAt());
        assertEquals(entity.getUpdatedAt(), result.updatedAt());
    }

    @Test
    void toResponse_validModel_returnsResponseObject() {
        // Arrange
        SeasonGroupPlayer model = SeasonTestFactory.createSeasonGroupPlayer();

        // Act
        SeasonGroupPlayerResponse result = mapper.toResponse(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertEquals(model.gameSave(), result.getGameSave());
        assertEquals(model.season(), result.getSeason());
        assertEquals(model.tournament(), result.getTournament());
        assertEquals(model.phase(), result.getPhase());
        assertEquals(model.group(), result.getGroup());
        assertEquals(model.gameSavePlayer(), result.getGameSavePlayer());
        assertEquals(model.playerId(), result.getPlayerId());
        assertEquals(model.position(), result.getPosition());
        assertEquals(model.points(), result.getPoints());
        assertEquals(model.wins(), result.getWins());
        assertEquals(model.draws(), result.getDraws());
        assertEquals(model.loses(), result.getLoses());
        assertEquals(model.matches(), result.getMatches());
        assertEquals(model.pairId(), result.getPairId());
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

    @Test
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        SeasonGroupPlayer model = SeasonTestFactory.createSeasonGroupPlayer();

        // Act
        SeasonGroupPlayerEntity entity = mapper.toEntity(model);

        // Assert
        assertNotNull(entity);
        assertEquals(model.id(), entity.getId());
        assertEquals(model.gameSave().id(), entity.getGameSave().getId());
        assertEquals(model.season().id(), entity.getSeason().getId());
        assertEquals(model.tournament().id(), entity.getTournament().getId());
        assertEquals(model.phase().id(), entity.getPhase().getId());
        assertEquals(model.group().groupId(), entity.getGroup().getGroupId());
        assertEquals(model.gameSavePlayer().playerId(), entity.getGameSavePlayer().getPlayerId());
        assertEquals(model.playerId(), entity.getPlayerId());
        assertEquals(model.position(), entity.getPosition());
        assertEquals(model.points(), entity.getPoints());
        assertEquals(model.wins(), entity.getWins());
        assertEquals(model.draws(), entity.getDraws());
        assertEquals(model.loses(), entity.getLoses());
        assertEquals(model.matches(), entity.getMatches());
        assertEquals(model.pairId(), entity.getPairId());
        assertEquals(model.createdAt(), entity.getCreatedAt());
        assertEquals(model.updatedAt(), entity.getUpdatedAt());
    }

}
