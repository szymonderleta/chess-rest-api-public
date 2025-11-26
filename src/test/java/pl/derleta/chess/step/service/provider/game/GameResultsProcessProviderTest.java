package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.dbenum.game.GameResult;
import pl.derleta.chess.service.game.GameResultProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameResultsProcessProviderTest {

    @Mock
    private GameResultProvider provider;

    @InjectMocks
    private GameResultsProcessProvider sut;

    @Test
    @SuppressWarnings("unchecked")
    void getDataForProcessor_validGameSaveId_returnsAllGameResults() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameResult result1 = mock(GameResult.class);
        GameResult result2 = mock(GameResult.class);
        GameResult result3 = mock(GameResult.class);
        List<GameResult> gameResults = List.of(result1, result2, result3);

        when(provider.findAll()).thenReturn(gameResults);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(3, result.getList().size());
        assertThat((List<GameResult>) result.getList()).containsExactly(result1, result2, result3);
        verify(provider).findAll();
    }

    @Test
    void getDataForProcessor_emptyResults_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        when(provider.findAll()).thenReturn(Collections.emptyList());

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertTrue(result.getList().isEmpty());
        verify(provider).findAll();
    }

    @Test
    @SuppressWarnings("unchecked")
    void getDataForProcessor_singleResult_returnsSingleGameResult() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameResult gameResult = mock(GameResult.class);
        List<GameResult> gameResults = List.of(gameResult);

        when(provider.findAll()).thenReturn(gameResults);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(gameSaveId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(1, result.getList().size());
        assertThat((List<GameResult>) result.getList()).containsExactly(gameResult);
        verify(provider).findAll();
    }

    @Test
    void getDataForProcessor_nullGameSaveId_stillReturnsAllResults() {
        // Arrange
        GameResult result1 = mock(GameResult.class);
        List<GameResult> gameResults = List.of(result1);

        when(provider.findAll()).thenReturn(gameResults);

        // Act
        StepDataResult<? extends ModelData> result = sut.getDataForProcessor(null);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(1, result.getList().size());
        verify(provider).findAll();
    }

    @Test
    void getDataForProcessor_multipleInvocations_callsProviderEachTime() {
        // Arrange
        UUID gameSaveId1 = UUID.randomUUID();
        UUID gameSaveId2 = UUID.randomUUID();
        GameResult result = mock(GameResult.class);
        List<GameResult> gameResults = List.of(result);

        when(provider.findAll()).thenReturn(gameResults);

        // Act
        sut.getDataForProcessor(gameSaveId1);
        sut.getDataForProcessor(gameSaveId2);

        // Assert
        verify(provider, times(2)).findAll();
    }
}
