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
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.service.season.SeasonGroupPlayerProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class TournamentPlayerPositionProcessProviderTest {

    @Mock
    private SeasonGroupPlayerProvider seasonGroupPlayerProvider;

    @InjectMocks
    private TournamentPlayerPositionProcessProvider provider;

    @Test
    void getDataForProcessor_noArgs_throwsUnsupportedOperationException() {
        // Arrange
        UUID anyGameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.getDataForProcessor(anyGameSaveId))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("This method is not supported for this provider");
        verifyNoInteractions(seasonGroupPlayerProvider);
    }

    @Test
    void getDataForProcessor_validArgs_returnsSinglePlayerResult() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();

        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(), null, UUID.randomUUID(), UUID.randomUUID(), tournamentUuid,
                null, null, null, null, null, null, null, null
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(), "save", playerUuid, 1L, null,
                null, null, null, step, null, null, null
        );

        SeasonGroupPlayer expected = mock(SeasonGroupPlayer.class);
        when(seasonGroupPlayerProvider.findTournamentResultForPlayer(eq(tournamentUuid), eq(playerUuid)))
                .thenReturn(expected);

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isFalse();
        assertThat(result.getSingle()).isSameAs(expected);
        verify(seasonGroupPlayerProvider).findTournamentResultForPlayer(eq(tournamentUuid), eq(playerUuid));
    }

    @Test
    void getDataForProcessor_invalidArgs_throwsIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.getDataForProcessor(gameSaveId, "not-a-gamesave"))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(seasonGroupPlayerProvider);
    }

    @Test
    void getDataForProcessor_providerReturnsNull_resultsSingleNull() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();

        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(), null, UUID.randomUUID(), UUID.randomUUID(), tournamentUuid,
                null, null, null, null, null, null, null, null
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(), "save", playerUuid, 1L, null,
                null, null, null, step, null, null, null
        );

        when(seasonGroupPlayerProvider.findTournamentResultForPlayer(eq(tournamentUuid), eq(playerUuid)))
                .thenReturn(null);

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isFalse();
        assertThat(result.getSingle()).isNull();
        verify(seasonGroupPlayerProvider).findTournamentResultForPlayer(eq(tournamentUuid), eq(playerUuid));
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
            verifyNoInteractions(seasonGroupPlayerProvider);
        }
    }
}
