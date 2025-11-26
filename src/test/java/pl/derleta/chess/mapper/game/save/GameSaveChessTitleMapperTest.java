package pl.derleta.chess.mapper.game.save;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import pl.derleta.chess.domain.entity.game.save.GameSaveChessTitleEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveChessTitle;
import pl.derleta.chess.factory.PlayerTestFactory;

import java.sql.Timestamp;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GameSaveChessTitleMapperTest {

    private final GameSaveChessTitleMapper mapper = Mappers.getMapper(GameSaveChessTitleMapper.class);

    @Test
    void toModel_mapsEntityToModel() {
        GameSaveChessTitleEntity entity = new GameSaveChessTitleEntity();
        entity.setId(UUID.randomUUID());
        entity.setGameSaveId(UUID.randomUUID());
        entity.setPlayerId(123L);
        entity.setChessTitle(PlayerTestFactory.createChessTitleEntity());
        entity.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        entity.setUpdatedAt(new Timestamp(System.currentTimeMillis()));

        GameSaveChessTitle model = mapper.toModel(entity);

        assertThat(model.id()).isEqualTo(entity.getId());
        assertThat(model.gameSaveId()).isEqualTo(entity.getGameSaveId());
        assertThat(model.playerId()).isEqualTo(entity.getPlayerId());
        assertThat(model.chessTitle().id()).isEqualTo(entity.getChessTitle().getId());
        assertThat(model.createdAt()).isEqualTo(entity.getCreatedAt());
        assertThat(model.updatedAt()).isEqualTo(entity.getUpdatedAt());
    }

    @Test
    void toEntity_mapsModelToEntity() {
        GameSaveChessTitle model = new GameSaveChessTitle(
                UUID.randomUUID(),
                UUID.randomUUID(),
                456L,
                PlayerTestFactory.createChessTitle(2, "International Master", "IM", "desc"),
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );

        GameSaveChessTitleEntity entity = mapper.toEntity(model);

        assertThat(entity.getId()).isEqualTo(model.id());
        assertThat(entity.getGameSaveId()).isEqualTo(model.gameSaveId());
        assertThat(entity.getPlayerId()).isEqualTo(model.playerId());
        assertThat(entity.getChessTitle().getId()).isEqualTo(model.chessTitle().id());
        assertThat(entity.getCreatedAt()).isEqualTo(model.createdAt());
        assertThat(entity.getUpdatedAt()).isEqualTo(model.updatedAt());
    }

}
