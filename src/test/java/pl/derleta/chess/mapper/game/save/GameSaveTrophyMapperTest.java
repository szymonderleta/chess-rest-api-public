package pl.derleta.chess.mapper.game.save;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.game.save.GameSaveTrophyEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;
import pl.derleta.chess.domain.model.reference.Trophy;
import pl.derleta.chess.domain.response.game.save.GameSaveTrophyResponse;
import pl.derleta.chess.factory.TrophyTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GameSaveTrophyMapperTest {
    private final GameSaveTrophyMapper mapper = new GameSaveTrophyMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        GameSaveTrophyEntity entity = TrophyTestFactory.createGameSaveTrophyEntity();

        // Act
        GameSaveTrophy result = mapper.toModel(entity);

        // Assert
        assertNotNull(result);
        assertEquals(entity.getId(), result.id());
        assertEquals(entity.getGameSaveId(), result.gameSaveId());
        assertThat(result.trophy())
                .isNotNull()
                .satisfies(trophy -> {
                    assertThat(trophy).isInstanceOf(Trophy.class);
                    assertThat(trophy.id()).isEqualTo(entity.getTrophy().getId());
                    assertThat(trophy.name()).isEqualTo(entity.getTrophy().getName());
                    assertThat(trophy.description()).isEqualTo(entity.getTrophy().getDescription());
                });
        assertEquals(entity.getBestPlace(), result.bestPlace());
        assertEquals(entity.getTimes(), result.times());
        assertThat(result.firstSeason())
                .isNotNull()
                .satisfies(season -> {
                    assertThat(season.id()).isEqualTo(entity.getFirstSeason().getId());
                    assertThat(season.name()).isEqualTo(entity.getFirstSeason().getName());
                    assertThat(season.year()).isEqualTo(entity.getFirstSeason().getYear());
                });
        assertEquals(entity.getCreatedAt(), result.createdAt());
        assertEquals(entity.getUpdatedAt(), result.updatedAt());
    }

    @Test
    void toResponse_validEntity_returnsModelObject() {
        // Arrange
        GameSaveTrophy model = TrophyTestFactory.createGameSaveTrophy();

        // Act
        GameSaveTrophyResponse result = mapper.toResponse(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertEquals(model.gameSaveId(), result.getGameSaveId());
        assertThat(result.getTrophy())
                .isNotNull()
                .satisfies(trophy -> {
                    assertThat(trophy).isInstanceOf(Trophy.class);
                    assertThat(trophy.id()).isEqualTo(model.trophy().id());
                    assertThat(trophy.name()).isEqualTo(model.trophy().name());
                    assertThat(trophy.description()).isEqualTo(model.trophy().description());
                });
        assertEquals(model.bestPlace(), result.getBestPlace());
        assertEquals(model.times(), result.getTimes());
        assertThat(result.getFirstSeason())
                .isNotNull()
                .satisfies(season -> {
                    assertThat(season.getId()).isEqualTo(model.firstSeason().id());
                    assertThat(season.getName()).isEqualTo(model.firstSeason().name());
                    assertThat(season.getYear()).isEqualTo(model.firstSeason().year());
                });
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

    @Test
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        GameSaveTrophy model = TrophyTestFactory.createGameSaveTrophy();

        // Act
        GameSaveTrophyEntity result = mapper.toEntity(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertEquals(model.gameSaveId(), result.getGameSaveId());
        assertNotNull(result.getTrophy());
        assertEquals(model.trophy().id(), result.getTrophy().getId());
        assertEquals(model.trophy().name(), result.getTrophy().getName());
        assertEquals(model.trophy().description(), result.getTrophy().getDescription());
        assertEquals(model.bestPlace(), result.getBestPlace());
        assertEquals(model.times(), result.getTimes());
        assertNotNull(result.getFirstSeason());
        assertEquals(model.firstSeason().id(), result.getFirstSeason().getId());
        assertEquals(model.firstSeason().name(), result.getFirstSeason().getName());
        assertEquals(model.firstSeason().year(), result.getFirstSeason().getYear());
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

}
