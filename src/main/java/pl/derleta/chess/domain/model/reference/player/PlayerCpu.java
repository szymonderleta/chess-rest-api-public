package pl.derleta.chess.domain.model.reference.player;

import jakarta.validation.constraints.NotNull;
import pl.derleta.chess.domain.model.ModelData;

public record PlayerCpu(
        @NotNull Long id,
        Integer totalPoints,
        Integer concentration,
        Integer analyze,
        Integer intelligence,
        Integer reliability,
        Integer timing,
        PlayerCpuSubgroup subgroup,
        Integer subgroupPosition
) implements ModelData { }
