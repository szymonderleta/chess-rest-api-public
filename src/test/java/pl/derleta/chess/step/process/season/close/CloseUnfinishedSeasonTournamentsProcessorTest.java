package pl.derleta.chess.step.process.season.close;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.StatusEntity;
import pl.derleta.chess.domain.entity.season.SeasonTournamentEntity;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.mapper.season.SeasonTournamentMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.UnfinishedSeasonTournamentProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentProcessUpdater;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CloseUnfinishedSeasonTournamentsProcessorTest {

    private final SeasonTournamentMapper mapper = mock(SeasonTournamentMapper.class);
    private final SeasonTournamentProcessUpdater updater = mock(SeasonTournamentProcessUpdater.class);

    private final CloseUnfinishedSeasonTournamentsProcessor processor =
            new CloseUnfinishedSeasonTournamentsProcessor(updater, mapper);

    @Test
    void processList_withTournaments_setsClosedStatusAndMapsEntities() {
        // Arrange
        SeasonTournament t1 = mock(SeasonTournament.class);
        SeasonTournament t2 = mock(SeasonTournament.class);
        SeasonTournamentEntity e1 = new SeasonTournamentEntity();
        SeasonTournamentEntity e2 = new SeasonTournamentEntity();
        when(mapper.toEntity(t1)).thenReturn(e1);
        when(mapper.toEntity(t2)).thenReturn(e2);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                UnfinishedSeasonTournamentProcessProvider.class, List.of(t1, t2)
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act
        List<SeasonTournamentEntity> result = processor.processList(dataMap, resultMap);

        // Assert
        assertEquals(2, result.size());
        assertSame(e1, result.get(0));
        assertSame(e2, result.get(1));
        StatusEntity expected = pl.derleta.chess.step.base.factory.StatusFactory.CLOSED_ENTITY;
        assertSame(expected, e1.getStatus());
        assertSame(expected, e2.getStatus());
        verify(mapper, times(1)).toEntity(t1);
        verify(mapper, times(1)).toEntity(t2);
    }

    @Test
    void processList_emptyList_returnsEmpty() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                UnfinishedSeasonTournamentProcessProvider.class, List.of()
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act
        List<SeasonTournamentEntity> result = processor.processList(dataMap, resultMap);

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
