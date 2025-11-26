package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.service.game.GameProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.sql.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class MonthlyGamesProcessProviderTest {

    @Mock
    private GameProvider provider;

    @InjectMocks
    private MonthlyGamesProcessProvider sut;

    @Test
    void getDataForProcessor_singleArg_throwsUnsupportedOperationException() {
        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> sut.getDataForProcessor(UUID.randomUUID()));
    }

    @Test
    void getDataForProcessor_withValidArgs_returnsStepDataResult() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Date date = Date.valueOf("2023-01-15");
        GameSaveStep step = mock(GameSaveStep.class);
        when(step.date()).thenReturn(date);
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.gameSaveStep()).thenReturn(step);

        List<Game> games = List.of(mock(Game.class));
        when(provider.findGamesInYearMonthFromDate(gameSaveId, date)).thenReturn(games);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId, gameSave);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertSame(games, result.getList());
        verify(provider).findGamesInYearMonthFromDate(gameSaveId, date);
    }

    @Test
    void getDataForProcessor_withNullArgs_throwsException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.getDataForProcessor(UUID.randomUUID(), (Object[]) null));
    }

    @Test
    void getDataForProcessor_withInvalidTypeArgs_throwsException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sut.getDataForProcessor(UUID.randomUUID(), "notAGameSave"));
    }
}