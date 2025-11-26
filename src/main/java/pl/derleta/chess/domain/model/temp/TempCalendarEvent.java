package pl.derleta.chess.domain.model.temp;

import pl.derleta.chess.domain.model.ModelData;

public record TempCalendarEvent(
        Integer id,
        Integer tournamentId,
        Integer phaseId,
        Integer round,
        Integer month,
        Integer week,
        Integer dayOfWeek
) implements ModelData {
}
