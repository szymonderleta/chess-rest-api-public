package pl.derleta.chess.step.process.phase.update;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pl.derleta.chess.domain.entity.season.SeasonPhaseGroupEntity;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.mapper.season.SeasonPhaseGroupMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.UpdatePhaseGroupsProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonPhaseGroupProcessUpdater;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class UpdateSeasonPhaseGroupsProcessorTest {

    private final SeasonPhaseGroupProcessUpdater updater = mock(SeasonPhaseGroupProcessUpdater.class);
    private final SeasonPhaseGroupMapper mapper = mock(SeasonPhaseGroupMapper.class);

    private final UpdateSeasonPhaseGroupsProcessor processor = new UpdateSeasonPhaseGroupsProcessor(updater, mapper);

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void processList_validGroups_returnsMappedEntities() {
        // Arrange
        SeasonPhaseGroup g1 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup g2 = mock(SeasonPhaseGroup.class);
        List<SeasonPhaseGroup> input = List.of(g1, g2);

        // After TournamentUtils transformation (could be different instances)
        SeasonPhaseGroup g1InProgress = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup g2InProgress = mock(SeasonPhaseGroup.class);

        SeasonPhaseGroupEntity e1 = mock(SeasonPhaseGroupEntity.class);
        SeasonPhaseGroupEntity e2 = mock(SeasonPhaseGroupEntity.class);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();


        ((Map) resultMap).put(UpdatePhaseGroupsProcessProvider.class, input);

        try (var utilities = Mockito.mockStatic(TournamentUtils.class)) {
            utilities.when(() -> TournamentUtils.setInProgressSeasonPhaseGroups(input))
                    .thenReturn(List.of(g1InProgress, g2InProgress));
            when(mapper.toEntity(g1InProgress)).thenReturn(e1);
            when(mapper.toEntity(g2InProgress)).thenReturn(e2);

            // Act
            List<SeasonPhaseGroupEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(2, result.size());
            assertSame(e1, result.get(0));
            assertSame(e2, result.get(1));
            verify(mapper, times(1)).toEntity(g1InProgress);
            verify(mapper, times(1)).toEntity(g2InProgress);
            utilities.verify(() -> TournamentUtils.setInProgressSeasonPhaseGroups(input), times(1));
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
    @SuppressWarnings({"rawtypes", "unchecked"})
    void processList_emptyList_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        ((Map) resultMap).put(UpdatePhaseGroupsProcessProvider.class, List.of());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void processList_invalidType_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        ((Map) resultMap).put(UpdatePhaseGroupsProcessProvider.class, List.of("not a group"));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }
}
