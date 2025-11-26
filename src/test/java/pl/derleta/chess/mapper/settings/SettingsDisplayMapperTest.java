package pl.derleta.chess.mapper.settings;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.settings.SettingsDisplayEntity;
import pl.derleta.chess.domain.model.settings.SettingsDisplay;
import pl.derleta.chess.domain.request.settings.SettingsDisplayRequest;
import pl.derleta.chess.factory.SettingsTestFactory;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class SettingsDisplayMapperTest {

    private final SettingsDisplayMapper mapper = new SettingsDisplayMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        SettingsDisplayEntity entity = SettingsTestFactory.createSettingsDisplayEntity();

        // Act
        SettingsDisplay result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.autoChange()).isEqualTo(entity.getAutoChange());
                    assertThat(item.theme())
                            .isNotNull()
                            .satisfies(theme -> {
                                assertThat(theme.id()).isEqualTo(entity.getTheme().getId());
                                assertThat(theme.name()).isEqualTo(entity.getTheme().getName());
                            });
                    assertThat(item.createdAt()).isEqualTo(entity.getCreatedAt());
                    assertThat(item.updatedAt()).isEqualTo(entity.getUpdatedAt());
                });
    }

    @Test
    void toEntity_setsGameSaveIdCorrectly() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsDisplayRequest request = SettingsTestFactory.createSettingsDisplayRequest();

        // Act
        SettingsDisplayEntity entity = mapper.toEntity(request, gameSaveId);

        // Assert
        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isEqualTo(gameSaveId);
        assertThat(entity.getAutoChange()).isEqualTo(request.getAutoChange());
        assertThat(entity.getTheme()).isNotNull()
                .satisfies(theme -> {
                    assertThat(theme.getId()).isEqualTo(request.getTheme().id());
                    assertThat(theme.getName()).isEqualTo(request.getTheme().name());
                });
        assertThat(entity.getUpdatedAt()).isNull(); // should be set to null or current timestamp by the database
        assertThat(entity.getCreatedAt()).isNull();
    }

}
