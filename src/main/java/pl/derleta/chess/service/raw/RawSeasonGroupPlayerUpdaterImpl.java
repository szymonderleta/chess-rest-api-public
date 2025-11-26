package pl.derleta.chess.service.raw;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;
import pl.derleta.chess.domain.entity.season.SeasonPhaseGroupEntity;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.raw.SeasonGroupPlayerRaw;
import pl.derleta.chess.mapper.season.SeasonGroupPlayerMapper;
import pl.derleta.chess.repository.game.save.GameSavePlayerRepository;
import pl.derleta.chess.repository.season.SeasonGroupPlayerRepository;
import pl.derleta.chess.repository.season.SeasonPhaseGroupRepository;
import pl.derleta.chess.service.BatchSaver;

import java.util.Collection;
import java.util.List;


/**
 * Service implementation for updating raw season group player data.
 * This class is annotated with `@Service` to indicate that it is a Spring service component.
 * It uses constructor-based dependency injection to initialize the required dependencies.
 */
@Service
@RequiredArgsConstructor
public class RawSeasonGroupPlayerUpdaterImpl implements RawSeasonGroupPlayerUpdater {

    // Repository for managing SeasonGroupPlayerEntity persistence
    @NonNull
    private final SeasonGroupPlayerRepository repository;

    // Mapper for converting between SeasonGroupPlayerEntity and SeasonGroupPlayer models
    @NonNull
    private final SeasonGroupPlayerMapper mapper;

    // Repository for managing SeasonPhaseGroupEntity references
    @NonNull
    private final SeasonPhaseGroupRepository seasonPhaseGroupRepository;

    // Repository for managing GameSavePlayerEntity references
    @NonNull
    private final GameSavePlayerRepository gameSavePlayerRepository;

    /**
     * Saves a single SeasonGroupPlayerRaw object to the repository.
     * Converts the raw data to an entity, persists it, and maps the result to a domain model.
     *
     * @param data the SeasonGroupPlayerRaw object to save; must not be null
     * @return the saved entity mapped to a SeasonGroupPlayer model
     */
    @Override
    public SeasonGroupPlayer save(final SeasonGroupPlayerRaw data) {
        var entity = fromRaw(data);
        var result = repository.save(entity);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of SeasonGroupPlayerRaw objects to the repository.
     * Converts the raw data to entities, persists them, and maps the results to domain models.
     *
     * @param data the collection of SeasonGroupPlayerRaw objects to save; must not be null or empty
     * @return a list of saved entities mapped to SeasonGroupPlayer models
     */
    @Override
    public List<SeasonGroupPlayer> saveAll(final Collection<SeasonGroupPlayerRaw> data) {
        return BatchSaver.saveAll(data, this::fromRaw, repository::saveAll, mapper::toModel);
    }

    /**
     * Converts a SeasonGroupPlayerRaw object to a SeasonGroupPlayerEntity.
     * Maps the raw data fields to the corresponding entity fields and resolves references.
     *
     * @param data the SeasonGroupPlayerRaw object to convert; must not be null
     * @return the constructed SeasonGroupPlayerEntity
     */
    private SeasonGroupPlayerEntity fromRaw(final SeasonGroupPlayerRaw data) {
        SeasonPhaseGroupEntity seasonPhaseGroupEntity = seasonPhaseGroupRepository.getReferenceById(data.seasonGroupPhaseId());

        SeasonGroupPlayerEntity entity = new SeasonGroupPlayerEntity();
        entity.setId(data.id());
        entity.setGameSave(seasonPhaseGroupEntity.getGameSave());
        entity.setSeason(seasonPhaseGroupEntity.getSeason());
        entity.setTournament(seasonPhaseGroupEntity.getTournament());
        entity.setPhase(seasonPhaseGroupEntity.getPhase());
        entity.setGroup(seasonPhaseGroupEntity);
        entity.setGameSavePlayer(gameSavePlayerRepository.getReferenceById(data.gameSavePlayerId()));
        entity.setPlayerId(data.playerId());
        entity.setPosition(data.position());
        entity.setPoints(data.points());
        entity.setWins(data.wins());
        entity.setDraws(data.draws());
        entity.setLoses(data.loses());
        entity.setMatches(data.matches());
        entity.setPairId(data.pairId());
        entity.setCreatedAt(data.createdAt());
        entity.setUpdatedAt(data.updatedAt());
        return entity;
    }

}