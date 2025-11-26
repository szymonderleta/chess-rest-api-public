package pl.derleta.chess.step.service.provider.reference;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.reference.GameType;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.service.reference.GameTypeProvider;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameTypeProcessProviderTest {

    @Test
    void getDataForProcessor_singleItem_returnsSingle() {
        // Arrange
        GameTypeProvider gameTypeProvider = mock(GameTypeProvider.class);
        GameTypeProcessProvider provider = new GameTypeProcessProvider(gameTypeProvider);
        GameType item = mock(GameType.class);
        when(gameTypeProvider.findAll()).thenReturn(List.of(item));

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(UUID.randomUUID());

        // Assert
        assertNotNull(result);
        assertFalse(result.isList());
        assertSame(item, result.getSingle());
        verify(gameTypeProvider).findAll();
        verifyNoMoreInteractions(gameTypeProvider);
    }

    @Test
    void getDataForProcessor_noItems_returnsEmptyList() {
        // Arrange
        GameTypeProvider gameTypeProvider = mock(GameTypeProvider.class);
        GameTypeProcessProvider provider = new GameTypeProcessProvider(gameTypeProvider);
        when(gameTypeProvider.findAll()).thenReturn(List.of());

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(UUID.randomUUID());

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertNotNull(result.getList());
        assertTrue(result.getList().isEmpty());
        verify(gameTypeProvider).findAll();
        verifyNoMoreInteractions(gameTypeProvider);
    }

    @Test
    void getDataForProcessor_multipleItems_returnsList() {
        // Arrange
        GameTypeProvider gameTypeProvider = mock(GameTypeProvider.class);
        GameTypeProcessProvider provider = new GameTypeProcessProvider(gameTypeProvider);
        GameType item1 = mock(GameType.class);
        GameType item2 = mock(GameType.class);
        when(gameTypeProvider.findAll()).thenReturn(List.of(item1, item2));

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(UUID.randomUUID());

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(2, result.getList().size());
        assertTrue(result.getList().contains(item1));
        assertTrue(result.getList().contains(item2));
        verify(gameTypeProvider).findAll();
        verifyNoMoreInteractions(gameTypeProvider);
    }
}
