package pl.derleta.chess.step.process.month.start;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pl.derleta.chess.domain.entity.season.SeasonPhaseGroupEntity;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.mapper.season.SeasonPhaseGroupMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.MonthlyGroupProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonPhaseGroupProcessUpdater;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class UpdateMonthSeasonGroupsProcessorTest {

    private final SeasonPhaseGroupProcessUpdater updater = mock(SeasonPhaseGroupProcessUpdater.class);
    private final SeasonPhaseGroupMapper mapper = mock(SeasonPhaseGroupMapper.class);

    private final UpdateMonthSeasonGroupsProcessor processor = new UpdateMonthSeasonGroupsProcessor(updater, mapper);

    @Test
    void processList_validGroups_mapsInProgressEntities() {
        // Arrange
        SeasonPhaseGroup g1 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup g2 = mock(SeasonPhaseGroup.class);
        List<SeasonPhaseGroup> input = List.of(g1, g2);

        // List returned after TournamentUtils processing (could be new instances)
        SeasonPhaseGroup inProgress1 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup inProgress2 = mock(SeasonPhaseGroup.class);

        SeasonPhaseGroupEntity e1 = mock(SeasonPhaseGroupEntity.class);
        SeasonPhaseGroupEntity e2 = mock(SeasonPhaseGroupEntity.class);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                MonthlyGroupProcessProvider.class, input
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        try (var utilities = Mockito.mockStatic(TournamentUtils.class)) {
            utilities.when(() -> TournamentUtils.setInProgressSeasonPhaseGroups(input))
                    .thenReturn(List.of(inProgress1, inProgress2));
            when(mapper.toEntity(inProgress1)).thenReturn(e1);
            when(mapper.toEntity(inProgress2)).thenReturn(e2);

            // Act
            List<SeasonPhaseGroupEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(2, result.size());
            assertSame(e1, result.get(0));
            assertSame(e2, result.get(1));
            verify(mapper, times(1)).toEntity(inProgress1);
            verify(mapper, times(1)).toEntity(inProgress2);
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
        verifyNoInteractions(mapper);
    }

    @Test
    void processList_emptyList_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                MonthlyGroupProcessProvider.class, List.of()
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
        verifyNoInteractions(mapper);
    }

    @Test
    void processList_invalidType_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                MonthlyGroupProcessProvider.class, List.of("not a group")
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }
}
