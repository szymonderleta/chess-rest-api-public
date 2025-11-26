package pl.derleta.chess.step.service.provider.reference;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.reference.Rules;
import pl.derleta.chess.service.reference.RulesProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class RulesProcessProviderTest {

    @Test
    void getDataForProcessor_singleItem_returnsSingle() {
        // Arrange
        RulesProvider rulesProvider = mock(RulesProvider.class);
        RulesProcessProvider provider = new RulesProcessProvider(rulesProvider);
        Rules item = mock(Rules.class);
        when(rulesProvider.findAll()).thenReturn(List.of(item));

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(UUID.randomUUID());

        // Assert
        assertNotNull(result);
        assertFalse(result.isList());
        assertSame(item, result.getSingle());
        verify(rulesProvider).findAll();
        verifyNoMoreInteractions(rulesProvider);
    }

    @Test
    void getDataForProcessor_noItems_returnsEmptyList() {
        // Arrange
        RulesProvider rulesProvider = mock(RulesProvider.class);
        RulesProcessProvider provider = new RulesProcessProvider(rulesProvider);
        when(rulesProvider.findAll()).thenReturn(List.of());

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(UUID.randomUUID());

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertNotNull(result.getList());
        assertTrue(result.getList().isEmpty());
        verify(rulesProvider).findAll();
        verifyNoMoreInteractions(rulesProvider);
    }

    @Test
    void getDataForProcessor_multipleItems_returnsList() {
        // Arrange
        RulesProvider rulesProvider = mock(RulesProvider.class);
        RulesProcessProvider provider = new RulesProcessProvider(rulesProvider);
        Rules item1 = mock(Rules.class);
        Rules item2 = mock(Rules.class);
        when(rulesProvider.findAll()).thenReturn(List.of(item1, item2));

        // Act
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(UUID.randomUUID());

        // Assert
        assertNotNull(result);
        assertTrue(result.isList());
        assertEquals(2, result.getList().size());
        assertTrue(result.getList().contains(item1));
        assertTrue(result.getList().contains(item2));
        verify(rulesProvider).findAll();
        verifyNoMoreInteractions(rulesProvider);
    }
}
