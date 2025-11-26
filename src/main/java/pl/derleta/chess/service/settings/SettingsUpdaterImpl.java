package pl.derleta.chess.service.settings;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.settings.Settings;
import pl.derleta.chess.domain.request.game.save.GameSaveCreateDataRequest;
import pl.derleta.chess.domain.request.settings.SettingsRequest;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.exceptions.InvalidRequestObjectException;
import pl.derleta.chess.util.ParameterValidator;

import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;
import static pl.derleta.chess.exceptions.InvalidRequestObjectException.NULL_SETTINGS_REQUEST;


/**
 * Service implementation for updating Settings entities.
 * This class is annotated with @Service to indicate that it is a Spring-managed service component.
 * It uses constructor-based dependency injection, as indicated by the @RequiredArgsConstructor annotation.
 */
@Service
@RequiredArgsConstructor
public class SettingsUpdaterImpl implements SettingsUpdater {

    /**
     * Service for updating general settings.
     */
    @NonNull
    private final SettingsGeneralUpdater settingsGeneralUpdater;

    /**
     * Service for updating display settings.
     */
    @NonNull
    private final SettingsDisplayUpdater settingsDisplayUpdater;

    /**
     * Service for updating sound settings.
     */
    @NonNull
    private final SettingsSoundUpdater settingsSoundUpdater;

    /**
     * Updates the settings based on the provided request.
     *
     * @param request the settings request containing the updated values.
     * @return the updated Settings entity.
     * @throws InvalidRequestObjectException  if the request object is null.
     * @throws InvalidQueryParameterException if the gameSaveId in, the request is null.
     */
    @Transactional
    @Override
    public Settings update(final SettingsRequest request) {
        ParameterValidator.validateRequestObject(request, NULL_SETTINGS_REQUEST);
        ParameterValidator.validateQueryParameter(request.getGameSaveId(), NULL_GAME_SAVE_ID);

        UUID gameSaveId = request.getGameSaveId();
        var general = settingsGeneralUpdater.upset(request.getGeneral(), gameSaveId);
        var display = settingsDisplayUpdater.upset(request.getDisplay(), gameSaveId);
        var sound = settingsSoundUpdater.upset(request.getSound(), gameSaveId);
        return new Settings(
                gameSaveId,
                general,
                display,
                sound
        );
    }

    /**
     * Creates new settings based on the provided request and gameSaveId.
     *
     * @param request    the request containing the initial settings data.
     * @param gameSaveId the unique identifier for the game save.
     * @return the newly created Settings entity.
     * @throws InvalidQueryParameterException if the gameSaveId is null.
     */
    @Transactional
    @Override
    public Settings create(final GameSaveCreateDataRequest request, final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        var general = settingsGeneralUpdater.upset(request.getSettingsGeneral(), gameSaveId);
        var display = settingsDisplayUpdater.upset(request.getSettingsDisplay(), gameSaveId);
        var sound = settingsSoundUpdater.upset(request.getSettingsSound(), gameSaveId);
        return new Settings(
                gameSaveId,
                general,
                display,
                sound
        );
    }

}
