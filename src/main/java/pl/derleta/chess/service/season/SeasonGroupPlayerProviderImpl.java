package pl.derleta.chess.service.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.season.SeasonGroupPlayerMapper;
import pl.derleta.chess.repository.season.SeasonGroupPlayerRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.util.List;
import java.util.UUID;

import static org.aspectj.weaver.Dump.NULL_OR_EMPTY;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.*;


/**
 * Service implementation for providing SeasonGroupPlayer entities.
 * This class is annotated with @Service to indicate that it is a Spring-managed service component.
 * It uses constructor-based dependency injection, as indicated by the @RequiredArgsConstructor annotation.
 */
@Service
@RequiredArgsConstructor
public class SeasonGroupPlayerProviderImpl implements SeasonGroupPlayerProvider {

    @NonNull
    private final SeasonGroupPlayerRepository repository;

    @NonNull
    private final SeasonGroupPlayerMapper mapper;

    /**
     * Retrieves a list of SeasonGroupPlayer entities based on the provided group ID.
     *
     * @param groupId the unique identifier of the group; must not be null
     * @return a list of SeasonGroupPlayer entities mapped to their model representation;
     * returns an empty list if no entities are found
     * @throws InvalidQueryParameterException if the groupId is null
     */
    @Override
    public List<SeasonGroupPlayer> findByGroupId(final UUID groupId) {
        ParameterValidator.validateQueryParameter(groupId, NULL_GROUP_ID);
        var entities = repository.findByGroupId(groupId);
        if (entities.isEmpty()) return List.of();
        return entities.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves a list of SeasonGroupPlayer entities based on the provided game save ID,
     * season ID, and tournament ID.
     *
     * @param gameSaveId       the unique identifier of the game save; must not be null
     * @param gameSaveSeasonId the unique identifier of the game save season; must not be null
     * @param tournamentId     the ID of the tournament; must not be null
     * @return a list of SeasonGroupPlayer entities mapped to their model representation;
     * returns an empty list if no entities are found
     * @throws InvalidQueryParameterException if any of the parameters are invalid
     */
    @Override
    public List<SeasonGroupPlayer> findAllByGameSaveIdAndSeasonIdAndTournamentId(final UUID gameSaveId,
                                                                                 final UUID gameSaveSeasonId,
                                                                                 final Integer tournamentId) {
        ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, gameSaveSeasonId);
        ParameterValidator.validateQueryParameter(tournamentId, NULL_SEASON_TOURNAMENT_ID);
        var result = repository.findAllByGameSaveIdAndSeasonIdAndTournamentId(gameSaveId, gameSaveSeasonId, tournamentId);
        if (result.isEmpty()) return List.of();
        return result.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves a list of SeasonGroupPlayer entities based on the provided game save ID,
     * season ID, tournament ID, and a list of phase IDs.
     *
     * @param gameSaveId       the unique identifier of the game save; must not be null
     * @param gameSaveSeasonId the unique identifier of the game save season; must not be null
     * @param tournamentId     the ID of the tournament; must not be null
     * @param phaseIds         a list of phase IDs to filter the results; must not be null
     * @return a list of SeasonGroupPlayer entities mapped to their model representation;
     * returns an empty list if no entities are found
     * @throws InvalidQueryParameterException if any of the parameters are invalid
     */
    @Override
    public List<SeasonGroupPlayer> findAllByParamsWithPhaseIds(final UUID gameSaveId,
                                                               final UUID gameSaveSeasonId,
                                                               final Integer tournamentId,
                                                               final List<Integer> phaseIds) {
        ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, gameSaveSeasonId);
        ParameterValidator.validateQueryParameter(tournamentId, NULL_SEASON_TOURNAMENT_ID);
        var result = repository.findAllByParamsWithPhaseIds(gameSaveId, gameSaveSeasonId, tournamentId, phaseIds);
        if (result.isEmpty()) return List.of();
        return result.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves a list of SeasonGroupPlayer entities associated with the specified phase ID.
     * The entities are mapped to their model representation.
     *
     * @param phaseId the unique identifier of the phase; must not be null
     * @return a list of SeasonGroupPlayer objects mapped from the entities;
     * returns an empty list if no entities are found
     * @throws InvalidQueryParameterException if the provided phaseId is null
     */
    @Override
    public List<SeasonGroupPlayer> findAllByPhaseId(final UUID phaseId) {
        ParameterValidator.validateQueryParameter(phaseId, NULL_PHASE_ID);
        return repository.findAllByPhaseId(phaseId).stream()
                .map(mapper::toModel)
                .toList();
    }

    /**
     * Retrieves a list of SeasonGroupPlayer entities based on the provided tournament ID
     * and a list of phase IDs. The entities are mapped to their model representation.
     *
     * @param tournamentId the unique identifier of the tournament; must not be null
     * @param phaseIds     a list of phase IDs to filter the results; must not be null or empty
     * @return a list of SeasonGroupPlayer objects mapped from the entities;
     * returns an empty list if no entities are found
     * @throws InvalidQueryParameterException if the tournamentId or phaseIds are invalid
     */
    @Override
    public List<SeasonGroupPlayer> findByTournamentIdAndContainsPhases(final UUID tournamentId, final List<Integer> phaseIds) {
        ParameterValidator.validateQueryParameter(tournamentId, NULL_SEASON_TOURNAMENT_ID);
        ParameterValidator.validateQueryParameter(phaseIds, NULL_OR_EMPTY);
        int[] phaseIdsArray = phaseIds.stream().mapToInt(Integer::intValue).toArray();
        var result = repository.findByTournamentIdAndContainsPhaseIds(tournamentId, phaseIdsArray);
        return result.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves the tournament result for a specific player in a given tournament.
     * Validates the input parameters before querying the repository.
     * If a result is found, it is mapped to the SeasonGroupPlayer model; otherwise, null is returned.
     *
     * @param seasonTournamentId the unique identifier of the tournament; must not be null
     * @param gameSavePlayerId   the unique identifier of the player; must not be null
     * @return the mapped SeasonGroupPlayer model if a result is found, or null if no result is found
     * @throws InvalidQueryParameterException if any of the input parameters are invalid
     */
    @Override
    public SeasonGroupPlayer findTournamentResultForPlayer(final UUID seasonTournamentId, final UUID gameSavePlayerId) {
        ParameterValidator.validateQueryParameter(seasonTournamentId, NULL_SEASON_TOURNAMENT_ID);
        ParameterValidator.validateQueryParameter(gameSavePlayerId, NULL_GAME_SAVE_PLAYER_ID);
        var result = repository.findTournamentResultForPlayer(seasonTournamentId, gameSavePlayerId);
        return result.map(mapper::toModel).orElse(null);
    }

    /**
     * Retrieves a list of SeasonGroupPlayer entities based on the provided tournament ID.
     * Validates the input parameter before querying the repository.
     * If results are found, they are mapped to their model representation; otherwise, an empty list is returned.
     *
     * @param seasonTournamentId the unique identifier of the tournament; must not be null
     * @return a list of SeasonGroupPlayer objects mapped from the entities;
     * returns an empty list if no entities are found
     * @throws InvalidQueryParameterException if the seasonTournamentId is null
     */
    @Override
    public List<SeasonGroupPlayer> findAllByTournamentId(final UUID seasonTournamentId) {
        ParameterValidator.validateQueryParameter(seasonTournamentId, NULL_SEASON_TOURNAMENT_ID);
        var result = repository.findAllByTournamentId(seasonTournamentId);
        if (!result.isEmpty()) return result.stream().map(mapper::toModel).toList();
        return List.of();
    }

    /**
     * Retrieves a list of SeasonGroupPlayer entities for a given tournament ID
     * where the players are Swiss winners. Validates the input parameter before
     * querying the repository. If results are found, they are mapped to their
     * model representation; otherwise, an empty list is returned.
     *
     * @param seasonTournamentId the unique identifier of the tournament; must not be null
     * @return a list of SeasonGroupPlayer objects mapped from the entities;
     * returns an empty list if no entities are found
     * @throws InvalidQueryParameterException if the seasonTournamentId is null
     */
    @Override
    public List<SeasonGroupPlayer> findSwissWinners(final UUID seasonTournamentId) {
        ParameterValidator.validateQueryParameter(seasonTournamentId, NULL_SEASON_TOURNAMENT_ID);
        var result = repository.findSwissWinners(seasonTournamentId);
        if (!result.isEmpty()) return result.stream().map(mapper::toModel).toList();
        return List.of();
    }

    /**
     * Retrieves the top player(s) for a given tournament based on the highest phase ID.
     * Validates the input parameter before querying the repository.
     * If results are found, they are mapped to their model representation; otherwise, an empty list is returned.
     *
     * @param seasonTournamentId the unique identifier of the tournament; must not be null
     * @return a list of SeasonGroupPlayer objects mapped from the entities;
     * returns an empty list if no entities are found
     * @throws InvalidQueryParameterException if the seasonTournamentId is null
     */
    @Override
    public List<SeasonGroupPlayer> findTopPlayer(final UUID seasonTournamentId) {
        ParameterValidator.validateQueryParameter(seasonTournamentId, NULL_SEASON_TOURNAMENT_ID);
        var result = repository.findTopPlayerWithHighestPhase(seasonTournamentId);
        if (!result.isEmpty()) return result.stream().map(mapper::toModel).toList();
        return List.of();
    }
}
