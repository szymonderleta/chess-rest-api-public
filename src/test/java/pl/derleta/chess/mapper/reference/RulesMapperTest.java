package pl.derleta.chess.mapper.reference;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.RulesEntity;
import pl.derleta.chess.domain.model.reference.Rules;
import pl.derleta.chess.factory.RulesTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class RulesMapperTest {

    private final RulesMapper mapper = new RulesMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        RulesEntity entity = RulesTestFactory.createRulesEntity();

        // Act
        Rules result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.name()).isEqualTo(entity.getName());
                    assertThat(item.totalTime()).isEqualTo(entity.getTotalTime());
                    assertThat(item.timePerMove()).isEqualTo(entity.getTimePerMove());
                });
    }

    @Test
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        Rules model = RulesTestFactory.createRules();

        // Act
        RulesEntity result = mapper.toEntity(model);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(entity -> {
                    assertThat(entity.getId()).isEqualTo(model.id());
                    assertThat(entity.getName()).isEqualTo(model.name());
                    assertThat(entity.getTotalTime()).isEqualTo(model.totalTime());
                    assertThat(entity.getTimePerMove()).isEqualTo(model.timePerMove());
                });
    }

}
