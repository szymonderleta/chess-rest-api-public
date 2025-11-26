package pl.derleta.chess.service.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.mapper.season.SeasonTournamentPhaseMapper;
import pl.derleta.chess.repository.season.SeasonTournamentPhaseRepository;

import java.util.Collection;
import java.util.List;


/**
 * Service implementation for updating and saving SeasonTournamentPhase entities.
 * This class provides methods to save a single SeasonTournamentPhase entity or a collection of them.
 * It uses a repository for database operations and a mapper to convert between entity and model.
 */
@Service
@RequiredArgsConstructor
public class SeasonTournamentPhaseUpdaterImpl implements SeasonTournamentPhaseUpdater {

    @NonNull
    private final SeasonTournamentPhaseRepository repository; // Repository for SeasonTournamentPhase entities

    @NonNull
    private final SeasonTournamentPhaseMapper mapper; // Mapper for converting between entity and model

    /**
     * Saves a single SeasonTournamentPhase entity to the database.
     *
     * @param data the SeasonTournamentPhaseEntity to be saved; must not be null
     * @return the saved SeasonTournamentPhase model
     * @throws NullPointerException if the provided data is null
     */
    @Override
    public SeasonTournamentPhase save(final SeasonTournamentPhaseEntity data) {
        if (data == null) {
            throw new NullPointerException("SeasonTournamentPhaseEntity cannot be null");
        }
        var result = repository.save(data);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of SeasonTournamentPhase entities to the database.
     *
     * @param data the collection of SeasonTournamentPhaseEntity objects to be saved; must not be null
     * @return a list of saved SeasonTournamentPhase models
     * @throws NullPointerException if the provided data collection is null
     */
    @Override
    public List<SeasonTournamentPhase> saveAll(final Collection<SeasonTournamentPhaseEntity> data) {
        if (data == null) {
            throw new NullPointerException("Collection of SeasonTournamentPhaseEntity cannot be null");
        }
        var result = repository.saveAll(data);
        return result.stream().map(mapper::toModel).toList();
    }

}
