package pl.derleta.chess.service.raw;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingSeasonEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.raw.GameSaveRankingSeasonRaw;
import pl.derleta.chess.mapper.game.save.GameSaveRankingSeasonMapper;
import pl.derleta.chess.repository.game.save.GameSavePlayerRepository;
import pl.derleta.chess.repository.game.save.GameSaveRankingSeasonRepository;
import pl.derleta.chess.service.BatchSaver;

import java.util.Collection;
import java.util.List;


/**
 * Service implementation for updating raw game save ranking season data.
 * This class is annotated with `@Service` to indicate that it is a Spring service component.
 * It uses constructor-based dependency injection to initialize the required dependencies.
 */
@Service
@RequiredArgsConstructor
public class RawGameSaveRankingSeasonUpdaterImpl implements RawGameSaveRankingSeasonUpdater {

    // Repository for managing GameSaveRankingSeasonEntity persistence
    private final GameSaveRankingSeasonRepository repository;

    // Mapper for converting between GameSaveRankingSeasonEntity and GameSaveRankingSeason models
    private final GameSaveRankingSeasonMapper mapper;

    // Repository for managing GameSavePlayerEntity references
    private final GameSavePlayerRepository gameSavePlayerRepository;

    /**
     * Saves a single GameSaveRankingSeasonRaw object to the repository.
     * Converts the raw data to an entity, persists it, and maps the result to a domain model.
     *
     * @param data the GameSaveRankingSeasonRaw object to save; must not be null
     * @return the saved entity mapped to a GameSaveRankingSeason model
     */
    @Override
    public GameSaveRankingSeason save(GameSaveRankingSeasonRaw data) {
        var entity = fromRaw(data);
        var result = repository.save(entity);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of GameSaveRankingSeasonRaw objects to the repository.
     * Converts the raw data to entities, persists them, and maps the results to domain models.
     *
     * @param data the collection of GameSaveRankingSeasonRaw objects to save; must not be null or empty
     * @return a list of saved entities mapped to GameSaveRankingSeason models
     */
    @Override
    public List<GameSaveRankingSeason> saveAll(Collection<GameSaveRankingSeasonRaw> data) {
        return BatchSaver.saveAll(data, this::fromRaw, repository::saveAll, mapper::toModel);
    }

    /**
     * Converts a GameSaveRankingSeasonRaw object to a GameSaveRankingSeasonEntity.
     * Maps the raw data fields to the corresponding entity fields and resolves references.
     *
     * @param raw the GameSaveRankingSeasonRaw object to convert; must not be null
     * @return the constructed GameSaveRankingSeasonEntity
     */
    private GameSaveRankingSeasonEntity fromRaw(GameSaveRankingSeasonRaw raw) {
        GameSaveRankingSeasonEntity entity = new GameSaveRankingSeasonEntity();
        entity.setId(raw.id());
        entity.setGameSaveId(raw.gameSaveId());
        entity.setRankingId(raw.rankingId());
        entity.setGameSavePlayer(gameSavePlayerRepository.getReferenceById(raw.gameSavePlayerId()));
        entity.setPosition(raw.positon());
        entity.setDifference(raw.difference());
        entity.setPoints(raw.points());
        entity.setActualWinInRow(raw.actualWinInRow());
        entity.setBestWinInRow(raw.bestWinInRow());
        entity.setWinRatio(raw.winRatio());
        entity.setWins(raw.wins());
        entity.setDraws(raw.draws());
        entity.setLoses(raw.loses());
        entity.setCreatedAt(raw.createdAt());
        entity.setUpdatedAt(raw.updatedAt());
        return entity;
    }

}
