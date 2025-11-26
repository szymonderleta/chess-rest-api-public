package pl.derleta.chess.service.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.season.SeasonPhaseGroupEntity;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.mapper.season.SeasonPhaseGroupMapper;
import pl.derleta.chess.repository.season.SeasonPhaseGroupRepository;

import java.util.Collection;
import java.util.List;


/**
 * Implementation of the SeasonPhaseGroupUpdater interface.
 * Provides functionality to save and update SeasonPhaseGroup entities.
 */
@Service
@RequiredArgsConstructor
public class SeasonPhaseGroupUpdaterImpl implements SeasonPhaseGroupUpdater {

    /**
     * Repository for accessing and persisting SeasonPhaseGroup entities.
     */
    @NonNull
    private final SeasonPhaseGroupRepository repository;

    /**
     * Mapper for converting between SeasonPhaseGroup entities and models.
     */
    @NonNull
    private final SeasonPhaseGroupMapper mapper;

    /**
     * Saves a single SeasonPhaseGroupEntity to the repository.
     *
     * @param data the SeasonPhaseGroupEntity to save; must not be null.
     * @return the saved SeasonPhaseGroup model.
     * @throws NullPointerException if the provided data is null.
     */
    @Override
    public SeasonPhaseGroup save(final SeasonPhaseGroupEntity data) {
        if (data == null) {
            throw new NullPointerException("SeasonPhaseGroupEntity cannot be null");
        }
        var result = repository.save(data);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of SeasonPhaseGroupEntity objects to the repository.
     *
     * @param data the collection of SeasonPhaseGroupEntity objects to save; must not be null.
     * @return a list of saved SeasonPhaseGroup models.
     * @throws NullPointerException if the provided collection is null.
     */
    @Override
    public List<SeasonPhaseGroup> saveAll(final Collection<SeasonPhaseGroupEntity> data) {
        if (data == null) {
            throw new NullPointerException("Collection of SeasonPhaseGroupEntity cannot be null");
        }
        var result = repository.saveAll(data);
        return result.stream().map(mapper::toModel).toList();
    }

}
