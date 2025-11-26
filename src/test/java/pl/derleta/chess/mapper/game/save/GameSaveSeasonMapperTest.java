package pl.derleta.chess.mapper.game.save;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.game.save.GameSaveSeasonEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.response.game.save.GameSaveSeasonResponse;
import pl.derleta.chess.factory.SeasonTestFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GameSaveSeasonMapperTest {


    private final GameSaveSeasonMapper mapper = new GameSaveSeasonMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        GameSaveSeasonEntity entity = SeasonTestFactory.createGameSaveSeasonEntity();

        // Act
        GameSaveSeason result = mapper.toModel(entity);

        // Assert
        assertNotNull(result);
        assertEquals(entity.getId(), result.id());
        assertThat(result.gameSave())
                .isNotNull()
                .satisfies(gameSave -> {
                    assertEquals(gameSave.id(), entity.getGameSave().getId());
                    assertEquals(gameSave.name(), entity.getGameSave().getName());
                    assertEquals(gameSave.playerId(), entity.getGameSave().getPlayerId());
                    assertEquals(gameSave.currentGameDate(), entity.getGameSave().getCurrentGameDate());
                    assertEquals(gameSave.currentGameYear(), entity.getGameSave().getCurrentGameYear());
                    assertEquals(gameSave.currentGameMonth(), entity.getGameSave().getCurrentGameMonth());
                    assertEquals(gameSave.createdAt(), entity.getGameSave().getCreatedAt());
                    assertEquals(gameSave.updatedAt(), entity.getGameSave().getUpdatedAt());
                });
        assertEquals(entity.getName(), result.name());
        assertThat(result.status())
                .isNotNull()
                .satisfies(status -> {
                    assertEquals(status.id(), entity.getStatus().getId());
                    assertEquals(status.name(), entity.getStatus().getName());
                });
        assertEquals(entity.getYear(), result.year());
        assertThat(result.ranking())
                .isNotNull()
                .satisfies(ranking -> {
                    assertEquals(ranking.id(), entity.getRanking().getId());
                    assertEquals(ranking.name(), entity.getRanking().getName());
                });
        assertEquals(entity.getCreatedAt(), result.createdAt());
        assertEquals(entity.getUpdatedAt(), result.updatedAt());
    }

    @Test
    void toResponse_validEntity_returnsModelObject() {
        // Arrange
        GameSaveSeason model = SeasonTestFactory.createGameSaveSeason();

        // Act
        GameSaveSeasonResponse result = mapper.toResponse(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertThat(result.getGameSave())
                .isNotNull()
                .satisfies(gameSave -> {
                    assertEquals(gameSave.id(), model.gameSave().id());
                    assertEquals(gameSave.name(), model.gameSave().name());
                    assertEquals(gameSave.playerId(), model.gameSave().playerId());
                    assertEquals(gameSave.currentGameDate(), model.gameSave().currentGameDate());
                    assertEquals(gameSave.currentGameYear(), model.gameSave().currentGameYear());
                    assertEquals(gameSave.currentGameMonth(), model.gameSave().currentGameMonth());
                    assertEquals(gameSave.createdAt(), model.gameSave().createdAt());
                    assertEquals(gameSave.updatedAt(), model.gameSave().updatedAt());
                });
        assertEquals(model.name(), result.getName());
        assertThat(result.getStatus())
                .isNotNull()
                .satisfies(status -> {
                    assertEquals(status.id(), model.status().id());
                    assertEquals(status.name(), model.status().name());
                });
        assertEquals(model.year(), result.getYear());
        assertThat(result.getRanking())
                .isNotNull()
                .satisfies(ranking -> {
                    assertEquals(ranking.id(), model.ranking().id());
                    assertEquals(ranking.name(), model.ranking().name());
                });
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

    @Test
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        GameSaveSeason model = SeasonTestFactory.createGameSaveSeason();

        // Act
        GameSaveSeasonEntity result = mapper.toEntity(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertThat(result.getGameSave())
                .isNotNull()
                .satisfies(gameSave -> {
                    assertEquals(model.gameSave().id(), gameSave.getId());
                    assertEquals(model.gameSave().name(), gameSave.getName());
                    assertEquals(model.gameSave().playerId(), gameSave.getPlayerId());
                    assertEquals(model.gameSave().currentGameDate(), gameSave.getCurrentGameDate());
                    assertEquals(model.gameSave().currentGameYear(), gameSave.getCurrentGameYear());
                    assertEquals(model.gameSave().currentGameMonth(), gameSave.getCurrentGameMonth());
                    assertEquals(model.gameSave().createdAt(), gameSave.getCreatedAt());
                    assertEquals(model.gameSave().updatedAt(), gameSave.getUpdatedAt());
                });
        assertEquals(model.name(), result.getName());
        assertThat(result.getStatus())
                .isNotNull()
                .satisfies(status -> {
                    assertEquals(model.status().id(), status.getId());
                    assertEquals(model.status().name(), status.getName());
                });
        assertEquals(model.year(), result.getYear());
        assertThat(result.getRanking())
                .isNotNull()
                .satisfies(ranking -> {
                    assertEquals(model.ranking().id(), ranking.getId());
                    assertEquals(model.ranking().name(), ranking.getName());
                });
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

}
