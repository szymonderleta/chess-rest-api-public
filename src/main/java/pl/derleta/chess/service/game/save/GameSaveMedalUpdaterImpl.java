package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.save.GameSaveMedalEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.mapper.game.save.GameSaveMedalMapper;
import pl.derleta.chess.repository.game.save.GameSaveMedalRepository;

import java.util.Collection;
import java.util.List;


/**
 * Service implementation for updating and saving GameSaveMedal entities.
 * This class provides methods to save a single GameSaveMedalEntity or a collection of them.
 */
@Service
@RequiredArgsConstructor
public class GameSaveMedalUpdaterImpl implements GameSaveMedalUpdater {

    /**
     * Repository for performing CRUD operations on GameSaveMedal entities.
     */
    @NonNull
    private final GameSaveMedalRepository repository;

    /**
     * Mapper for converting between GameSaveMedalEntity and GameSaveMedal models.
     */
    @NonNull
    private final GameSaveMedalMapper mapper;

    /**
     * Saves a single GameSaveMedalEntity to the database and maps it to a GameSaveMedal model.
     *
     * @param data the GameSaveMedalEntity to be saved; must not be null.
     * @return the saved GameSaveMedal model.
     * @throws NullPointerException if the provided data is null.
     */
    @Override
    public GameSaveMedal save(final GameSaveMedalEntity data) {
        if (data == null) {
            throw new NullPointerException("GameSaveMedalEntity cannot be null");
        }
        var result = repository.save(data);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of GameSaveMedalEntity objects to the database and maps them to a list of GameSaveMedal models.
     *
     * @param data the collection of GameSaveMedalEntity objects to be saved; must not be null.
     * @return a list of saved GameSaveMedal models.
     * @throws NullPointerException if the provided collection is null.
     */
    @Override
    public List<GameSaveMedal> saveAll(final Collection<GameSaveMedalEntity> data) {
        if (data == null) {
            throw new NullPointerException("Collection of GameSaveMedalEntity cannot be null");
        }
        var result = repository.saveAll(data);
        return result.stream().map(mapper::toModel).toList();
    }

}
