package pl.derleta.chess.domain.raw;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

public record SeasonGroupPlayerRaw(
        UUID id,
        UUID gameSaveId,
        UUID gameSaveSeasonId,
        UUID seasonTournamentId,
        UUID seasonTournamentPhaseId,
        UUID seasonGroupPhaseId,
        UUID gameSavePlayerId,
        Long playerId,
        Integer position,
        Integer points,
        Integer wins,
        Integer draws,
        Integer loses,
        Integer matches,
        Integer pairId,
        Timestamp createdAt,
        Timestamp updatedAt
) implements RawData {

    public SeasonGroupPlayerRaw(
            UUID id,
            UUID gameSaveId,
            UUID gameSaveSeasonId,
            UUID seasonTournamentId,
            UUID seasonTournamentPhaseId,
            UUID seasonGroupPhaseId,
            UUID gameSavePlayerId,
            Long playerId,
            Integer position) {
        this(
                id,
                gameSaveId,
                gameSaveSeasonId,
                seasonTournamentId,
                seasonTournamentPhaseId,
                seasonGroupPhaseId,
                gameSavePlayerId,
                playerId,
                position,
                0, // points
                0, // wins
                0, // draws
                0, // loses
                0, // matches
                1, // pairId
                Timestamp.from(Instant.now()), // createdAt
                Timestamp.from(Instant.now())  // updatedAt
        );
    }

}
