package pl.derleta.chess.step.process.phase.create;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pl.derleta.chess.domain.entity.season.SeasonTournamentPhaseEntity;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.mapper.season.SeasonTournamentPhaseMapper;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.SeasonTournamentProcessProvider;
import pl.derleta.chess.step.service.provider.template.TempTournamentPhaseProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentPhaseProcessUpdater;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CreateSeasonPhasesProcessorTest {

    private final SeasonTournamentPhaseProcessUpdater updater = mock(SeasonTournamentPhaseProcessUpdater.class);
    private final SeasonTournamentPhaseMapper mapper = mock(SeasonTournamentPhaseMapper.class);

    private final CreateSeasonPhasesProcessor processor = new CreateSeasonPhasesProcessor(updater, mapper);

    @Test
    void processList_validInputs_mapsPhasesToEntities() {
        // Arrange
        List<SeasonTournament> tournaments = List.of(mock(SeasonTournament.class));
        List<TempTournamentPhase> template = List.of(mock(TempTournamentPhase.class));

        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                SeasonTournamentProcessProvider.class, tournaments,
                TempTournamentPhaseProcessProvider.class, template
        );

        SeasonTournamentPhase phase1 = mock(SeasonTournamentPhase.class);
        SeasonTournamentPhase phase2 = mock(SeasonTournamentPhase.class);
        SeasonTournamentPhaseEntity entity1 = mock(SeasonTournamentPhaseEntity.class);
        SeasonTournamentPhaseEntity entity2 = mock(SeasonTournamentPhaseEntity.class);

        try (var utilities = Mockito.mockStatic(TournamentUtils.class)) {
            utilities.when(() -> TournamentUtils.buildSeasonTournamentPhases(tournaments, template))
                    .thenReturn(List.of(phase1, phase2));
            when(mapper.toEntity(phase1)).thenReturn(entity1);
            when(mapper.toEntity(phase2)).thenReturn(entity2);

            // Act
            List<SeasonTournamentPhaseEntity> result = processor.processList(dataMap, Map.of());

            // Assert
            assertEquals(2, result.size());
            assertSame(entity1, result.get(0));
            assertSame(entity2, result.get(1));
            verify(mapper, times(1)).toEntity(phase1);
            verify(mapper, times(1)).toEntity(phase2);
        }
    }

    @Test
    void processList_missingTournaments_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                TempTournamentPhaseProcessProvider.class, List.of(mock(TempTournamentPhase.class))
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, Map.of()));
    }

    @Test
    void processList_emptyTournaments_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                SeasonTournamentProcessProvider.class, List.of(),
                TempTournamentPhaseProcessProvider.class, List.of(mock(TempTournamentPhase.class))
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, Map.of()));
    }

    @Test
    void processList_missingTemplateData_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                SeasonTournamentProcessProvider.class, List.of(mock(SeasonTournament.class))
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, Map.of()));
    }

    @Test
    void processList_emptyTemplateData_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of(
                SeasonTournamentProcessProvider.class, List.of(mock(SeasonTournament.class)),
                TempTournamentPhaseProcessProvider.class, List.of()
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, Map.of()));
    }
}
