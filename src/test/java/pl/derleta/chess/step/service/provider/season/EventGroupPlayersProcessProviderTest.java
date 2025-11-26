package pl.derleta.chess.step.service.provider.season;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.service.season.SeasonGroupPlayerProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class EventGroupPlayersProcessProviderTest {

    @Mock
    private SeasonGroupPlayerProvider provider;

    @InjectMocks
    private EventGroupPlayersProcessProvider sut;

    @Test
    void getDataForProcessor_withValidArgs_returnsStepDataResultWithList() {
        // Arrange
        UUID phaseId = UUID.randomUUID();
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.phaseId()).thenReturn(phaseId);

        List<SeasonGroupPlayer> players = List.of(mock(SeasonGroupPlayer.class));
        when(provider.findAllByPhaseId(phaseId)).thenReturn(players);

        // Act
        StepDataResult<?> result = sut.getDataForProcessor(UUID.randomUUID(), gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(players, result.getList());
        verify(provider, times(1)).findAllByPhaseId(phaseId);
    }

    @Test
    void getDataForProcessor_providerReturnsEmptyList_returnsEmptyList() {
        // Arrange
        UUID phaseId = UUID.randomUUID();
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.phaseId()).thenReturn(phaseId);

        when(provider.findAllByPhaseId(phaseId)).thenReturn(Collections.emptyList());

        // Act
        StepDataResult<?> result = sut.getDataForProcessor(UUID.randomUUID(), gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertTrue(result.getList().isEmpty());
        verify(provider, times(1)).findAllByPhaseId(phaseId);
    }

    @Test
    void getDataForProcessor_noArgs_throwsUnsupportedOperationException() {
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
}