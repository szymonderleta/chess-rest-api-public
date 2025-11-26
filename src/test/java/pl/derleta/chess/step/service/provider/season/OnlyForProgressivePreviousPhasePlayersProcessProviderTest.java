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
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.service.season.SeasonGroupPlayerProvider;
import pl.derleta.chess.service.season.SeasonTournamentPhaseProvider;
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
class OnlyForProgressivePreviousPhasePlayersProcessProviderTest {

    @Mock
    private SeasonGroupPlayerProvider seasonGroupPlayerProvider;

    @Mock
    private SeasonTournamentPhaseProvider seasonTournamentPhaseProvider;

    @Mock
    private SeasonTournamentProvider seasonTournamentProvider;

    @InjectMocks
    private OnlyForProgressivePreviousPhasePlayersProcessProvider provider;

    @Test
    void getDataForProcessor_noArgs_throwsUnsupportedOperationException() {
        // Arrange
        UUID anyGameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.getDataForProcessor(anyGameSaveId))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("This method is not supported for this provider");
        verifyNoInteractions(seasonGroupPlayerProvider, seasonTournamentPhaseProvider, seasonTournamentProvider);
    }

    @Test
    void getDataForProcessor_nonProgressiveTournament_returnsEmptyListWithoutFurtherCalls() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        UUID phaseId = UUID.randomUUID();

        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(), null, UUID.randomUUID(), UUID.randomUUID(), tournamentId,
                phaseId, null, null, null, null, null, null, null
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(), "save", UUID.randomUUID(), 1L, null,
                null, null, null, step, null, null, null
        );

        Tournament nonProgressiveTournament = new Tournament(999, null, null, null, null, null, null);
        SeasonTournament seasonTournament = new SeasonTournament(
                UUID.randomUUID(), null, null, null, nonProgressiveTournament, null, null, null
        );
        when(seasonTournamentProvider.findById(tournamentId)).thenReturn(seasonTournament);

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isTrue();
        assertThat(result.getList()).isEmpty();
        verify(seasonTournamentProvider).findById(tournamentId);
        verifyNoInteractions(seasonTournamentPhaseProvider, seasonGroupPlayerProvider);
    }

    @Test
    @SuppressWarnings("unchecked")
    void getDataForProcessor_progressiveTournament_returnsPlayersFromPreviousPhase() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        UUID currentPhaseId = UUID.randomUUID();
        UUID previousPhaseId = UUID.randomUUID();

        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(), null, UUID.randomUUID(), UUID.randomUUID(), tournamentId,
                currentPhaseId, null, null, null, null, null, null, null
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(), "save", UUID.randomUUID(), 1L, null,
                null, null, null, step, null, null, null
        );

        Tournament progressiveTournament = new Tournament(TournamentUtils.CUP_OF_NATIONS_ID, null, null, null, null, null, null);
        SeasonTournament seasonTournament = new SeasonTournament(
                UUID.randomUUID(), null, null, null, progressiveTournament, null, null, null
        );
        when(seasonTournamentProvider.findById(tournamentId)).thenReturn(seasonTournament);

        SeasonTournamentPhase previousPhase = new SeasonTournamentPhase(previousPhaseId,
                null, null, null, null, null, null, null, null, null, null, null);
        when(seasonTournamentPhaseProvider.findPreviousPhase(currentPhaseId)).thenReturn(previousPhase);

        SeasonGroupPlayer p1 = mock(SeasonGroupPlayer.class);
        SeasonGroupPlayer p2 = mock(SeasonGroupPlayer.class);
        when(seasonGroupPlayerProvider.findAllByPhaseId(previousPhaseId)).thenReturn(List.of(p1, p2));

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isTrue();
        assertThat((List<SeasonGroupPlayer>) result.getList()).containsExactly(p1, p2);
        verify(seasonTournamentProvider).findById(tournamentId);
        verify(seasonTournamentPhaseProvider).findPreviousPhase(currentPhaseId);
        verify(seasonGroupPlayerProvider).findAllByPhaseId(previousPhaseId);
    }

    @Test
    void getDataForProcessor_progressiveTournament_emptyPlayers_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        UUID currentPhaseId = UUID.randomUUID();
        UUID previousPhaseId = UUID.randomUUID();

        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(), null, UUID.randomUUID(), UUID.randomUUID(), tournamentId,
                currentPhaseId, null, null, null, null, null, null, null
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(), "save", UUID.randomUUID(), 1L, null,
                null, null, null, step, null, null, null
        );

        Tournament progressiveTournament = new Tournament(TournamentUtils.CUP_OF_NATIONS_ID, null, null, null, null, null, null);
        SeasonTournament seasonTournament = new SeasonTournament(
                UUID.randomUUID(), null, null, null, progressiveTournament, null, null, null
        );
        when(seasonTournamentProvider.findById(tournamentId)).thenReturn(seasonTournament);

        SeasonTournamentPhase previousPhase = new SeasonTournamentPhase(previousPhaseId,
                null, null, null, null, null, null, null, null, null, null, null);
        when(seasonTournamentPhaseProvider.findPreviousPhase(currentPhaseId)).thenReturn(previousPhase);

        when(seasonGroupPlayerProvider.findAllByPhaseId(previousPhaseId)).thenReturn(List.of());

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isTrue();
        assertThat(result.getList()).isEmpty();
        verify(seasonTournamentProvider).findById(tournamentId);
        verify(seasonTournamentPhaseProvider).findPreviousPhase(currentPhaseId);
        verify(seasonGroupPlayerProvider).findAllByPhaseId(previousPhaseId);
    }

    @Test
    void getDataForProcessor_progressiveTournament_nullPlayers_returnsNullList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        UUID currentPhaseId = UUID.randomUUID();
        UUID previousPhaseId = UUID.randomUUID();

        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(), null, UUID.randomUUID(), UUID.randomUUID(), tournamentId,
                currentPhaseId, null, null, null, null, null, null, null
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(), "save", UUID.randomUUID(), 1L, null,
                null, null, null, step, null, null, null
        );

        Tournament progressiveTournament = new Tournament(TournamentUtils.CUP_OF_NATIONS_ID, null, null, null, null, null, null);
        SeasonTournament seasonTournament = new SeasonTournament(
                UUID.randomUUID(), null, null, null, progressiveTournament, null, null, null
        );
        when(seasonTournamentProvider.findById(tournamentId)).thenReturn(seasonTournament);

        SeasonTournamentPhase previousPhase = new SeasonTournamentPhase(previousPhaseId,
                null, null, null, null, null, null, null, null, null, null, null);
        when(seasonTournamentPhaseProvider.findPreviousPhase(currentPhaseId)).thenReturn(previousPhase);

        when(seasonGroupPlayerProvider.findAllByPhaseId(previousPhaseId)).thenReturn(null);

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isFalse();
        assertThat(result.getList()).isNull();
        verify(seasonTournamentProvider).findById(tournamentId);
        verify(seasonTournamentPhaseProvider).findPreviousPhase(currentPhaseId);
        verify(seasonGroupPlayerProvider).findAllByPhaseId(previousPhaseId);
    }

    @Test
    void getDataForProcessor_previousPhaseIsNull_throwsNullPointerException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        UUID currentPhaseId = UUID.randomUUID();

        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(), null, UUID.randomUUID(), UUID.randomUUID(), tournamentId,
                currentPhaseId, null, null, null, null, null, null, null
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(), "save", UUID.randomUUID(), 1L, null,
                null, null, null, step, null, null, null
        );

        Tournament progressiveTournament = new Tournament(TournamentUtils.CUP_OF_NATIONS_ID, null, null, null, null, null, null);
        SeasonTournament seasonTournament = new SeasonTournament(
                UUID.randomUUID(), null, null, null, progressiveTournament, null, null, null
        );
        when(seasonTournamentProvider.findById(tournamentId)).thenReturn(seasonTournament);

        when(seasonTournamentPhaseProvider.findPreviousPhase(currentPhaseId)).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> provider.getDataForProcessor(gameSaveId, gameSave))
                .isInstanceOf(NullPointerException.class);
        verify(seasonTournamentProvider).findById(tournamentId);
        verify(seasonTournamentPhaseProvider).findPreviousPhase(currentPhaseId);
        verifyNoInteractions(seasonGroupPlayerProvider);
    }

    @Test
    void getDataForProcessor_invalidArgs_throwsIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.getDataForProcessor(gameSaveId, "not-a-gamesave"))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(seasonGroupPlayerProvider, seasonTournamentPhaseProvider, seasonTournamentProvider);
    }

    @Test
    void getDataForProcessor_utilThrowsException_propagates() {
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
            verifyNoInteractions(seasonGroupPlayerProvider, seasonTournamentPhaseProvider, seasonTournamentProvider);
        }
    }

    @Test
    void getDataForProcessor_phaseProviderThrows_propagates() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        UUID currentPhaseId = UUID.randomUUID();

        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(), null, UUID.randomUUID(), UUID.randomUUID(), tournamentId,
                currentPhaseId, null, null, null, null, null, null, null
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(), "save", UUID.randomUUID(), 1L, null,
                null, null, null, step, null, null, null
        );

        Tournament progressiveTournament = new Tournament(TournamentUtils.CUP_OF_NATIONS_ID, null, null, null, null, null, null);
        SeasonTournament seasonTournament = new SeasonTournament(
                UUID.randomUUID(), null, null, null, progressiveTournament, null, null, null
        );
        when(seasonTournamentProvider.findById(tournamentId)).thenReturn(seasonTournament);

        RuntimeException ex = new RuntimeException("Phase provider fail");
        when(seasonTournamentPhaseProvider.findPreviousPhase(currentPhaseId)).thenThrow(ex);

        // Act & Assert
        assertThatThrownBy(() -> provider.getDataForProcessor(gameSaveId, gameSave))
                .isSameAs(ex);
        verify(seasonTournamentProvider).findById(tournamentId);
        verify(seasonTournamentPhaseProvider).findPreviousPhase(currentPhaseId);
        verifyNoInteractions(seasonGroupPlayerProvider);
    }

    @Test
    void getDataForProcessor_playersProviderThrows_propagates() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        UUID currentPhaseId = UUID.randomUUID();
        UUID previousPhaseId = UUID.randomUUID();

        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(), null, UUID.randomUUID(), UUID.randomUUID(), tournamentId,
                currentPhaseId, null, null, null, null, null, null, null
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(), "save", UUID.randomUUID(), 1L, null,
                null, null, null, step, null, null, null
        );

        Tournament progressiveTournament = new Tournament(TournamentUtils.CUP_OF_NATIONS_ID, null, null, null, null, null, null);
        SeasonTournament seasonTournament = new SeasonTournament(
                UUID.randomUUID(), null, null, null, progressiveTournament, null, null, null
        );
        when(seasonTournamentProvider.findById(tournamentId)).thenReturn(seasonTournament);

        SeasonTournamentPhase previousPhase = new SeasonTournamentPhase(previousPhaseId,
                null, null, null, null, null, null, null, null, null, null, null);
        when(seasonTournamentPhaseProvider.findPreviousPhase(currentPhaseId)).thenReturn(previousPhase);

        RuntimeException ex = new RuntimeException("Players provider fail");
        when(seasonGroupPlayerProvider.findAllByPhaseId(previousPhaseId)).thenThrow(ex);

        // Act & Assert
        assertThatThrownBy(() -> provider.getDataForProcessor(gameSaveId, gameSave))
                .isSameAs(ex);
        verify(seasonTournamentProvider).findById(tournamentId);
        verify(seasonTournamentPhaseProvider).findPreviousPhase(currentPhaseId);
        verify(seasonGroupPlayerProvider).findAllByPhaseId(previousPhaseId);
    }
}
