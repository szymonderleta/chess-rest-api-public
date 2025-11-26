package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveAward;
import pl.derleta.chess.service.game.save.GameSaveAwardProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class SeasonGameSaveAwardProcessProviderTest {

    @Mock
    private GameSaveAwardProvider provider;

    @InjectMocks
    private SeasonGameSaveAwardProcessProvider sut;

    @Test
    void getDataForProcessor_withoutArgs_shouldThrowUnsupportedOperationException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class,
                () -> sut.getDataForProcessor(gameSaveId));

        assertTrue(ex.getMessage().contains("not supported"));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withValidGameSave_shouldReturnAwardsList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        GameSave gameSave = createMockGameSave(seasonId);
        GameSaveAward award1 = mock(GameSaveAward.class);
        GameSaveAward award2 = mock(GameSaveAward.class);
        List<GameSaveAward> expectedAwards = List.of(award1, award2);

        when(provider.findByGameSaveIdAndSeasonId(gameSaveId, seasonId))
                .thenReturn(expectedAwards);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertSame(expectedAwards, result.getList());
        verify(provider).findByGameSaveIdAndSeasonId(gameSaveId, seasonId);
    }

    @Test
    void getDataForProcessor_withEmptyAwardsList_shouldReturnEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        GameSave gameSave = createMockGameSave(seasonId);
        List<GameSaveAward> emptyAwards = List.of();

        when(provider.findByGameSaveIdAndSeasonId(gameSaveId, seasonId))
                .thenReturn(emptyAwards);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertTrue(result.getList().isEmpty());
        verify(provider).findByGameSaveIdAndSeasonId(gameSaveId, seasonId);
    }

    @Test
    void getDataForProcessor_withNullArgs_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> sut.getDataForProcessor(gameSaveId, (Object[]) null));

        assertTrue(ex.getMessage().toLowerCase().contains("gamesave"));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withInvalidArgumentType_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        String invalidArg = "notAGameSave";

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> sut.getDataForProcessor(gameSaveId, invalidArg));

        assertTrue(ex.getMessage().toLowerCase().contains("gamesave"));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withEmptyArgs_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> sut.getDataForProcessor(gameSaveId, new Object[]{}));

        assertTrue(ex.getMessage().toLowerCase().contains("gamesave"));
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_withMultipleGameSaveArgs_shouldThrowIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSave gameSave1 = mock(GameSave.class);
        GameSave gameSave2 = mock(GameSave.class);

        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> sut.getDataForProcessor(gameSaveId, gameSave1, gameSave2));

        assertTrue(ex.getMessage().contains("Exactly one argument of type GameSave is required"));
        verifyNoInteractions(provider);
    }

    private GameSave createMockGameSave(UUID seasonId) {
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.seasonId()).thenReturn(seasonId);

        return gameSave;
    }
}
