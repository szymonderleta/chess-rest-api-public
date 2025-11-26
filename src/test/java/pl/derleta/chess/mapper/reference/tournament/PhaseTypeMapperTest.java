package pl.derleta.chess.mapper.reference.tournament;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.tournament.PhaseTypeEntity;
import pl.derleta.chess.domain.model.reference.tournament.PhaseType;
import pl.derleta.chess.factory.TournamentTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;


class PhaseTypeMapperTest {


    private final PhaseTypeMapper mapper = new PhaseTypeMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        PhaseTypeEntity entity = TournamentTestFactory.createPhaseTypeEntity();

        // Act
        PhaseType result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.name()).isEqualTo(entity.getName());
                    assertThat(item.description()).isEqualTo(entity.getDescription());
                });
    }

}
