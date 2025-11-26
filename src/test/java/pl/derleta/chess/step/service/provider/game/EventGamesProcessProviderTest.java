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
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class EventGamesProcessProviderTest {

    @Mock
    private GameProvider provider;

    @InjectMocks
    private EventGamesProcessProvider sut;

    @Test
    void getDataForProcessor_noArgs_throwsUnsupportedOperationException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> sut.getDataForProcessor(gameSaveId))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("This method is not supported for this provider");
        verifyNoInteractions(provider);
    }

    @Test
    @SuppressWarnings("unchecked")
    void getDataForProcessor_validGameSave_returnsEventGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");
        GameSave gameSave = createMockGameSave(date);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);

        when(provider.findEventGames(gameSaveId, date)).thenReturn(List.of(game1, game2));

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(gameSave);

            // Act
            StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

            // Assert
            assertThat(result).isNotNull();
            assertThat((List<Game>) result.getList()).containsExactly(game1, game2);
            verify(provider).findEventGames(gameSaveId, date);
        }
    }

    @Test
    void getDataForProcessor_noGamesFound_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");
        GameSave gameSave = createMockGameSave(date);

        when(provider.findEventGames(gameSaveId, date)).thenReturn(List.of());

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(gameSave);

            // Act
            StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getList()).isEmpty();
            verify(provider).findEventGames(gameSaveId, date);
        }
    }

    @Test
    void getDataForProcessor_providerReturnsNull_returnsNullList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");
        GameSave gameSave = createMockGameSave(date);

        when(provider.findEventGames(gameSaveId, date)).thenReturn(null);

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(gameSave);

            // Act
            StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getList()).isNull();
            verify(provider).findEventGames(gameSaveId, date);
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void getDataForProcessor_singleGame_returnsSingleGame() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");
        GameSave gameSave = createMockGameSave(date);
        Game game = mock(Game.class);

        when(provider.findEventGames(gameSaveId, date)).thenReturn(List.of(game));

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(gameSave);

            // Act
            StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

            // Assert
            assertThat(result).isNotNull();
            assertThat((List<Game>) result.getList()).containsExactly(game);
            verify(provider).findEventGames(gameSaveId, date);
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void getDataForProcessor_multipleGames_returnsAllGames() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");
        GameSave gameSave = createMockGameSave(date);
        Game game1 = mock(Game.class);
        Game game2 = mock(Game.class);
        Game game3 = mock(Game.class);

        when(provider.findEventGames(gameSaveId, date)).thenReturn(List.of(game1, game2, game3));

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(gameSave);

            // Act
            StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

            // Assert
            assertThat(result).isNotNull();
            assertThat((List<Game>) result.getList()).containsExactly(game1, game2, game3);
            verify(provider).findEventGames(gameSaveId, date);
        }
    }

    @Test
    void getDataForProcessor_differentDates_callsProviderWithCorrectDate() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Date date1 = Date.valueOf("2023-01-15");
        Date date2 = Date.valueOf("2023-07-26");
        GameSave gameSave1 = createMockGameSave(date1);
        GameSave gameSave2 = createMockGameSave(date2);

        when(provider.findEventGames(any(), any())).thenReturn(List.of());

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any()))
                    .thenReturn(gameSave1)
                    .thenReturn(gameSave2);

            // Act
            sut.getDataForProcessor(gameSaveId, gameSave1);
            sut.getDataForProcessor(gameSaveId, gameSave2);

            // Assert
            verify(provider).findEventGames(gameSaveId, date1);
            verify(provider).findEventGames(gameSaveId, date2);
        }
    }

    @Test
    void getDataForProcessor_utilThrowsException_propagates() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Object[] args = new Object[]{null};

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(args))
                    .thenThrow(new IllegalArgumentException("Invalid args"));

            // Act & Assert
            assertThatThrownBy(() -> sut.getDataForProcessor(gameSaveId, args))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Invalid args");
            verifyNoInteractions(provider);
        }
    }

    @Test
    void getDataForProcessor_passesCorrectParamsToProvider_verifiesInvocation() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Date date = Date.valueOf("2023-05-20");
        GameSave gameSave = createMockGameSave(date);

        when(provider.findEventGames(any(), any())).thenReturn(List.of());

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(gameSave);

            // Act
            sut.getDataForProcessor(gameSaveId, gameSave);

            // Assert
            verify(provider, times(1)).findEventGames(gameSaveId, date);
        }
    }

    private GameSave createMockGameSave(Date date) {
        GameSave gameSave = mock(GameSave.class);
        GameSaveStep gameSaveStep = mock(GameSaveStep.class);

        when(gameSave.gameSaveStep()).thenReturn(gameSaveStep);
        when(gameSaveStep.date()).thenReturn(date);

        return gameSave;
    }

}
