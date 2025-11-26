package pl.derleta.chess.service.settings;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.settings.SettingsKeypassEntity;
import pl.derleta.chess.domain.model.settings.SettingsKeypass;
import pl.derleta.chess.domain.request.settings.SettingsKeypassRequest;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.settings.SettingsKeypassMapper;
import pl.derleta.chess.repository.settings.SettingsKeypassRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;


/**
 * Service implementation for updating keypass settings.
 * This class is annotated with @Service to indicate that it is a Spring-managed service component.
 * It uses constructor-based dependency injection, as indicated by the @RequiredArgsConstructor annotation.
 */
@Service
@RequiredArgsConstructor
public class SettingsKeypassUpdaterImpl implements SettingsKeypassUpdater {

    /**
     * Repository for accessing and persisting keypass settings entities.
     */
    @NonNull
    private final SettingsKeypassRepository repository;

    /**
     * Mapper for converting between SettingsKeypassEntity and SettingsKeypass models.
     */
    @NonNull
    private final SettingsKeypassMapper mapper;

    /**
     * Saves or updates a list of keypass settings for the given game save ID.
     *
     * @param gameSaveId  the unique identifier for the game save.
     * @param keypassList the list of keypass settings requests to be saved or updated.
     * @return a list of updated or newly created keypass settings models.
     * @throws InvalidQueryParameterException if the gameSaveId is null.
     */
    @Override
    @Transactional
    public List<SettingsKeypass> saveOrUpdateList(final UUID gameSaveId, final List<SettingsKeypassRequest> keypassList) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);

        var existingKeypassEntities = repository.findByGameSaveId(gameSaveId);
        var existingKeypassById = mapEntitiesToIdMap(existingKeypassEntities);

        deleteRemovedKeypassEntities(existingKeypassEntities, keypassList);
        var updatedEntities = prepareEntitiesToSave(keypassList, gameSaveId, existingKeypassById);

        return saveAndMapToModel(updatedEntities);
    }

    /**
     * Maps a list of keypass entities to a map with their IDs as keys.
     *
     * @param entities the list of keypass entities.
     * @return a map of keypass entities keyed by their IDs.
     */
    private Map<UUID, SettingsKeypassEntity> mapEntitiesToIdMap(final List<SettingsKeypassEntity> entities) {
        return entities.stream()
                .collect(Collectors.toMap(SettingsKeypassEntity::getId, entity -> entity));
    }

    /**
     * Deletes keypass entities that are no longer present in the incoming keypass list.
     *
     * @param existingEntities the list of existing keypass entities.
     * @param keypassList      the incoming list of keypass requests.
     */
    private void deleteRemovedKeypassEntities(final List<SettingsKeypassEntity> existingEntities,
                                              final List<SettingsKeypassRequest> keypassList) {
        var incomingIds = keypassList.stream()
                .map(SettingsKeypassRequest::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        existingEntities.stream()
                .filter(entity -> !incomingIds.contains(entity.getId()))
                .forEach(repository::delete);
    }

    /**
     * Prepares a list of keypass entities to be saved based on the incoming requests.
     *
     * @param keypassList  the list of keypass requests.
     * @param gameSaveId   the unique identifier for the game save.
     * @param existingById a map of existing keypass entities keyed by their IDs.
     * @return a list of keypass entities to be saved.
     */
    private List<SettingsKeypassEntity> prepareEntitiesToSave(final List<SettingsKeypassRequest> keypassList,
                                                              final UUID gameSaveId,
                                                              final Map<UUID, SettingsKeypassEntity> existingById) {
        return keypassList.stream()
                .map(request -> createOrUpdateEntity(request, gameSaveId, existingById))
                .toList();
    }

    /**
     * Creates or updates a keypass entity based on the incoming request.
     *
     * @param request      the keypass request containing the data.
     * @param gameSaveId   the unique identifier for the game save.
     * @param existingById a map of existing keypass entities keyed by their IDs.
     * @return the created or updated keypass entity.
     */
    private SettingsKeypassEntity createOrUpdateEntity(final SettingsKeypassRequest request,
                                                       final UUID gameSaveId,
                                                       final Map<UUID, SettingsKeypassEntity> existingById) {
        var entity = mapper.toEntity(request, gameSaveId);
        if (shouldPreserveCreationDate(request, existingById)) {
            entity.setCreatedAt(existingById.get(request.getId()).getCreatedAt());
        }
        return entity;
    }

    /**
     * Determines whether the creation date of an existing entity should be preserved.
     *
     * @param request      the keypass request.
     * @param existingById a map of existing keypass entities keyed by their IDs.
     * @return true if the creation date should be preserved, false otherwise.
     */
    private boolean shouldPreserveCreationDate(final SettingsKeypassRequest request,
                                               final Map<UUID, SettingsKeypassEntity> existingById) {
        return request.getId() != null && existingById.containsKey(request.getId());
    }

    /**
     * Saves a list of keypass entities and maps them to their corresponding models.
     *
     * @param entities the list of keypass entities to be saved.
     * @return a list of keypass models corresponding to the saved entities.
     */
    private List<SettingsKeypass> saveAndMapToModel(final List<SettingsKeypassEntity> entities) {
        return repository.saveAll(entities)
                .stream()
                .map(mapper::toModel)
                .toList();
    }

}
