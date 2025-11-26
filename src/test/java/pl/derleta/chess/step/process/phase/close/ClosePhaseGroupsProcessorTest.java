package pl.derleta.chess.step.process.phase.close;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import pl.derleta.chess.domain.entity.season.SeasonPhaseGroupEntity;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.mapper.season.SeasonPhaseGroupMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.CurrentPhaseGroupsProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonPhaseGroupProcessUpdater;
import pl.derleta.chess.util.StatusUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class ClosePhaseGroupsProcessorTest {

    private final SeasonPhaseGroupMapper mapper = mock(SeasonPhaseGroupMapper.class);
    private final SeasonPhaseGroupProcessUpdater updater = mock(SeasonPhaseGroupProcessUpdater.class);

    private final ClosePhaseGroupsProcessor processor = new ClosePhaseGroupsProcessor(updater, mapper);

    @Test
    void processList_mixedStatuses_mapsOnlyInProgressAsFinished() {
        // Arrange
        SeasonPhaseGroup base = SeasonTestFactory.createSeasonPhaseGroup(); // completed by default
        SeasonPhaseGroup inProgress1 = base.withInProgressStatus();
        SeasonPhaseGroup inProgress2 = base.withInProgressStatus();
        SeasonPhaseGroup finished = base.withFinishedStatus();
        SeasonPhaseGroup notStarted = new SeasonPhaseGroup(
                base.id(), base.name(), base.phase(), base.groupId(),
                StatusUtils.NOT_STARTED, base.createdAt(), base.updatedAt()
        );

        SeasonPhaseGroupEntity e1 = new SeasonPhaseGroupEntity();
        SeasonPhaseGroupEntity e2 = new SeasonPhaseGroupEntity();
        when(mapper.toEntity(any())).thenReturn(e1, e2);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                CurrentPhaseGroupsProcessProvider.class, List.of(inProgress1, finished, notStarted, inProgress2)
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act
        List<SeasonPhaseGroupEntity> result = processor.processList(dataMap, resultMap);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertSame(e1, result.get(0));
        assertSame(e2, result.get(1));

        ArgumentCaptor<SeasonPhaseGroup> captor = ArgumentCaptor.forClass(SeasonPhaseGroup.class);
        verify(mapper, times(2)).toEntity(captor.capture());
        List<SeasonPhaseGroup> mappedModels = captor.getAllValues();
        assertEquals(StatusUtils.FINISHED, mappedModels.get(0).status());
        assertEquals(StatusUtils.FINISHED, mappedModels.get(1).status());
    }

    @Test
    void processList_allNotStartedOrFinished_returnsEmptyAndNoMapping() {
        // Arrange
        SeasonPhaseGroup base = SeasonTestFactory.createSeasonPhaseGroup();
        SeasonPhaseGroup finished = base.withFinishedStatus();
        SeasonPhaseGroup notStarted = new SeasonPhaseGroup(
                base.id(), base.name(), base.phase(), base.groupId(),
                StatusUtils.NOT_STARTED, base.createdAt(), base.updatedAt()
        );
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                CurrentPhaseGroupsProcessProvider.class, List.of(finished, notStarted)
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act
        List<SeasonPhaseGroupEntity> result = processor.processList(dataMap, resultMap);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, never()).toEntity(any());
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
                CurrentPhaseGroupsProcessProvider.class, List.of()
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }
}
