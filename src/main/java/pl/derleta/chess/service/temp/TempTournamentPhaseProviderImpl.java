package pl.derleta.chess.service.temp;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.temp.TempTournamentPhaseMapper;
import pl.derleta.chess.repository.temp.TempTournamentPhaseRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_PHASE_ID;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_SEASON_TOURNAMENT_ID;


/**
 * Service implementation for managing TempTournamentPhase entities.
 * Provides methods to retrieve all entities or find a specific entity
 * based on tournament and phase identifiers.
 */
@Service
@RequiredArgsConstructor
public class TempTournamentPhaseProviderImpl implements TempTournamentPhaseProvider {

    /**
     * Repository for accessing TempTournamentPhase entities.
     */
    @NonNull
    private final TempTournamentPhaseRepository repository;

    /**
     * Mapper for converting TempTournamentPhase entities to models.
     */
    @NonNull
    private final TempTournamentPhaseMapper mapper;

    /**
     * Retrieves all TempTournamentPhase entities from the repository,
     * maps them to models, and returns them as a list.
     *
     * @return a list of all TempTournamentPhase models.
     */
    @Override
    public List<TempTournamentPhase> getAll() {
        return repository.findAll().stream()
                .map(mapper::toModel)
                .toList();
    }

    /**
     * Finds a TempTournamentPhase entity based on the provided tournament ID
     * and phase ID. Validates the input parameters, retrieves the entity from
     * the repository, maps it to a model, and returns it. If no entity is found, it
     * returns null.
     *
     * @param tournamentId the ID of the tournament to search for.
     * @param phaseId      the ID of the phase to search for.
     * @return the mapped TempTournamentPhase model, or null if not found.
     * @throws InvalidQueryParameterException if any of the parameters are invalid.
     */
    @Override
    public TempTournamentPhase findByParams(final UUID tournamentId, final UUID phaseId) {
        ParameterValidator.validateQueryParameter(tournamentId, NULL_SEASON_TOURNAMENT_ID);
        ParameterValidator.validateQueryParameter(phaseId, NULL_PHASE_ID);
        return repository.findByTournamentIdAndPhaseId(tournamentId, phaseId)
                .map(mapper::toModel)
                .orElse(null);
    }

    /**
     * Finds the previous TempTournamentPhase entity based on the provided tournament ID
     * and current phase ID. Validates the input parameters, retrieves the entity from
     * the repository, maps it to a model, and returns it. If no entity is found, it
     * returns null.
     *
     * @param tournamentId   the ID of the tournament to search for
     * @param currentPhaseId the ID of the current phase to search for the previous phase
     * @return the mapped TempTournamentPhase model, or null if not found
     * @throws InvalidQueryParameterException if any of the parameters are invalid
     */
    @Override
    public TempTournamentPhase findPrevious(final UUID tournamentId, final UUID currentPhaseId) {
        ParameterValidator.validateQueryParameter(tournamentId, NULL_SEASON_TOURNAMENT_ID);
        ParameterValidator.validateQueryParameter(currentPhaseId, NULL_PHASE_ID);
        return repository.findPreviousByTournamentIdAndPhaseId(tournamentId, currentPhaseId)
                .map(mapper::toModel)
                .orElse(null);
    }

}
