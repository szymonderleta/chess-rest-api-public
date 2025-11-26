package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.game.save.GameSavePlayerMapper;
import pl.derleta.chess.repository.game.save.GameSavePlayerRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_PLAYER_ID;


/**
 * Service implementation for updating and creating game save players.
 * This class provides methods to create human and CPU players for a specific game save.
 */
@Service
@RequiredArgsConstructor
public class GameSavePlayerProviderImpl implements GameSavePlayerProvider {

    @NonNull
    private final GameSavePlayerRepository repository;

    @NonNull
    private final GameSavePlayerMapper mapper;

    /**
     * Retrieves a list of GameSavePlayer objects associated with the specified game save ID.
     *
     * @param gameSaveId the unique identifier of the game save; must not be null
     * @return a list of GameSavePlayer objects mapped from the corresponding entities
     * @throws InvalidQueryParameterException if the gameSaveId is null
     */
    @Override
    public List<GameSavePlayer> findByGameSave(final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        var entities = repository.findAllByGameSaveId(gameSaveId);
        return entities.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves a specific GameSavePlayer object based on the game save ID and player ID.
     *
     * @param gameSaveId       the unique identifier of the game save; must not be null
     * @param gameSavePlayerId the unique identifier of the game save player; must not be null
     * @return the GameSavePlayer object mapped from the corresponding entity, or null if not found
     * @throws InvalidQueryParameterException if either gameSaveId or gameSavePlayerId is null
     */
    @Override
    public GameSavePlayer findByGameSaveAndPlayerId(final UUID gameSaveId, final UUID gameSavePlayerId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        ParameterValidator.validateQueryParameter(gameSavePlayerId, NULL_GAME_SAVE_PLAYER_ID);
        var result = repository.findByGameSaveIdAndPlayerId(gameSaveId, gameSavePlayerId).orElse(null);
        if (result == null) return null;
        return mapper.toModel(result);
    }
}
