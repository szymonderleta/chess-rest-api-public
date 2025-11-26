package pl.derleta.chess.step.process.month.start;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.season.SeasonTournamentEntity;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.mapper.season.SeasonTournamentMapper;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.season.MonthlyTournamentProcessProvider;
import pl.derleta.chess.step.service.updater.season.SeasonTournamentProcessUpdater;
import pl.derleta.chess.util.StatusUtils;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class UpdateMonthSeasonTournamentsProcessorTest {

    @Mock
    @SuppressWarnings("unused")
    private SeasonTournamentProcessUpdater dataUpdater;

    @Mock
    private SeasonTournamentMapper mapper;

    @InjectMocks
    private UpdateMonthSeasonTournamentsProcessor processor;

    @BeforeEach
    void setUp() {
        // nothing
    }

    @Test
    void processList_dataMissing_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        dataMap.put(MonthlyTournamentProcessProvider.class, null);
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("List<SeasonTournament>");
        verifyNoInteractions(mapper);
    }

    @Test
    void processList_emptyList_throwsIllegalArgumentException() {
        // Arrange
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        dataMap.put(MonthlyTournamentProcessProvider.class, List.of());
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act & Assert
        assertThatThrownBy(() -> processor.processList(dataMap, resultMap))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("List<SeasonTournament>");
        verifyNoInteractions(mapper);
    }

    @Test
    void processList_mixedStatuses_returnsMappedEntitiesForNotStartedOnly() {
        // Arrange
        var notStartedTournament = buildTournament(UUID.randomUUID(), StatusUtils.NOT_STARTED);
        var inProgressTournament = buildTournament(UUID.randomUUID(), StatusUtils.IN_PROGRESS_STATUS);
        var tournaments = List.of(notStartedTournament, inProgressTournament);

        SeasonTournamentEntity mappedEntity = new SeasonTournamentEntity();
        when(mapper.toEntity(any(SeasonTournament.class))).thenReturn(mappedEntity);

        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        dataMap.put(MonthlyTournamentProcessProvider.class, tournaments);
        Map<Class<? extends StepProcessor>, Object> resultMap = Map.of();

        // Act
        List<SeasonTournamentEntity> result = processor.processList(dataMap, resultMap);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst()).isSameAs(mappedEntity);
        // Only NOT_STARTED should be converted and mapped
        verify(mapper, times(1)).toEntity(any(SeasonTournament.class));
        verifyNoMoreInteractions(mapper);
    }

    // Helper to build a minimal SeasonTournament
    private SeasonTournament buildTournament(UUID id, Status status) {
        return new SeasonTournament(
                id,
                "t",
                null,
                null,
                new Tournament(1, "t", null, null, null, null, null),
                status,
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );
    }
}
