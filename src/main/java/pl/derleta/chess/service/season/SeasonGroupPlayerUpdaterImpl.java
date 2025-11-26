package pl.derleta.chess.service.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.mapper.season.SeasonGroupPlayerMapper;
import pl.derleta.chess.repository.season.SeasonGroupPlayerRepository;

import java.util.Collection;


/**
 * Service implementation for updating and saving SeasonGroupPlayer entities.
 * This class provides methods to save a single entity or a collection of entities
 * and map them to their corresponding model representation.
 */
@Service
@RequiredArgsConstructor
public class SeasonGroupPlayerUpdaterImpl implements SeasonGroupPlayerUpdater {

    /**
     * Repository for performing CRUD operations on SeasonGroupPlayer entities.
     */
    @NonNull
    private final SeasonGroupPlayerRepository repository;

    /**
     * Mapper for converting between SeasonGroupPlayerEntity and SeasonGroupPlayer models.
     */
    @NonNull
    private final SeasonGroupPlayerMapper mapper;

    /**
     * Saves a single SeasonGroupPlayerEntity to the repository and maps it to a model.
     *
     * @param data the SeasonGroupPlayerEntity to save; must not be null.
     * @return the mapped SeasonGroupPlayer model.
     * @throws NullPointerException if the provided entity is null.
     */
    @Override
    public SeasonGroupPlayer save(final SeasonGroupPlayerEntity data) {
        if (data == null) {
            throw new NullPointerException("SeasonPhaseGroupEntity cannot be null");
        }
        var result = repository.save(data);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of SeasonGroupPlayerEntity objects to the repository and maps them to models.
     *
     * @param data the collection of SeasonGroupPlayerEntity objects to save; must not be null.
     * @return a collection of mapped SeasonGroupPlayer models.
     * @throws NullPointerException if the provided collection is null.
     */
    @Override
    public Collection<SeasonGroupPlayer> saveAll(final Collection<SeasonGroupPlayerEntity> data) {
        if (data == null) {
            throw new NullPointerException("Collection of SeasonPhaseGroupEntity cannot be null");
        }
        var result = repository.saveAll(data);
        return result.stream().map(mapper::toModel).toList();
    }

}
