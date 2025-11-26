package pl.derleta.chess.step.service.provider.season;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.service.season.SeasonTournamentProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CurrentTournamentProcessProviderTest {

    private final SeasonTournamentProvider provider = mock(SeasonTournamentProvider.class);
    private final CurrentTournamentProcessProvider sut = new CurrentTournamentProcessProvider(provider);

    @Test
    void getDataForProcessor_validArgs_returnsTournamentInResult() {
        // Arrange
        UUID expectedTournamentId = UUID.randomUUID();
        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(),
                pl.derleta.chess.factory.GameSaveStepTestFactory.createNextStep(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                expectedTournamentId,
                UUID.randomUUID(),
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
        SeasonTournament tournament = SeasonTestFactory.createSeasonTournament();
        when(provider.findById(expectedTournamentId)).thenReturn(tournament);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(UUID.randomUUID(), gameSave);

        // Assert
        assertNotNull(result);
        assertFalse(result.isList());
        assertSame(tournament, result.getSingle());
        verify(provider, times(1)).findById(expectedTournamentId);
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
        UUID tournamentId = UUID.randomUUID();
        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(),
                pl.derleta.chess.factory.GameSaveStepTestFactory.createNextStep(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                tournamentId,
                UUID.randomUUID(),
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
        when(provider.findById(tournamentId)).thenReturn(null);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(UUID.randomUUID(), gameSave);

        // Assert
        assertNotNull(result);
        assertFalse(result.isList());
        assertNull(result.getSingle());
        verify(provider, times(1)).findById(tournamentId);
    }

    @Test
    void getDataForProcessor_utilThrowsException_propagates() {
        // Arrange
        UUID anyId = UUID.randomUUID();
        Object[] args = new Object[]{new Object()};

        // Act & Assert
        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(args))
                    .thenThrow(new IllegalArgumentException("Exactly one argument of type GameSave is required"));

            assertThrows(IllegalArgumentException.class, () -> sut.getDataForProcessor(anyId, args));
        }
        verifyNoInteractions(provider);
    }
}
