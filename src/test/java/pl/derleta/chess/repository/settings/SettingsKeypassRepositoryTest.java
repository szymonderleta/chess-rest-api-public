package pl.derleta.chess.repository.settings;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.settings.SettingsKeypassEntity;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
class SettingsKeypassRepositoryTest {

    @Autowired
    private SettingsKeypassRepository repository;


    @Test
    @Transactional
    void findByGameSaveId_returnsEmptyList_whenNoEntities() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act
        List<SettingsKeypassEntity> result = repository.findByGameSaveId(gameSaveId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    @Transactional
    void findByGameSaveId_returnsSortedEntities_whenEntitiesExist() {
        // Arrange
        UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        Byte keypassId = 1;

        // Act
        List<SettingsKeypassEntity> result = repository.findByGameSaveId(gameSaveId);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getKeypass().getId()).isEqualTo(keypassId);
    }

}
