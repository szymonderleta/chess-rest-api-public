package pl.derleta.chess.step.service.provider.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.game.save.GameSaveProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameSaveProcessProviderTest {

    @Mock
    private GameSaveProvider gameSaveProvider;

    @InjectMocks
    private GameSaveProcessProvider sut;

    @Test
    void getDataForProcessor_singleGameSave_returnsSingleModelWrapped() {
        // Arrange
        UUID id = UUID.randomUUID();
        GameSave model = new GameSave(
                id,
                "Test Save",
                null,
                1L,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
        when(gameSaveProvider.getById(id)).thenReturn(model);

        // Act
        StepDataResult<?> result = sut.getDataForProcessor(id);

        // Assert
        assertNotNull(result);
        assertFalse(result.isList());
        assertSame(model, result.getSingle());
        verify(gameSaveProvider, times(1)).getById(id);
        verifyNoMoreInteractions(gameSaveProvider);
    }

}
