package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.mapper.game.save.GameSaveMedalMapper;
import pl.derleta.chess.repository.game.save.GameSaveMedalRepository;
import pl.derleta.chess.util.ParameterValidator;
import pl.derleta.chess.util.tournament.MedalUtils;

import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_PLAYER_ID;


/**
 * Implementation of the GameSaveMedalProvider interface, providing methods to retrieve
 * GameSaveMedal entities based on various criteria such as game save ID, season ID, player information,
 * or tournament IDs. The class validates the input parameters before executing repository queries.
 * Uses a repository for data access and a mapper to convert entities to the domain model.
 * Marked as a Spring service for dependency injection.
 */
@Service
@RequiredArgsConstructor
public class GameSaveMedalProviderImpl implements GameSaveMedalProvider {

    @NonNull
    private final GameSaveMedalRepository repository;

    @NonNull
    private final GameSaveMedalMapper mapper;

    /**
     * Retrieves a list of GameSaveMedal entities based on the provided game save ID, season ID,
     * and game save player ID. Validates the input parameters before querying the repository.
     *
     * @param gameSaveId       the unique identifier of the game save; must not be null
     * @param seasonId         the unique identifier of the season; must not be null
     * @param gameSavePlayerId the unique identifier of the game save player; must not be null
     * @return a list of GameSaveMedal objects that match the specified criteria; an empty list if
     * no matching entities are found
     */
    @Override
    public List<GameSaveMedal> findByGameSaveIdAndSeasonIdAndGameSavePlayerId(final UUID gameSaveId, final UUID seasonId, final UUID gameSavePlayerId) {
        ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, seasonId);
        ParameterValidator.validateQueryParameter(gameSavePlayerId, NULL_GAME_SAVE_PLAYER_ID);
        return repository.findByGameSaveIdAndSeasonIdAndPlayerId(gameSaveId, seasonId, gameSavePlayerId).stream()
                .map(mapper::toModel).toList();
    }

    /**
     * Retrieves a list of GameSaveMedal entities based on the given game save ID, season ID,
     * and a list of tournament IDs. Validates the game save ID and season ID before performing
     * the query. Returns an empty list if the tournament ID list is empty.
     *
     * @param gameSaveId    the unique identifier of the game save; must not be null
     * @param seasonId      the unique identifier of the season; must not be null
     * @param tournamentIds a list of tournament IDs to filter by; must not be null or empty
     * @return a list of GameSaveMedal objects that match the specified criteria;
     * an empty list if no matching entities are found or if the tournament ID list is empty
     */
    @Override
    public List<GameSaveMedal> findByGameSaveIdAndSeasonIdAndTournamentIds(final UUID gameSaveId, final UUID seasonId, final List<Integer> tournamentIds) {
        ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, seasonId);
        if (tournamentIds.isEmpty()) return List.of();
        return repository.findByGameSaveIdAndSeasonIdAndTournamentIds(gameSaveId, seasonId, tournamentIds)
                .stream()
                .map(mapper::toModel).toList();
    }

    /**
     * Retrieves a list of GameSaveMedal objects based on the provided game save ID, player ID, and year.
     * Validates the input parameters before querying the repository.
     * Converts the retrieved entities to domain models using the mapper.
     *
     * @param gameSaveId the unique identifier of the game save; must not be null
     * @param playerId   the unique identifier of the player; must not be null
     * @param year       the year associated with the game save; must be a valid year
     * @return a list of GameSaveMedal objects that match the specified criteria;
     * an empty list if no matching entities are found
     */
    @Override
    public List<GameSaveMedal> findByGameSaveIdAndPlayerIdAndYear(final UUID gameSaveId, final UUID playerId, final int year) {
        ParameterValidator.validateParametersGameSaveWithPlayer(gameSaveId, playerId);
        return repository.findByGameSaveIdAndPlayerIdAndYear(gameSaveId, playerId, year)
                .stream()
                .map(mapper::toModel).toList();
    }

    /**
     * Retrieves a list of GameSaveMedal objects for players who have the maximum number of gold trophies
     * in a specific game save and season. Validates the input parameters before querying the repository.
     * Converts the retrieved entities to domain models using the mapper.
     *
     * @param gameSaveId the unique identifier of the game save; must not be null
     * @param seasonId   the unique identifier of the season; must not be null
     * @return a list of GameSaveMedal objects representing all medals of the top gold medal owners;
     * an empty list if no matching entities are found
     */
    @Override
    public List<GameSaveMedal> getAchievementCandidates(final UUID gameSaveId, final UUID seasonId) {
        ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, seasonId);
        return repository.findAllMedalsFromTopMedalOwnersInSeason(gameSaveId, seasonId, MedalUtils.GOLD_TROPHY_ID)
                .stream()
                .map(mapper::toModel).toList();
    }
}
