package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingSeasonEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.mapper.game.save.GameSaveRankingSeasonMapper;
import pl.derleta.chess.repository.game.save.GameSaveRankingSeasonRepository;

import java.util.Collection;


/**
 * Service implementation for updating and saving game save ranking season data.
 * This class provides methods for saving single or multiple GameSaveRankingSeason entities.
 */
@Service
@RequiredArgsConstructor
public class GameSaveRankingSeasonUpdaterImpl implements GameSaveRankingSeasonUpdater {

    /**
     * Repository for accessing and managing GameSaveRankingSeason entities.
     */
    private final GameSaveRankingSeasonRepository repository;

    /**
     * Mapper for converting between GameSaveRankingSeason entities and models.
     */
    private final GameSaveRankingSeasonMapper mapper;

    /**
     * Saves a single GameSaveRankingSeason entity to the repository.
     * Converts the saved entity to its model representation.
     *
     * @param data the GameSaveRankingSeasonEntity to save
     * @return the saved GameSaveRankingSeason model
     */
    @Override
    public GameSaveRankingSeason save(final GameSaveRankingSeasonEntity data) {
        var result = repository.save(data);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of GameSaveRankingSeason entities to the repository.
     * Converts the saved entities to their model representations.
     *
     * @param data the collection of GameSaveRankingSeasonEntity objects to save
     * @return a collection of saved GameSaveRankingSeason models
     */
    @Override
    public Collection<GameSaveRankingSeason> saveAll(final Collection<GameSaveRankingSeasonEntity> data) {
        var result = repository.saveAll(data);
        return result.stream().map(mapper::toModel).toList();
    }

}
