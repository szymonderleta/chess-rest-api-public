package pl.derleta.chess.mapper.reference;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.reference.AwardEntity;
import pl.derleta.chess.domain.model.reference.Award;
import pl.derleta.chess.repository.reference.AwardRepository;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ActiveProfiles("test")
@SpringBootTest
class AwardMapperTest {

    @Autowired
    private AwardMapper mapper;

    @Autowired
    private AwardRepository repository;

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        AwardEntity entity = repository.findAll().getFirst();

        // Act
        Award result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(status -> {
                    assertThat(status.id()).isEqualTo(1);
                    assertThat(status.name()).isEqualTo("MVP");
                    assertThat(status.description())
                            .contains("Best player in season ranking");
                });
    }

}
