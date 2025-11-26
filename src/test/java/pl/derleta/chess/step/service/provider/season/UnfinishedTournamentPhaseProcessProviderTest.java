package pl.derleta.chess.step.service.provider.season;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.service.season.SeasonTournamentPhaseProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class UnfinishedTournamentPhaseProcessProviderTest {

    @Mock
    private SeasonTournamentPhaseProvider phaseProvider;

    @InjectMocks
    private UnfinishedTournamentPhaseProcessProvider subject;

    // getDataForProcessor_noArgs_throwsUnsupportedOperationException
    @Test
    void getDataForProcessor_noArgs_throwsUnsupportedOperationException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> subject.getDataForProcessor(gameSaveId))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("This method is not supported for this provider");
    }

    // getDataForProcessor_withValidGameSave_callsProviderAndReturnsResult
    @Test
    void getDataForProcessor_withValidGameSave_callsProviderAndReturnsResult() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        GameSave gameSave = getGameSave(tournamentId);

        List<SeasonTournamentPhase> unfinished = List.of(mock(SeasonTournamentPhase.class), mock(SeasonTournamentPhase.class));
        when(phaseProvider.findUnfinishedByGameSaveIdAndTournamentId(eq(gameSaveId), eq(tournamentId)))
                .thenReturn(unfinished);

        // Act
        StepDataResult<? extends pl.derleta.chess.domain.model.ModelData> result = subject.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isTrue();
        assertThat(result.getList()).isSameAs(unfinished);
        verify(phaseProvider).findUnfinishedByGameSaveIdAndTournamentId(eq(gameSaveId), eq(tournamentId));
    }

    // getDataForProcessor_withNullArgs_throwsIllegalArgumentException
    @Test
    void getDataForProcessor_withNullArgs_throwsIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> subject.getDataForProcessor(gameSaveId, (Object[]) null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Exactly one argument of type GameSave is required");
    }

    // getDataForProcessor_withWrongArgType_throwsIllegalArgumentException
    @Test
    void getDataForProcessor_withWrongArgType_throwsIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> subject.getDataForProcessor(gameSaveId, UUID.randomUUID()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Exactly one argument of type GameSave is required");
    }

    // getProviderType_always_returnsOwnClass
    @Test
    void getProviderType_always_returnsOwnClass() {
        // Arrange
        // No arrangement needed

        // Act
        Class<?> type = subject.getProviderType();

        // Assert
        assertThat(type).isEqualTo(UnfinishedTournamentPhaseProcessProvider.class);
    }

    // helpers

    private static GameSave getGameSave(UUID tournamentId) {
        GameSaveStep step = new GameSaveStep(
                null, // id
                null, // nextStep
                null, // gameSaveId
                null, // seasonId
                tournamentId, // tournamentId
                null, // phaseId
                null, // groupId
                null, // priority
                null, // order
                null, // date
                null, // completed
                null, // createdAt
                null  // updatedAt
        );
        return new GameSave(
                null, // id
                null, // name
                null, // gameSavePlayerId
                null, // playerId
                null, // status
                null, // currentGameDate
                null, // currentGameYear
                null, // currentGameMonth
                step, // gameSaveStep
                null, // achievementProgress
                null, // createdAt
                null  // updatedAt
        );
    }

}
