package pl.derleta.chess.service.settings;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.reference.DifficultyEntity;
import pl.derleta.chess.domain.entity.settings.SettingsGeneralEntity;
import pl.derleta.chess.domain.model.reference.Difficulty;
import pl.derleta.chess.domain.model.settings.SettingsGeneral;
import pl.derleta.chess.domain.request.settings.SettingsGeneralRequest;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.exceptions.InvalidRequestObjectException;
import pl.derleta.chess.factory.SettingsTestFactory;
import pl.derleta.chess.mapper.reference.DifficultyMapper;
import pl.derleta.chess.mapper.settings.SettingsGeneralMapper;
import pl.derleta.chess.repository.settings.SettingsGeneralRepository;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;
import static pl.derleta.chess.exceptions.InvalidRequestObjectException.NULL_SETTINGS_GENERAL_REQUEST;


@ExtendWith(MockitoExtension.class)
class SettingsGeneralUpdaterImplTest {

    @Mock
    SettingsGeneralRepository repository;
    @Mock
    SettingsGeneralMapper mapper;
    @Mock
    DifficultyMapper difficultyMapper;

    @InjectMocks
    SettingsGeneralUpdaterImpl updater;

    @Test
    void upset_existingEntity_updatesFieldsAndReturnsModel() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsGeneralRequest request = mock(SettingsGeneralRequest.class);
        SettingsGeneralEntity entity = new SettingsGeneralEntity();
        DifficultyEntity difficultyEntity = SettingsTestFactory.createDifficultyEntity();
        Difficulty difficultyModel = SettingsTestFactory.createDifficulty();
        SettingsGeneral model = mock(SettingsGeneral.class);

        when(repository.findById(gameSaveId)).thenReturn(Optional.of(entity));
        when(request.getAutoPromotionQueen()).thenReturn(true);
        when(request.getBonusContent()).thenReturn(false);
        when(request.getDifficulty()).thenReturn(difficultyModel);
        when(difficultyMapper.toEntity(difficultyModel)).thenReturn(difficultyEntity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        SettingsGeneral result = updater.upset(request, gameSaveId);

        // Assert
        assertThat(result).isEqualTo(model);
        assertThat(entity.getAutoPromotionQueen()).isTrue();
        assertThat(entity.getBonusContent()).isFalse();
        assertThat(entity.getDifficulty()).isEqualTo(difficultyEntity);
        assertThat(entity.getUpdatedAt()).isNotNull();
        verify(repository).save(entity);
    }

    @Test
    void upset_entityNotExists_createsNewEntityAndReturnsModel() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsGeneralRequest request = mock(SettingsGeneralRequest.class);
        SettingsGeneralEntity entity = new SettingsGeneralEntity();
        SettingsGeneral model = mock(SettingsGeneral.class);

        when(repository.findById(gameSaveId)).thenReturn(Optional.empty());
        when(mapper.toEntity(request, gameSaveId)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        SettingsGeneral result = updater.upset(request, gameSaveId);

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
        SettingsGeneralRequest request = mock(SettingsGeneralRequest.class);
        SettingsGeneralEntity entity = new SettingsGeneralEntity();
        entity.setCreatedAt(new java.sql.Timestamp(123456789L));
        DifficultyEntity difficultyEntity = SettingsTestFactory.createDifficultyEntity();
        Difficulty difficultyModel = SettingsTestFactory.createDifficulty();
        SettingsGeneral model = mock(SettingsGeneral.class);

        when(repository.findById(gameSaveId)).thenReturn(Optional.of(entity));
        when(request.getAutoPromotionQueen()).thenReturn(true);
        when(request.getBonusContent()).thenReturn(false);
        when(request.getDifficulty()).thenReturn(difficultyModel);
        when(difficultyMapper.toEntity(difficultyModel)).thenReturn(difficultyEntity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        updater.upset(request, gameSaveId);

        // Assert
        assertThat(entity.getCreatedAt()).isEqualTo(new java.sql.Timestamp(123456789L));
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void upset_existingEntity_nullDifficulty_setsNullDifficultyEntity() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsGeneralRequest request = mock(SettingsGeneralRequest.class);
        SettingsGeneralEntity entity = new SettingsGeneralEntity();
        SettingsGeneral model = mock(SettingsGeneral.class);

        when(repository.findById(gameSaveId)).thenReturn(Optional.of(entity));
        when(request.getAutoPromotionQueen()).thenReturn(true);
        when(request.getBonusContent()).thenReturn(false);
        when(request.getDifficulty()).thenReturn(null);
        when(difficultyMapper.toEntity(null)).thenReturn(null);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        updater.upset(request, gameSaveId);

        // Assert
        assertThat(entity.getDifficulty()).isNull();
    }

    @Test
    void upset_repositoryThrowsException_propagatesException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsGeneralRequest request = mock(SettingsGeneralRequest.class);

        when(repository.findById(gameSaveId)).thenThrow(new RuntimeException("DB error"));

        // Act & Assert
        org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class, () -> updater.upset(request, gameSaveId));
    }

    @Test
    void upset_entityNotExists_doesNotCallDifficultyMapper() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsGeneralRequest request = mock(SettingsGeneralRequest.class);
        SettingsGeneralEntity entity = new SettingsGeneralEntity();
        SettingsGeneral model = mock(SettingsGeneral.class);

        when(repository.findById(gameSaveId)).thenReturn(Optional.empty());
        when(mapper.toEntity(request, gameSaveId)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        updater.upset(request, gameSaveId);

        // Assert
        verifyNoInteractions(difficultyMapper);
    }

    @Test
    void update_nullRequest_throwsInvalidRequestObjectException() {
        // Act & Assert
        org.junit.jupiter.api.Assertions.assertThrows(InvalidRequestObjectException.class,
                () -> updater.upset(null, UUID.randomUUID()),
                NULL_SETTINGS_GENERAL_REQUEST);
    }

    @Test
    void update_nullGameSaveId_throwsInvalidQueryParameterException() {
        // Arrange
        SettingsGeneralRequest request = mock(SettingsGeneralRequest.class);

        // Act & Assert
        org.junit.jupiter.api.Assertions.assertThrows(InvalidQueryParameterException.class,
                () -> updater.upset(request, null),
                NULL_GAME_SAVE_ID);
    }

}
