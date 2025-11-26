package pl.derleta.chess.mapper.game.save;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.game.save.GameSaveAwardEntity;
import pl.derleta.chess.domain.model.reference.Award;
import pl.derleta.chess.domain.model.game.save.GameSaveAward;
import pl.derleta.chess.domain.response.game.save.GameSaveAwardResponse;
import pl.derleta.chess.factory.AwardTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class GameSaveAwardMapperTest {
    private final GameSaveAwardMapper mapper = new GameSaveAwardMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        GameSaveAwardEntity entity = AwardTestFactory.createGameSaveAwardEntity();

        // Act
        GameSaveAward result = mapper.toModel(entity);

        // Assert
        assertNotNull(result);
        assertEquals(entity.getId(), result.id());
        assertEquals(entity.getGameSaveId(), result.gameSaveId());
        assertEquals(entity.getSeasonId(), result.seasonId());
        assertThat(result.award())
                .isNotNull()
                .satisfies(award -> {
                    assertThat(award).isInstanceOf(Award.class);
                    assertThat(award.id()).isEqualTo(entity.getAward().getId());
                    assertThat(award.name()).isEqualTo(entity.getAward().getName());
                    assertThat(award.description()).isEqualTo(entity.getAward().getDescription());
                });
        assertThat(result.bestPlayer())
                .isNotNull()
                .satisfies(player -> {
                    assertThat(player.id()).isEqualTo(entity.getBestPlayer().getId());
                    assertThat(player.gameSaveId()).isEqualTo(entity.getBestPlayer().getGameSaveId());
                    assertThat(player.playerId()).isEqualTo(entity.getBestPlayer().getPlayerId());
                    assertThat(player.firstName()).isEqualTo(entity.getBestPlayer().getFirstName());
                    assertThat(player.lastName()).isEqualTo(entity.getBestPlayer().getLastName());
                    assertThat(player.nickName()).isEqualTo(entity.getBestPlayer().getNickName());
                    assertThat(player.nationality())
                            .isNotNull()
                            .satisfies(nationality -> assertThat(nationality.id()).isEqualTo(entity.getBestPlayer().getNationality().getId()));
                });
        assertEquals(entity.getBestScore(), result.bestScore());
        assertEquals(entity.getPlayerScore(), result.playerScore());
        assertEquals(entity.getCreatedAt(), result.createdAt());
        assertEquals(entity.getUpdatedAt(), result.updatedAt());
    }

    @Test
    void toResponse_validEntity_returnsModelObject() {
        // Arrange
        GameSaveAward model = AwardTestFactory.createGameSaveAward();

        // Act
        GameSaveAwardResponse result = mapper.toResponse(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertEquals(model.gameSaveId(), result.getGameSaveId());
        assertEquals(model.seasonId(), result.getSeasonId());
        assertThat(result.getAward())
                .isNotNull()
                .satisfies(award -> {
                    assertThat(award).isInstanceOf(Award.class);
                    assertThat(award.id()).isEqualTo(model.award().id());
                    assertThat(award.name()).isEqualTo(model.award().name());
                    assertThat(award.description()).isEqualTo(model.award().description());
                });
        assertThat(result.getBestPlayer())
                .isNotNull()
                .satisfies(player -> {
                    assertThat(player.id()).isEqualTo(model.bestPlayer().id());
                    assertThat(player.gameSaveId()).isEqualTo(model.bestPlayer().gameSaveId());
                    assertThat(player.playerId()).isEqualTo(model.bestPlayer().playerId());
                    assertThat(player.firstName()).isEqualTo(model.bestPlayer().firstName());
                    assertThat(player.lastName()).isEqualTo(model.bestPlayer().lastName());
                    assertThat(player.nickName()).isEqualTo(model.bestPlayer().nickName());
                    assertThat(player.nationality())
                            .isNotNull()
                            .satisfies(nationality -> assertThat(nationality.id()).isEqualTo(model.bestPlayer().nationality().id()));
                });
        assertEquals(model.bestScore(), result.getBestScore());
        assertEquals(model.playerScore(), result.getPlayerScore());
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

    @Test
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        GameSaveAward model = AwardTestFactory.createGameSaveAward();

        // Act
        GameSaveAwardEntity result = mapper.toEntity(model);

        // Assert
        assertNotNull(result);
        assertEquals(model.id(), result.getId());
        assertEquals(model.gameSaveId(), result.getGameSaveId());
        assertEquals(model.seasonId(), result.getSeasonId());
        assertThat(result.getAward())
                .isNotNull()
                .satisfies(award -> {
                    assertThat(award.getId()).isEqualTo(model.award().id());
                    assertThat(award.getName()).isEqualTo(model.award().name());
                    assertThat(award.getDescription()).isEqualTo(model.award().description());
                });
        assertThat(result.getBestPlayer())
                .isNotNull()
                .satisfies(player -> {
                    assertThat(player.getId()).isEqualTo(model.bestPlayer().id());
                    assertThat(player.getGameSaveId()).isEqualTo(model.bestPlayer().gameSaveId());
                    assertThat(player.getPlayerId()).isEqualTo(model.bestPlayer().playerId());
                    assertThat(player.getFirstName()).isEqualTo(model.bestPlayer().firstName());
                    assertThat(player.getLastName()).isEqualTo(model.bestPlayer().lastName());
                    assertThat(player.getNickName()).isEqualTo(model.bestPlayer().nickName());
                    assertThat(player.getNationality())
                            .isNotNull()
                            .satisfies(nationality -> assertThat(nationality.getId()).isEqualTo(model.bestPlayer().nationality().id()));
                });
        assertEquals(model.bestScore(), result.getBestScore());
        assertEquals(model.playerScore(), result.getPlayerScore());
        assertEquals(model.createdAt(), result.getCreatedAt());
        assertEquals(model.updatedAt(), result.getUpdatedAt());
    }

}
