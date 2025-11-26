package pl.derleta.chess.step.service.provider.season;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.service.season.SeasonTournamentProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.time.Month;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class MonthlyTournamentProcessProviderTest {

    @Mock
    private SeasonTournamentProvider provider;

    @InjectMocks
    private MonthlyTournamentProcessProvider dataProvider;

    @Test
    @SuppressWarnings("unchecked")
    void getDataForProcessor_validArgs_returnsStepDataResultWithList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Month month = Month.JANUARY;
        GameSave gameSave = mock(GameSave.class);
        var tournament = mock(SeasonTournament.class);
        when(provider.findTournamentsStartsInMonth(gameSaveId, seasonId, month)).thenReturn(List.of(tournament));
        when(gameSave.gameStepMonth()).thenReturn(month);
        when(gameSave.seasonId()).thenReturn(seasonId);

        // Act
        StepDataResult<? extends ModelData> result = dataProvider.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat((List<SeasonTournament>) result.getList()).containsExactly(tournament);
        verify(provider).findTournamentsStartsInMonth(gameSaveId, seasonId, month);
    }

    @Test
    void getDataForProcessor_providerReturnsEmpty_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Month month = Month.FEBRUARY;
        GameSave gameSave = mock(GameSave.class);
        when(provider.findTournamentsStartsInMonth(gameSaveId, seasonId, month)).thenReturn(List.of());
        when(gameSave.gameStepMonth()).thenReturn(month);
        when(gameSave.seasonId()).thenReturn(seasonId);

        // Act
        StepDataResult<? extends ModelData> result = dataProvider.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getList()).isEmpty();
        verify(provider).findTournamentsStartsInMonth(gameSaveId, seasonId, month);
    }

    @Test
    void getDataForProcessor_providerReturnsNull_returnsNullList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Month month = Month.MARCH;
        GameSave gameSave = mock(GameSave.class);
        when(provider.findTournamentsStartsInMonth(gameSaveId, seasonId, month)).thenReturn(null);
        when(gameSave.gameStepMonth()).thenReturn(month);
        when(gameSave.seasonId()).thenReturn(seasonId);

        // Act
        StepDataResult<? extends ModelData> result = dataProvider.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getList()).isNull();
        verify(provider).findTournamentsStartsInMonth(gameSaveId, seasonId, month);
    }

    @Test
    void getDataForProcessor_invalidArgs_throwsException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> dataProvider.getDataForProcessor(gameSaveId, "not a GameSave"))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_utilThrowsException_propagates() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Object[] args = new Object[]{null};
        try (var mocked = mockStatic(DataForProcessorUtil.class)) {
            mocked.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(args))
                    .thenThrow(new IllegalStateException("Util error"));

            // Act & Assert
            assertThatThrownBy(() -> dataProvider.getDataForProcessor(gameSaveId, args))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Util error");
            verifyNoInteractions(provider);
        }
    }

    @Test
    void getDataForProcessor_noArgMethod_throwsUnsupportedOperationException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> dataProvider.getDataForProcessor(gameSaveId))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("This method is not supported for this provider");
        verifyNoInteractions(provider);
    }

}
