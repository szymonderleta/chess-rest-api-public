package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.game.save.GameSaveAward;
import pl.derleta.chess.mapper.game.save.GameSaveAwardMapper;
import pl.derleta.chess.repository.game.save.GameSaveAwardRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_PLAYER_ID;


/**
 * Service implementation of the {@link GameSaveAwardProvider} interface, responsible for
 * providing operations related to game save playerAwards.
 * This implementation interacts with the persistence layer through {@link GameSaveAwardRepository}
 * and maps entity objects to domain model objects using the {@link GameSaveAwardMapper}.
 * It encapsulates the business logic required to retrieve and process game save playerAwards.
 */
@Service
@RequiredArgsConstructor
public class GameSaveAwardProviderImpl implements GameSaveAwardProvider {

    @NonNull
    private final GameSaveAwardRepository repository;

    @NonNull
    private final GameSaveAwardMapper mapper;

    /**
     * Retrieves a list of GameSaveAward objects filtered by the specified game save ID and season ID.
     * Converts the data from entity objects to domain model objects before returning.
     *
     * @param gameSaveId the UUID of the game save to filter the playerAwards; must not be null
     * @param seasonId   the UUID of the season to filter the playerAwards; must not be null
     * @return a list of GameSaveAward instances matching the provided game save ID and season ID,
     * or an empty list if no records are found
     * @throws IllegalArgumentException if either gameSaveId or seasonId is null
     */
    @Override
    public List<GameSaveAward> findByGameSaveIdAndSeasonId(final UUID gameSaveId, final UUID seasonId) {
        ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, seasonId);
        var entities = repository.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);
        return entities.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves a list of unique GameSaveAward objects filtered by the specified game save ID and player ID.
     * Converts the data from entity objects to domain model objects before returning.
     *
     * @param gameSaveId the UUID of the game save to filter the awards; must not be null
     * @param playerId   the UUID of the player to filter the awards; must not be null
     * @return a list of unique GameSaveAward instances matching the provided game save ID and player ID,
     * or an empty list if no records are found
     * @throws IllegalArgumentException if either gameSaveId or playerId is null
     */
    @Override
    public List<GameSaveAward> findUniqueByGameSaveIdAndPlayerId(final UUID gameSaveId, final UUID playerId) {
        ParameterValidator.validateParametersGameSaveWithPlayer(gameSaveId, playerId);
        return repository.findUniqueByGameSaveIdAndPlayerId(gameSaveId, playerId)
                .stream()
                .map(mapper::toModel)
                .toList();
    }

    /**
     * Counts the number of distinct award IDs associated with the specified game save ID and player ID.
     *
     * @param gameSaveId the UUID of the game save to filter the awards; must not be null
     * @param playerId   the UUID of the player to filter the awards; must not be null
     * @return the count of distinct award IDs matching the provided game save ID and player ID
     * @throws IllegalArgumentException if either gameSaveId or playerId is null
     */
    @Override
    public int countDistinctAwardId(final UUID gameSaveId, final UUID playerId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        ParameterValidator.validateQueryParameter(playerId, NULL_GAME_SAVE_PLAYER_ID);
        return repository.countDistinctAwardId(gameSaveId, playerId);
    }

    /**
     * Retrieves a list of GameSaveAward objects filtered by the specified game save ID, season ID, and player ID.
     * Converts the data from entity objects to domain model objects before returning.
     *
     * @param gameSaveId       the UUID of the game save to filter the awards; must not be null
     * @param seasonId         the UUID of the season to filter the awards; must not be null
     * @param gameSavePlayerId the UUID of the player to filter the awards; must not be null
     * @return a list of GameSaveAward instances matching the provided game save ID, season ID, and player ID,
     * or an empty list if no records are found
     * @throws IllegalArgumentException if any of the provided parameters are null
     */
    @Override
    public List<GameSaveAward> findByGameSaveIdAndSeasonIdAndGameSavePlayerId(final UUID gameSaveId, final UUID seasonId, final UUID gameSavePlayerId) {
        ParameterValidator.validateParametersGameSaveWithSeason(gameSaveId, seasonId);
        ParameterValidator.validateQueryParameter(gameSavePlayerId, NULL_GAME_SAVE_PLAYER_ID);
        return repository.findByGameSaveIdAndSeasonIdAndGameSavePlayerId(gameSaveId, seasonId, gameSavePlayerId).stream()
                .map(mapper::toModel).toList();
    }

}
