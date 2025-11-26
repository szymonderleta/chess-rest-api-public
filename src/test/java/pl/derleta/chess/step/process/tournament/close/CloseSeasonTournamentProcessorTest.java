package pl.derleta.chess.step.process.tournament.close;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.season.SeasonTournamentEntity;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.mapper.season.SeasonTournamentMapper;
import pl.derleta.chess.step.base.factory.StatusFactory;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.CurrentTournamentProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentProcessUpdater;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CloseSeasonTournamentProcessorTest {

    private final SeasonTournamentMapper mapper = mock(SeasonTournamentMapper.class);
    private final SeasonTournamentProcessUpdater updater = mock(SeasonTournamentProcessUpdater.class);
    private final CloseSeasonTournamentProcessor sut = new CloseSeasonTournamentProcessor(updater, mapper);

    @Test
    void processItem_validTournament_setsFinishedStatusAndUpdatesTimestamp() {
        // Arrange
        SeasonTournament tournament = SeasonTestFactory.createSeasonTournament();
        SeasonTournamentEntity entity = SeasonTestFactory.createSeasonTournamentEntity();
        Timestamp before = new Timestamp(System.currentTimeMillis());
        entity.setUpdatedAt(new Timestamp(before.getTime() - 10_000));
        when(mapper.toEntity(tournament)).thenReturn(entity);
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        dataMap.put(CurrentTournamentProcessProvider.class, tournament);
        Map<Class<? extends StepProcessor>, Object> resultMap = new HashMap<>();

        // Act
        SeasonTournamentEntity result = sut.processItem(dataMap, resultMap);

        // Assert
        assertSame(entity, result);
        assertNotNull(result.getUpdatedAt());
        assertTrue(result.getUpdatedAt().getTime() >= before.getTime());
        assertSame(StatusFactory.FINISHED_ENTITY, result.getStatus());
        verify(mapper, times(1)).toEntity(tournament);
        verifyNoInteractions(updater);
    }

    @Test
    void processItem_nullTournament_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        dataMap.put(CurrentTournamentProcessProvider.class, null);
        Map<Class<? extends StepProcessor>, Object> resultMap = new HashMap<>();

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sut.processItem(dataMap, resultMap));
        assertEquals("Data must contain SeasonTournament", ex.getMessage());
        verifyNoInteractions(mapper, updater);
    }

    @Test
    void processItem_mapperCalledAndEntityReturned_sameInstance() {
        // Arrange
        SeasonTournament tournament = SeasonTestFactory.createSeasonTournament();
        SeasonTournamentEntity mapped = new SeasonTournamentEntity();
        when(mapper.toEntity(tournament)).thenReturn(mapped);
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        dataMap.put(CurrentTournamentProcessProvider.class, tournament);
        Map<Class<? extends StepProcessor>, Object> resultMap = new HashMap<>();

        // Act
        SeasonTournamentEntity result = sut.processItem(dataMap, resultMap);

        // Assert
        assertSame(mapped, result);
        assertSame(StatusFactory.FINISHED_ENTITY, result.getStatus());
        assertNotNull(result.getUpdatedAt());
        verify(mapper, times(1)).toEntity(tournament);
    }
}
