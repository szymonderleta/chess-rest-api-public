package pl.derleta.chess.domain.raw;

import pl.derleta.chess.util.StatusUtils;

import java.sql.Timestamp;
import java.util.UUID;

public record SeasonTournamentRaw(
        UUID id,
        String name,
        UUID gameSaveId,
        UUID seasonId,
        Integer tournamentId,
        Integer statusId,
        Timestamp createdAt,
        Timestamp updatedAt
) implements RawData {
    public SeasonTournamentRaw(
            int year,
            String name,
            UUID gameSaveId,
            UUID seasonId,
            Integer tournamentId
    ) {
        this(
                UUID.randomUUID(),
                "%s %d".formatted(name, year),
                gameSaveId,
                seasonId,
                tournamentId,
                StatusUtils.NOT_STARTED.id(),
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );
    }
}
