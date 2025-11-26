package pl.derleta.chess.service.temp;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.temp.TempCalendarEvent;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.temp.TempCalendarEventMapper;
import pl.derleta.chess.repository.temp.TempCalendarEventRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_PHASE_ID;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_SEASON_TOURNAMENT_ID;


/**
 * Service implementation for managing TempCalendarEvent entities.
 * Provides methods to retrieve all events or filter them by specific parameters.
 */
@Service
@RequiredArgsConstructor
public class TempCalendarEventProviderImpl implements TempCalendarEventProvider {

    /**
     * Repository for accessing TempCalendarEvent entities.
     */
    @NonNull
    private final TempCalendarEventRepository repository;

    /**
     * Mapper for converting TempCalendarEvent entities to their model representation.
     */
    @NonNull
    private final TempCalendarEventMapper mapper;

    /**
     * Retrieves all TempCalendarEvent entities from the repository and maps them to their model representation.
     *
     * @return a list of all TempCalendarEvent models.
     */
    @Override
    public List<TempCalendarEvent> getAll() {
        return repository.findAll().stream()
                .map(mapper::toModel)
                .toList();
    }

    /**
     * Retrieves TempCalendarEvent entities filtered by the specified tournament and phase UUIDs.
     * Validates the input parameters before querying the repository.
     *
     * @param tournamentId the UUID of the tournament to filter by.
     * @param phaseId      the UUID of the phase to filter by.
     * @return a list of TempCalendarEvent models matching the specified parameters.
     * @throws InvalidQueryParameterException if any of the parameters are null or invalid.
     */
    @Override
    public List<TempCalendarEvent> findByParams(final UUID tournamentId, final UUID phaseId) {
        ParameterValidator.validateQueryParameter(tournamentId, NULL_SEASON_TOURNAMENT_ID);
        ParameterValidator.validateQueryParameter(phaseId, NULL_PHASE_ID);
        return repository.findByUUIDs(tournamentId, phaseId)
                .stream().map(mapper::toModel)
                .toList();
    }

}
