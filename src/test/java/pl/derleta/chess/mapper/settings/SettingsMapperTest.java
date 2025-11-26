package pl.derleta.chess.mapper.settings;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.settings.Settings;
import pl.derleta.chess.domain.response.settings.SettingsResponse;
import pl.derleta.chess.factory.SettingsTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;


class SettingsMapperTest {

    private final SettingsMapper mapper = new SettingsMapperImpl();

    @Test
    @Transactional
    void toResponse_validEntity_returnsResponseObject() {
        // Arrange
        Settings model = SettingsTestFactory.createSettings();

        // Act
        SettingsResponse result = mapper.toResponse(model);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(response -> {
                    assertThat(response.getGameSaveId()).isEqualTo(model.gameSaveId());
                    assertThat(response.getGeneral()).isEqualTo(model.general());
                    assertThat(response.getDisplay()).isEqualTo(model.display());
                    assertThat(response.getSound()).isEqualTo(model.sound());
                });
    }

}
