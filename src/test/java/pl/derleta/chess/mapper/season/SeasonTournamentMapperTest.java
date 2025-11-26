package pl.derleta.chess.mapper.season;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import pl.derleta.chess.domain.entity.season.SeasonTournamentEntity;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.domain.response.season.SeasonTournamentResponse;
import pl.derleta.chess.factory.SeasonTestFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SeasonTournamentMapperTest {

    private final SeasonTournamentMapper mapper = Mappers.getMapper(SeasonTournamentMapper.class);

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        SeasonTournamentEntity entity = SeasonTestFactory.createSeasonTournamentEntity();

        // Act
        SeasonTournament result = mapper.toModel(entity);

        // Assert
        assertNotNull(result);
        assertEquals(entity.getId(), result.id());
        assertEquals(entity.getName(), result.name());
        if (entity.getGameSave() != null && result.gameSave() != null) {
            assertEquals(entity.getGameSave().getId(), result.gameSave().id());
        }
        if (entity.getSeason() != null && result.season() != null) {
            assertEquals(entity.getSeason().getId(), result.season().id());
        }
        if (entity.getTournament() != null && result.tournament() != null) {
            assertEquals(entity.getTournament().getId(), result.tournament().id());
        }
        if (entity.getStatus() != null && result.status() != null) {
            assertEquals(entity.getStatus().getId(), result.status().id());
        }
        assertEquals(entity.getCreatedAt(), result.createdAt());
        assertEquals(entity.getUpdatedAt(), result.updatedAt());
    }

    @Test
    void toResponse_validModel_returnsResponseObject() {
        // Arrange
        SeasonTournament model = SeasonTestFactory.createSeasonTournament();

        // Act
        SeasonTournamentResponse result = mapper.toResponse(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertEquals(model.name(), result.getName());
        if (model.gameSave() != null && result.getGameSave() != null) {
            assertEquals(model.gameSave().id(), result.getGameSave().id());
        }
        if (model.season() != null && result.getSeason() != null) {
            assertEquals(model.season().id(), result.getSeason().id());
        }
        if (model.tournament() != null && result.getTournament() != null) {
            assertEquals(model.tournament().id(), result.getTournament().id());
        }
        if (model.status() != null && result.getStatus() != null) {
            assertEquals(model.status().id(), result.getStatus().id());
        }
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

    @Test
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        SeasonTournament model = SeasonTestFactory.createSeasonTournament();

        // Act
        SeasonTournamentEntity result = mapper.toEntity(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertEquals(model.name(), result.getName());
        if (model.gameSave() != null && result.getGameSave() != null) {
            assertEquals(model.gameSave().id(), result.getGameSave().getId());
        }
        if (model.season() != null && result.getSeason() != null) {
            assertEquals(model.season().id(), result.getSeason().getId());
        }
        if (model.tournament() != null && result.getTournament() != null) {
            assertEquals(model.tournament().id(), result.getTournament().getId());
        }
        if (model.status() != null && result.getStatus() != null) {
            assertEquals(model.status().id(), result.getStatus().getId());
        }
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

}
