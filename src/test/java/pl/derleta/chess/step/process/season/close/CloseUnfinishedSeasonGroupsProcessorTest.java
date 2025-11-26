package pl.derleta.chess.step.process.season.close;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.StatusEntity;
import pl.derleta.chess.domain.entity.season.SeasonPhaseGroupEntity;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.mapper.season.SeasonPhaseGroupMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.UnfinishedSeasonGroupProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonPhaseGroupProcessUpdater;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CloseUnfinishedSeasonGroupsProcessorTest {

    private final SeasonPhaseGroupMapper mapper = mock(SeasonPhaseGroupMapper.class);
    private final SeasonPhaseGroupProcessUpdater updater = mock(SeasonPhaseGroupProcessUpdater.class);

    private final CloseUnfinishedSeasonGroupsProcessor processor =
            new CloseUnfinishedSeasonGroupsProcessor(updater, mapper);

    @Test
    void processList_withGroups_setsClosedStatusAndMapsEntities() {
        // Arrange
        SeasonPhaseGroup g1 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup g2 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroupEntity e1 = new SeasonPhaseGroupEntity();
        SeasonPhaseGroupEntity e2 = new SeasonPhaseGroupEntity();
        when(mapper.toEntity(g1)).thenReturn(e1);
        when(mapper.toEntity(g2)).thenReturn(e2);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                UnfinishedSeasonGroupProcessProvider.class, List.of(g1, g2)
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act
        List<SeasonPhaseGroupEntity> result = processor.processList(dataMap, resultMap);

        // Assert
        assertEquals(2, result.size());
        assertSame(e1, result.get(0));
        assertSame(e2, result.get(1));
        StatusEntity expected = pl.derleta.chess.step.base.factory.StatusFactory.CLOSED_ENTITY;
        assertSame(expected, e1.getStatus());
        assertSame(expected, e2.getStatus());
        verify(mapper, times(1)).toEntity(g1);
        verify(mapper, times(1)).toEntity(g2);
    }

    @Test
    void processList_emptyList_returnsEmpty() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                UnfinishedSeasonGroupProcessProvider.class, List.of()
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act
        List<SeasonPhaseGroupEntity> result = processor.processList(dataMap, resultMap);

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
