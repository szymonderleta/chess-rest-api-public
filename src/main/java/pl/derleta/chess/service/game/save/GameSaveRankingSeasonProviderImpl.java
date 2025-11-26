package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingSeasonEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.mapper.game.save.GameSaveRankingSeasonMapper;
import pl.derleta.chess.repository.game.save.GameSaveRankingSeasonRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_RANKING_ID;


/**
 * Implementation of the {@link GameSaveRankingSeasonProvider} interface
 * responsible for providing operations related to game save ranking seasons.
 * <p>
 * This service interacts with the data repository and mapping components
 * to retrieve and process ranking season information for a specific game save.
 */
@Service
@RequiredArgsConstructor
public class GameSaveRankingSeasonProviderImpl implements GameSaveRankingSeasonProvider {

    private final GameSaveRankingSeasonRepository repository;
    private final GameSaveRankingSeasonMapper mapper;

    /**
     * Retrieves a paginated list of ranking seasons for a specific game save and ranking.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param rankingId  the unique identifier of the ranking
     * @param page       the zero-based page index to retrieve
     * @param size       the size of the page to retrieve
     * @return a paginated list of ranking seasons for the specified game save and ranking
     * @throws pl.derleta.chess.exceptions.InvalidQueryParameterException if one or more parameters are invalid
     */
    @Override
    public Page<GameSaveRankingSeason> findPageByGameSaveIdAndRankingId(final UUID gameSaveId, final Integer rankingId, final Integer page, final Integer size) {
        ParameterValidator.validateParameters(gameSaveId, rankingId, page, size);

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("position").ascending()
                .and(Sort.by("points").descending()));

        Page<GameSaveRankingSeasonEntity> result = repository.findPageByGameSaveIdAndRankingId(gameSaveId, rankingId, pageRequest);

        return result.map(mapper::toModel);
    }

    /**
     * Finds the last recorded ranking season for a specific game save and player.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param playerId   the unique identifier of the player
     * @return the last ranking season entry for the specified game save and player,
     * or null if no such entry exists
     * @throws pl.derleta.chess.exceptions.InvalidQueryParameterException if the provided parameters are invalid
     */
    @Override
    public GameSaveRankingSeason findLastByGameSaveIdAndPlayerId(final UUID gameSaveId, final UUID playerId) {
        ParameterValidator.validateParametersGameSaveWithPlayer(gameSaveId, playerId);
        return repository.findLastByGameSaveIdAndPlayerId(gameSaveId, playerId)
                .map(mapper::toModel)
                .orElse(null);
    }

    /**
     * Retrieves the top players in a specific game save and ranking starting from a given position.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param rankingId  the unique identifier of the ranking
     * @param position   the minimum ranking position to retrieve the top players from
     * @return a list of top players in the specified game save and ranking starting from the given position
     * @throws pl.derleta.chess.exceptions.InvalidQueryParameterException if the provided parameters are invalid
     */
    @Override
    public List<GameSaveRankingSeason> findTopPlayers(final UUID gameSaveId, final Integer rankingId, final Integer position) {
        ParameterValidator.validateParametersWithRankingIdAndPosition(gameSaveId, rankingId, position);
        return repository.findByGameSaveIdAndRankingIdAndMinPosition(gameSaveId, rankingId, position)
                .stream()
                .map(mapper::toModel)
                .toList();
    }


    /**
     * Retrieves the ranking details of a player for a specific game save and ranking.
     *
     * @param gameSaveId       the unique identifier of the game save
     * @param rankingId        the unique identifier of the ranking
     * @param gameSavePlayerId the unique identifier of the player in the game save
     * @return the ranking details of the player in the specified game save and ranking
     * @throws pl.derleta.chess.exceptions.InvalidQueryParameterException if the provided parameters are invalid
     */
    @Override
    public GameSaveRankingSeason findPlayerRankingByGameSaveIdAndRankingId(final UUID gameSaveId, final Integer rankingId, final UUID gameSavePlayerId) {
        ParameterValidator.validateParametersGameSaveWithPlayer(gameSaveId, gameSavePlayerId);
        ParameterValidator.validateQueryParameter(rankingId, NULL_RANKING_ID);
        var entity = repository.findPlayerRankingByGameSaveIdAndRankingId(gameSaveId, rankingId, gameSavePlayerId).orElseThrow();
        return mapper.toModel(entity);
    }

    /**
     * Finds the best players for the specified number of distinct nationalities
     * based on their ranking positions in a given game save and ranking.
     *
     * @param gameSaveId         the unique identifier of the game save
     * @param rankingId          the unique identifier of the ranking
     * @param nationalitiesCount the number of nationalities for which the best players should be retrieved
     * @return a list of the best-ranked players across the specified number of nationalities
     */
    @Override
    public List<GameSaveRankingSeason> findBestNationalityPlayers(final UUID gameSaveId, final Integer rankingId, final int nationalitiesCount) {
        ParameterValidator.validateParameters(gameSaveId, rankingId, 1, nationalitiesCount);
        var entities = repository.findAllByGameSaveIdAndRankingIdOrderByNationalityAndPosition(gameSaveId, rankingId);

        Map<Integer, GameSaveRankingSeasonEntity> bestPlayersByNationality = new LinkedHashMap<>();
        for (var entity : entities) {
            var nationalityId = entity.getGameSavePlayer().getNationality().getId();
            if (!bestPlayersByNationality.containsKey(nationalityId)) {
                bestPlayersByNationality.put(nationalityId, entity);
                if (bestPlayersByNationality.size() >= nationalitiesCount) {
                    break;
                }
            }
        }

        return bestPlayersByNationality.values().stream()
                .map(mapper::toModel)
                .toList();
    }

    /**
     * Retrieves a list of ranking seasons for a specific game save.
     * <p>
     * This method validates the provided game save ID, queries the repository
     * for matching entities, and maps the results to their corresponding model objects.
     * If no entities are found, an empty list is returned.
     *
     * @param gameSaveId the unique identifier of the game save
     * @return a list of ranking seasons for the specified game save, or an empty list if none are found
     * @throws pl.derleta.chess.exceptions.InvalidQueryParameterException if the provided game save ID is null
     */
    @Override
    public List<GameSaveRankingSeason> findAllByGameSaveId(final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        var result = repository.findAllByGameSaveId(gameSaveId);
        if (result.isEmpty()) return List.of();
        return result.stream().map(mapper::toModel).toList();
    }

}
