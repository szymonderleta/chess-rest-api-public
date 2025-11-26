package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.game.save.GameSaveMedalEntity;
import pl.derleta.chess.domain.entity.reference.TrophyEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.reference.Trophy;

import java.sql.Timestamp;
import java.util.UUID;

public class MedalTestFactory {

    public static GameSaveMedalEntity createGameSaveMedalEntity() {
        TrophyEntity trophyEntity = TrophyTestFactory.createTrophyEntity();

        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Long playerId = 1L;

        GameSaveMedalEntity entity = new GameSaveMedalEntity();
        entity.setId(id);
        entity.setGameSaveId(gameSaveId);
        entity.setSeasonId(seasonId);
        entity.setPlayerId(playerId);
        entity.setTrophy(trophyEntity);
        entity.setPosition(2);
        entity.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        entity.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return entity;
    }

    public static GameSaveMedal createGameSaveMedal() {
        Trophy trophy = TrophyTestFactory.createTrophy();

        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        GameSavePlayer gameSavePlayer = PlayerTestFactory.createGameSavePlayerCpu();
        Long playerId = 1L;

        return new GameSaveMedal(
                id,
                gameSaveId,
                seasonId,
                trophy,
                gameSavePlayer,
                playerId,
                2,
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );
    }


}
