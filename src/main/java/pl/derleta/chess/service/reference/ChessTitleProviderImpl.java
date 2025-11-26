package pl.derleta.chess.service.reference;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.reference.ChessTitle;
import pl.derleta.chess.mapper.reference.ChessTitleMapper;
import pl.derleta.chess.repository.reference.ChessTitleRepository;

import java.util.List;


/**
 * Service implementation for providing chess titles.
 * This class is annotated as a Spring service and uses constructor injection
 * to initialize its dependencies.
 */
@Service
@RequiredArgsConstructor
public class ChessTitleProviderImpl implements ChessTitleProvider {

    /**
     * Repository for accessing chess title entities from the database.
     */
    @NonNull
    private final ChessTitleRepository repository;

    /**
     * Mapper for converting chess title entities to their corresponding model representations.
     */
    @NonNull
    private final ChessTitleMapper mapper;

    /**
     * Retrieves all chess titles from the repository and maps them to their model representations.
     *
     * @return a list of all chess titles as model objects
     */
    @Override
    public List<ChessTitle> getAll() {
        return repository.findAll().stream()
                .map(mapper::toModel)
                .toList();
    }

}
