package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.reference.AwardEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveAwardEntity;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.model.reference.Award;
import pl.derleta.chess.domain.model.game.save.GameSaveAward;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;

import java.sql.Timestamp;
import java.util.UUID;

public class AwardTestFactory {

    public static AwardEntity createAwardEntity() {

        AwardEntity entity = new AwardEntity();
        entity.setId(1);
        entity.setName("Test Award");
        entity.setDescription("This is a test award.");

        return entity;
    }

    public static Award createAward() {
        return new Award(
                1,
                "Test Award",
                "This is a test award."
                );
    }

    public static GameSaveAwardEntity createGameSaveAwardEntity() {
        GameSavePlayerEntity playerEntity = PlayerTestFactory.createGameSavePlayerCpuEntity();
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        GameSaveAwardEntity entity = new GameSaveAwardEntity();
        entity.setId(id);
        entity.setGameSaveId(gameSaveId);
        entity.setSeasonId(seasonId);
        entity.setAward(createAwardEntity());
        entity.setBestPlayer(playerEntity);
        entity.setBestScore(100.0);
        entity.setPlayerScore(75.4);
        entity.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        entity.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return entity;
    }

    public static GameSaveAward createGameSaveAward() {
        GameSavePlayer bestPlayer = PlayerTestFactory.createGameSavePlayerCpu();
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        return new GameSaveAward(
                id,
                gameSaveId,
                seasonId,
                createAward(),
                bestPlayer,
                100.0,
                75.4,
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );
    }

    public static GameSaveAwardEntity createGameSaveAwardEntity(UUID id, UUID gameSaveId, UUID seasonId) {
        GameSavePlayerEntity playerEntity = PlayerTestFactory.createGameSavePlayerCpuEntity();
        GameSaveAwardEntity entity = new GameSaveAwardEntity();
        entity.setId(id);
        entity.setGameSaveId(gameSaveId);
        entity.setSeasonId(seasonId);
        entity.setAward(createAwardEntity());
        entity.setBestPlayer(playerEntity);
        entity.setBestScore(100.0);
        entity.setPlayerScore(75.4);
        entity.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        entity.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return entity;
    }

    public static GameSaveAward createGameSaveAward(UUID id, UUID gameSaveId, UUID seasonId) {
        GameSavePlayer bestPlayer = PlayerTestFactory.createGameSavePlayerCpu();
        return new GameSaveAward(
                id,
                gameSaveId,
                seasonId,
                createAward(),
                bestPlayer,
                100.0,
                75.4,
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );
    }


}
