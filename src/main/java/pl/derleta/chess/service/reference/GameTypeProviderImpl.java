package pl.derleta.chess.service.reference;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.reference.GameType;
import pl.derleta.chess.mapper.reference.GameTypeMapper;
import pl.derleta.chess.repository.reference.GameTypeRepository;

import java.util.List;


/**
 * Service implementation for providing game type data.
 * This class is annotated with `@Service` to indicate that it is a Spring service component.
 * It uses constructor-based dependency injection to initialize the required dependencies.
 */
@Service
@RequiredArgsConstructor
public class GameTypeProviderImpl implements GameTypeProvider {

    // Repository for managing GameTypeEntity persistence
    @NonNull
    private final GameTypeRepository repository;

    // Mapper for converting between GameTypeEntity and GameType models
    @NonNull
    private final GameTypeMapper mapper;

    /**
     * Retrieves all game types from the repository.
     * If no game types are found, returns an empty list.
     *
     * @return a list of all game types mapped to GameType models
     */
    @Override
    public List<GameType> findAll() {
        var result = repository.findAll();
        if (result.isEmpty()) {
            return List.of();
        }
        return result.stream().map(mapper::toModel).toList();
    }

}
