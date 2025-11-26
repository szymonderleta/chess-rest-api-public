package pl.derleta.chess.repository.view;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.view.VNationalityCountEntity;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
class VNationalityCountRepositoryTest {


    @Autowired
    private VNationalityCountRepository repository;

    @Test
    @Transactional
    void countForGameSaveId_givenExistingGameSaveId_returnsEntities() {
        // Arrange
        UUID gameSaveId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");

        // Act
        List<VNationalityCountEntity> result = repository.countForGameSaveId(gameSaveId);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).allMatch(e -> gameSaveId.equals(e.getGameSaveId()));
    }

    @Test
    @Transactional
    void countForGameSaveId_givenUnknownGameSaveId_returnsEmptyList() {
        // Arrange
        UUID unknownId = UUID.randomUUID();

        // Act
        List<VNationalityCountEntity> result = repository.countForGameSaveId(unknownId);

        // Assert
        assertThat(result).isEmpty();
    }

}
