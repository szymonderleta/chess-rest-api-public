package pl.derleta.chess.mapper.settings;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.settings.SettingsSoundEntity;
import pl.derleta.chess.domain.model.settings.SettingsSound;
import pl.derleta.chess.domain.request.settings.SettingsSoundRequest;
import pl.derleta.chess.factory.SettingsTestFactory;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SettingsSoundMapperTest {

    private final SettingsSoundMapper mapper = new SettingsSoundMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        SettingsSoundEntity entity = SettingsTestFactory.createSettingsSoundEntity();

        // Act
        SettingsSound result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.muted()).isEqualTo(entity.getMuted());
                    assertThat(item.volumeMaster()).isEqualTo(entity.getVolumeMaster());
                    assertThat(item.volumeMusic()).isEqualTo(entity.getVolumeMusic());
                    assertThat(item.volumeEffects()).isEqualTo(entity.getVolumeEffects());
                    assertThat(item.createdAt()).isEqualTo(entity.getCreatedAt());
                    assertThat(item.updatedAt()).isEqualTo(entity.getUpdatedAt());
                });
    }

    @Test
    void toEntity_setsGameSaveIdCorrectly() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsSoundRequest request = SettingsTestFactory.createSettingsSoundRequest();

        // Act
        SettingsSoundEntity entity = mapper.toEntity(request, gameSaveId);

        // Assert
        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isEqualTo(gameSaveId);
        assertThat(entity.getMuted()).isEqualTo(request.getMuted());
        assertThat(entity.getVolumeMaster()).isEqualTo(request.getVolumeMaster());
        assertThat(entity.getVolumeMusic()).isEqualTo(request.getVolumeMusic());
        assertThat(entity.getVolumeEffects()).isEqualTo(request.getVolumeEffects());
        assertThat(entity.getUpdatedAt()).isNull(); // should be set to null or current timestamp by the database
        assertThat(entity.getCreatedAt()).isNull();
    }

}
