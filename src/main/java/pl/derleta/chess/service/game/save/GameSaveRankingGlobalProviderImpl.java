package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingGlobalEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.mapper.game.save.GameSaveRankingGlobalMapper;
import pl.derleta.chess.repository.game.save.GameSaveRankingGlobalRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;


/**
 * Service implementation for providing global game save rankings.
 * This class interacts with the repository to retrieve and manage
 * `GameSaveRankingGlobal` data and uses a mapper to convert entities to models.
 */
@Service
@RequiredArgsConstructor
public class GameSaveRankingGlobalProviderImpl implements GameSaveRankingGlobalProvider {

    private final GameSaveRankingGlobalRepository repository;
    private final GameSaveRankingGlobalMapper mapper;

    /**
     * Retrieves a paginated list of `GameSaveRankingGlobal` objects for a given game save ID.
     * The results are sorted by position in ascending order and points in descending order.
     *
     * @param gameSaveId the unique identifier of the game save; must not be null
     * @param page       the page number to retrieve; must not be null
     * @param size       the number of items per page; must not be null
     * @return a paginated list of `GameSaveRankingGlobal` objects
     * @throws IllegalArgumentException if any of the parameters are invalid
     */
    @Override
    public Page<GameSaveRankingGlobal> findPageByGameSaveId(final UUID gameSaveId, final Integer page, final Integer size) {
        ParameterValidator.validateParameters(gameSaveId, page, size);

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("position").ascending()
                .and(Sort.by("points").descending()));

        Page<GameSaveRankingGlobalEntity> result = repository.findPageByGameSaveId(gameSaveId, pageRequest);

        return result.map(mapper::toModel);
    }

    /**
     * Retrieves a `GameSaveRankingGlobal` object for a given game save ID and player ID.
     *
     * @param gameSaveId the unique identifier of the game save; must not be null
     * @param playerId   the unique identifier of the player; must not be null
     * @return the `GameSaveRankingGlobal` object, or `null` if no matching record is found
     * @throws IllegalArgumentException if any of the parameters are invalid
     */
    @Override
    public GameSaveRankingGlobal findByGameSaveIdAndPlayerId(final UUID gameSaveId, final UUID playerId) {
        ParameterValidator.validateParametersGameSaveWithPlayer(gameSaveId, playerId);
        return repository.findByGameSaveIdAndPlayerId(gameSaveId, playerId)
                .map(mapper::toModel)
                .orElse(null);
    }

    /**
     * Retrieves a list of all `GameSaveRankingGlobal` objects for a given game save ID.
     *
     * @param gameSaveId the unique identifier of the game save; must not be null
     * @return a list of `GameSaveRankingGlobal` objects, or an empty list if no matching records are found
     * @throws IllegalArgumentException if the game save ID is invalid
     */
    @Override
    public List<GameSaveRankingGlobal> findAllByGameSaveId(final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        var result = repository.findAllByGameSaveId(gameSaveId);
        if (result.isEmpty()) return List.of();
        return result.stream().map(mapper::toModel).toList();
    }

}
