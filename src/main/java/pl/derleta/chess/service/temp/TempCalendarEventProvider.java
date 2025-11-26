package pl.derleta.chess.service.temp;

import pl.derleta.chess.domain.model.temp.TempCalendarEvent;

import java.util.List;
import java.util.UUID;


public interface TempCalendarEventProvider {

    List<TempCalendarEvent> getAll();

    List<TempCalendarEvent> findByParams(UUID tournamentId, UUID phaseId);

}
