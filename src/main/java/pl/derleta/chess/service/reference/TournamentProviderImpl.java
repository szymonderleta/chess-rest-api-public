package pl.derleta.chess.service.reference;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;
import pl.derleta.chess.mapper.reference.tournament.TournamentMapper;
import pl.derleta.chess.repository.reference.TournamentRepository;

import java.util.List;


/**
 * Service implementation for providing tournament data.
 * This class is annotated with `@Service` to indicate that it is a Spring service component.
 * It uses constructor-based dependency injection to initialize the required dependencies.
 */
@Service
@RequiredArgsConstructor
public class TournamentProviderImpl implements TournamentProvider {

    // Repository for managing TournamentEntity persistence
    @NonNull
    private final TournamentRepository repository;

    // Mapper for converting between TournamentEntity and Tournament models
    @NonNull
    private final TournamentMapper mapper;

    /**
     * Retrieves all tournaments from the repository.
     * Maps the retrieved entities to domain models.
     *
     * @return a list of all tournaments mapped to Tournament models
     */
    @Override
    public List<Tournament> getAll() {
        return repository.findAll().stream()
                .map(mapper::toModel)
                .toList();
    }

}
