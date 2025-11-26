package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.dbenum.game.GameScoreType;
import pl.derleta.chess.service.game.GameScoreTypeProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameScoreTypesProcessProviderTest {

    @Mock
    private GameScoreTypeProvider provider;

    @InjectMocks
    private GameScoreTypesProcessProvider sut;

    @Test
    void getDataForProcessor_whenMultipleScoreTypesExist_returnsWrappedList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameScoreType scoreType1 = mock(GameScoreType.class);
        GameScoreType scoreType2 = mock(GameScoreType.class);
        GameScoreType scoreType3 = mock(GameScoreType.class);
        List<GameScoreType> scoreTypes = List.of(scoreType1, scoreType2, scoreType3);

        when(provider.findAll()).thenReturn(scoreTypes);

        // Act
        StepDataResult<?> result = sut.getDataForProcessor(gameSaveId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        @SuppressWarnings("unchecked")
        List<GameScoreType> resultList = (List<GameScoreType>) result.getList();
        assertThat(resultList).containsExactly(scoreType1, scoreType2, scoreType3);
        verify(provider, times(1)).findAll();
        verifyNoMoreInteractions(provider);
    }

    @Test
    void getDataForProcessor_whenNoScoreTypesExist_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        when(provider.findAll()).thenReturn(List.of());

        // Act
        StepDataResult<?> result = sut.getDataForProcessor(gameSaveId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertThat(result.getList()).isEmpty();
        verify(provider, times(1)).findAll();
        verifyNoMoreInteractions(provider);
    }

    @Test
    void getDataForProcessor_whenSingleScoreTypeExists_returnsListWithOneElement() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameScoreType scoreType = mock(GameScoreType.class);
        List<GameScoreType> scoreTypes = List.of(scoreType);

        when(provider.findAll()).thenReturn(scoreTypes);

        // Act
        StepDataResult<?> result = sut.getDataForProcessor(gameSaveId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        @SuppressWarnings("unchecked")
        List<GameScoreType> resultList = (List<GameScoreType>) result.getList();
        assertThat(resultList).hasSize(1).containsExactly(scoreType);
        verify(provider, times(1)).findAll();
        verifyNoMoreInteractions(provider);
    }

    @Test
    void getDataForProcessor_ignoresGameSaveIdParameter() {
        // Arrange
        UUID gameSaveId1 = UUID.randomUUID();
        UUID gameSaveId2 = UUID.randomUUID();
        List<GameScoreType> scoreTypes = List.of(mock(GameScoreType.class));

        when(provider.findAll()).thenReturn(scoreTypes);

        // Act
        StepDataResult<?> result1 = sut.getDataForProcessor(gameSaveId1);
        StepDataResult<?> result2 = sut.getDataForProcessor(gameSaveId2);

        // Assert
        assertThat(result1.getList()).isEqualTo(result2.getList());
        verify(provider, times(2)).findAll();
        verifyNoMoreInteractions(provider);
    }

}
