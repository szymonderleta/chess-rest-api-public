package pl.derleta.chess.step.process.phase.create;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pl.derleta.chess.domain.entity.season.SeasonPhaseGroupEntity;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.model.view.VNationalityCount;
import pl.derleta.chess.mapper.season.SeasonPhaseGroupMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.view.VNationalityCountProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonPhaseGroupProcessUpdater;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CreateSeasonGroupsProcessorTest {

    private final SeasonPhaseGroupProcessUpdater updater = mock(SeasonPhaseGroupProcessUpdater.class);
    private final SeasonPhaseGroupMapper mapper = mock(SeasonPhaseGroupMapper.class);

    private final CreateSeasonGroupsProcessor processor = new CreateSeasonGroupsProcessor(updater, mapper);

    @Test
    @SuppressWarnings("unchecked")
    void processList_validInputs_mapsGroupsToEntities() {
        // Arrange
        List<VNationalityCount> nationalityCounts = List.of(mock(VNationalityCount.class));
        List<SeasonTournamentPhase> phases = List.of(mock(SeasonTournamentPhase.class));

        @SuppressWarnings("rawtypes")
        Map dataMap = Map.of(
                VNationalityCountProcessProvider.class, nationalityCounts,
                // Note: phases are read from dataMap with the key CreateSeasonPhasesProcessor.class
                CreateSeasonPhasesProcessor.class, phases
        );
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        SeasonPhaseGroup model1 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup model2 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroupEntity entity1 = mock(SeasonPhaseGroupEntity.class);
        SeasonPhaseGroupEntity entity2 = mock(SeasonPhaseGroupEntity.class);

        try (var utilities = Mockito.mockStatic(TournamentUtils.class)) {
            utilities.when(() -> TournamentUtils.buildSeasonPhaseGroups(phases, nationalityCounts))
                    .thenReturn(List.of(model1, model2));
            when(mapper.toEntity(model1)).thenReturn(entity1);
            when(mapper.toEntity(model2)).thenReturn(entity2);

            // Act
            List<SeasonPhaseGroupEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(2, result.size());
            assertSame(entity1, result.get(0));
            assertSame(entity2, result.get(1));
            verify(mapper, times(1)).toEntity(model1);
            verify(mapper, times(1)).toEntity(model2);
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void processList_emptyNationalityCounts_throwsIllegalArgumentException() {
        // Arrange
        @SuppressWarnings("rawtypes")
        Map dataMap = Map.of(
                VNationalityCountProcessProvider.class, List.of(),
                CreateSeasonPhasesProcessor.class, List.of(mock(SeasonTournamentPhase.class))
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, Map.of()));
    }

    @Test
    @SuppressWarnings("unchecked")
    void processList_missingNationalityCounts_throwsIllegalArgumentException() {
        // Arrange
        @SuppressWarnings("rawtypes")
        Map dataMap = Map.of(
                CreateSeasonPhasesProcessor.class, List.of(mock(SeasonTournamentPhase.class))
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, Map.of()));
    }

    @Test
    @SuppressWarnings("unchecked")
    void processList_emptyPhases_throwsIllegalArgumentException() {
        // Arrange
        @SuppressWarnings("rawtypes")
        Map dataMap = Map.of(
                VNationalityCountProcessProvider.class, List.of(mock(VNationalityCount.class)),
                CreateSeasonPhasesProcessor.class, List.of()
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, Map.of()));
    }

    @Test
    void processList_missingPhases_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                VNationalityCountProcessProvider.class, List.of(mock(VNationalityCount.class))
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, Map.of()));
    }
}
