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
import pl.derleta.chess.exceptions.InvalidQueryParameterException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class SettingsProviderImplTest {

    @Mock
    private SettingsGeneralProvider settingsGeneralProvider;
    @Mock
    private SettingsDisplayProvider settingsDisplayProvider;
    @Mock
    private SettingsSoundProvider settingsSoundProvider;

    @InjectMocks
    private SettingsProviderImpl provider;

    @Test
    void shouldThrowException_whenGameSaveIdIsNull() {
        assertThatThrownBy(() -> provider.findByGameSaveId(null))
                .isInstanceOf(InvalidQueryParameterException.class);
    }

    @Test
    void shouldReturnSettings_whenProvidersReturnModels() {
        UUID gameSaveId = UUID.randomUUID();
        SettingsGeneral general = mock(SettingsGeneral.class);
        SettingsDisplay display = mock(SettingsDisplay.class);
        SettingsSound sound = mock(SettingsSound.class);

        when(settingsGeneralProvider.findById(gameSaveId)).thenReturn(general);
        when(settingsDisplayProvider.findById(gameSaveId)).thenReturn(display);
        when(settingsSoundProvider.findById(gameSaveId)).thenReturn(sound);

        Settings result = provider.findByGameSaveId(gameSaveId);

        assertThat(result.gameSaveId()).isEqualTo(gameSaveId);
        assertThat(result.general()).isEqualTo(general);
        assertThat(result.display()).isEqualTo(display);
        assertThat(result.sound()).isEqualTo(sound);

        verify(settingsGeneralProvider).findById(gameSaveId);
        verify(settingsDisplayProvider).findById(gameSaveId);
        verify(settingsSoundProvider).findById(gameSaveId);
    }

}
