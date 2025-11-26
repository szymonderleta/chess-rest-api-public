package pl.derleta.chess.service.settings;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.settings.SettingsSoundEntity;
import pl.derleta.chess.domain.model.settings.SettingsSound;
import pl.derleta.chess.domain.request.settings.SettingsSoundRequest;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.exceptions.InvalidRequestObjectException;
import pl.derleta.chess.mapper.settings.SettingsSoundMapper;
import pl.derleta.chess.repository.settings.SettingsSoundRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.sql.Timestamp;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;
import static pl.derleta.chess.exceptions.InvalidRequestObjectException.NULL_SETTINGS_SOUND_REQUEST;


/**
 * Service implementation for managing sound settings.
 * This class is annotated with @Service to indicate that it is a Spring-managed service component.
 * It uses constructor-based dependency injection, as indicated by the @RequiredArgsConstructor annotation.
 */
@Service
@RequiredArgsConstructor
public class SettingsSoundUpdaterImpl implements SettingsSoundUpdater {

    /**
     * Repository for accessing and persisting sound settings entities.
     */
    @NonNull
    private SettingsSoundRepository repository;

    /**
     * Mapper for converting between SettingsSoundEntity and SettingsSound models.
     */
    @NonNull
    private SettingsSoundMapper mapper;

    /**
     * Updates or creates a sound settings entity based on the provided request and gameSaveId.
     *
     * @param request    the request containing the sound settings data.
     * @param gameSaveId the unique identifier for the game save.
     * @return the updated or newly created sound settings model.
     * @throws InvalidQueryParameterException if the gameSaveId is null.
     * @throws InvalidRequestObjectException  if the request object is null.
     */
    @Override
    public SettingsSound upset(final SettingsSoundRequest request, final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        ParameterValidator.validateRequestObject(request, NULL_SETTINGS_SOUND_REQUEST);
        var now = new Timestamp(System.currentTimeMillis());
        var entityOpt = repository.findById(gameSaveId);
        SettingsSoundEntity entity;
        if (entityOpt.isPresent()) {
            entity = entityOpt.get();
            entity.setMuted(request.getMuted());
            entity.setVolumeMaster(request.getVolumeMaster());
            entity.setVolumeMusic(request.getVolumeMusic());
            entity.setVolumeEffects(request.getVolumeEffects());
        } else {
            entity = mapper.toEntity(request, gameSaveId);
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);
        var result = repository.save(entity);
        return mapper.toModel(result);
    }

}
