package pl.derleta.chess.mapper.temp;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.temp.TempCalendarEventEntity;
import pl.derleta.chess.domain.model.temp.TempCalendarEvent;

import static org.assertj.core.api.Assertions.assertThat;

class TempCalendarEventMapperTest {

    private final TempCalendarEventMapper mapper = new TempCalendarEventMapperImpl();

    @Test
    void toModel_withValidEntity_returnsModel() {
        // Arrange
        TempCalendarEventEntity entity = new TempCalendarEventEntity();
        entity.setId(1);
        entity.setTournamentId(2);
        entity.setPhaseId(3);
        entity.setRound(4);
        entity.setMonth(5);
        entity.setWeek(8);
        entity.setDayOfWeek(7);

        // Act
        TempCalendarEvent model = mapper.toModel(entity);

        // Assert
        assertThat(model).isNotNull();
        assertThat(model.id()).isEqualTo(entity.getId());
        assertThat(model.tournamentId()).isEqualTo(entity.getTournamentId());
        assertThat(model.phaseId()).isEqualTo(entity.getPhaseId());
        assertThat(model.round()).isEqualTo(entity.getRound());
        assertThat(model.month()).isEqualTo(entity.getMonth());
        assertThat(model.week()).isEqualTo(entity.getWeek());
        assertThat(model.dayOfWeek()).isEqualTo(entity.getDayOfWeek());

    }

}
