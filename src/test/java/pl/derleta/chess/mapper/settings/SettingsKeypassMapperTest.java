package pl.derleta.chess.mapper.settings;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.settings.SettingsKeypassEntity;
import pl.derleta.chess.domain.model.settings.SettingsKeypass;
import pl.derleta.chess.domain.request.settings.SettingsKeypassRequest;
import pl.derleta.chess.domain.response.settings.SettingsKeypassResponse;
import pl.derleta.chess.factory.KeypassTestFactory;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class SettingsKeypassMapperTest {

    private final SettingsKeypassMapper mapper = new SettingsKeypassMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        SettingsKeypassEntity entity = KeypassTestFactory.createSettingsKeypassEntity();

        // Act
        SettingsKeypass result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.gameSaveId()).isEqualTo(entity.getGameSaveId());
                    assertThat(item.isActive()).isEqualTo(entity.getIsActive());
                    assertThat(item.keypass())
                            .isNotNull()
                            .satisfies(keypass -> {
                                assertThat(keypass.id()).isEqualTo(entity.getKeypass().getId());
                                assertThat(keypass.code()).isEqualTo(entity.getKeypass().getCode());
                                assertThat(keypass.name()).isEqualTo(entity.getKeypass().getName());
                                assertThat(keypass.description()).isEqualTo(entity.getKeypass().getDescription());
                                assertThat(keypass.createdAt()).isEqualTo(entity.getKeypass().getCreatedAt());
                            });
                });
    }

    @Test
    void toResponse_validEntity_returnsModelObject() {
        // Arrange
        SettingsKeypass model = KeypassTestFactory.createSettingsKeypass();

        // Act
        SettingsKeypassResponse result = mapper.toResponse(model);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.getId()).isEqualTo(model.id());
                    assertThat(item.getGameSaveId()).isEqualTo(model.gameSaveId());
                    assertThat(item.getIsActive()).isEqualTo(model.isActive());
                    assertThat(item.getKeypass())
                            .isNotNull()
                            .satisfies(keypass -> {
                                assertThat(keypass.id()).isEqualTo(model.keypass().id());
                                assertThat(keypass.code()).isEqualTo(model.keypass().code());
                                assertThat(keypass.name()).isEqualTo(model.keypass().name());
                                assertThat(keypass.description()).isEqualTo(model.keypass().description());
                                assertThat(keypass.createdAt()).isEqualTo(model.keypass().createdAt());
                            });
                    assertThat(item.getCreatedAt()).isEqualTo(model.createdAt());
                    assertThat(item.getUpdatedAt()).isEqualTo(model.updatedAt());
                });
    }

    @Test
    void toEntity_setsGameSaveIdCorrectly() {
        // Arrange
        UUID id = UUID.randomUUID();
        SettingsKeypassRequest request = KeypassTestFactory.createSettingsKeypassRequestWithId(id);
        UUID gameSaveId = UUID.randomUUID();

        // Act
        SettingsKeypassEntity entity = mapper.toEntity(request, gameSaveId);

        // Assert
        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isEqualTo(request.getId());
        assertThat(entity.getGameSaveId()).isEqualTo(gameSaveId);

        assertThat(entity.getKeypass()).isNotNull();
        assertThat(entity.getKeypass().getId()).isEqualTo(request.getKeypass().id());
        assertThat(entity.getKeypass().getCode()).isEqualTo(request.getKeypass().code());
        assertThat(entity.getKeypass().getName()).isEqualTo(request.getKeypass().name());
        assertThat(entity.getKeypass().getDescription()).isEqualTo(request.getKeypass().description());
        assertThat(entity.getKeypass().getCreatedAt()).isEqualTo(request.getKeypass().createdAt());

        assertThat(entity.getIsActive()).isEqualTo(request.getIsActive());
        assertThat(entity.getUpdatedAt()).isNull(); // should be set to null or current timestamp by the database
    }

}
