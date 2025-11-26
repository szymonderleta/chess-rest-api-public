package pl.derleta.chess.step.process.month.start;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.mapper.season.SeasonGroupPlayerMapper;
import pl.derleta.chess.step.base.domain.model.MonthSeasonGroupPlayerModel;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.model.MonthSeasonGroupPlayerProcessProvider;
import pl.derleta.chess.step.service.raw.season.RawSeasonGroupPlayerProcessUpdater;
import pl.derleta.chess.util.tournament.GroupPlayerUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CreateMonthSeasonPlayersProcessorTest {

    private final SeasonGroupPlayerMapper mapper = mock(SeasonGroupPlayerMapper.class);
    private final RawSeasonGroupPlayerProcessUpdater updater = mock(RawSeasonGroupPlayerProcessUpdater.class);

    private final CreateMonthSeasonPlayersProcessor processor = new CreateMonthSeasonPlayersProcessor(updater, mapper);

    @Test
    void processList_ValidData_MapsToEntities() {
        // Arrange
        MonthSeasonGroupPlayerModel monthModel = mock(MonthSeasonGroupPlayerModel.class);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonGroupPlayer model = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayerEntity entity = mock(SeasonGroupPlayerEntity.class);

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                MonthSeasonGroupPlayerProcessProvider.class, monthModel
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                UpdateMonthSeasonGroupsProcessor.class, List.of(group)
        );

        try (var utilities = Mockito.mockStatic(GroupPlayerUtils.class)) {
            // Act
            utilities.when(() -> GroupPlayerUtils.buildMonthSeasonPhaseGroups(monthModel, List.of(group)))
                    .thenReturn(List.of(model));
            when(mapper.toEntity(model)).thenReturn(entity);

            List<SeasonGroupPlayerEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(1, result.size());
            assertSame(entity, result.getFirst());
            utilities.verify(() -> GroupPlayerUtils.buildMonthSeasonPhaseGroups(monthModel, List.of(group)), times(1));
            verify(mapper, times(1)).toEntity(model);
        }
    }

    @Test
    void processList_MissingMonthSeasonGroupPlayerModel_ThrowsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
        verifyNoInteractions(mapper);
    }

    @Test
    void processList_InvalidOrEmptyGroups_ThrowsIllegalArgumentException() {
        // Arrange
        MonthSeasonGroupPlayerModel monthModel = mock(MonthSeasonGroupPlayerModel.class);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                MonthSeasonGroupPlayerProcessProvider.class, monthModel
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                UpdateMonthSeasonGroupsProcessor.class, List.of()
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
        verifyNoInteractions(mapper);
    }

    @Test
    void processList_GroupPlayerUtilsThrows_PropagatesException() {
        // Arrange
        MonthSeasonGroupPlayerModel monthModel = mock(MonthSeasonGroupPlayerModel.class);
        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                MonthSeasonGroupPlayerProcessProvider.class, monthModel
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of(
                UpdateMonthSeasonGroupsProcessor.class, List.of(group)
        );

        try (var utilities = Mockito.mockStatic(GroupPlayerUtils.class)) {
            utilities.when(() -> GroupPlayerUtils.buildMonthSeasonPhaseGroups(monthModel, List.of(group)))
                    .thenThrow(new UnsupportedOperationException("Not yet implemented"));

            // Act & Assert
            assertThrows(UnsupportedOperationException.class, () -> processor.processList(dataMap, resultMap));
            verifyNoInteractions(mapper);
        }
    }
}
