package pl.derleta.chess.step.service.provider.season;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.service.season.SeasonGroupPlayerProvider;
import pl.derleta.chess.service.season.SeasonTournamentPhaseProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class PreviousPhasePlayersProcessProviderTest {

    @Mock
    private SeasonGroupPlayerProvider seasonGroupPlayerProvider;

    @Mock
    private SeasonTournamentPhaseProvider seasonTournamentPhaseProvider;

    @InjectMocks
    private PreviousPhasePlayersProcessProvider provider;

    @Test
    void getDataForProcessor_unsupportedOverload_throwsUnsupportedOperationException() {
        // Arrange
        UUID anyGameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.getDataForProcessor(anyGameSaveId))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessageContaining("not supported");
        verifyNoInteractions(seasonGroupPlayerProvider, seasonTournamentPhaseProvider);
    }

    @Test
    void getDataForProcessor_validArgs_returnsPlayersFromPreviousPhase() {
        // Arrange
        UUID currentPhaseId = UUID.randomUUID();
        UUID previousPhaseId = UUID.randomUUID();
        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(), null, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                currentPhaseId, null, null, null, null, null, null, null
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(), "save", UUID.randomUUID(), 1L, null,
                null, null, null, step, null, null, null
        );
        SeasonTournamentPhase previousPhase = new SeasonTournamentPhase(previousPhaseId,
                null, null, null, null, null, null, null, null, null, null, null);
        SeasonGroupPlayer player = mock(SeasonGroupPlayer.class);
        List<SeasonGroupPlayer> expected = List.of(player);
        when(seasonTournamentPhaseProvider.findPreviousPhase(currentPhaseId)).thenReturn(previousPhase);
        when(seasonGroupPlayerProvider.findAllByPhaseId(previousPhaseId)).thenReturn(expected);

        // Act
        StepDataResult<? extends pl.derleta.chess.domain.model.ModelData> result = provider.getDataForProcessor(UUID.randomUUID(), gameSave);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.isList()).isTrue();
        assertThat(result.getList()).hasSize(1);
        assertThat(result.getList().getFirst()).isSameAs(player);
        verify(seasonTournamentPhaseProvider).findPreviousPhase(currentPhaseId);
        verify(seasonGroupPlayerProvider).findAllByPhaseId(previousPhaseId);
    }

    @Test
    void getDataForProcessor_previousPhaseIsNull_throwsNullPointerException() {
        // Arrange
        UUID currentPhaseId = UUID.randomUUID();
        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(), null, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                currentPhaseId, null, null, null, null, null, null, null
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(), "save", UUID.randomUUID(), 1L, null,
                null, null, null, step, null, null, null
        );
        when(seasonTournamentPhaseProvider.findPreviousPhase(currentPhaseId)).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> provider.getDataForProcessor(UUID.randomUUID(), gameSave))
                .isInstanceOf(NullPointerException.class);
        verify(seasonTournamentPhaseProvider).findPreviousPhase(currentPhaseId);
        verifyNoInteractions(seasonGroupPlayerProvider);
    }

    @Test
    void getDataForProcessor_invalidArgs_throwsIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> provider.getDataForProcessor(gameSaveId, "not-a-gamesave"))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(seasonGroupPlayerProvider, seasonTournamentPhaseProvider);
    }
}
