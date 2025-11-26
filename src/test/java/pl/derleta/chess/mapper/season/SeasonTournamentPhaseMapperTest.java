package pl.derleta.chess.mapper.season;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.response.season.SeasonTournamentPhaseResponse;
import pl.derleta.chess.factory.SeasonTestFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SeasonTournamentPhaseMapperTest {

    private final SeasonTournamentPhaseMapper mapper = Mappers.getMapper(SeasonTournamentPhaseMapper.class);

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        SeasonTournamentPhaseEntity entity = SeasonTestFactory.createSeasonTournamentPhaseEntity();

        // Act
        SeasonTournamentPhase result = mapper.toModel(entity);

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
        assertEquals(entity.getPhaseId(), result.phaseId());
        if (entity.getStatus() != null && result.status() != null) {
            assertEquals(entity.getStatus().getId(), result.status().id());
        }
        assertEquals(entity.getGroupsCount(), result.groupsCount());
        assertEquals(entity.getGroupsSize(), result.groupsSize());
        if (entity.getType() != null && result.type() != null) {
            assertEquals(entity.getType().getId(), result.type().id());
        }
        assertEquals(entity.getCreatedAt(), result.createdAt());
        assertEquals(entity.getUpdatedAt(), result.updatedAt());
    }

    @Test
    void toResponse_validModel_returnsResponseObject() {
        // Arrange
        SeasonTournamentPhase model = SeasonTestFactory.createSeasonTournamentPhase();

        // Act
        SeasonTournamentPhaseResponse result = mapper.toResponse(model);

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
        assertEquals(model.phaseId(), result.getPhaseId());
        if (model.status() != null && result.getStatus() != null) {
            assertEquals(model.status().id(), result.getStatus().id());
        }
        assertEquals(model.groupsCount(), result.getGroupsCount());
        assertEquals(model.groupsSize(), result.getGroupsSize());
        if (model.type() != null && result.getType() != null) {
            assertEquals(model.type().id(), result.getType().id());
        }
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

    @Test
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        SeasonTournamentPhase model = SeasonTestFactory.createSeasonTournamentPhase();

        // Act
        SeasonTournamentPhaseEntity result = mapper.toEntity(model);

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
        assertEquals(model.phaseId(), result.getPhaseId());
        if (model.status() != null && result.getStatus() != null) {
            assertEquals(model.status().id(), result.getStatus().getId());
        }
        assertEquals(model.groupsCount(), result.getGroupsCount());
        assertEquals(model.groupsSize(), result.getGroupsSize());
        if (model.type() != null && result.getType() != null) {
            assertEquals(model.type().id(), result.getType().getId());
        }
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

}
