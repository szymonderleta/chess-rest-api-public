package pl.derleta.chess.step.process.month.start;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.mapper.season.SeasonTournamentPhaseMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.MonthlyPhaseProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentPhaseProcessUpdater;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class UpdateMonthSeasonPhasesProcessorTest {

    private final SeasonTournamentPhaseProcessUpdater updater = mock(SeasonTournamentPhaseProcessUpdater.class);
    private final SeasonTournamentPhaseMapper mapper = mock(SeasonTournamentPhaseMapper.class);

    private final UpdateMonthSeasonPhasesProcessor processor = new UpdateMonthSeasonPhasesProcessor(updater, mapper);

    @Test
    void processList_validPhases_setsInProgressAndMapsEntities() {
        // Arrange
        SeasonTournamentPhase phase1 = mock(SeasonTournamentPhase.class);
        SeasonTournamentPhase phase2 = mock(SeasonTournamentPhase.class);
        List<SeasonTournamentPhase> input = List.of(phase1, phase2);

        // List returned after TournamentUtils processing (could be new instances)
        SeasonTournamentPhase inProgress1 = mock(SeasonTournamentPhase.class);
        SeasonTournamentPhase inProgress2 = mock(SeasonTournamentPhase.class);

        SeasonTournamentPhaseEntity e1 = mock(SeasonTournamentPhaseEntity.class);
        SeasonTournamentPhaseEntity e2 = mock(SeasonTournamentPhaseEntity.class);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                MonthlyPhaseProcessProvider.class, input
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        try (var utilities = Mockito.mockStatic(TournamentUtils.class)) {
            utilities.when(() -> TournamentUtils.setInProgressSeasonTournamentPhases(input))
                    .thenReturn(List.of(inProgress1, inProgress2));
            when(mapper.toEntity(inProgress1)).thenReturn(e1);
            when(mapper.toEntity(inProgress2)).thenReturn(e2);

            // Act
            List<SeasonTournamentPhaseEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(2, result.size());
            assertSame(e1, result.get(0));
            assertSame(e2, result.get(1));
            verify(mapper, times(1)).toEntity(inProgress1);
            verify(mapper, times(1)).toEntity(inProgress2);
            utilities.verify(() -> TournamentUtils.setInProgressSeasonTournamentPhases(input), times(1));
        }
    }

    @Test
    void processList_missingProvider_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    void processList_emptyList_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                MonthlyPhaseProcessProvider.class, List.of()
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    void processList_invalidType_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                MonthlyPhaseProcessProvider.class, List.of("not a phase")
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }
}
