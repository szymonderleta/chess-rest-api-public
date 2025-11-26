package pl.derleta.chess.domain.raw;

import java.sql.Timestamp;
import java.util.UUID;

public record GameSaveRankingSeasonRaw(

        UUID id,
        UUID gameSaveId,
        Integer rankingId,
        UUID gameSavePlayerId,
        Integer positon,
        Integer difference,
        Integer points,
        Integer actualWinInRow,
        Integer bestWinInRow,
        Float winRatio,
        Integer wins,
        Integer draws,
        Integer loses,
        Timestamp createdAt,
        Timestamp updatedAt

) implements RawData {

    public GameSaveRankingSeasonRaw(
            UUID gameSaveId,
            Integer rankingId,
            UUID gameSavePlayerId
    ) {
        this(
                UUID.randomUUID(),
                gameSaveId,
                rankingId,
                gameSavePlayerId,
                0,
                0,
                0,
                0,
                0,
                0.0f,
                0,
                0,
                0,
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );
    }

}
