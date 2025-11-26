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
import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;
import pl.derleta.chess.service.game.save.GameSaveTrophyProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class TournamentGameSaveTrophyProcessProviderTest {

    @Mock
    private GameSaveTrophyProvider gameSaveTrophyProvider;

    @InjectMocks
    private TournamentGameSaveTrophyProcessProvider provider;

    @Test
    void getDataForProcessor_noArgs_throwsUnsupportedOperationException() {
        // Arrange
        UUID anyGameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.getDataForProcessor(anyGameSaveId))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("This method is not supported for this provider");
        verifyNoInteractions(gameSaveTrophyProvider);
    }

    @Test
    void getDataForProcessor_validArgs_returnsSingleTrophyResult() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonTournamentId = UUID.randomUUID();

        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(), null, UUID.randomUUID(), UUID.randomUUID(), seasonTournamentId,
                null, null, null, null, null, null, null, null
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(), "save", UUID.randomUUID(), 1L, null,
                null, null, null, step, null, null, null
        );

        GameSaveTrophy expected = mock(GameSaveTrophy.class);
        when(gameSaveTrophyProvider.findByGameSaveIdAndSeasonTournamentId(eq(gameSaveId), eq(seasonTournamentId)))
                .thenReturn(expected);

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any()))
                    .thenReturn(gameSave);

            // Act
            StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId, gameSave);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.isList()).isFalse();
            assertThat(result.getSingle()).isSameAs(expected);
            verify(gameSaveTrophyProvider).findByGameSaveIdAndSeasonTournamentId(eq(gameSaveId), eq(seasonTournamentId));
        }
    }

    @Test
    void getDataForProcessor_invalidArgs_throwsIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any()))
                    .thenThrow(new IllegalArgumentException("Invalid arg"));

            // Act & Assert
            assertThatThrownBy(() -> provider.getDataForProcessor(gameSaveId, "not-a-gamesave"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Invalid arg");
            verifyNoInteractions(gameSaveTrophyProvider);
        }
    }

    @Test
    void getDataForProcessor_providerReturnsNull_resultsSingleNull() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonTournamentId = UUID.randomUUID();

        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(), null, UUID.randomUUID(), UUID.randomUUID(), seasonTournamentId,
                null, null, null, null, null, null, null, null
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(), "save", UUID.randomUUID(), 1L, null,
                null, null, null, step, null, null, null
        );

        when(gameSaveTrophyProvider.findByGameSaveIdAndSeasonTournamentId(eq(gameSaveId), eq(seasonTournamentId)))
                .thenReturn(null);

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any()))
                    .thenReturn(gameSave);

            // Act
            StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId, gameSave);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.isList()).isFalse();
            assertThat(result.getSingle()).isNull();
            verify(gameSaveTrophyProvider).findByGameSaveIdAndSeasonTournamentId(eq(gameSaveId), eq(seasonTournamentId));
        }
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
            verifyNoInteractions(gameSaveTrophyProvider);
        }
    }
}
