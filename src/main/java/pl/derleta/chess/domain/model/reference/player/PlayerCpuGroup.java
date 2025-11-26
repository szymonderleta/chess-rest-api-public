package pl.derleta.chess.domain.model.reference.player;

import pl.derleta.chess.domain.model.ModelData;

public record PlayerCpuGroup(
        Integer id,
        String name
) implements ModelData {
}
