package pl.derleta.chess.domain.model.reference.player;

import pl.derleta.chess.domain.model.ModelData;

public record PlayerCpuSubgroup(
        Integer id,
        String name,
        PlayerCpuGroup group
) implements ModelData {
}
