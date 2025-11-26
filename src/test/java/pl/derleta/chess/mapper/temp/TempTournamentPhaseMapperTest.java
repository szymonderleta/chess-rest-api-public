package pl.derleta.chess.mapper.temp;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.tournament.PhaseTypeEntity;
import pl.derleta.chess.domain.entity.reference.tournament.TournamentEntity;
import pl.derleta.chess.domain.entity.temp.TempTournamentPhaseEntity;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.factory.TournamentTestFactory;

import static org.assertj.core.api.Assertions.assertThat;

class TempTournamentPhaseMapperTest {

    private final TempTournamentPhaseMapper mapper = new TempTournamentPhaseMapperImpl();

    @Test
    void toModel_withValidEntity_returnsModel() {
        // Arrange
        TournamentEntity tournamentEntity = TournamentTestFactory.createTournamentEntity();
        PhaseTypeEntity phaseTypeEntity = TournamentTestFactory.createPhaseTypeEntity();

        TempTournamentPhaseEntity entity = getTempTournamentPhaseEntity(tournamentEntity, phaseTypeEntity);

        // Act
        TempTournamentPhase model = mapper.toModel(entity);

        // Assert
        assertThat(model).isNotNull();
        assertThat(model.id()).isEqualTo(1);

        assertThat(model.tournament()).satisfies(tournament -> {
            assertThat(tournament.id()).isEqualTo(tournamentEntity.getId());
            assertThat(tournament.name()).isEqualTo(tournamentEntity.getName());
            assertThat(tournament.description()).isEqualTo(tournamentEntity.getDescription());
        });
        assertThat(model.phaseId()).isEqualTo(3);
        assertThat(model.name()).isEqualTo("Test");
        assertThat(model.description()).isEqualTo("Test Description");
        assertThat(model.groupsCount()).isEqualTo(2);
        assertThat(model.groupSize()).isEqualTo(5);
        assertThat(model.phaseType()).satisfies(phaseType -> {
            assertThat(phaseType.id()).isEqualTo(phaseTypeEntity.getId());
            assertThat(phaseType.name()).isEqualTo(phaseTypeEntity.getName());
            assertThat(phaseType.description()).isEqualTo(phaseTypeEntity.getDescription());
        });
        assertThat(model.degradationPosition()).isEqualTo(4);
        assertThat(model.promotionPosition()).isEqualTo(2);
        assertThat(model.pointsMultiplier()).isEqualTo(1.5);
        assertThat(model.startingMonth()).isEqualTo(1);
        assertThat(model.updatedAtMonthStart()).isEqualTo(false);

    }

    private static TempTournamentPhaseEntity getTempTournamentPhaseEntity(TournamentEntity tournamentEntity, PhaseTypeEntity phaseTypeEntity) {
        TempTournamentPhaseEntity entity = new TempTournamentPhaseEntity();
        entity.setId(1);
        entity.setTournament(tournamentEntity);
        entity.setPhaseId(3);

        entity.setName("Test");
        entity.setDescription("Test Description");
        entity.setGroupsCount(2);
        entity.setGroupSize(5);
        entity.setPhaseType(phaseTypeEntity);
        entity.setDegradationPosition(4);
        entity.setPromotionPosition(2);
        entity.setPointsMultiplier(1.5);
        entity.setStartingMonth(1);
        entity.setUpdatedAtMonthStart(false);
        return entity;
    }

}
