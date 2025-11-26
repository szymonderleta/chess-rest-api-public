package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.save.GameSaveTrophyEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;
import pl.derleta.chess.mapper.game.save.GameSaveTrophyMapper;
import pl.derleta.chess.repository.game.save.GameSaveTrophyRepository;

import java.util.Collection;
import java.util.List;


/**
 * Service implementation for updating and saving GameSaveTrophy entities.
 * This class provides methods to save a single GameSaveTrophyEntity or a collection of them.
 */
@Service
@RequiredArgsConstructor
public class GameSaveTrophyUpdaterImpl implements GameSaveTrophyUpdater {

    /**
     * Repository for performing CRUD operations on GameSaveTrophy entities.
     */
    @NonNull
    private final GameSaveTrophyRepository repository;

    /**
     * Mapper for converting between GameSaveTrophyEntity and GameSaveTrophy models.
     */
    @NonNull
    private final GameSaveTrophyMapper mapper;

    /**
     * Saves a single GameSaveTrophyEntity to the database and maps it to a GameSaveTrophy model.
     *
     * @param data the GameSaveTrophyEntity to be saved; must not be null.
     * @return the saved GameSaveTrophy model.
     * @throws NullPointerException if the provided data is null.
     */
    @Override
    public GameSaveTrophy save(GameSaveTrophyEntity data) {
        if (data == null) {
            throw new NullPointerException("GameSaveMedalEntity cannot be null");
        }
        var result = repository.save(data);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of GameSaveTrophyEntity objects to the database and maps them to a list of GameSaveTrophy models.
     *
     * @param data the collection of GameSaveTrophyEntity objects to be saved; must not be null.
     * @return a list of saved GameSaveTrophy models.
     * @throws NullPointerException if the provided collection is null.
     */
    @Override
    public List<GameSaveTrophy> saveAll(final Collection<GameSaveTrophyEntity> data) {
        if (data == null) {
            throw new NullPointerException("Collection of GameSaveMedalEntity cannot be null");
        }
        var result = repository.saveAll(data);
        return result.stream().map(mapper::toModel).toList();
    }

}
