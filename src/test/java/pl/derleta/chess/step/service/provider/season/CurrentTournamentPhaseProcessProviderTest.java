package pl.derleta.chess.step.service.provider.season;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.season.SeasonTournamentPhase;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.service.season.SeasonTournamentPhaseProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CurrentTournamentPhaseProcessProviderTest {

    private final SeasonTournamentPhaseProvider provider = mock(SeasonTournamentPhaseProvider.class);
    private final CurrentTournamentPhaseProcessProvider sut = new CurrentTournamentPhaseProcessProvider(provider);

    @Test
    void getDataForProcessor_validArgs_returnsStepDataResultWithSingle() {
        // Arrange
        UUID expectedPhaseId = UUID.randomUUID();
        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(),
                pl.derleta.chess.factory.GameSaveStepTestFactory.createNextStep(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                expectedPhaseId,
                1,
                1,
                1,
                java.sql.Date.valueOf("2023-01-01"),
                false,
                new java.sql.Timestamp(System.currentTimeMillis()),
                new java.sql.Timestamp(System.currentTimeMillis())
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(),
                "Test GS",
                UUID.randomUUID(),
                1L,
                pl.derleta.chess.factory.StatusTestFactory.createStatusInProgress(),
                java.sql.Date.valueOf("2023-01-01"),
                2023,
                1,
                step,
                0.0f,
                new java.sql.Timestamp(System.currentTimeMillis()),
                new java.sql.Timestamp(System.currentTimeMillis())
        );
        SeasonTournamentPhase phase = SeasonTestFactory.createSeasonTournamentPhase();
        when(provider.findById(expectedPhaseId)).thenReturn(phase);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(UUID.randomUUID(), gameSave);

        // Assert
        assertNotNull(result);
        assertFalse(result.isList());
        assertSame(phase, result.getSingle());
        verify(provider, times(1)).findById(expectedPhaseId);
    }

    @Test
    void getDataForProcessor_noArgMethod_throwsUnsupportedOperationException() {
        // Arrange
        UUID anyId = UUID.randomUUID();

        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> sut.getDataForProcessor(anyId));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_missingGameSaveArg_throwsIllegalArgumentException() {
        // Arrange
        UUID anyId = UUID.randomUUID();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.getDataForProcessor(anyId, new Object[]{}));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_nullGameSaveArg_throwsIllegalArgumentException() {
        // Arrange
        UUID anyId = UUID.randomUUID();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.getDataForProcessor(anyId, new Object[]{null}));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_validArgs_providerReturnsNull_returnsNullSingle() {
        // Arrange
        UUID phaseId = UUID.randomUUID();
        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(),
                pl.derleta.chess.factory.GameSaveStepTestFactory.createNextStep(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                phaseId,
                1,
                1,
                1,
                java.sql.Date.valueOf("2023-01-01"),
                false,
                new java.sql.Timestamp(System.currentTimeMillis()),
                new java.sql.Timestamp(System.currentTimeMillis())
        );
        GameSave gameSave = new GameSave(
                UUID.randomUUID(),
                "Test GS",
                UUID.randomUUID(),
                1L,
                pl.derleta.chess.factory.StatusTestFactory.createStatusInProgress(),
                java.sql.Date.valueOf("2023-01-01"),
                2023,
                1,
                step,
                0.0f,
                new java.sql.Timestamp(System.currentTimeMillis()),
                new java.sql.Timestamp(System.currentTimeMillis())
        );
        when(provider.findById(phaseId)).thenReturn(null);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(UUID.randomUUID(), gameSave);

        // Assert
        assertNotNull(result);
        assertFalse(result.isList());
        assertNull(result.getSingle());
        verify(provider, times(1)).findById(phaseId);
    }
}
