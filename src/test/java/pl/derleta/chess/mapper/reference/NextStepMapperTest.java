package pl.derleta.chess.mapper.reference;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.reference.NextStepEntity;
import pl.derleta.chess.domain.model.reference.NextStep;
import pl.derleta.chess.repository.reference.NextStepRepository;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ActiveProfiles("test")
@SpringBootTest
class NextStepMapperTest {

    @Autowired
    private NextStepMapper mapper;

    @Autowired
    private NextStepRepository repository;

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        NextStepEntity entity = repository.findAll().getFirst();

        // Act
        NextStep result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(status -> {
                    assertThat(status.id()).isEqualTo(1);
                    assertThat(status.name()).isEqualTo("CREATE_SEASON");
                    assertThat(status.description())
                            .contains("Step used to create new season.");
                });
    }

}
