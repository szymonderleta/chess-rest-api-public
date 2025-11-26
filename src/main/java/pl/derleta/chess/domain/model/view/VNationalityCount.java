package pl.derleta.chess.domain.model.view;

import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.reference.nationality.Nationality;

import java.util.UUID;

public record VNationalityCount(
        Integer nationalityId,
        UUID gameSaveId,
        Nationality nationality,
        Long counts
) implements ModelData {
}
