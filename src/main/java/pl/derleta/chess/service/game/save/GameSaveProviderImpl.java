package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;
import pl.derleta.chess.repository.game.save.GameSaveRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_PLAYER_ID;


/**
 * Implementation of the {@code GameSaveProvider} interface that provides methods
 * for retrieving game save data. This class interacts with the {@code GameSaveRepository}
 * to access persistent game save entities and uses a {@code GameSaveMapper} to map
 * these entities to their corresponding domain models.
 * <p>
 * This implementation ensures that data retrieval operations are efficient and
 * properly use application-defined mapping logic to convert entities into reusable
 * domain models.
 * <p>
 * Dependencies are injected via constructor to comply with dependency injection
 * principles and to facilitate testing.
 */
@Service
@RequiredArgsConstructor
public class GameSaveProviderImpl implements GameSaveProvider {

    @NonNull
    private final GameSaveRepository repository;

    @NonNull
    private final GameSaveMapper mapper;

    /**
     * Retrieves the most recently updated game save for the specified player ID.
     * This method uses the repository to fetch the latest game save entity,
     * maps it to the domain model, and returns the result.
     *
     * @param playerId the ID of the player whose latest game save is being retrieved
     *                 (must not be null or negative).
     * @return the latest {@code GameSave} for the given player ID, or {@code null} if no save exists.
     */
    @Override
    public GameSave getLatest(final Long playerId) {
        if (playerId <= 0) throw new IllegalArgumentException("Player ID must be positive");
        return repository.findFirstByPlayerIdOrderByUpdatedAtDesc(playerId)
                .map(mapper::toModel)
                .orElse(null);

    }

    /**
     * Retrieves a game save by its unique identifier.
     * This method validates the provided identifier, queries the repository
     * for the corresponding game save entity, maps it to the domain model,
     * and returns the result.
     *
     * @param gameSaveId the unique identifier of the game save to retrieve; must not be null
     * @return the corresponding {@code GameSave} if found, or {@code null} if no game save exists
     */
    @Override
    public GameSave getById(final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        return repository.findById(gameSaveId)
                .map(mapper::toModel)
                .orElse(null);
    }

    /**
     * Retrieves all game saves associated with the specified user ID.
     * This method validates the provided user ID, queries the repository
     * for all corresponding game save entities sorted by their update timestamp
     * in descending order, maps those entities to domain models, and returns the results.
     *
     * @param userId the ID of the user whose game saves are to be retrieved; must not be null
     *               and must pass validation.
     * @return a list of {@code GameSave} objects associated with the specified user ID,
     * sorted by their last update timestamp in descending order.
     */
    @Override
    public List<GameSave> findAllByUserId(final Long userId) {
        ParameterValidator.validateQueryParameter(userId, NULL_PLAYER_ID);
        return repository.findAllByPlayerIdOrderByUpdatedAtDesc(userId)
                .stream()
                .map(mapper::toModel)
                .toList();
    }

    /**
     * Retrieves a game save by its unique identifier.
     * This method queries the repository for the game save entity
     * corresponding to the provided UUID, maps it to the domain model,
     * and returns the result. If no entity is found, it returns {@code null}.
     *
     * @param uuid the unique identifier of the game save to retrieve; must not be null
     * @return the corresponding {@code GameSave} if found, or {@code null} if no game save exists
     */
    @Override
    public GameSave findById(final UUID uuid) {
        return repository.findById(uuid)
                .map(mapper::toModel)
                .orElse(null);
    }
}
