package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.service.game.save.GameSavePlayerProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameSavePlayerProcessProviderTest {

    @Mock
    private GameSavePlayerProvider playerProvider;

    @InjectMocks
    private GameSavePlayerProcessProvider sut;

    @Test
    @SuppressWarnings("unchecked")
    void getDataForProcessor_whenGamePlayersRequested_shouldReturnWrappedList() {
        // Arrange
        UUID id = UUID.randomUUID();
        List<?> list = List.of(); // an empty list is allowed here (no validation inside provider)
        when(playerProvider.findByGameSave(id)).thenReturn((List<GameSavePlayer>) list);

        // Act
        StepDataResult<?> result = sut.getDataForProcessor(id);

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertSame(list, result.getList());
        verify(playerProvider, times(1)).findByGameSave(id);
        verifyNoMoreInteractions(playerProvider);
    }

}
