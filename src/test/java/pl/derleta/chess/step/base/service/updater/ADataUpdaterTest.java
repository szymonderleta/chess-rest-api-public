package pl.derleta.chess.step.base.service.updater;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.SaveData;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.ServiceUpdater;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@SuppressWarnings({"unchecked", "rawtypes"})
class ADataUpdaterTest {

    // Minimal concrete implementation for testing
    private static class TestDataUpdater extends ADataUpdater {
        TestDataUpdater(ServiceUpdater serviceUpdater) {
            super(serviceUpdater);
        }
    }

    @Test
    void saveList_validData_returnsSavedModelDataList() {
        // Arrange
        ServiceUpdater serviceUpdater = mock(ServiceUpdater.class);
        TestDataUpdater updater = new TestDataUpdater(serviceUpdater);

        SaveData s1 = mock(SaveData.class);
        SaveData s2 = mock(SaveData.class);
        List<SaveData> input = List.of(s1, s2);

        ModelData m1 = mock(ModelData.class);
        ModelData m2 = mock(ModelData.class);
        List<ModelData> serviceReturned = new ArrayList<>(List.of(m1, m2));

        when(serviceUpdater.saveAll(input)).thenReturn(serviceReturned);

        // Act
        List<ModelData> result = updater.saveList(input);

        // Assert
        assertEquals(2, result.size());
        assertSame(m1, result.get(0));
        assertSame(m2, result.get(1));
        // the result should be a copy, modifying it should not change the original from service
        result.add(mock(ModelData.class));
        assertEquals(2, serviceReturned.size());
    }

    @Test
    void saveList_serviceReturnsNull_throwsNullPointerException() {
        // Arrange
        ServiceUpdater serviceUpdater = mock(ServiceUpdater.class);
        TestDataUpdater updater = new TestDataUpdater(serviceUpdater);

        SaveData s = mock(SaveData.class);
        List<SaveData> input = List.of(s);

        when(serviceUpdater.saveAll(input)).thenReturn(null);

        // Act & Assert
        assertThrows(NullPointerException.class, () -> updater.saveList(input));
    }

    @Test
    void saveItem_validData_returnsSavedModelData() {
        // Arrange
        ServiceUpdater serviceUpdater = mock(ServiceUpdater.class);
        TestDataUpdater updater = new TestDataUpdater(serviceUpdater);

        SaveData input = mock(SaveData.class);
        ModelData returned = mock(ModelData.class);

        when(serviceUpdater.save(input)).thenReturn(returned);

        // Act
        ModelData result = updater.saveItem(input);

        // Assert
        assertSame(returned, result);
        verify(serviceUpdater, times(1)).save(input);
    }

    @Test
    void saveItem_serviceReturnsNull_returnsNull() {
        // Arrange
        ServiceUpdater serviceUpdater = mock(ServiceUpdater.class);
        TestDataUpdater updater = new TestDataUpdater(serviceUpdater);

        SaveData input = mock(SaveData.class);
        when(serviceUpdater.save(input)).thenReturn(null);

        // Act
        ModelData result = updater.saveItem(input);

        // Assert
        assertNull(result);
    }

    @Test
    void saveList_delegatesAndReturnsSeparateCopy_result() {
        // Arrange
        ServiceUpdater serviceUpdater = mock(ServiceUpdater.class);
        TestDataUpdater updater = new TestDataUpdater(serviceUpdater);

        SaveData s = mock(SaveData.class);
        List<SaveData> input = List.of(s);

        ModelData m = mock(ModelData.class);
        List<ModelData> serviceReturned = new ArrayList<>(List.of(m));

        when(serviceUpdater.saveAll(input)).thenReturn(serviceReturned);

        // Act
        List<ModelData> result = updater.saveList(input);

        // Assert
        // ensure service was invoked
        verify(serviceUpdater, times(1)).saveAll(input);
        // ensure a returned list is a separate instance (covers the ArrayList copy constructor)
        assertNotSame(serviceReturned, result);
        // contents should be equal and contain the element
        assertEquals(1, result.size());
        assertSame(m, result.getFirst());
    }

}
