package pl.derleta.chess.step.service.provider.season;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.factory.GameSaveStepTestFactory;
import pl.derleta.chess.service.season.SeasonPhaseGroupProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class CurrentPhaseGroupsProcessProviderTest {

    private final SeasonPhaseGroupProvider provider = mock(SeasonPhaseGroupProvider.class);
    private final CurrentPhaseGroupsProcessProvider sut = new CurrentPhaseGroupsProcessProvider(provider);

    @Test
    void getDataForProcessor_validArgs_returnsStepDataResultWithList() {
        // Arrange
        UUID expectedPhaseId = UUID.randomUUID();
        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(),
                GameSaveStepTestFactory.createNextStep(),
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
        List<SeasonPhaseGroup> groups = List.of(pl.derleta.chess.factory.SeasonTestFactory.createSeasonPhaseGroup());
        when(provider.findByPhaseId(expectedPhaseId)).thenReturn(groups);

        // Act
        StepDataResult<? extends pl.derleta.chess.domain.model.ModelData> result = sut.getDataForProcessor(UUID.randomUUID(), gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(groups, result.getList());
        verify(provider, times(1)).findByPhaseId(expectedPhaseId);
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
    void getDataForProcessor_validArgs_providerReturnsEmptyList_returnsEmptyList() {
        // Arrange
        UUID phaseId = UUID.randomUUID();
        GameSaveStep step = new GameSaveStep(
                UUID.randomUUID(),
                GameSaveStepTestFactory.createNextStep(),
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
        when(provider.findByPhaseId(phaseId)).thenReturn(List.of());

        // Act
        StepDataResult<? extends pl.derleta.chess.domain.model.ModelData> result = sut.getDataForProcessor(UUID.randomUUID(), gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertNotNull(result.getList());
        assertTrue(result.getList().isEmpty());
        verify(provider, times(1)).findByPhaseId(phaseId);
    }
}
