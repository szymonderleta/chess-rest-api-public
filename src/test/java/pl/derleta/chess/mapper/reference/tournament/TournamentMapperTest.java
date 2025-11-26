package pl.derleta.chess.mapper.reference.tournament;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.tournament.TournamentEntity;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;
import pl.derleta.chess.factory.TournamentTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class TournamentMapperTest {

    private final TournamentMapper mapper = new TournamentMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        TournamentEntity entity = TournamentTestFactory.createTournamentEntity();

        // Act
        Tournament result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.name()).isEqualTo(entity.getName());
                    assertThat(item.description()).isEqualTo(entity.getDescription());
                    assertThat(item.group().id()).isEqualTo(entity.getGroup().getId());
                    assertThat(item.group().name()).isEqualTo(entity.getGroup().getName());
                    assertThat(item.type().id()).isEqualTo(entity.getType().getId());
                    assertThat(item.type().name()).isEqualTo(entity.getType().getName());
                    assertThat(item.intervalYears()).isEqualTo(entity.getIntervalYears());
                    assertThat(item.firstSeason()).isEqualTo(entity.getFirstSeason());
                });
    }

    @Test
    void toEntity_validModel_returnsEntityObject() {
        // Arrange
        Tournament model = TournamentTestFactory.createTournament();

        // Act
        TournamentEntity result = mapper.toEntity(model);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(entity -> {
                    assertThat(entity.getId()).isEqualTo(model.id());
                    assertThat(entity.getName()).isEqualTo(model.name());
                    assertThat(entity.getDescription()).isEqualTo(model.description());
                    assertThat(entity.getGroup().getId()).isEqualTo(model.group().id());
                    assertThat(entity.getGroup().getName()).isEqualTo(model.group().name());
                    assertThat(entity.getType().getId()).isEqualTo(model.type().id());
                    assertThat(entity.getType().getName()).isEqualTo(model.type().name());
                    assertThat(entity.getIntervalYears()).isEqualTo(model.intervalYears());
                    assertThat(entity.getFirstSeason()).isEqualTo(model.firstSeason());
                });
    }

}
