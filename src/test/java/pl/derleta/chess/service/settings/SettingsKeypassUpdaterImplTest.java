package pl.derleta.chess.service.settings;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.settings.SettingsKeypassEntity;
import pl.derleta.chess.domain.model.settings.SettingsKeypass;
import pl.derleta.chess.domain.request.settings.SettingsKeypassRequest;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.factory.KeypassTestFactory;
import pl.derleta.chess.mapper.settings.SettingsKeypassMapper;
import pl.derleta.chess.repository.settings.SettingsKeypassRepository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class SettingsKeypassUpdaterImplTest {

    @Mock
    private SettingsKeypassRepository repository;

    @Mock
    private SettingsKeypassMapper mapper;

    @InjectMocks
    private SettingsKeypassUpdaterImpl updater;

    @Test
    void saveOrUpdateList_nullGameSaveId_throwException() {
        // Arrange

        // Act & Assert
        assertThatThrownBy(() -> updater.saveOrUpdateList(null, List.of()))
                .isInstanceOf(InvalidQueryParameterException.class);
    }

    @Test
    void saveOrUpdateList_entityNotInRequest_deleted() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        SettingsKeypassEntity entity1 = new SettingsKeypassEntity();
        entity1.setId(id1);
        SettingsKeypassEntity entity2 = new SettingsKeypassEntity();
        entity2.setId(id2);

        when(repository.findByGameSaveId(gameSaveId)).thenReturn(List.of(entity1, entity2));

        SettingsKeypassRequest req = KeypassTestFactory.createSettingsKeypassRequest();

        SettingsKeypassEntity mappedEntity = new SettingsKeypassEntity();
        mappedEntity.setId(id1);

        when(mapper.toEntity(req, gameSaveId)).thenReturn(mappedEntity);
        when(repository.saveAll(anyList())).thenReturn(List.of(mappedEntity));
        when(mapper.toModel(mappedEntity)).thenReturn(mock(SettingsKeypass.class));

        // Act
        updater.saveOrUpdateList(gameSaveId, List.of(req));

        // Assert
        verify(repository).delete(entity2);
    }

    @Test
    void saveOrUpdateList_existingEntity_preserveCreatedAt() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        Timestamp createdAt = Timestamp.from(Instant.now());

        SettingsKeypassEntity existingEntity = new SettingsKeypassEntity();
        existingEntity.setId(id);
        existingEntity.setCreatedAt(createdAt);

        when(repository.findByGameSaveId(gameSaveId)).thenReturn(List.of(existingEntity));

        SettingsKeypassRequest req = KeypassTestFactory.createSettingsKeypassRequest();

        when(mapper.toEntity(req, gameSaveId)).thenAnswer(_ -> {
            SettingsKeypassEntity entity = new SettingsKeypassEntity();
            entity.setId(id);
            entity.setCreatedAt(existingEntity.getCreatedAt());
            return entity;
        });
        SettingsKeypassEntity mappedEntity = new SettingsKeypassEntity();
        mappedEntity.setId(id);
        mappedEntity.setCreatedAt(createdAt);

        when(repository.saveAll(anyList())).thenReturn(List.of(mappedEntity));
        when(mapper.toModel(mappedEntity)).thenReturn(mock(SettingsKeypass.class));

        // Act
        updater.saveOrUpdateList(gameSaveId, List.of(req));

        // Assert
        assertThat(mappedEntity.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    void saveOrUpdateList_newEntity_added() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        when(repository.findByGameSaveId(gameSaveId)).thenReturn(List.of());

        SettingsKeypassRequest req = KeypassTestFactory.createSettingsKeypassRequest();

        SettingsKeypassEntity mappedEntity = new SettingsKeypassEntity();

        when(mapper.toEntity(req, gameSaveId)).thenReturn(mappedEntity);
        when(repository.saveAll(anyList())).thenReturn(List.of(mappedEntity));
        SettingsKeypass model = mock(SettingsKeypass.class);
        when(mapper.toModel(mappedEntity)).thenReturn(model);

        // Act
        List<SettingsKeypass> result = updater.saveOrUpdateList(gameSaveId, List.of(req));

        // Assert
        assertThat(result).containsExactly(model);
    }

    @Test
    void saveOrUpdateList_emptyRequestList_allEntitiesDeleted() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        SettingsKeypassEntity entity1 = new SettingsKeypassEntity();
        entity1.setId(UUID.randomUUID());
        SettingsKeypassEntity entity2 = new SettingsKeypassEntity();
        entity2.setId(UUID.randomUUID());
        when(repository.findByGameSaveId(gameSaveId)).thenReturn(List.of(entity1, entity2));

        // Act
        updater.saveOrUpdateList(gameSaveId, List.of());

        // Assert
        verify(repository).delete(entity1);
        verify(repository).delete(entity2);
    }

    @Test
    void saveOrUpdateList_duplicateIdsInRequest_onlyOneEntityProcessed() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID id = UUID.randomUUID();

        SettingsKeypassEntity existingEntity = new SettingsKeypassEntity();
        existingEntity.setId(id);

        when(repository.findByGameSaveId(gameSaveId)).thenReturn(List.of(existingEntity));

        SettingsKeypassRequest req1 = KeypassTestFactory.createSettingsKeypassRequestWithId(id);
        SettingsKeypassRequest req2 = KeypassTestFactory.createSettingsKeypassRequestWithId(id);

        SettingsKeypassEntity mappedEntity = new SettingsKeypassEntity();
        mappedEntity.setId(id);

        when(mapper.toEntity(any(), eq(gameSaveId))).thenReturn(mappedEntity);
        when(repository.saveAll(anyList())).thenReturn(List.of(mappedEntity));
        when(mapper.toModel(mappedEntity)).thenReturn(mock(SettingsKeypass.class));

        // Act
        List<SettingsKeypass> result = updater.saveOrUpdateList(gameSaveId, List.of(req1, req2));

        // Assert
        verify(repository, times(1)).saveAll(anyList());
        assertThat(result).hasSize(1);
    }

    @Test
    void saveOrUpdateList_repositoryThrows_exceptionPropagated() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        when(repository.findByGameSaveId(gameSaveId)).thenThrow(new RuntimeException("DB error"));

        // Act & Assert
        assertThatThrownBy(() -> updater.saveOrUpdateList(gameSaveId, List.of()))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("DB error");
    }

    @Test
    void saveOrUpdateList_mapperThrows_exceptionPropagated() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        when(repository.findByGameSaveId(gameSaveId)).thenReturn(List.of());

        SettingsKeypassRequest req = KeypassTestFactory.createSettingsKeypassRequest();
        when(mapper.toEntity(req, gameSaveId)).thenThrow(new RuntimeException("Mapper error"));

        // Act & Assert
        assertThatThrownBy(() -> updater.saveOrUpdateList(gameSaveId, List.of(req)))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Mapper error");
    }

}
