package pl.derleta.chess.mapper.reference;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.reference.TrophyEntity;
import pl.derleta.chess.domain.model.reference.Trophy;
import pl.derleta.chess.repository.reference.TrophyRepository;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ActiveProfiles("test")
@SpringBootTest
class TrophyMapperTest {

    @Autowired
    private TrophyMapper mapper;

    @Autowired
    private TrophyRepository repository;

    @Test
    @Transactional
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        TrophyEntity entity = repository.findAll().getFirst();

        // Act
        Trophy result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(status -> {
                    assertThat(status.id()).isEqualTo(1);
                    assertThat(status.name()).isEqualTo("League Trophy");
                    assertThat(status.description())
                            .contains("Trophy for best league player");
                });
    }

}
