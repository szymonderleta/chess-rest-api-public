package pl.derleta.chess.step.process.phase.update;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.mapper.season.SeasonTournamentPhaseMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.UpdatePhaseProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentPhaseProcessUpdater;
import pl.derleta.chess.util.StatusUtils;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class UpdateSeasonTournamentPhasesProcessorTest {

    private final SeasonTournamentPhaseMapper mapper = mock(SeasonTournamentPhaseMapper.class);
    private final SeasonTournamentPhaseProcessUpdater updater = mock(SeasonTournamentPhaseProcessUpdater.class);

    private final UpdateSeasonTournamentPhasesProcessor processor = new UpdateSeasonTournamentPhasesProcessor(updater, mapper);

    @Test
    void processItem_phaseProvided_returnsMappedEntity() {
        // Arrange
        SeasonTournamentPhase phase = SeasonTestFactory.createSeasonTournamentPhaseNotStartedStatus();
        SeasonTournamentPhaseEntity entity = new SeasonTournamentPhaseEntity();
        when(mapper.toEntity(any())).thenReturn(entity);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                UpdatePhaseProcessProvider.class, phase
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act
        SeasonTournamentPhaseEntity result = processor.processItem(dataMap, resultMap);

        // Assert
        assertSame(entity, result);
        verify(mapper, times(1)).toEntity(any());
    }

    @Test
    void processItem_phaseProvided_mapperReceivesInProgressPhase() {
        // Arrange
        SeasonTournamentPhase phase = SeasonTestFactory.createSeasonTournamentPhaseNotStartedStatus();
        when(mapper.toEntity(any())).thenReturn(new SeasonTournamentPhaseEntity());
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                UpdatePhaseProcessProvider.class, phase
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();
        ArgumentCaptor<SeasonTournamentPhase> captor = ArgumentCaptor.forClass(SeasonTournamentPhase.class);

        // Act
        processor.processItem(dataMap, resultMap);

        // Assert
        verify(mapper).toEntity(captor.capture());
        SeasonTournamentPhase inProgress = captor.getValue();
        assertNotNull(inProgress);
        assertEquals(StatusUtils.IN_PROGRESS_STATUS, inProgress.status());
        assertNotNull(inProgress.updatedAt());
    }

    @Test
    void processItem_missingProvider_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processItem(dataMap, resultMap));
    }

    @Test
    void processItem_nullValue_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        dataMap.put(UpdatePhaseProcessProvider.class, null);
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processItem(dataMap, resultMap));
    }
}
