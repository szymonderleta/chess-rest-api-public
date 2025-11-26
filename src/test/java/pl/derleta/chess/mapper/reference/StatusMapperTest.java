package pl.derleta.chess.mapper.reference;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.reference.StatusEntity;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.factory.StatusTestFactory;
import pl.derleta.chess.repository.reference.StatusRepository;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ActiveProfiles("test")
@SpringBootTest
class StatusMapperTest {

    @Autowired
    private StatusMapper mapper;

    @Autowired
    private StatusRepository repository;

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        StatusEntity entity = repository.findAll().getFirst();

        // Act
        Status result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(status -> {
                    assertThat(status.id()).isEqualTo(1);
                    assertThat(status.name()).isEqualTo("Not started");
                    assertThat(status.description())
                            .contains("Used to mark not started items");
                });
    }

    @Test
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        Status model = StatusTestFactory.createStatusCompleted();

        // Act
        StatusEntity result = mapper.toEntity(model);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(statusEntity -> {
                    assertThat(statusEntity.getId()).isEqualTo(model.id());
                    assertThat(statusEntity.getName()).isEqualTo(model.name());
                    assertThat(statusEntity.getDescription()).isEqualTo(model.description());
                });
    }

}
