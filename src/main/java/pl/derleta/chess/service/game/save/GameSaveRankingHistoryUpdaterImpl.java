package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingHistoryEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;
import pl.derleta.chess.mapper.game.save.GameSaveRankingHistoryMapper;
import pl.derleta.chess.repository.game.save.GameSaveRankingHistoryRepository;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.Collection;


/**
 * Service implementation for managing and updating game save ranking history.
 * This class provides methods to save, batch save, and create ranking history records.
 */
@Service
@RequiredArgsConstructor
public class GameSaveRankingHistoryUpdaterImpl implements GameSaveRankingHistoryUpdater {

    private final GameSaveRankingHistoryRepository repository;

    private final GameSaveRankingHistoryMapper mapper;

    /**
     * Saves a single GameSaveRankingHistoryEntity to the repository and maps it to its domain model.
     *
     * @param data the GameSaveRankingHistoryEntity to be saved
     * @return the saved GameSaveRankingHistory domain model
     */
    @Override
    public GameSaveRankingHistory save(final GameSaveRankingHistoryEntity data) {
        var result = repository.save(data);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of GameSaveRankingHistoryEntity objects to the repository and maps them to their domain models.
     *
     * @param data a collection of GameSaveRankingHistoryEntity objects to be saved
     * @return a collection of saved GameSaveRankingHistory domain models
     */
    @Override
    public Collection<GameSaveRankingHistory> saveAll(final Collection<GameSaveRankingHistoryEntity> data) {
        var result = repository.saveAll(data);
        return result.stream().map(mapper::toModel).toList();
    }

    /**
     * Creates a new GameSaveRankingHistory record based on the provided global ranking data and date.
     *
     * @param gameSaveRankingGlobal the global ranking data used to create the history record
     * @param date                  the date associated with the history record
     * @return the created GameSaveRankingHistory domain model
     */
    @Override
    public GameSaveRankingHistory create(final GameSaveRankingGlobal gameSaveRankingGlobal, final Date date) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        GameSaveRankingHistoryEntity entity = new GameSaveRankingHistoryEntity();
        entity.setGameSaveId(gameSaveRankingGlobal.gameSaveId());
        entity.setPlayerId(gameSaveRankingGlobal.gameSavePlayerLongId());
        entity.setDate(date);
        entity.setPosition(gameSaveRankingGlobal.position());
        entity.setPoints(gameSaveRankingGlobal.points());
        entity.setWinRatio(gameSaveRankingGlobal.winRatio());
        entity.setWins(gameSaveRankingGlobal.wins());
        entity.setDraws(gameSaveRankingGlobal.draws());
        entity.setLoses(gameSaveRankingGlobal.loses());
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        var result = repository.save(entity);
        return mapper.toModel(result);
    }

}
