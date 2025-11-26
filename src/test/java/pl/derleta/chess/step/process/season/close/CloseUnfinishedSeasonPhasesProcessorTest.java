package pl.derleta.chess.step.process.season.close;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.StatusEntity;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.mapper.season.SeasonTournamentPhaseMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.UnfinishedSeasonPhaseProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentPhaseProcessUpdater;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CloseUnfinishedSeasonPhasesProcessorTest {

    private final SeasonTournamentPhaseMapper mapper = mock(SeasonTournamentPhaseMapper.class);
    private final SeasonTournamentPhaseProcessUpdater updater = mock(SeasonTournamentPhaseProcessUpdater.class);

    private final CloseUnfinishedSeasonPhasesProcessor processor =
            new CloseUnfinishedSeasonPhasesProcessor(updater, mapper);

    @Test
    void processList_withPhases_setsClosedStatusAndMapsEntities() {
        // Arrange
        SeasonTournamentPhase p1 = mock(SeasonTournamentPhase.class);
        SeasonTournamentPhase p2 = mock(SeasonTournamentPhase.class);
        SeasonTournamentPhaseEntity e1 = new SeasonTournamentPhaseEntity();
        SeasonTournamentPhaseEntity e2 = new SeasonTournamentPhaseEntity();
        when(mapper.toEntity(p1)).thenReturn(e1);
        when(mapper.toEntity(p2)).thenReturn(e2);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                UnfinishedSeasonPhaseProcessProvider.class, List.of(p1, p2)
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act
        List<SeasonTournamentPhaseEntity> result = processor.processList(dataMap, resultMap);

        // Assert
        assertEquals(2, result.size());
        assertSame(e1, result.get(0));
        assertSame(e2, result.get(1));
        StatusEntity expected = pl.derleta.chess.step.base.factory.StatusFactory.CLOSED_ENTITY;
        assertSame(expected, e1.getStatus());
        assertSame(expected, e2.getStatus());
        verify(mapper, times(1)).toEntity(p1);
        verify(mapper, times(1)).toEntity(p2);
    }

    @Test
    void processList_emptyList_returnsEmpty() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                UnfinishedSeasonPhaseProcessProvider.class, List.of()
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act
        List<SeasonTournamentPhaseEntity> result = processor.processList(dataMap, resultMap);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void processList_missingProvider_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }
}
