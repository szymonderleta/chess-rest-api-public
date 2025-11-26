package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.save.GameSaveAwardEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAward;
import pl.derleta.chess.mapper.game.save.GameSaveAwardMapper;
import pl.derleta.chess.repository.game.save.GameSaveAwardRepository;

import java.util.Collection;
import java.util.List;


/**
 * Service implementation for updating and saving GameSaveAward entities.
 * This class provides methods to save a single GameSaveAwardEntity or a collection of them.
 * It uses a repository for persistence and a mapper for converting entities to models.
 */
@Service
@RequiredArgsConstructor
public class GameSaveAwardUpdaterImpl implements GameSaveAwardUpdater {

    /**
     * Repository for performing CRUD operations on GameSaveAward entities.
     */
    @NonNull
    private final GameSaveAwardRepository repository;

    /**
     * Mapper for converting GameSaveAward entities to their corresponding models.
     */
    @NonNull
    private final GameSaveAwardMapper mapper;

    /**
     * Saves a single GameSaveAwardEntity to the repository and maps it to a model.
     *
     * @param data the GameSaveAwardEntity to be saved; must not be null.
     * @return the saved GameSaveAward model.
     * @throws NullPointerException if the provided data is null.
     */
    @Override
    public GameSaveAward save(final GameSaveAwardEntity data) {
        if (data == null) {
            throw new NullPointerException("%s cannot be null".formatted(GameSaveAwardEntity.class.getSimpleName()));
        }
        var result = repository.save(data);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of GameSaveAwardEntity objects to the repository and maps them to models.
     *
     * @param data the collection of GameSaveAwardEntity objects to be saved; must not be null.
     * @return a list of saved GameSaveAward models.
     * @throws NullPointerException if the provided collection is null.
     */
    @Override
    public List<GameSaveAward> saveAll(final Collection<GameSaveAwardEntity> data) {
        if (data == null) {
            throw new NullPointerException("Collection of %s cannot be null".formatted(GameSaveAwardEntity.class.getSimpleName()));
        }
        var result = repository.saveAll(data);
        return result.stream().map(mapper::toModel).toList();
    }

}
