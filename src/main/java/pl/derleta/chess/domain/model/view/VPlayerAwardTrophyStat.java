package pl.derleta.chess.domain.model.view;

import pl.derleta.chess.domain.model.ModelData;

import java.util.UUID;

public record VPlayerAwardTrophyStat(
        UUID gameSaveId,
        UUID seasonId,
        UUID playerId,
        Long totalAwards,
        Long seasonAwards,
        Long totalTrophies,
        Long seasonTrophies
) implements ModelData {
}
