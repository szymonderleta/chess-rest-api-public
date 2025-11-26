package pl.derleta.chess.service.game;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.dbenum.game.GameScoreType;
import pl.derleta.chess.mapper.dbenum.game.GameScoreTypeMapper;
import pl.derleta.chess.repository.game.GameScoreTypeRepository;

import java.util.List;


/**
 * Service implementation for providing game score types.
 * This class is responsible for fetching and mapping game score types
 * from the repository to the model representation.
 * <p>
 * It uses the {@link GameScoreTypeRepository} to retrieve data from the database
 * and the {@link GameScoreTypeMapper} to map entities to models.
 * <p>
 * This class is annotated with {@code @Service} to indicate that it is a Spring service
 * and {@code @RequiredArgsConstructor} to automatically generate a constructor
 * for the final fields.
 */
@Service
@RequiredArgsConstructor
public class GameScoreTypeProviderImpl implements GameScoreTypeProvider {

    /**
     * Repository for accessing game score type entities.
     * This is a required dependency and is injected via constructor.
     */
    @NonNull
    private final GameScoreTypeRepository repository;

    /**
     * Mapper for converting game score type entities to models.
     * This is a required dependency and is injected via constructor.
     */
    @NonNull
    private final GameScoreTypeMapper mapper;

    /**
     * Retrieves all game score types from the repository and maps them to models.
     *
     * @return a list of {@link GameScoreType} models representing all game score types.
     */
    @Override
    @Cacheable("gameScoreTypes")
    public List<GameScoreType> findAll() {
        return repository.findAll().stream().map(mapper::toModel).toList();
    }
}
