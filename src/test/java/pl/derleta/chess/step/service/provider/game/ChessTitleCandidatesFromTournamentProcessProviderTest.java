package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.service.season.SeasonGroupPlayerProvider;
import pl.derleta.chess.service.season.SeasonTournamentProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class ChessTitleCandidatesFromTournamentProcessProviderTest {

    @Mock
    private SeasonGroupPlayerProvider provider;

    @Mock
    private SeasonTournamentProvider tournamentProvider;

    @InjectMocks
    private ChessTitleCandidatesFromTournamentProcessProvider processorProvider;

    @Test
    void getDataForProcessor_leagueTournament_returnsAllPlayers() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();
        GameSave save = mock(GameSave.class);
        when(save.tournamentId()).thenReturn(tournamentId);
        when(tournamentProvider.findById(tournamentId)).thenReturn(SeasonTestFactory.createSeasonTournament(tournamentId, TournamentUtils.LEAGUE_ID));
        List<SeasonGroupPlayer> players = List.of(mock(SeasonGroupPlayer.class));
        when(provider.findAllByTournamentId(tournamentId)).thenReturn(players);

        // Act
        StepDataResult<? extends ModelData> result = processorProvider.getDataForProcessor(null, save);

        // Assert
        assertThat(result.getList()).isEqualTo(players);
        verify(provider).findAllByTournamentId(tournamentId);
        verifyNoMoreInteractions(provider);
    }

    @Test
    void getDataForProcessor_swissNationalTournament_returnsSwissWinners() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();
        GameSave save = mock(GameSave.class);
        when(save.tournamentId()).thenReturn(tournamentId);
        when(tournamentProvider.findById(tournamentId)).thenReturn(SeasonTestFactory.createSeasonTournament(tournamentId, TournamentUtils.SWISS_NATIONAL_ID));
        List<SeasonGroupPlayer> winners = List.of(mock(SeasonGroupPlayer.class));
        when(provider.findSwissWinners(tournamentId)).thenReturn(winners);

        // Act
        StepDataResult<? extends ModelData> result = processorProvider.getDataForProcessor(null, save);

        // Assert
        assertThat(result.getList()).isEqualTo(winners);
        verify(provider).findSwissWinners(tournamentId);
        verifyNoMoreInteractions(provider);
    }


    @Test
    void getDataForProcessor_swissContinentalTournament_returnsSwissWinners() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();
        GameSave save = mock(GameSave.class);
        when(save.tournamentId()).thenReturn(tournamentId);
        // Return a tournament with SWISS_CONTINENTAL_ID from the provider
        when(tournamentProvider.findById(tournamentId)).thenReturn(SeasonTestFactory.createSeasonTournament(tournamentId, TournamentUtils.SWISS_CONTINENTAL_ID));
        List<SeasonGroupPlayer> winners = List.of(mock(SeasonGroupPlayer.class));
        when(provider.findSwissWinners(tournamentId)).thenReturn(winners);

        // Act
        StepDataResult<? extends ModelData> result = processorProvider.getDataForProcessor(null, save);

        // Assert
        assertThat(result.getList()).isEqualTo(winners);
        verify(provider).findSwissWinners(tournamentId);
        verifyNoMoreInteractions(provider);
    }

    @Test
    void getDataForProcessor_otherTournament_returnsTopPlayer() {
        // Arrange
        UUID tournamentId = UUID.randomUUID();
        GameSave save = mock(GameSave.class);
        when(save.tournamentId()).thenReturn(tournamentId);
        when(tournamentProvider.findById(tournamentId)).thenReturn(SeasonTestFactory.createSeasonTournament(tournamentId, TournamentUtils.WINNING_CHALLENGE_ID));
        List<SeasonGroupPlayer> topPlayers = List.of(mock(SeasonGroupPlayer.class));
        when(provider.findTopPlayer(tournamentId)).thenReturn(topPlayers);

        // Act
        StepDataResult<? extends ModelData> result = processorProvider.getDataForProcessor(null, save);

        // Assert
        assertThat(result.getList()).isEqualTo(topPlayers);
        verify(provider).findTopPlayer(tournamentId);
        verifyNoMoreInteractions(provider);
    }

    @Test
    void getDataForProcessor_unsupportedMethod_throwsUnsupportedOperationException() {
        // Act & Assert
        assertThatThrownBy(() -> processorProvider.getDataForProcessor(UUID.randomUUID()))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessageContaining("not supported");
    }

}
