package pl.derleta.chess.step.service.provider.template;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.service.temp.TempTournamentPhaseProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class PreviousTempTournamentPhaseProcessProviderTest {

    @Mock
    private TempTournamentPhaseProvider tempProvider;

    @InjectMocks
    private PreviousTempTournamentPhaseProcessProvider provider;

    @Test
    void getDataForProcessor_unsupportedOverload_throwsUnsupportedOperationException() {
        // Arrange
        UUID anyGameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.getDataForProcessor(anyGameSaveId))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessageContaining("not supported");
        verifyNoInteractions(tempProvider);
    }

    @Test
    void getDataForProcessor_validArgs_returnsSinglePreviousTempPhase() {
        // Arrange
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
        TempTournamentPhase previous = mock(TempTournamentPhase.class);
        when(tempProvider.findPrevious(tournamentId, currentPhaseId)).thenReturn(previous);

        // Act
        StepDataResult<? extends pl.derleta.chess.domain.model.ModelData> result = provider.getDataForProcessor(UUID.randomUUID(), gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isFalse();
        assertThat(result.getSingle()).isSameAs(previous);
        verify(tempProvider).findPrevious(tournamentId, currentPhaseId);
    }

    @Test
    void getDataForProcessor_invalidArgs_throwsIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.getDataForProcessor(gameSaveId, "not-a-gamesave"))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(tempProvider);
    }

    @Test
    void getDataForProcessor_providerReturnsNull_resultSingleIsNull() {
        // Arrange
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
        when(tempProvider.findPrevious(tournamentId, currentPhaseId)).thenReturn(null);

        // Act
        StepDataResult<? extends pl.derleta.chess.domain.model.ModelData> result = provider.getDataForProcessor(UUID.randomUUID(), gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isFalse();
        assertThat(result.getSingle()).isNull();
        verify(tempProvider).findPrevious(tournamentId, currentPhaseId);
    }
}
