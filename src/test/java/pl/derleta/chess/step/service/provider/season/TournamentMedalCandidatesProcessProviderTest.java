package pl.derleta.chess.step.service.provider.season;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.service.season.SeasonGroupPlayerProvider;
import pl.derleta.chess.service.season.SeasonTournamentProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class TournamentMedalCandidatesProcessProviderTest {

    @Mock
    private SeasonGroupPlayerProvider seasonGroupPlayerProvider;

    @Mock
    private SeasonTournamentProvider seasonTournamentProvider;

    @InjectMocks
    private TournamentMedalCandidatesProcessProvider provider;

    @Test
    void getDataForProcessor_noArgs_throwsUnsupportedOperationException() {
        // Arrange
        UUID anyGameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.getDataForProcessor(anyGameSaveId))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("This method is not supported for this provider");
        verifyNoInteractions(seasonGroupPlayerProvider, seasonTournamentProvider);
    }

    @Test
    @SuppressWarnings("unchecked")
    void getDataForProcessor_validArgs_returnsPlayersFromConfiguredPhases() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentUuid = UUID.randomUUID();

        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(), null, UUID.randomUUID(), UUID.randomUUID(), tournamentUuid,
                null, null, null, null, null, null, null, null
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(), "save", UUID.randomUUID(), 1L, null,
                null, null, null, step, null, null, null
        );

        // Choose a tournament id that exists in MedalUtils.TOURNAMENT_MEDAL_PHASES mapping
        Tournament tournament = new Tournament(TournamentUtils.LEAGUE_ID, null, null, null, null, null, null);
        SeasonTournament seasonTournament = new SeasonTournament(
                tournamentUuid, null, null, null, tournament, null, null, null
        );
        when(seasonTournamentProvider.findById(tournamentUuid)).thenReturn(seasonTournament);

        SeasonGroupPlayer p1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer p2 = mock(SeasonGroupPlayer.class);
        // The mapped phases for LEAGUE_ID are [1]; the provider should be called with that list
        when(seasonGroupPlayerProvider.findByTournamentIdAndContainsPhases(eq(tournamentUuid), eq(List.of(1))))
                .thenReturn(List.of(p1, p2));

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isTrue();
        assertThat((List<SeasonGroupPlayer>) result.getList()).containsExactly(p1, p2);
        verify(seasonTournamentProvider).findById(tournamentUuid);
        verify(seasonGroupPlayerProvider).findByTournamentIdAndContainsPhases(eq(tournamentUuid), eq(List.of(1)));
    }

    @Test
    void getDataForProcessor_invalidArgs_throwsIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.getDataForProcessor(gameSaveId, "not-a-gamesave"))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(seasonGroupPlayerProvider, seasonTournamentProvider);
    }

    @Test
    @SuppressWarnings("unchecked")
    void getDataForProcessor_missingMedalPhases_callsProviderWithNullAndReturnsAsProvided() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentUuid = UUID.randomUUID();

        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(), null, UUID.randomUUID(), UUID.randomUUID(), tournamentUuid,
                null, null, null, null, null, null, null, null
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(), "save", UUID.randomUUID(), 1L, null,
                null, null, null, step, null, null, null
        );

        // Use a tournament id not present in MedalUtils.TOURNAMENT_MEDAL_PHASES (e.g., 99999)
        Tournament tournament = new Tournament(99999, null, null, null, null, null, null);
        SeasonTournament seasonTournament = new SeasonTournament(
                tournamentUuid, null, null, null, tournament, null, null, null
        );
        when(seasonTournamentProvider.findById(tournamentUuid)).thenReturn(seasonTournament);

        SeasonGroupPlayer p1 = mock(SeasonGroupPlayer.class);
        when(seasonGroupPlayerProvider.findByTournamentIdAndContainsPhases(tournamentUuid, null))
                .thenReturn(List.of(p1));

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isTrue();
        assertThat((List<SeasonGroupPlayer>) result.getList()).containsExactly(p1);
        verify(seasonTournamentProvider).findById(tournamentUuid);
        verify(seasonGroupPlayerProvider).findByTournamentIdAndContainsPhases(tournamentUuid, null);
    }

    @Test
    void getDataForProcessor_providerReturnsEmpty_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentUuid = UUID.randomUUID();

        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(), null, UUID.randomUUID(), UUID.randomUUID(), tournamentUuid,
                null, null, null, null, null, null, null, null
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(), "save", UUID.randomUUID(), 1L, null,
                null, null, null, step, null, null, null
        );

        Tournament tournament = new Tournament(TournamentUtils.LEAGUE_ID, null, null, null, null, null, null);
        SeasonTournament seasonTournament = new SeasonTournament(
                tournamentUuid, null, null, null, tournament, null, null, null
        );
        when(seasonTournamentProvider.findById(tournamentUuid)).thenReturn(seasonTournament);

        when(seasonGroupPlayerProvider.findByTournamentIdAndContainsPhases(eq(tournamentUuid), eq(List.of(1))))
                .thenReturn(List.of());

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isTrue();
        assertThat(result.getList()).isEmpty();
        verify(seasonTournamentProvider).findById(tournamentUuid);
        verify(seasonGroupPlayerProvider).findByTournamentIdAndContainsPhases(eq(tournamentUuid), eq(List.of(1)));
    }

    @Test
    void getDataForProcessor_providerReturnsNull_resultsNullList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentUuid = UUID.randomUUID();

        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(), null, UUID.randomUUID(), UUID.randomUUID(), tournamentUuid,
                null, null, null, null, null, null, null, null
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(), "save", UUID.randomUUID(), 1L, null,
                null, null, null, step, null, null, null
        );

        Tournament tournament = new Tournament(TournamentUtils.LEAGUE_ID, null, null, null, null, null, null);
        SeasonTournament seasonTournament = new SeasonTournament(
                tournamentUuid, null, null, null, tournament, null, null, null
        );
        when(seasonTournamentProvider.findById(tournamentUuid)).thenReturn(seasonTournament);

        when(seasonGroupPlayerProvider.findByTournamentIdAndContainsPhases(eq(tournamentUuid), eq(List.of(1))))
                .thenReturn(null);

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isFalse();
        assertThat(result.getList()).isNull();
        verify(seasonTournamentProvider).findById(tournamentUuid);
        verify(seasonGroupPlayerProvider).findByTournamentIdAndContainsPhases(eq(tournamentUuid), eq(List.of(1)));
    }

    @Test
    void getDataForProcessor_utilThrows_propagates() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Object[] args = new Object[]{null};

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(args))
                    .thenThrow(new IllegalStateException("Util error"));

            // Act & Assert
            assertThatThrownBy(() -> provider.getDataForProcessor(gameSaveId, args))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Util error");
            verifyNoInteractions(seasonGroupPlayerProvider, seasonTournamentProvider);
        }
    }
}
