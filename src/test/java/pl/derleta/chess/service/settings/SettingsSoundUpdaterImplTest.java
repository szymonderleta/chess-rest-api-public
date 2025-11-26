package pl.derleta.chess.service.settings;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.settings.SettingsSoundEntity;
import pl.derleta.chess.domain.model.settings.SettingsSound;
import pl.derleta.chess.domain.request.settings.SettingsSoundRequest;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.exceptions.InvalidRequestObjectException;
import pl.derleta.chess.mapper.settings.SettingsSoundMapper;
import pl.derleta.chess.repository.settings.SettingsSoundRepository;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;
import static pl.derleta.chess.exceptions.InvalidRequestObjectException.NULL_SETTINGS_SOUND_REQUEST;


@ExtendWith(MockitoExtension.class)
class SettingsSoundUpdaterImplTest {

    @Mock
    SettingsSoundRepository repository;
    @Mock
    SettingsSoundMapper mapper;

    @InjectMocks
    SettingsSoundUpdaterImpl updater;

    @Test
    void upset_existingEntity_updatesFieldsAndReturnsModel() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsSoundRequest request = mock(SettingsSoundRequest.class);
        SettingsSoundEntity entity = new SettingsSoundEntity();
        SettingsSound model = mock(SettingsSound.class);

        when(repository.findById(gameSaveId)).thenReturn(Optional.of(entity));
        when(request.getMuted()).thenReturn(true);
        when(request.getVolumeMaster()).thenReturn(100);
        when(request.getVolumeMusic()).thenReturn(80);
        when(request.getVolumeEffects()).thenReturn(90);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        SettingsSound result = updater.upset(request, gameSaveId);

        // Assert
        assertThat(result).isEqualTo(model);
        assertThat(entity.getMuted()).isTrue();
        assertThat(entity.getVolumeMaster()).isEqualTo(100);
        assertThat(entity.getVolumeMusic()).isEqualTo(80);
        assertThat(entity.getVolumeEffects()).isEqualTo(90);
        assertThat(entity.getUpdatedAt()).isNotNull();
        verify(repository).save(entity);
    }

    @Test
    void upset_entityNotExists_createsNewEntityAndReturnsModel() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsSoundRequest request = mock(SettingsSoundRequest.class);
        SettingsSoundEntity entity = new SettingsSoundEntity();
        SettingsSound model = mock(SettingsSound.class);

        when(repository.findById(gameSaveId)).thenReturn(Optional.empty());
        when(mapper.toEntity(request, gameSaveId)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        SettingsSound result = updater.upset(request, gameSaveId);

        // Assert
        assertThat(result).isEqualTo(model);
        assertThat(entity.getCreatedAt()).isNotNull();
        assertThat(entity.getUpdatedAt()).isNotNull();
        verify(repository).save(entity);
    }

    @Test
    void upset_existingEntity_doesNotOverwriteCreatedAt() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsSoundRequest request = mock(SettingsSoundRequest.class);
        SettingsSoundEntity entity = new SettingsSoundEntity();
        entity.setCreatedAt(new java.sql.Timestamp(123456789L));
        SettingsSound model = mock(SettingsSound.class);

        when(repository.findById(gameSaveId)).thenReturn(Optional.of(entity));
        when(request.getMuted()).thenReturn(true);
        when(request.getVolumeMaster()).thenReturn(100);
        when(request.getVolumeMusic()).thenReturn(80);
        when(request.getVolumeEffects()).thenReturn(90);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        updater.upset(request, gameSaveId);

        // Assert
        assertThat(entity.getCreatedAt()).isEqualTo(new java.sql.Timestamp(123456789L));
    }

    @Test
    void upset_repositoryThrowsException_propagatesException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsSoundRequest request = mock(SettingsSoundRequest.class);

        when(repository.findById(gameSaveId)).thenThrow(new RuntimeException("DB error"));

        // Act & Assert
        org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class, () -> updater.upset(request, gameSaveId));
    }

    @Test
    void update_nullRequest_throwsInvalidRequestObjectException() {
        // Act & Assert
        org.junit.jupiter.api.Assertions.assertThrows(InvalidRequestObjectException.class,
                () -> updater.upset(null, UUID.randomUUID()),
                NULL_SETTINGS_SOUND_REQUEST);
    }

    @Test
    void update_nullGameSaveId_throwsInvalidQueryParameterException() {
        // Arrange
        SettingsSoundRequest request = mock(SettingsSoundRequest.class);

        // Act & Assert
        org.junit.jupiter.api.Assertions.assertThrows(InvalidQueryParameterException.class,
                () -> updater.upset(request, null),
                NULL_GAME_SAVE_ID);
    }

}
