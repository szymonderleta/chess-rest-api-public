package pl.derleta.chess.service.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.season.SeasonTournamentEntity;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.mapper.season.SeasonTournamentMapper;
import pl.derleta.chess.repository.season.SeasonTournamentRepository;

import java.util.Collection;
import java.util.List;


/**
 * Service implementation for updating and saving SeasonTournament entities.
 * This class provides methods to save a single SeasonTournament entity or a collection of them.
 * It uses a repository for database operations and a mapper to convert between entity and model.
 */
@Service
@RequiredArgsConstructor
public class SeasonTournamentUpdaterImpl implements SeasonTournamentUpdater {

    @NonNull
    private final SeasonTournamentRepository repository; // Repository for SeasonTournament entities

    @NonNull
    private final SeasonTournamentMapper mapper; // Mapper for converting between entity and model

    /**
     * Saves a single SeasonTournament entity to the database.
     *
     * @param data the SeasonTournamentEntity to be saved; must not be null
     * @return the saved SeasonTournament model
     * @throws NullPointerException if the provided data is null
     */
    @Override
    public SeasonTournament save(final SeasonTournamentEntity data) {
        if (data == null) {
            throw new NullPointerException("SeasonTournamentEntity cannot be null");
        }
        var result = repository.save(data);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of SeasonTournament entities to the database.
     *
     * @param data the collection of SeasonTournamentEntity objects to be saved; must not be null
     * @return a list of saved SeasonTournament models
     * @throws NullPointerException if the provided data collection is null
     */
    @Override
    public List<SeasonTournament> saveAll(final Collection<SeasonTournamentEntity> data) {
        if (data == null) {
            throw new NullPointerException("Collection of SeasonTournamentEntity cannot be null");
        }
        var result = repository.saveAll(data);
        return result.stream().map(mapper::toModel).toList();
    }

}
