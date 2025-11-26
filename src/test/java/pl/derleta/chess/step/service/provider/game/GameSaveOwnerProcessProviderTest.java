package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.service.game.save.GameSavePlayerProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameSaveOwnerProcessProviderTest {

    @Mock
    private GameSavePlayerProvider provider;

    @InjectMocks
    private GameSaveOwnerProcessProvider sut;

    @Test
    void getDataForProcessor_withoutArgs_shouldThrowUnsupportedOperationException() {
        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> sut.getDataForProcessor(UUID.randomUUID()));
    }

    @Test
    void getDataForProcessor_withArgs_valid_shouldReturnStepDataResultWithPlayer() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        GameSavePlayer mockPlayer = mock(GameSavePlayer.class);
        var mockGameSave = mock(pl.derleta.chess.domain.model.game.save.GameSave.class);
        when(mockGameSave.id()).thenReturn(gameSaveId);
        when(mockGameSave.gameSavePlayerId()).thenReturn(playerId);
        when(provider.findByGameSaveAndPlayerId(gameSaveId, playerId)).thenReturn(mockPlayer);

        // Mock util
        try (var utilMocked = mockStatic(DataForProcessorUtil.class)) {
            utilMocked.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(mockGameSave);

            // Act
            StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, mockGameSave);

            // Assert
            assertNotNull(result);
            assertSame(mockPlayer, result.getSingle());
            verify(provider).findByGameSaveAndPlayerId(gameSaveId, playerId);
        }
    }

    @Test
    void getDataForProcessor_withArgs_providerReturnsNull_shouldReturnStepDataResultWithNull() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        var mockGameSave = mock(pl.derleta.chess.domain.model.game.save.GameSave.class);
        when(mockGameSave.id()).thenReturn(gameSaveId);
        when(mockGameSave.gameSavePlayerId()).thenReturn(playerId);
        when(provider.findByGameSaveAndPlayerId(gameSaveId, playerId)).thenReturn(null);

        // Mock util
        try (var utilMocked = mockStatic(DataForProcessorUtil.class)) {
            utilMocked.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(mockGameSave);

            // Act
            StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, mockGameSave);

            // Assert
            assertNotNull(result);
            assertNull(result.getSingle());
            verify(provider).findByGameSaveAndPlayerId(gameSaveId, playerId);
        }
    }

    @Test
    void getDataForProcessor_withArgs_nullArgs_shouldThrowException() {
        // Act & Assert
        assertThrows(Exception.class, () -> sut.getDataForProcessor(UUID.randomUUID(), (Object[]) null));
    }

    @Test
    void getDataForProcessor_withArgs_invalidArgs_shouldThrowException() {
        // Act & Assert
        assertThrows(Exception.class, () -> sut.getDataForProcessor(UUID.randomUUID(), "invalidArg"));
    }

}
