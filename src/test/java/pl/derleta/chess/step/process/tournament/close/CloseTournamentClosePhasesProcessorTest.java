package pl.derleta.chess.step.process.tournament.close;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.mapper.season.SeasonTournamentPhaseMapper;
import pl.derleta.chess.step.base.factory.StatusFactory;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.UnfinishedTournamentPhaseProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentPhaseProcessUpdater;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CloseTournamentClosePhasesProcessorTest {

    @Mock
    @SuppressWarnings("unused")
    private SeasonTournamentPhaseProcessUpdater updater;

    @Mock
    private SeasonTournamentPhaseMapper mapper;

    @InjectMocks
    private CloseTournamentClosePhasesProcessor processor;

    @Test
    void processList_withValidPhases_mapsToEntitiesSetsClosedAndUpdatedAt() {
        // Arrange
        SeasonTournamentPhase phase1 = mock(SeasonTournamentPhase.class);
        SeasonTournamentPhase phase2 = mock(SeasonTournamentPhase.class);
        SeasonTournamentPhaseEntity entity1 = new SeasonTournamentPhaseEntity();
        SeasonTournamentPhaseEntity entity2 = new SeasonTournamentPhaseEntity();
        when(mapper.toEntity(phase1)).thenReturn(entity1);
        when(mapper.toEntity(phase2)).thenReturn(entity2);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                UnfinishedTournamentPhaseProcessProvider.class,
                List.of(phase1, phase2)
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        Timestamp before = new Timestamp(System.currentTimeMillis());

        // Act
        List<SeasonTournamentPhaseEntity> result = processor.processList(dataMap, resultMap);

        Timestamp after = new Timestamp(System.currentTimeMillis());

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isSameAs(entity1);
        assertThat(result.get(1)).isSameAs(entity2);

        verify(mapper).toEntity(phase1);
        verify(mapper).toEntity(phase2);

        // status should be CLOSED (id=5)
        assertThat(entity1.getStatus()).isNotNull();
        assertThat(entity1.getStatus().getId()).isEqualTo(StatusFactory.CLOSED.id());
        assertThat(entity2.getStatus()).isNotNull();
        assertThat(entity2.getStatus().getId()).isEqualTo(StatusFactory.CLOSED.id());

        // updatedAt should be set between before and after
        assertThat(entity1.getUpdatedAt()).isNotNull();
        assertThat(!entity1.getUpdatedAt().before(before) && !entity1.getUpdatedAt().after(after)).isTrue();
        assertThat(entity2.getUpdatedAt()).isNotNull();
        assertThat(!entity2.getUpdatedAt().before(before) && !entity2.getUpdatedAt().after(after)).isTrue();
    }

    @Test
    void processList_withEmptyList_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                UnfinishedTournamentPhaseProcessProvider.class,
                List.of()
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("List<SeasonTournamentPhase>");
    }

    @Test
    void processList_withWrongType_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                UnfinishedTournamentPhaseProcessProvider.class,
                List.of("not-a-phase")
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("List<SeasonTournamentPhase>");
    }

    @Test
    void processList_withMissingKey_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("List<SeasonTournamentPhase>");
    }

}
