package pl.derleta.chess.mapper.game.save;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.game.save.GameSaveMedalEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.reference.Trophy;
import pl.derleta.chess.domain.response.game.save.GameSaveMedalResponse;
import pl.derleta.chess.factory.MedalTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GameSaveMedalMapperTest {

    private final GameSaveMedalMapper mapper = new GameSaveMedalMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        GameSaveMedalEntity entity = MedalTestFactory.createGameSaveMedalEntity();

        // Act
        GameSaveMedal result = mapper.toModel(entity);

        // Assert
        assertNotNull(result);
        assertEquals(entity.getId(), result.id());
        assertEquals(entity.getGameSaveId(), result.gameSaveId());
        assertEquals(entity.getSeasonId(), result.seasonId());
        assertEquals(entity.getPlayerId(), result.playerId());
        assertThat(result.trophy())
                .isNotNull()
                .satisfies(trophy -> {
                    assertThat(trophy).isInstanceOf(Trophy.class);
                    assertThat(trophy.id()).isEqualTo(entity.getTrophy().getId());
                    assertThat(trophy.name()).isEqualTo(entity.getTrophy().getName());
                    assertThat(trophy.description()).isEqualTo(entity.getTrophy().getDescription());
                });
        assertEquals(entity.getPosition(), result.position());
        assertEquals(entity.getCreatedAt(), result.createdAt());
        assertEquals(entity.getUpdatedAt(), result.updatedAt());
    }

    @Test
    void toResponse_validEntity_returnsModelObject() {
        // Arrange
        GameSaveMedal model = MedalTestFactory.createGameSaveMedal();

        // Act
        GameSaveMedalResponse result = mapper.toResponse(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertEquals(model.gameSaveId(), result.getGameSaveId());
        assertEquals(model.gameSavePlayer(), result.getGameSavePlayer());
        assertEquals(model.seasonId(), result.getSeasonId());
        assertEquals(model.playerId(), result.getPlayerId());
        assertThat(result.getTrophy())
                .isNotNull()
                .satisfies(trophy -> {
                    assertThat(trophy).isInstanceOf(Trophy.class);
                    assertThat(trophy.id()).isEqualTo(model.trophy().id());
                    assertThat(trophy.name()).isEqualTo(model.trophy().name());
                    assertThat(trophy.description()).isEqualTo(model.trophy().description());
                });
        assertEquals(model.position(), result.getPosition());
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

    @Test
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        GameSaveMedal model = MedalTestFactory.createGameSaveMedal();

        // Act
        GameSaveMedalEntity result = mapper.toEntity(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertEquals(model.gameSaveId(), result.getGameSaveId());
        assertEquals(model.seasonId(), result.getSeasonId());
        assertEquals(model.playerId(), result.getPlayerId());
        assertNotNull(result.getTrophy());
        assertEquals(model.trophy().id(), result.getTrophy().getId());
        assertEquals(model.trophy().name(), result.getTrophy().getName());
        assertEquals(model.trophy().description(), result.getTrophy().getDescription());
        assertEquals(model.position(), result.getPosition());
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

}
