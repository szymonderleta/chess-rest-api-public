package pl.derleta.chess.domain.raw;

import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.step.base.factory.StatusFactory;

import java.sql.Timestamp;
import java.util.UUID;

public record GameSaveSeasonRaw(

        UUID id,
        UUID gameSaveId,
        String name,
        Status status,
        Integer year,
        Integer rankingId,
        Timestamp createdAt,
        Timestamp updatedAt

) implements RawData {

    public GameSaveSeasonRaw(
            UUID gameSaveId,
            Integer year
    ) {
        this(
                UUID.randomUUID(),
                gameSaveId,
                "Season %d".formatted(year),
                StatusFactory.NOT_STARTED,
                year,
                year,
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );
    }

}
