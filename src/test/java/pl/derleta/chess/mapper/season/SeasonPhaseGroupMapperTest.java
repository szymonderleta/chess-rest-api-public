package pl.derleta.chess.mapper.season;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.season.SeasonPhaseGroupEntity;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.response.season.SeasonPhaseGroupResponse;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
class SeasonPhaseGroupMapperTest {

    @Mock
    GameSaveMapper gameSaveMapper;

    @Mock
    GameSaveSeasonMapper gameSaveSeasonMapper;

    @Mock
    SeasonTournamentMapper seasonTournamentMapper;

    @Mock
    SeasonTournamentPhaseMapper seasonTournamentPhaseMapper;

    @InjectMocks
    SeasonPhaseGroupMapperImpl mapper;


    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        UUID randomUUID = java.util.UUID.randomUUID();
        SeasonPhaseGroupEntity entity = SeasonTestFactory.createSeasonPhaseGroupEntity(randomUUID);

        // Act
        SeasonPhaseGroup result = mapper.toModel(entity);

        // Assert
        assertNotNull(result);
        assertEquals(entity.getId(), result.id());
        assertEquals(entity.getName(), result.name());


        if (entity.getGameSave() != null && result.gameSave() != null) {
            assertEquals(entity.getPhase().getGameSave().getId(), result.gameSave().id());
        }
        if (entity.getSeason() != null && result.season() != null) {
            assertEquals(entity.getPhase().getSeason().getId(), result.season().id());
        }
        if (entity.getTournament() != null && result.tournament() != null) {
            assertEquals(entity.getPhase().getTournament().getId(), result.tournament().id());
        }
        if (entity.getPhase() != null && result.phase() != null) {
            assertEquals(entity.getPhase().getId(), result.phase().id());
        }
        assertEquals(entity.getGroupId(), result.groupId());
        if (entity.getStatus() != null && result.status() != null) {
            assertEquals(entity.getStatus().getId(), result.status().id());
        }
        assertEquals(entity.getCreatedAt(), result.createdAt());
        assertEquals(entity.getUpdatedAt(), result.updatedAt());
    }

    @Test
    void toResponse_validModel_returnsResponseObject() {
        // Arrange
        SeasonPhaseGroup model = SeasonTestFactory.createSeasonPhaseGroup();

        // Act
        SeasonPhaseGroupResponse result = mapper.toResponse(model);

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
        if (model.phase() != null && result.getPhase() != null) {
            assertEquals(model.phase().id(), result.getPhase().id());
        }
        assertEquals(model.groupId(), result.getGroupId());
        if (model.status() != null && result.getStatus() != null) {
            assertEquals(model.status().id(), result.getStatus().id());
        }
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

    @Test
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        SeasonPhaseGroup model = SeasonTestFactory.createSeasonPhaseGroup();

        // Act
        SeasonPhaseGroupEntity result = mapper.toEntity(model);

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
        if (model.phase() != null && result.getPhase() != null) {
            assertEquals(model.phase().id(), result.getPhase().getId());
        }
        assertEquals(model.groupId(), result.getGroupId());
        if (model.status() != null && result.getStatus() != null) {
            assertEquals(model.status().id(), result.getStatus().getId());
        }
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

}
