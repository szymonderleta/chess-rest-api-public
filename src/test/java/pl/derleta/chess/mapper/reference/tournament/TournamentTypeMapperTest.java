package pl.derleta.chess.mapper.reference.tournament;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.tournament.TournamentTypeEntity;
import pl.derleta.chess.domain.model.reference.tournament.TournamentType;
import pl.derleta.chess.factory.TournamentTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class TournamentTypeMapperTest {

    private final TournamentTypeMapper mapper = new TournamentTypeMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        TournamentTypeEntity entity = TournamentTestFactory.createTournamentTypeEntity();

        // Act
        TournamentType result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.name()).isEqualTo(entity.getName());
                });
    }

}
