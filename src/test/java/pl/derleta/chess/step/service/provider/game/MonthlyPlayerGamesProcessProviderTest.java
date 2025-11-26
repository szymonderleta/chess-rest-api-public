package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.service.game.GameProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class MonthlyPlayerGamesProcessProviderTest {

    @Mock
    private GameProvider provider;

    @InjectMocks
    private MonthlyPlayerGamesProcessProvider dataProvider;

    @Test
    void getDataForProcessor_noArgs_throwsUnsupportedOperationException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> dataProvider.getDataForProcessor(gameSaveId))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("This method is not supported for this provider");
        verifyNoInteractions(provider);
    }

    @Test
    @SuppressWarnings("unchecked")
    void getDataForProcessor_validGameSave_returnsStepDataResultWithList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        LocalDate localDate = LocalDate.of(2025, 1, 15);
        Date date = new Date(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli());

        GameSaveStep step = mock(GameSaveStep.class);
        when(step.date()).thenReturn(date);

        GameSave gameSave = mock(GameSave.class);
        when(gameSave.gameSaveStep()).thenReturn(step);
        when(gameSave.gameSavePlayerId()).thenReturn(playerId);

        Game game = mock(Game.class);
        when(provider.findPlayerGamesInYearMonthFromDate(gameSaveId, date, playerId))
                .thenReturn(List.of(game));

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(gameSave);

            // Act
            StepDataResult<? extends ModelData> result = dataProvider.getDataForProcessor(gameSaveId, gameSave);

            // Assert
            assertThat(result).isNotNull();
            assertThat((List<Game>) result.getList()).containsExactly(game);
            verify(provider).findPlayerGamesInYearMonthFromDate(gameSaveId, date, playerId);
        }
    }

    @Test
    void getDataForProcessor_providerReturnsEmpty_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        LocalDate localDate = LocalDate.of(2025, 2, 1);
        Date date = new Date(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli());

        GameSaveStep step = mock(GameSaveStep.class);
        when(step.date()).thenReturn(date);

        GameSave gameSave = mock(GameSave.class);
        when(gameSave.gameSaveStep()).thenReturn(step);
        when(gameSave.gameSavePlayerId()).thenReturn(playerId);

        when(provider.findPlayerGamesInYearMonthFromDate(gameSaveId, date, playerId))
                .thenReturn(List.of());

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(gameSave);

            // Act
            StepDataResult<? extends ModelData> result = dataProvider.getDataForProcessor(gameSaveId, gameSave);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getList()).isEmpty();
            verify(provider).findPlayerGamesInYearMonthFromDate(gameSaveId, date, playerId);
        }
    }

    @Test
    void getDataForProcessor_providerReturnsNull_returnsNullList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        LocalDate localDate = LocalDate.of(2025, 3, 1);
        Date date = new Date(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli());

        GameSaveStep step = mock(GameSaveStep.class);
        when(step.date()).thenReturn(date);

        GameSave gameSave = mock(GameSave.class);
        when(gameSave.gameSaveStep()).thenReturn(step);
        when(gameSave.gameSavePlayerId()).thenReturn(playerId);

        when(provider.findPlayerGamesInYearMonthFromDate(gameSaveId, date, playerId))
                .thenReturn(null);

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(gameSave);

            // Act
            StepDataResult<? extends ModelData> result = dataProvider.getDataForProcessor(gameSaveId, gameSave);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getList()).isNull();
            verify(provider).findPlayerGamesInYearMonthFromDate(gameSaveId, date, playerId);
        }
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
            assertThatThrownBy(() -> dataProvider.getDataForProcessor(gameSaveId, args))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Util error");
            verifyNoInteractions(provider);
        }
    }

    @Test
    void getDataForProcessor_passesCorrectParamsToProvider_verifiesInvocation() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        LocalDate localDate = LocalDate.of(2025, 10, 20);
        Date date = new Date(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli());

        GameSaveStep step = mock(GameSaveStep.class);
        when(step.date()).thenReturn(date);

        GameSave gameSave = mock(GameSave.class);
        when(gameSave.gameSaveStep()).thenReturn(step);
        when(gameSave.gameSavePlayerId()).thenReturn(playerId);

        when(provider.findPlayerGamesInYearMonthFromDate(any(), any(), any())).thenReturn(List.of());

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(gameSave);

            // Act
            dataProvider.getDataForProcessor(gameSaveId, gameSave);

            // Assert
            verify(provider, times(1)).findPlayerGamesInYearMonthFromDate(gameSaveId, date, playerId);
        }
    }
}
