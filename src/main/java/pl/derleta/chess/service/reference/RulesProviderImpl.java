package pl.derleta.chess.service.reference;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.reference.Rules;
import pl.derleta.chess.mapper.reference.RulesMapper;
import pl.derleta.chess.repository.reference.RulesRepository;

import java.util.List;


/**
 * Service implementation for providing rules data.
 * This class is annotated with `@Service` to indicate that it is a Spring service component.
 * It uses constructor-based dependency injection to initialize the required dependencies.
 */
@Service
@RequiredArgsConstructor
public class RulesProviderImpl implements RulesProvider {

    // Repository for managing RulesEntity persistence
    @NonNull
    private final RulesRepository repository;

    // Mapper for converting between RulesEntity and Rules models
    @NonNull
    private final RulesMapper mapper;

    /**
     * Retrieves all rules from the repository.
     * If no rules are found, returns an empty list.
     *
     * @return a list of all rules mapped to Rules models
     */
    @Override
    public List<Rules> findAll() {
        var result = repository.findAll();
        if (result.isEmpty()) {
            return List.of();
        }
        return result.stream().map(mapper::toModel).toList();
    }

}
