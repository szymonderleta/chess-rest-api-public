package pl.derleta.chess.service.raw;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.season.SeasonTournamentEntity;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.domain.raw.SeasonTournamentRaw;
import pl.derleta.chess.mapper.season.SeasonTournamentMapper;
import pl.derleta.chess.repository.game.save.GameSaveRepository;
import pl.derleta.chess.repository.game.save.GameSaveSeasonRepository;
import pl.derleta.chess.repository.reference.StatusRepository;
import pl.derleta.chess.repository.reference.TournamentRepository;
import pl.derleta.chess.repository.season.SeasonTournamentRepository;

import java.util.Collection;
import java.util.List;


/**
 * Service implementation for updating raw season tournament data.
 * This class is annotated with `@Service` to indicate that it is a Spring service component.
 * It uses constructor-based dependency injection to initialize the required dependencies.
 */
@Service
@RequiredArgsConstructor
public class RawSeasonTournamentUpdaterImpl implements RawSeasonTournamentUpdater {

    // Repository for managing SeasonTournamentEntity persistence
    @NonNull
    private final SeasonTournamentRepository repository;

    // Repository for managing GameSaveEntity references
    @NonNull
    private final GameSaveRepository gameSaveRepository;

    // Repository for managing GameSaveSeasonEntity references
    @NonNull
    private final GameSaveSeasonRepository seasonRepository;

    // Repository for managing TournamentEntity references
    @NonNull
    private final TournamentRepository tournamentRepository;

    // Repository for managing StatusEntity references
    @NonNull
    private final StatusRepository statusRepository;

    // Mapper for converting between SeasonTournamentEntity and SeasonTournament models
    @NonNull
    private final SeasonTournamentMapper mapper;

    /**
     * Saves a single SeasonTournamentRaw object to the repository.
     * Converts the raw data to an entity, persists it, and maps the result to a domain model.
     *
     * @param data the SeasonTournamentRaw object to save; must not be null
     * @return the saved entity mapped to a SeasonTournament model
     */
    @Override
    public SeasonTournament save(final SeasonTournamentRaw data) {
        var entity = fromRaw(data);
        var result = repository.save(entity);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of SeasonTournamentRaw objects to the repository.
     * Converts the raw data to entities, persists them, and maps the results to domain models.
     *
     * @param data the collection of SeasonTournamentRaw objects to save; must not be null
     * @return a list of saved entities mapped to SeasonTournament models
     */
    @Override
    public List<SeasonTournament> saveAll(final Collection<SeasonTournamentRaw> data) {
        List<SeasonTournamentEntity> entities = data.stream().map(this::fromRaw).toList();
        var result = repository.saveAll(entities);
        return result.stream()
                .map(mapper::toModel)
                .toList();
    }

    /**
     * Converts a SeasonTournamentRaw object to a SeasonTournamentEntity.
     * Maps the raw data fields to the corresponding entity fields and resolves references.
     *
     * @param raw the SeasonTournamentRaw object to convert; must not be null
     * @return the constructed SeasonTournamentEntity
     */
    private SeasonTournamentEntity fromRaw(final SeasonTournamentRaw raw) {
        SeasonTournamentEntity entity = new SeasonTournamentEntity();
        entity.setId(raw.id());
        entity.setName(raw.name());
        entity.setGameSave(gameSaveRepository.getReferenceById(raw.gameSaveId()));
        entity.setSeason(seasonRepository.getReferenceById(raw.seasonId()));
        entity.setTournament(tournamentRepository.getReferenceById(raw.tournamentId()));
        entity.setStatus(statusRepository.getReferenceById(raw.statusId()));
        entity.setCreatedAt(raw.createdAt());
        entity.setUpdatedAt(raw.updatedAt());
        return entity;
    }

}
