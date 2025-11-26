package pl.derleta.chess.service.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.mapper.season.SeasonPhaseGroupMapper;
import pl.derleta.chess.repository.season.SeasonPhaseGroupRepository;
import pl.derleta.chess.util.ParameterValidator;
import pl.derleta.chess.util.StatusUtils;

import java.time.Month;
import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.*;


/**
 * Implementation of the SeasonPhaseGroupProvider interface, responsible for providing
 * business logic and operations for managing season phase groups. Utilizes the
 * SeasonPhaseGroupRepository for data access and the SeasonPhaseGroupMapper
 * for mapping between entity and model representations.
 * <p>
 * This class provides methods to retrieve and process season phase groups based
 * on various criteria.
 */
@Service
@RequiredArgsConstructor
public class SeasonPhaseGroupProviderImpl implements SeasonPhaseGroupProvider {

    @NonNull
    private final SeasonPhaseGroupRepository repository;

    @NonNull
    private final SeasonPhaseGroupMapper mapper;

    /**
     * Retrieves a list of SeasonPhaseGroup objects associated with the specified phase ID.
     * Validates the provided phase ID to ensure it is not null before performing the query.
     *
     * @param phaseId the unique identifier of the phase for which the groups will be retrieved
     * @return a list of SeasonPhaseGroup objects mapped from the repository entities,
     * or null if no entities are found for the specified phase ID
     */
    @Override
    public List<SeasonPhaseGroup> findByPhaseId(final UUID phaseId) {
        ParameterValidator.validateQueryParameter(phaseId, NULL_PHASE_ID);
        var entities = repository.findByPhaseId(phaseId);
        if (entities.isEmpty()) return null;
        return entities.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves a list of unfinished SeasonPhaseGroup objects associated with the specified game save ID and season ID.
     * Validates the provided parameters to ensure they are not null before performing the query.
     *
     * @param gameSaveId the unique identifier of the game save for which the season phase groups will be retrieved
     * @param seasonId   the unique identifier of the season for which the phase groups will be retrieved
     * @return a list of unfinished SeasonPhaseGroup objects mapped from the repository entities
     */
    @Override
    public List<SeasonPhaseGroup> findUnfinishedByGameSaveIdAndSeasonId(final UUID gameSaveId, final UUID seasonId) {
        ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, seasonId);
        var result = repository.findByGameSaveIdAndSeasonIdAndStatusContains(gameSaveId, seasonId, StatusUtils.UNFINISHED_STATUS_IDS);
        return result.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves a list of SeasonPhaseGroup objects that start in the specified month, associated
     * with the provided game save ID and season ID. Validates the provided parameters
     * to ensure they are not null before performing the query.
     *
     * @param gameSaveId the unique identifier of the game save for which the season phase groups will be retrieved
     * @param seasonId   the unique identifier of the season for which the phase groups will be retrieved
     * @param month      the month in which the groups start, used as a
     */
    @Override
    public List<SeasonPhaseGroup> findGroupsStartsInMonth(final UUID gameSaveId, final UUID seasonId, final Month month) {
        ParameterValidator.validateParametersGameSaveWithSeasonAndMonth(gameSaveId, seasonId, month);
        var result = repository.findGroupsStartsInMonth(gameSaveId, seasonId, month.getValue());
        return result.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves a list of unfinished {@code SeasonPhaseGroup} entities based on the specified game save ID
     * and tournament ID. Unfinished groups are determined by their status, which must match predefined
     * unfinished status identifiers.
     *
     * @param gameSaveId   the unique identifier of the game save associated with the phase groups
     * @param tournamentId the unique identifier of the tournament for which unfinished groups are to be retrieved
     * @return a list of {@code SeasonPhaseGroup} objects representing unfinished groups for the specified
     * game save and tournament, or an empty list if no such entities exist
     * @throws IllegalArgumentException if either {@code gameSaveId} or {@code tournamentId} is {@code null}
     */
    @Override
    public List<SeasonPhaseGroup> findUnfinishedByGameSaveIdAndTournamentId(final UUID gameSaveId, final UUID tournamentId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        ParameterValidator.validateQueryParameter(tournamentId, NULL_SEASON_TOURNAMENT_ID);
        var result = repository.findByGameSaveIdAndTournamentIdAndStatusContains(gameSaveId, tournamentId, StatusUtils.UNFINISHED_STATUS_IDS);
        return result.stream().map(mapper::toModel).toList();
    }

}
