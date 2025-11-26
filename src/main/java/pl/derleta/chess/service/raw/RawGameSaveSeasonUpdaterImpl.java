package pl.derleta.chess.service.raw;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.save.GameSaveSeasonEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.raw.GameSaveSeasonRaw;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;
import pl.derleta.chess.repository.game.save.GameSaveRepository;
import pl.derleta.chess.repository.game.save.GameSaveSeasonRepository;
import pl.derleta.chess.repository.reference.RankingRepository;
import pl.derleta.chess.repository.reference.StatusRepository;
import pl.derleta.chess.service.BatchSaver;

import java.util.Collection;
import java.util.List;


/**
 * Service implementation for updating raw game save season data.
 * This class is annotated with `@Service` to indicate that it is a Spring service component.
 * It uses constructor-based dependency injection to initialize the required dependencies.
 */
@Service
@RequiredArgsConstructor
public class RawGameSaveSeasonUpdaterImpl implements RawGameSaveSeasonUpdater {

    // Repository for managing GameSaveSeasonEntity persistence
    @NonNull
    private final GameSaveSeasonRepository repository;

    // Mapper for converting between GameSaveSeasonEntity and GameSaveSeason models
    @NonNull
    private final GameSaveSeasonMapper mapper;

    // Repository for managing GameSaveEntity references
    private final GameSaveRepository gameSaveRepository;

    // Repository for managing StatusEntity references
    private final StatusRepository statusRepository;

    // Repository for managing RankingEntity references
    private final RankingRepository rankingRepository;

    /**
     * Saves a single GameSaveSeasonRaw object to the repository.
     * Converts the raw data to an entity, persists it, and maps the result to a domain model.
     *
     * @param data the GameSaveSeasonRaw object to save; must not be null
     * @return the saved entity mapped to a GameSaveSeason model
     */
    @Override
    public GameSaveSeason save(GameSaveSeasonRaw data) {
        var entity = fromRaw(data);
        var result = repository.save(entity);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of GameSaveSeasonRaw objects to the repository.
     * Converts the raw data to entities, persists them, and maps the results to domain models.
     *
     * @param data the collection of GameSaveSeasonRaw objects to save; must not be null or empty
     * @return a list of saved entities mapped to GameSaveSeason models
     */
    @Override
    public List<GameSaveSeason> saveAll(Collection<GameSaveSeasonRaw> data) {
        return BatchSaver.saveAll(data, this::fromRaw, repository::saveAll, mapper::toModel);
    }

    /**
     * Converts a GameSaveSeasonRaw object to a GameSaveSeasonEntity.
     * Maps the raw data fields to the corresponding entity fields and resolves references.
     *
     * @param raw the GameSaveSeasonRaw object to convert; must not be null
     * @return the constructed GameSaveSeasonEntity
     */
    private GameSaveSeasonEntity fromRaw(GameSaveSeasonRaw raw) {
        GameSaveSeasonEntity entity = new GameSaveSeasonEntity();
        entity.setGameSave(gameSaveRepository.getReferenceById(raw.gameSaveId()));
        entity.setName(raw.name());
        entity.setStatus(statusRepository.getReferenceById(raw.status().id()));
        entity.setYear(raw.year());
        entity.setRanking(rankingRepository.getReferenceById(raw.rankingId()));
        entity.setCreatedAt(raw.createdAt());
        entity.setUpdatedAt(raw.updatedAt());
        return entity;
    }

}
