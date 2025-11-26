package pl.derleta.chess.service.settings;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.reference.ThemeEntity;
import pl.derleta.chess.domain.entity.settings.SettingsDisplayEntity;
import pl.derleta.chess.domain.model.reference.Theme;
import pl.derleta.chess.domain.model.settings.SettingsDisplay;
import pl.derleta.chess.domain.request.settings.SettingsDisplayRequest;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.exceptions.InvalidRequestObjectException;
import pl.derleta.chess.factory.SettingsTestFactory;
import pl.derleta.chess.mapper.reference.ThemeMapper;
import pl.derleta.chess.mapper.settings.SettingsDisplayMapper;
import pl.derleta.chess.repository.settings.SettingsDisplayRepository;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;
import static pl.derleta.chess.exceptions.InvalidRequestObjectException.NULL_SETTINGS_DISPLAY_REQUEST;


@ExtendWith(MockitoExtension.class)
class SettingsDisplayUpdaterImplTest {

    @Mock
    SettingsDisplayRepository repository;
    @Mock
    SettingsDisplayMapper mapper;
    @Mock
    ThemeMapper themeMapper;

    @InjectMocks
    SettingsDisplayUpdaterImpl updater;

    @Test
    void upset_existingEntity_updatesFieldsAndReturnsModel() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsDisplayRequest request = mock(SettingsDisplayRequest.class);
        SettingsDisplayEntity entity = new SettingsDisplayEntity();
        ThemeEntity themeEntity = SettingsTestFactory.createThemeEntity();
        Theme themeModel = SettingsTestFactory.createTheme();
        SettingsDisplay model = mock(SettingsDisplay.class);

        when(repository.findById(gameSaveId)).thenReturn(Optional.of(entity));
        when(request.getAutoChange()).thenReturn(true);
        when(request.getTheme()).thenReturn(themeModel);
        when(themeMapper.toEntity(themeModel)).thenReturn(themeEntity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        SettingsDisplay result = updater.upset(request, gameSaveId);

        // Assert
        assertThat(result).isEqualTo(model);
        assertThat(entity.getAutoChange()).isTrue();
        assertThat(entity.getTheme()).isEqualTo(themeEntity);
        assertThat(entity.getUpdatedAt()).isNotNull();
        verify(repository).save(entity);
    }

    @Test
    void upset_entityNotExists_createsNewEntityAndReturnsModel() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsDisplayRequest request = mock(SettingsDisplayRequest.class);
        SettingsDisplayEntity entity = new SettingsDisplayEntity();
        SettingsDisplay model = mock(SettingsDisplay.class);

        when(repository.findById(gameSaveId)).thenReturn(Optional.empty());
        when(mapper.toEntity(request, gameSaveId)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        SettingsDisplay result = updater.upset(request, gameSaveId);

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
        SettingsDisplayRequest request = mock(SettingsDisplayRequest.class);
        SettingsDisplayEntity entity = new SettingsDisplayEntity();
        entity.setCreatedAt(new java.sql.Timestamp(123456789L));
        ThemeEntity themeEntity = SettingsTestFactory.createThemeEntity();
        Theme themeModel = SettingsTestFactory.createTheme();
        SettingsDisplay model = mock(SettingsDisplay.class);

        when(repository.findById(gameSaveId)).thenReturn(Optional.of(entity));
        when(request.getAutoChange()).thenReturn(true);
        when(request.getTheme()).thenReturn(themeModel);
        when(themeMapper.toEntity(themeModel)).thenReturn(themeEntity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        updater.upset(request, gameSaveId);

        // Assert
        assertThat(entity.getCreatedAt()).isEqualTo(new java.sql.Timestamp(123456789L));
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void upset_existingEntity_nullTheme_setsNullThemeEntity() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsDisplayRequest request = mock(SettingsDisplayRequest.class);
        SettingsDisplayEntity entity = new SettingsDisplayEntity();
        SettingsDisplay model = mock(SettingsDisplay.class);

        when(repository.findById(gameSaveId)).thenReturn(Optional.of(entity));
        when(request.getAutoChange()).thenReturn(true);
        when(request.getTheme()).thenReturn(null);
        when(themeMapper.toEntity(null)).thenReturn(null);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        updater.upset(request, gameSaveId);

        // Assert
        assertThat(entity.getTheme()).isNull();
    }

    @Test
    void upset_repositoryThrowsException_propagatesException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsDisplayRequest request = mock(SettingsDisplayRequest.class);

        when(repository.findById(gameSaveId)).thenThrow(new RuntimeException("DB error"));

        // Act & Assert
        org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class, () -> updater.upset(request, gameSaveId));
    }

    @Test
    void upset_entityNotExists_doesNotCallThemeMapper() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsDisplayRequest request = mock(SettingsDisplayRequest.class);
        SettingsDisplayEntity entity = new SettingsDisplayEntity();
        SettingsDisplay model = mock(SettingsDisplay.class);

        when(repository.findById(gameSaveId)).thenReturn(Optional.empty());
        when(mapper.toEntity(request, gameSaveId)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        updater.upset(request, gameSaveId);

        // Assert
        verifyNoInteractions(themeMapper);
    }

    @Test
    void update_nullRequest_throwsInvalidRequestObjectException() {
        // Act & Assert
        org.junit.jupiter.api.Assertions.assertThrows(InvalidRequestObjectException.class,
                () -> updater.upset(null, UUID.randomUUID()),
                NULL_SETTINGS_DISPLAY_REQUEST);
    }

    @Test
    void update_nullGameSaveId_throwsInvalidQueryParameterException() {
        // Arrange
        SettingsDisplayRequest request = mock(SettingsDisplayRequest.class);

        // Act & Assert
        org.junit.jupiter.api.Assertions.assertThrows(InvalidQueryParameterException.class,
                () -> updater.upset(request, null),
                NULL_GAME_SAVE_ID);
    }

}
