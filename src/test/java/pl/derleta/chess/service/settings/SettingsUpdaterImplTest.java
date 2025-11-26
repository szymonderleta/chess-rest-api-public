package pl.derleta.chess.service.settings;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.settings.Settings;
import pl.derleta.chess.domain.model.settings.SettingsDisplay;
import pl.derleta.chess.domain.model.settings.SettingsGeneral;
import pl.derleta.chess.domain.model.settings.SettingsSound;
import pl.derleta.chess.domain.request.game.save.GameSaveCreateDataRequest;
import pl.derleta.chess.domain.request.settings.SettingsDisplayRequest;
import pl.derleta.chess.domain.request.settings.SettingsGeneralRequest;
import pl.derleta.chess.domain.request.settings.SettingsRequest;
import pl.derleta.chess.domain.request.settings.SettingsSoundRequest;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.exceptions.InvalidRequestObjectException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;
import static pl.derleta.chess.exceptions.InvalidRequestObjectException.NULL_SETTINGS_REQUEST;


@ExtendWith(MockitoExtension.class)
class SettingsUpdaterImplTest {

    @Mock
    SettingsGeneralUpdater settingsGeneralUpdater;
    @Mock
    SettingsDisplayUpdater settingsDisplayUpdater;
    @Mock
    SettingsSoundUpdater settingsSoundUpdater;

    @InjectMocks
    SettingsUpdaterImpl updater;

    @Test
    void update_validRequest_returnsSettingsWithAllSections() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsGeneralRequest generalRequest = mock(SettingsGeneralRequest.class);
        SettingsDisplayRequest displayRequest = mock(SettingsDisplayRequest.class);
        SettingsSoundRequest soundRequest = mock(SettingsSoundRequest.class);
        SettingsRequest request = mock(SettingsRequest.class);

        SettingsGeneral general = mock(SettingsGeneral.class);
        SettingsDisplay display = mock(SettingsDisplay.class);
        SettingsSound sound = mock(SettingsSound.class);

        when(request.getGameSaveId()).thenReturn(gameSaveId);
        when(request.getGeneral()).thenReturn(generalRequest);
        when(request.getDisplay()).thenReturn(displayRequest);
        when(request.getSound()).thenReturn(soundRequest);

        when(settingsGeneralUpdater.upset(generalRequest, gameSaveId)).thenReturn(general);
        when(settingsDisplayUpdater.upset(displayRequest, gameSaveId)).thenReturn(display);
        when(settingsSoundUpdater.upset(soundRequest, gameSaveId)).thenReturn(sound);

        // Act
        Settings result = updater.update(request);

        // Assert
        assertThat(result.gameSaveId()).isEqualTo(gameSaveId);
        assertThat(result.general()).isEqualTo(general);
        assertThat(result.display()).isEqualTo(display);
        assertThat(result.sound()).isEqualTo(sound);

        verify(settingsGeneralUpdater).upset(generalRequest, gameSaveId);
        verify(settingsDisplayUpdater).upset(displayRequest, gameSaveId);
        verify(settingsSoundUpdater).upset(soundRequest, gameSaveId);
    }

    @Test
    void update_whenUpdaterThrowsException_propagatesException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsGeneralRequest generalRequest = mock(SettingsGeneralRequest.class);
        SettingsRequest request = mock(SettingsRequest.class);

        when(request.getGameSaveId()).thenReturn(gameSaveId);
        when(request.getGeneral()).thenReturn(generalRequest);
        when(settingsGeneralUpdater.upset(generalRequest, gameSaveId)).thenThrow(new RuntimeException("error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> updater.update(request));
    }

    @Test
    void update_nullRequest_throwsInvalidRequestObjectException() {
        // Act & Assert
        assertThrows(InvalidRequestObjectException.class,
                () -> updater.update(null),
                NULL_SETTINGS_REQUEST);
    }

    @Test
    void update_nullGameSaveId_throwsInvalidQueryParameterException() {
        // Arrange
        SettingsRequest request = mock(SettingsRequest.class);
        when(request.getGameSaveId()).thenReturn(null);

        // Act & Assert
        assertThrows(InvalidQueryParameterException.class,
                () -> updater.update(request),
                NULL_GAME_SAVE_ID);
    }

    @Test
    void create_validRequest_returnsSettingsWithAllSections() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveCreateDataRequest request = mock(GameSaveCreateDataRequest.class);
        SettingsGeneralRequest generalRequest = mock(SettingsGeneralRequest.class);
        SettingsDisplayRequest displayRequest = mock(SettingsDisplayRequest.class);
        SettingsSoundRequest soundRequest = mock(SettingsSoundRequest.class);

        SettingsGeneral general = mock(SettingsGeneral.class);
        SettingsDisplay display = mock(SettingsDisplay.class);
        SettingsSound sound = mock(SettingsSound.class);

        when(request.getSettingsGeneral()).thenReturn(generalRequest);
        when(request.getSettingsDisplay()).thenReturn(displayRequest);
        when(request.getSettingsSound()).thenReturn(soundRequest);

        when(settingsGeneralUpdater.upset(generalRequest, gameSaveId)).thenReturn(general);
        when(settingsDisplayUpdater.upset(displayRequest, gameSaveId)).thenReturn(display);
        when(settingsSoundUpdater.upset(soundRequest, gameSaveId)).thenReturn(sound);

        // Act
        Settings result = updater.create(request, gameSaveId);

        // Assert
        assertThat(result.gameSaveId()).isEqualTo(gameSaveId);
        assertThat(result.general()).isEqualTo(general);
        assertThat(result.display()).isEqualTo(display);
        assertThat(result.sound()).isEqualTo(sound);

        verify(settingsGeneralUpdater).upset(generalRequest, gameSaveId);
        verify(settingsDisplayUpdater).upset(displayRequest, gameSaveId);
        verify(settingsSoundUpdater).upset(soundRequest, gameSaveId);
    }

    @Test
    void create_nullGameSaveId_throwsInvalidQueryParameterException() {
        // Arrange
        GameSaveCreateDataRequest request = mock(GameSaveCreateDataRequest.class);

        // Act & Assert
        assertThrows(InvalidQueryParameterException.class, () -> updater.create(request, null));
    }

}
