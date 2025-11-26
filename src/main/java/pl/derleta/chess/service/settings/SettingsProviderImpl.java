package pl.derleta.chess.service.settings;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.settings.Settings;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.util.ParameterValidator;

import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;


/**
 * Service implementation for providing settings.
 * This class is annotated with @Service to indicate that it is a Spring-managed service component.
 * It uses constructor-based dependency injection, as indicated by the @RequiredArgsConstructor annotation.
 */
@Service
@RequiredArgsConstructor
public class SettingsProviderImpl implements SettingsProvider {

    /**
     * Service for providing general settings.
     */
    @NonNull
    private final SettingsGeneralProvider settingsGeneralProvider;

    /**
     * Service for providing display settings.
     */
    @NonNull
    private final SettingsDisplayProvider settingsDisplayProvider;

    /**
     * Service for providing sound settings.
     */
    @NonNull
    private final SettingsSoundProvider settingsSoundProvider;

    /**
     * Retrieves the settings for the given game save ID.
     *
     * @param gameSaveId the unique identifier for the game save.
     * @return the settings model containing general, display, and sound settings.
     * @throws InvalidQueryParameterException if the gameSaveId is null.
     */
    @Override
    public Settings findByGameSaveId(final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        var settingsGeneral = settingsGeneralProvider.findById(gameSaveId);
        var settingsDisplay = settingsDisplayProvider.findById(gameSaveId);
        var settingsSound = settingsSoundProvider.findById(gameSaveId);
        return new Settings(
                gameSaveId,
                settingsGeneral,
                settingsDisplay,
                settingsSound
        );
    }

}
