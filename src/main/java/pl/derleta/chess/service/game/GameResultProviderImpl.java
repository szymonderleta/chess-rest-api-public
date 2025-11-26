package pl.derleta.chess.service.game;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.dbenum.game.GameResult;
import pl.derleta.chess.mapper.dbenum.game.GameResultMapper;
import pl.derleta.chess.repository.game.GameResultRepository;

import java.util.List;


/**
 * Service implementation for providing game results.
 * This class is responsible for fetching and mapping game result data from the repository.
 */
@Service
@RequiredArgsConstructor
public class GameResultProviderImpl implements GameResultProvider {

    /**
     * Repository for accessing game result data from the database.
     */
    @NonNull
    private final GameResultRepository repository;

    /**
     * Mapper for converting GameResultEntity objects to GameResult model objects.
     */
    @NonNull
    private final GameResultMapper mapper;

    /**
     * Retrieves all game results from the database, maps them to the model, and caches the result.
     *
     * @return a list of {@link GameResult} objects representing all game results.
     */
    @Override
    @Cacheable("gameResults")
    public List<GameResult> findAll() {
        return repository.findAll().stream().map(mapper::toModel).toList();
    }
}
