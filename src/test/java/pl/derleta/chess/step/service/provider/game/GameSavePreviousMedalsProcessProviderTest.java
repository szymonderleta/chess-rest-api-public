package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.service.game.save.GameSaveMedalProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameSavePreviousMedalsProcessProviderTest {

    @Mock
    private GameSaveMedalProvider provider;

    @InjectMocks
    private GameSavePreviousMedalsProcessProvider sut;

    @Test
    void getDataForProcessor_noArgs_throwsUnsupportedOperationException() {
        // Act & Assert
        UUID gameSaveId = UUID.randomUUID();
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class,
                () -> sut.getDataForProcessor(gameSaveId));
        assertTrue(ex.getMessage().contains("not supported"));
    }

    @Test
    void getDataForProcessor_withValidArgs_returnsStepDataResult() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        int currentYear = 2025;
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.currentGameYear()).thenReturn(currentYear);
        when(gameSave.gameSavePlayerId()).thenReturn(playerId);
        List<GameSaveMedal> medals = List.of(mock(GameSaveMedal.class));
        when(provider.findByGameSaveIdAndPlayerIdAndYear(gameSaveId, playerId, currentYear - 1)).thenReturn(medals);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertSame(medals, result.getList());
        verify(provider).findByGameSaveIdAndPlayerIdAndYear(gameSaveId, playerId, currentYear - 1);
    }

    @Test
    void getDataForProcessor_withNullArgs_throwsIllegalArgumentException() {
        // Act & Assert
        UUID gameSaveId = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class, () -> sut.getDataForProcessor(gameSaveId, (Object[]) null));
    }

    @Test
    void getDataForProcessor_withInvalidType_throwsIllegalArgumentException() {
        // Act & Assert
        UUID gameSaveId = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class, () -> sut.getDataForProcessor(gameSaveId, "notAGameSave"));
    }
}