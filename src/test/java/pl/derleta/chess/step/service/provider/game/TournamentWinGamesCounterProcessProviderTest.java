package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.game.GameProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.domain.model.CountModelData;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class TournamentWinGamesCounterProcessProviderTest {

    @Mock
    private GameProvider provider;

    @InjectMocks
    private TournamentWinGamesCounterProcessProvider sut;

    @Test
    void getDataForProcessor_withValidGameSave_returnsCountModelData() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        Integer expectedCount = 5;

        GameSave gameSave = createMockGameSave(playerId, tournamentId);

        when(provider.countPlayerWinGamesInTournament(gameSaveId, playerId, tournamentId))
                .thenReturn(expectedCount);

        // Act
        StepDataResult<?> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(!result.isList()).isTrue();
        assertThat(result.getSingle()).isInstanceOf(CountModelData.class);
        CountModelData countData = (CountModelData) result.getSingle();
        assertThat(countData.count()).isEqualTo(expectedCount);
        verify(provider).countPlayerWinGamesInTournament(gameSaveId, playerId, tournamentId);
    }

    @Test
    void getDataForProcessor_withZeroWins_returnsZeroCount() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();

        GameSave gameSave = createMockGameSave(playerId, tournamentId);

        when(provider.countPlayerWinGamesInTournament(gameSaveId, playerId, tournamentId))
                .thenReturn(0);

        // Act
        StepDataResult<?> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        CountModelData countData = (CountModelData) result.getSingle();
        assertThat(countData.count()).isZero();
        verify(provider).countPlayerWinGamesInTournament(gameSaveId, playerId, tournamentId);
    }

    @Test
    void getDataForProcessor_withMultipleWins_returnsCorrectCount() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        Integer expectedCount = 15;

        GameSave gameSave = createMockGameSave(playerId, tournamentId);

        when(provider.countPlayerWinGamesInTournament(gameSaveId, playerId, tournamentId))
                .thenReturn(expectedCount);

        // Act
        StepDataResult<?> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        CountModelData countData = (CountModelData) result.getSingle();
        assertThat(countData.count()).isEqualTo(expectedCount);
        verify(provider).countPlayerWinGamesInTournament(gameSaveId, playerId, tournamentId);
    }

    @Test
    void getDataForProcessor_withNoArgs_throwsUnsupportedOperationException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> sut.getDataForProcessor(gameSaveId))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("This method is not supported for this provider");
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withNullArg_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> sut.getDataForProcessor(gameSaveId, (Object) null))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withInvalidArgType_throwsIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        String invalidArg = "not a GameSave";

        // Act & Assert
        assertThatThrownBy(() -> sut.getDataForProcessor(gameSaveId, invalidArg))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withMultipleArgs_throwsIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSave gameSave1 = mock(GameSave.class);
        GameSave gameSave2 = mock(GameSave.class);

        // Act & Assert
        assertThatThrownBy(() -> sut.getDataForProcessor(gameSaveId, gameSave1, gameSave2))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withEmptyArgs_throwsIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> sut.getDataForProcessor(gameSaveId, new Object[0]))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_extractsCorrectPlayerAndTournamentIds() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();

        GameSave gameSave = createMockGameSave(playerId, tournamentId);

        when(provider.countPlayerWinGamesInTournament(gameSaveId, playerId, tournamentId))
                .thenReturn(3);

        // Act
        sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        verify(gameSave).gameSavePlayerId();
        verify(provider).countPlayerWinGamesInTournament(gameSaveId, playerId, tournamentId);
    }

    private GameSave createMockGameSave(UUID playerId, UUID tournamentId) {
        GameSave gameSave = mock(GameSave.class);

        when(gameSave.gameSavePlayerId()).thenReturn(playerId);
        when(gameSave.tournamentId()).thenReturn(tournamentId);

        return gameSave;
    }

}