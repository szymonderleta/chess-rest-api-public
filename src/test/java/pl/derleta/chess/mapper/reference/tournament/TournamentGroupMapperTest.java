package pl.derleta.chess.mapper.reference.tournament;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.tournament.TournamentGroupEntity;
import pl.derleta.chess.domain.model.reference.tournament.TournamentGroup;
import pl.derleta.chess.factory.TournamentTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class TournamentGroupMapperTest {

    private final TournamentGroupMapper mapper = new TournamentGroupMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        TournamentGroupEntity entity = TournamentTestFactory.createTournamentGroupEntity();

        // Act
        TournamentGroup result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.name()).isEqualTo(entity.getName());
                });
    }

}
