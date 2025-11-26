package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingGlobalEntity;
import pl.derleta.chess.domain.entity.temp.TempGlobalRankingEntity;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.mapper.game.save.GameSavePlayerMapper;
import pl.derleta.chess.mapper.game.save.GameSaveRankingGlobalMapper;
import pl.derleta.chess.repository.game.save.GameSaveRankingGlobalRepository;
import pl.derleta.chess.repository.temp.TempGlobalRankingRepository;
import pl.derleta.chess.util.UuidUtils;
import pl.derleta.chess.util.factory.GameSaveRankingGlobalEntityFactory;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * Service implementation for updating and saving global game save rankings.
 * This class provides methods for saving and creating global ranking entities
 * for game save players.
 */
@Service
@RequiredArgsConstructor
public class GameSaveRankingGlobalUpdaterImpl implements GameSaveRankingGlobalUpdater {

    private final GameSaveRankingGlobalRepository repository;

    private final TempGlobalRankingRepository tempGlobalRankingRepository;

    private final GameSavePlayerMapper playerMapper;

    private final GameSaveRankingGlobalMapper mapper;

    /**
     * Saves a single `GameSaveRankingGlobalEntity` to the repository and maps it to its domain model.
     *
     * @param data the `GameSaveRankingGlobalEntity` to be saved
     * @return the saved `GameSaveRankingGlobal` domain model
     */
    @Override
    public GameSaveRankingGlobal save(final GameSaveRankingGlobalEntity data) {
        var result = repository.save(data);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of `GameSaveRankingGlobalEntity` objects to the repository and maps them to their domain models.
     *
     * @param data a collection of `GameSaveRankingGlobalEntity` objects to be saved
     * @return a collection of saved `GameSaveRankingGlobal` domain models
     */
    @Override
    public Collection<GameSaveRankingGlobal> saveAll(final Collection<GameSaveRankingGlobalEntity> data) {
        var result = repository.saveAll(data);
        return result.stream().map(mapper::toModel).toList();
    }

    /**
     * Creates and returns the global ranking for a human player based on the provided game save players
     * and the player's unique identifier. This method retrieves temporary global rankings, maps them to
     * entities, and saves the results to the repository.
     *
     * @param gameSavePlayers A list of {@link GameSavePlayer} representing the players involved in the game save.
     * @param playerId        The {@link UUID} of the human player whose global ranking is to be created.
     * @return A {@link GameSaveRankingGlobal} object representing the global ranking of the specified human player.
     * @throws NoSuchElementException if the human player's global ranking entity cannot be found after saving.
     */
    @Override
    public GameSaveRankingGlobal createAndReturnHumanGlobalRanking(final List<GameSavePlayer> gameSavePlayers, final UUID playerId) {
        var tempGlobalRankingMap = tempGlobalRankingRepository.findAll()
                .stream()
                .collect(Collectors.toMap(TempGlobalRankingEntity::getPlayerId, Function.identity()));

        var entities = createAndReturnGlobalRanking(gameSavePlayers, tempGlobalRankingMap, playerId);

        var result = repository.saveAll(entities);
        return mapper.toModel(
                result.stream()
                        .filter(e -> e.getGameSavePlayer().getId().equals(playerId))
                        .findFirst()
                        .orElseThrow()
        );
    }

    /**
     * Creates and returns a list of global ranking entities based on the provided game save players,
     * a map of temporary global rankings, and the ID of the human player.
     *
     * @param gameSavePlayers      A list of players involved in the game save.
     * @param tempGlobalRankingMap A map of temporary global rankings, keyed by player IDs.
     * @param gameSavePlayerId     The UUID of the human player to be excluded from the initial processing.
     * @return A list of {@link GameSaveRankingGlobalEntity} representing the global rankings.
     */
    private List<GameSaveRankingGlobalEntity> createAndReturnGlobalRanking(List<GameSavePlayer> gameSavePlayers,
                                                                           Map<Long, TempGlobalRankingEntity> tempGlobalRankingMap,
                                                                           UUID gameSavePlayerId) {
        List<GameSaveRankingGlobalEntity> rankingGlobalList = new ArrayList<>();
        List<UUID> gameSavePlayerIds = UuidUtils.generateUniqueUuids(gameSavePlayers.size(), gameSavePlayerId);
        int counter = 0;
        GameSavePlayer humanPlayer = null;
        for (GameSavePlayer gameSavePlayer : gameSavePlayers) {
            if (gameSavePlayer.id().equals(gameSavePlayerId)) {
                humanPlayer = gameSavePlayer;
                continue; // Skip the human player
            }
            Long playerId = gameSavePlayer.playerId();
            TempGlobalRankingEntity tempGlobalRanking = tempGlobalRankingMap.get(playerId);

            GameSaveRankingGlobalEntity entity = GameSaveRankingGlobalEntityFactory.fromTemp(gameSavePlayer, tempGlobalRanking,
                    gameSavePlayerIds.get(counter++), playerMapper);
            rankingGlobalList.add(entity);
        }

        if (humanPlayer != null && counter < gameSavePlayerIds.size()) {
            UUID id = gameSavePlayerIds.get(counter);
            GameSaveRankingGlobalEntity entity = GameSaveRankingGlobalEntityFactory.forHuman(humanPlayer, id, gameSavePlayerIds.size(), playerMapper);
            rankingGlobalList.add(entity);
        }

        return rankingGlobalList;
    }

}
