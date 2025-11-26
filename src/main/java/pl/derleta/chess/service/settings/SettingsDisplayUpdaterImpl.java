package pl.derleta.chess.service.settings;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.reference.ThemeEntity;
import pl.derleta.chess.domain.entity.settings.SettingsDisplayEntity;
import pl.derleta.chess.domain.model.settings.SettingsDisplay;
import pl.derleta.chess.domain.request.settings.SettingsDisplayRequest;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.exceptions.InvalidRequestObjectException;
import pl.derleta.chess.mapper.reference.ThemeMapper;
import pl.derleta.chess.mapper.settings.SettingsDisplayMapper;
import pl.derleta.chess.repository.settings.SettingsDisplayRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.sql.Timestamp;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;
import static pl.derleta.chess.exceptions.InvalidRequestObjectException.NULL_SETTINGS_DISPLAY_REQUEST;


/**
 * Service implementation for updating display settings.
 * This class is annotated with @Service to indicate that it is a Spring-managed service component.
 * It uses constructor-based dependency injection, as indicated by the @RequiredArgsConstructor annotation.
 */
@Service
@RequiredArgsConstructor
public class SettingsDisplayUpdaterImpl implements SettingsDisplayUpdater {

    /**
     * Repository for accessing and persisting display settings entities.
     */
    @NonNull
    private SettingsDisplayRepository repository;

    /**
     * Mapper for converting between SettingsDisplayEntity and SettingsDisplay models.
     */
    @NonNull
    private SettingsDisplayMapper mapper;

    /**
     * Mapper for converting between ThemeEntity and Theme models.
     */
    @NonNull
    private ThemeMapper themeMapper;

    /**
     * Updates or creates a display settings entity based on the provided request and gameSaveId.
     *
     * @param request    the request containing the display settings data.
     * @param gameSaveId the unique identifier for the game save.
     * @return the updated or newly created display settings model.
     * @throws InvalidQueryParameterException if the gameSaveId is null.
     * @throws InvalidRequestObjectException  if the request object is null.
     */
    @Override
    public SettingsDisplay upset(final SettingsDisplayRequest request, final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        ParameterValidator.validateRequestObject(request, NULL_SETTINGS_DISPLAY_REQUEST);
        var now = new Timestamp(System.currentTimeMillis());
        var entityOpt = repository.findById(gameSaveId);
        SettingsDisplayEntity entity;
        if (entityOpt.isPresent()) {
            entity = entityOpt.get();
            entity.setAutoChange(request.getAutoChange());
            ThemeEntity themeEntity = themeMapper.toEntity(request.getTheme());
            entity.setTheme(themeEntity);
        } else {
            entity = mapper.toEntity(request, gameSaveId);
            entity.setCreatedAt(now);
        }
        entity.setUpdatedAt(now);
        var result = repository.save(entity);
        return mapper.toModel(result);
    }

}
