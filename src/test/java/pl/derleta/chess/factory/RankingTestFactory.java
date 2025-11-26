package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.game.save.GameSaveRankingHistoryEntity;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingGlobalEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingSeasonEntity;
import pl.derleta.chess.domain.entity.reference.RankingEntity;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.model.reference.Ranking;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

public class RankingTestFactory {

    public static GameSaveRankingGlobalEntity createGameSaveRankingGlobalEntity() {
        GameSavePlayerEntity playerEntity = PlayerTestFactory.createGameSavePlayerCpuEntity();
        UUID id = UUID.randomUUID();
        UUID gameSaveId = playerEntity.getGameSaveId();

        GameSaveRankingGlobalEntity entity = new GameSaveRankingGlobalEntity();
        entity.setId(id);
        entity.setGameSaveId(gameSaveId);
        entity.setGameSavePlayer(playerEntity);
        entity.setPosition(1);
        entity.setDifference(10);
        entity.setPoints(500);
        entity.setActualWinInRow(3);
        entity.setBestWinInRow(5);
        entity.setWinRatio(0.75f);
        entity.setWins(15);
        entity.setDraws(5);
        entity.setLoses(5);
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        entity.setUpdatedAt(Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));
        return entity;
    }

    public static GameSaveRankingGlobal createGameSaveRankingGlobal() {
        GameSavePlayer player = PlayerTestFactory.createGameSavePlayerCpu();
        UUID id = UUID.randomUUID();
        UUID gameSaveId = player.gameSaveId();

        return new GameSaveRankingGlobal(
                id,
                gameSaveId,
                player,
                1,
                10,
                500,
                3,
                5,
                0.75f,
                15,
                5,
                5,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static GameSaveRankingGlobal createGameSaveRankingGlobal(Long playerId, Integer regionId, Integer position) {
        GameSavePlayer player = PlayerTestFactory.createGameSavePlayerCpuWithPlayerIdAndRegionId(playerId, regionId);
        UUID id = UUID.randomUUID();
        UUID gameSaveId = player.gameSaveId();

        return new GameSaveRankingGlobal(
                id,
                gameSaveId,
                player,
                position,
                10,
                500,
                3,
                5,
                0.75f,
                15,
                5,
                5,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }


    public static GameSaveRankingSeasonEntity createGameSaveRankingSeasonEntity() {
        GameSavePlayerEntity playerEntity = PlayerTestFactory.createGameSavePlayerCpuEntity();
        UUID id = UUID.randomUUID();
        UUID gameSaveId = playerEntity.getGameSaveId();

        GameSaveRankingSeasonEntity entity = new GameSaveRankingSeasonEntity();
        entity.setId(id);
        entity.setGameSaveId(gameSaveId);
        entity.setRankingId(2025);
        entity.setGameSavePlayer(playerEntity);
        entity.setPosition(1);
        entity.setDifference(10);
        entity.setPoints(500);
        entity.setActualWinInRow(3);
        entity.setBestWinInRow(5);
        entity.setWinRatio(0.75f);
        entity.setWins(15);
        entity.setDraws(5);
        entity.setLoses(5);
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        entity.setUpdatedAt(Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));
        return entity;
    }

    public static GameSaveRankingSeason createGameSaveRankingSeason() {
        GameSavePlayer player = PlayerTestFactory.createGameSavePlayerCpu();
        UUID id = UUID.randomUUID();
        UUID gameSaveId = player.gameSaveId();

        return new GameSaveRankingSeason(
                id,
                gameSaveId,
                2025,
                player,
                1,
                10,
                500,
                3,
                5,
                0.75f,
                15,
                5,
                5,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static GameSaveRankingSeason createGameSaveRankingSeason(
            Long playerId,
            Integer rankingId,
            Integer position,
            Integer points) {
        GameSavePlayer gameSavePlayer = PlayerTestFactory.createGameSavePlayer(UUID.randomUUID(), playerId);

        return new GameSaveRankingSeason(
                UUID.randomUUID(),
                UUID.randomUUID(),
                rankingId,
                gameSavePlayer,
                position,
                0, // difference
                points,
                0, // actualWinInRow
                0, // bestWinInRow
                0.0f, // winRatio
                0, // wins
                0, // draws
                0, // loses
                new java.sql.Timestamp(System.currentTimeMillis()),
                new java.sql.Timestamp(System.currentTimeMillis())
        );
    }

    public static GameSaveRankingSeason createGameSaveRankingSeason(Long playerId, Integer regionId, Integer position) {
        GameSavePlayer player = PlayerTestFactory.createGameSavePlayerCpuWithPlayerIdAndRegionId(playerId, regionId);
        UUID id = UUID.randomUUID();
        UUID gameSaveId = player.gameSaveId();

        return new GameSaveRankingSeason(
                id,
                gameSaveId,
                2025,
                player,
                position,
                10,
                500,
                3,
                5,
                0.75f,
                15,
                5,
                5,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static GameSaveRankingHistoryEntity createGameSaveRankingHistoryEntity() {
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        Long playerId = 1L;
        Date date = Date.valueOf("2023-01-01");

        GameSaveRankingHistoryEntity entity = new GameSaveRankingHistoryEntity();
        entity.setId(id);
        entity.setGameSaveId(gameSaveId);
        entity.setPlayerId(playerId);
        entity.setDate(date);
        entity.setPosition(1);
        entity.setPoints(500);
        entity.setWinRatio(0.75f);
        entity.setWins(15);
        entity.setDraws(5);
        entity.setLoses(5);
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));
        entity.setUpdatedAt(Timestamp.from(Instant.parse("2023-01-02T00:00:00Z")));

        return entity;
    }

    public static GameSaveRankingHistory createGameSaveRankingHistory() {
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        Long playerId = 1L;
        Date date = Date.valueOf("2023-01-01");

        return new GameSaveRankingHistory(
                id,
                gameSaveId,
                playerId,
                date,
                1,
                500,
                0.75f,
                15,
                5,
                5,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }

    public static RankingEntity createRankingEntity() {
        RankingEntity entity = new RankingEntity();
        entity.setId(1);
        entity.setName("Global Ranking");
        return entity;
    }

    public static Ranking createRanking() {
        return new Ranking(
                1,
                "Global Ranking"
        );
    }

    public static GameSaveRankingSeason createGameSaveRankingSeasonWithUUIDPlayerId(UUID playerUUID, Long playerLongId, int position) {
        GameSavePlayer player = PlayerTestFactory.createGameSavePlayer(playerUUID, playerLongId);
        UUID id = UUID.randomUUID();
        UUID gameSaveId = player.gameSaveId();
        return new GameSaveRankingSeason(
                id,
                gameSaveId,
                2025,
                player,
                position,
                10,
                500,
                3,
                5,
                0.75f,
                15,
                5,
                5,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-02T00:00:00Z"))
        );
    }
}