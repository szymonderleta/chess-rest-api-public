package pl.derleta.chess.step.process.phase.update;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.mapper.season.SeasonGroupPlayerMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.PreviousPhasePlayersProcessProvider;
import pl.derleta.chess.step.service.provider.template.PreviousTempTournamentPhaseProcessProvider;
import pl.derleta.chess.step.service.raw.season.RawSeasonGroupPlayerProcessUpdater;
import pl.derleta.chess.util.tournament.GroupPlayerUtils;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class UpdatePhaseCreateGroupPlayersProcessorTest {

    private final RawSeasonGroupPlayerProcessUpdater updater = mock(RawSeasonGroupPlayerProcessUpdater.class);
    private final SeasonGroupPlayerMapper mapper = mock(SeasonGroupPlayerMapper.class);

    private final UpdatePhaseCreateGroupPlayersProcessor processor = new UpdatePhaseCreateGroupPlayersProcessor(updater, mapper);

    @Test
    @SuppressWarnings("unchecked")
    void processList_validInputs_returnsMappedEntities() {
        // Arrange
        TempTournamentPhase temp = mock(TempTournamentPhase.class);

        SeasonPhaseGroup g1 = mock(SeasonPhaseGroup.class);
        SeasonPhaseGroup g2 = mock(SeasonPhaseGroup.class);
        List<SeasonPhaseGroup> currentGroups = List.of(g1, g2);

        SeasonGroupPlayer p1Prev = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer p2Prev = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> previousPlayers = List.of(p1Prev, p2Prev);

        SeasonGroupPlayer p1New = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer p2New = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> built = List.of(p1New, p2New);

        SeasonGroupPlayerEntity e1 = mock(SeasonGroupPlayerEntity.class);
        SeasonGroupPlayerEntity e2 = mock(SeasonGroupPlayerEntity.class);

        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        @SuppressWarnings({"rawtypes"})
        Map rawDataMap = dataMap;
        rawDataMap.put(PreviousPhasePlayersProcessProvider.class, previousPlayers);

        rawDataMap.put(PreviousTempTournamentPhaseProcessProvider.class, temp);

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        @SuppressWarnings({"rawtypes"})
        Map rawResultMap = resultMap;
        rawResultMap.put(UpdateSeasonPhaseGroupsProcessor.class, currentGroups);

        try (var utilities = Mockito.mockStatic(GroupPlayerUtils.class)) {
            utilities.when(() -> GroupPlayerUtils.buildGroupPlayersForNextGroup(currentGroups, previousPlayers, temp))
                    .thenReturn(built);
            when(mapper.toEntity(p1New)).thenReturn(e1);
            when(mapper.toEntity(p2New)).thenReturn(e2);

            // Act
            List<SeasonGroupPlayerEntity> result = processor.processList(dataMap, resultMap);

            // Assert
            assertEquals(2, result.size());
            assertSame(e1, result.get(0));
            assertSame(e2, result.get(1));
            utilities.verify(() -> GroupPlayerUtils.buildGroupPlayersForNextGroup(currentGroups, previousPlayers, temp), times(1));
            verify(mapper, times(1)).toEntity(p1New);
            verify(mapper, times(1)).toEntity(p2New);
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void processList_missingPreviousPlayers_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = Map.of();
        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        @SuppressWarnings({"rawtypes"})
        Map rawResultMap = resultMap;
        rawResultMap.put(UpdateSeasonPhaseGroupsProcessor.class, List.of(mock(SeasonPhaseGroup.class)));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    @SuppressWarnings("unchecked")
    void processList_missingCurrentGroups_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        @SuppressWarnings({"rawtypes"})
        Map rawDataMap = dataMap;
        rawDataMap.put(PreviousPhasePlayersProcessProvider.class, List.of(mock(SeasonGroupPlayer.class)));
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    @SuppressWarnings("unchecked")
    void processList_emptyLists_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        @SuppressWarnings({"rawtypes"})
        Map rawDataMap = dataMap;
        rawDataMap.put(PreviousPhasePlayersProcessProvider.class, List.of());

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        @SuppressWarnings({"rawtypes"})
        Map rawResultMap = resultMap;
        rawResultMap.put(UpdateSeasonPhaseGroupsProcessor.class, List.of());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    @SuppressWarnings("unchecked")
    void processList_invalidTypes_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        @SuppressWarnings({"rawtypes"})
        Map rawDataMap = dataMap;
        rawDataMap.put(PreviousPhasePlayersProcessProvider.class, List.of("not a player"));

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        @SuppressWarnings({"rawtypes"})
        Map rawResultMap = resultMap;
        rawResultMap.put(UpdateSeasonPhaseGroupsProcessor.class, List.of("not a group"));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> processor.processList(dataMap, resultMap));
    }

    @Test
    @SuppressWarnings("unchecked")
    void processList_utilityThrows_propagatesException() {
        // Arrange
        TempTournamentPhase temp = mock(TempTournamentPhase.class);

        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        SeasonGroupPlayer prev = mock(SeasonGroupPlayer.class);
        List<SeasonPhaseGroup> currentGroups = List.of(group);
        List<SeasonGroupPlayer> previousPlayers = List.of(prev);

        Map<Class<? extends DataProvider>, Object> dataMap = new java.util.HashMap<>();
        @SuppressWarnings({"rawtypes"})
        Map rawDataMap = dataMap;
        rawDataMap.put(PreviousPhasePlayersProcessProvider.class, previousPlayers);
        rawDataMap.put(PreviousTempTournamentPhaseProcessProvider.class, temp);

        Map<Class<? extends StepProcessor>, Object> resultMap = new java.util.HashMap<>();
        @SuppressWarnings({"rawtypes"})
        Map rawResultMap = resultMap;
        rawResultMap.put(UpdateSeasonPhaseGroupsProcessor.class, currentGroups);

        try (var utilities = Mockito.mockStatic(GroupPlayerUtils.class)) {
            utilities.when(() -> GroupPlayerUtils.buildGroupPlayersForNextGroup(currentGroups, previousPlayers, temp))
                    .thenThrow(new UnsupportedOperationException("Not yet implemented"));

            // Act & Assert
            assertThrows(UnsupportedOperationException.class, () -> processor.processList(dataMap, resultMap));
            verifyNoInteractions(mapper);
        }
    }
}
