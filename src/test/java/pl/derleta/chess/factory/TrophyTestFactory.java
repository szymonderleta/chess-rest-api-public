package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.game.save.GameSaveTrophyEntity;
import pl.derleta.chess.domain.entity.reference.TrophyEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;
import pl.derleta.chess.domain.model.reference.Trophy;

import java.sql.Timestamp;
import java.util.UUID;

public class TrophyTestFactory {

    public static TrophyEntity createTrophyEntity() {

        TrophyEntity entity = new TrophyEntity();
        entity.setId(1);
        entity.setName("Test Trophy");
        entity.setDescription("This is a test trophy.");

        return entity;
    }

    public static Trophy createTrophy() {
        return new Trophy(
                1,
                "Test trophy",
                "This is a test trophy."
        );
    }

    public static GameSaveTrophyEntity createGameSaveTrophyEntity() {
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();

        GameSaveTrophyEntity entity = new GameSaveTrophyEntity();
        entity.setId(id);
        entity.setGameSaveId(gameSaveId);
        entity.setTrophy(createTrophyEntity());
        entity.setBestPlace(1);
        entity.setTimes(2);
        entity.setFirstSeason(SeasonTestFactory.createGameSaveSeasonEntity());
        entity.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        entity.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return entity;
    }

    public static GameSaveTrophy createGameSaveTrophy() {
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        return new GameSaveTrophy(
                id,
                gameSaveId,
                createTrophy(),
                1,
                2,
                SeasonTestFactory.createGameSaveSeason(),
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );
    }

    public static GameSaveTrophy createGameSaveTrophy(Trophy trophy, int bestPlace) {
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        return new GameSaveTrophy(
                id,
                gameSaveId,
                trophy,
                bestPlace,
                2,
                SeasonTestFactory.createGameSaveSeason(),
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );
    }

    public static GameSaveTrophyEntity createGameSaveTrophyEntity(UUID id, UUID gameSaveId, UUID seasonId) {
        GameSaveTrophyEntity entity = new GameSaveTrophyEntity();
        entity.setId(id);
        entity.setGameSaveId(gameSaveId);
        entity.setTrophy(createTrophyEntity());
        entity.setBestPlace(1);
        entity.setTimes(2);
        entity.setFirstSeason(SeasonTestFactory.createGameSaveSeasonEntity(seasonId));
        entity.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        entity.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        return entity;
    }

    public static GameSaveTrophy createGameSaveTrophy(UUID id, UUID gameSaveId, UUID seasonId) {
        return new GameSaveTrophy(
                id,
                gameSaveId,
                createTrophy(),
                1,
                2,
                SeasonTestFactory.createGameSaveSeason(seasonId),
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );
    }

}
