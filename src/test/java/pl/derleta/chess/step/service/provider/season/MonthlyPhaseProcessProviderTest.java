package pl.derleta.chess.step.service.provider.season;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.service.season.SeasonTournamentPhaseProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.time.Month;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class MonthlyPhaseProcessProviderTest {

    @Mock
    private SeasonTournamentPhaseProvider provider;

    @InjectMocks
    private MonthlyPhaseProcessProvider dataProvider;

    @Test
    @SuppressWarnings("unchecked")
    void getDataForProcessor_validArgs_returnsStepDataResultWithList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.gameStepMonth()).thenReturn(Month.JANUARY);
        when(gameSave.seasonId()).thenReturn(seasonId);

        SeasonTournamentPhase phase = mock(SeasonTournamentPhase.class);
        when(provider.findPhasesStartsInMonth(gameSaveId, seasonId, Month.JANUARY)).thenReturn(List.of(phase));

        // Act
        StepDataResult<? extends ModelData> result = dataProvider.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat((List<SeasonTournamentPhase>) result.getList()).containsExactly(phase);
        verify(provider).findPhasesStartsInMonth(gameSaveId, seasonId, Month.JANUARY);
    }

    @Test
    void getDataForProcessor_providerReturnsEmpty_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.gameStepMonth()).thenReturn(Month.FEBRUARY);
        when(gameSave.seasonId()).thenReturn(seasonId);

        when(provider.findPhasesStartsInMonth(gameSaveId, seasonId, Month.FEBRUARY)).thenReturn(List.of());

        // Act
        StepDataResult<? extends ModelData> result = dataProvider.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getList()).isEmpty();
        verify(provider).findPhasesStartsInMonth(gameSaveId, seasonId, Month.FEBRUARY);
    }

    @Test
    void getDataForProcessor_providerReturnsNull_returnsNullList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.gameStepMonth()).thenReturn(Month.MARCH);
        when(gameSave.seasonId()).thenReturn(seasonId);

        when(provider.findPhasesStartsInMonth(gameSaveId, seasonId, Month.MARCH)).thenReturn(null);

        // Act
        StepDataResult<? extends ModelData> result = dataProvider.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getList()).isNull();
        verify(provider).findPhasesStartsInMonth(gameSaveId, seasonId, Month.MARCH);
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
        // Mock static util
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
