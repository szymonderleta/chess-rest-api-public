package pl.derleta.chess.service.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.mapper.season.SeasonTournamentPhaseMapper;
import pl.derleta.chess.repository.season.SeasonTournamentPhaseRepository;
import pl.derleta.chess.util.ParameterValidator;
import pl.derleta.chess.util.StatusUtils;

import java.time.Month;
import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.*;


@Service
@RequiredArgsConstructor
public class SeasonTournamentPhaseProviderImpl implements SeasonTournamentPhaseProvider {

    @NonNull
    private final SeasonTournamentPhaseRepository repository;

    @NonNull
    private final SeasonTournamentPhaseMapper mapper;

    /**
     * Finds a {@code SeasonTournamentPhase} entity by its unique identifier.
     * If the entity is not found, the method returns {@code null}.
     *
     * @param id the unique identifier of the tournament phase to be retrieved
     * @return a {@code SeasonTournamentPhase} object corresponding to the specified ID,
     * or {@code null} if no matching entity is found
     * @throws IllegalArgumentException if the provided {@code id} is {@code null}
     */
    @Override
    public SeasonTournamentPhase findById(final UUID id) {
        ParameterValidator.validateQueryParameter(id, NULL_PHASE_ID);
        var entity = repository.findById(id).orElse(null);
        if (entity != null) return mapper.toModel(entity);
        return null;
    }

    /**
     * Retrieves a list of {@code SeasonTournamentPhase} entities associated with the given tournament ID.
     * If no entities are found, the method returns {@code null}.
     *
     * @param tournamentId the unique identifier of the tournament for which phases are to be retrieved
     * @return a list of {@code SeasonTournamentPhase} objects corresponding to the specified tournament ID,
     * or {@code null} if no matching entities are found
     * @throws IllegalArgumentException if the provided {@code tournamentId} is {@code null}
     */
    @Override
    public List<SeasonTournamentPhase> findByTournamentId(final UUID tournamentId) {
        ParameterValidator.validateQueryParameter(tournamentId, NULL_SEASON_TOURNAMENT_ID);
        var entities = repository.findByTournamentId(tournamentId);
        if (entities.isEmpty()) return null;
        return entities.stream().map(mapper::toModel).toList();
    }

    /**
     * Finds a list of unfinished {@code SeasonTournamentPhase} entities based on the specified game save and season IDs.
     * Unfinished phases are determined by their status, which must match predefined unfinished status identifiers.
     *
     * @param gameSaveId the unique identifier of the game save associated with the tournament phases
     * @param seasonId   the unique identifier of the season for which unfinished phases are to be retrieved
     * @return a list of {@code SeasonTournamentPhase} objects representing unfinished phases for the specified
     * game save and season, or an empty list if no such entities exist
     * @throws IllegalArgumentException if either {@code gameSaveId} or {@code seasonId} is {@code null}
     */
    @Override
    public List<SeasonTournamentPhase> findUnfinishedByGameSaveIdAndSeasonId(final UUID gameSaveId, final UUID seasonId) {
        ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, seasonId);
        var result = repository.findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, StatusUtils.UNFINISHED_STATUS_IDS);
        return result.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves a list of {@code SeasonTournamentPhase} entities associated with the specified game save ID and season ID.
     * If no entities are found, an empty list is returned.
     *
     * @param gameSaveId the unique identifier of the game save associated with the tournament phases
     * @param seasonId   the unique identifier of the season for which phases are to be retrieved
     * @return a list of {@code SeasonTournamentPhase} objects for the specified game save and season,
     * or an empty list if no matching entities are found
     * @throws IllegalArgumentException if either {@code gameSaveId} or {@code seasonId} is {@code null}
     */
    @Override
    public List<SeasonTournamentPhase> findByGameSaveIdAndSeasonId(final UUID gameSaveId, final UUID seasonId) {
        ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, seasonId);
        var result = repository.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);
        return result.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves a list of {@code SeasonTournamentPhase} entities that start in the specified month
     * for the given game save ID and season ID. If no entities are found, the method returns
     * an empty list.
     *
     * @param gameSaveId the unique identifier of the game save associated with the tournament phases
     * @param seasonId   the unique identifier of the season for which phases are to be retrieved
     * @param month      the month in which the phases start cannot be null
     * @return a list of {@code SeasonTournamentPhase} objects that start in the specified month,
     * or an empty list if no matching entities are found
     * @throws IllegalArgumentException if {@code gameSaveId}, {@code seasonId}, or {@code month} is {@code null}
     */
    @Override
    public List<SeasonTournamentPhase> findPhasesStartsInMonth(final UUID gameSaveId, final UUID seasonId, final Month month) {
        ParameterValidator.validateParametersGameSaveWithSeasonAndMonth(gameSaveId, seasonId, month);
        var result = repository.findPhasesStartsInMonth(gameSaveId, seasonId, month.getValue());
        return result.stream().map(mapper::toModel).toList();
    }

    /**
     * Finds the previous phase (phaseId - 1) within the same game save, season, and tournament
     * as the phase identified by the given currentPhaseId.
     *
     * @param currentPhaseId the unique identifier of the current phase; must not be null
     * @return the previous phase as a {@code SeasonTournamentPhase} object, or {@code null} if no previous phase exists
     * @throws IllegalArgumentException if the provided {@code currentPhaseId} is {@code null}
     */
    @Override
    public SeasonTournamentPhase findPreviousPhase(final UUID currentPhaseId) {
        ParameterValidator.validateQueryParameter(currentPhaseId, NULL_PHASE_ID);
        var entity = repository.findPreviousPhase(currentPhaseId).orElse(null);
        return entity != null ? mapper.toModel(entity) : null;
    }

    /**
     * Retrieves a list of unfinished {@code SeasonTournamentPhase} entities based on the specified game save ID
     * and tournament ID. Unfinished phases are determined by their status, which must match predefined unfinished
     * status identifiers.
     *
     * @param gameSaveId   the unique identifier of the game save associated with the tournament phases
     * @param tournamentId the unique identifier of the tournament for which unfinished phases are to be retrieved
     * @return a list of {@code SeasonTournamentPhase} objects representing unfinished phases for the specified
     * game save and tournament, or an empty list if no such entities exist
     * @throws IllegalArgumentException if either {@code gameSaveId} or {@code tournamentId} is {@code null}
     */
    @Override
    public List<SeasonTournamentPhase> findUnfinishedByGameSaveIdAndTournamentId(final UUID gameSaveId, final UUID tournamentId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        ParameterValidator.validateQueryParameter(tournamentId, NULL_SEASON_TOURNAMENT_ID);
        var result = repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, StatusUtils.UNFINISHED_STATUS_IDS);
        return result.stream().map(mapper::toModel).toList();
    }

}
