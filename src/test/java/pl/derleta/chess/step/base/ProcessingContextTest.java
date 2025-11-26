package pl.derleta.chess.step.base;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProcessingContextTest {

    // Dummy StepProcessor types for result map keys
    private static class DummyProcessorA implements StepProcessor {
        @Override public void process(ProcessingContext context) {}
        @Override public int getOrder() { return 0; }
    }
    private static class DummyProcessorB implements StepProcessor {
        @Override public void process(ProcessingContext context) {}
        @Override public int getOrder() { return 0; }
    }

    /**
     * Test class for ProcessingContext.
     * <p>
     * The getSingleData method is responsible for retrieving a single data object from
     * a map that is keyed by a class implementing DataProvider. The data value must
     * exist within a StepDataResult and should not be a list; otherwise, the method
     * returns null. The data is type-casted based on the provided class type.
     */
    @Test
    @SuppressWarnings("unchecked")
    void getSingleData_presentAndNotAList_returnsValue() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        StepDataResult<String> stepDataResult = Mockito.mock(StepDataResult.class);
        when(stepDataResult.isList()).thenReturn(false);
        when(stepDataResult.getSingle()).thenReturn("TestData");

        Class<? extends DataProvider> key = mock(DataProvider.class).getClass();
        dataMap.put(key, stepDataResult);

        ProcessingContext context = ProcessingContext.builder()
                .gameSaveId(gameSaveId)
                .data(dataMap)
                .build();

        // Act
        String result = context.getSingleData(key, String.class);

        // Assert
        assertEquals("TestData", result);
        verify(stepDataResult, times(1)).isList();
        verify(stepDataResult, times(1)).getSingle();
    }

    @Test
    @SuppressWarnings("unchecked")
    void getSingleData_resultIsList_returnsNull() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        StepDataResult<String> stepDataResult = Mockito.mock(StepDataResult.class);
        when(stepDataResult.isList()).thenReturn(true);

        Class<? extends DataProvider> key = mock(DataProvider.class).getClass();
        dataMap.put(key, stepDataResult);

        ProcessingContext context = ProcessingContext.builder()
                .gameSaveId(gameSaveId)
                .data(dataMap)
                .build();

        // Act
        String result = context.getSingleData(key, String.class);

        // Assert
        assertNull(result);
        verify(stepDataResult, times(1)).isList();
        verify(stepDataResult, never()).getSingle();
    }

    @Test
    void getSingleData_noDataForKey_returnsNull() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();

        Class<? extends DataProvider> key = mock(DataProvider.class).getClass();

        ProcessingContext context = ProcessingContext.builder()
                .gameSaveId(gameSaveId)
                .data(dataMap)
                .build();

        // Act
        String result = context.getSingleData(key, String.class);

        // Assert
        assertNull(result);
    }

    @Test
    @SuppressWarnings("unchecked")
    void getSingleData_incorrectDataType_throwsClassCastException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        StepDataResult<Integer> stepDataResult = Mockito.mock(StepDataResult.class);
        when(stepDataResult.isList()).thenReturn(false);
        when(stepDataResult.getSingle()).thenReturn(123);

        Class<? extends DataProvider> key = mock(DataProvider.class).getClass();
        dataMap.put(key, stepDataResult);

        ProcessingContext context = ProcessingContext.builder()
                .gameSaveId(gameSaveId)
                .data(dataMap)
                .build();

        // Act & Assert
        assertThrows(ClassCastException.class, () -> context.getSingleData(key, String.class));
        verify(stepDataResult, times(1)).isList();
        verify(stepDataResult, times(1)).getSingle();
    }

    // --- Tests for getListData ---

    @Test
    @SuppressWarnings("unchecked")
    void getListData_presentAndIsList_returnsCastedList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        StepDataResult<String> stepDataResult = Mockito.mock(StepDataResult.class);
        when(stepDataResult.isList()).thenReturn(true);
        when(stepDataResult.getList()).thenReturn(Arrays.asList("a", "b", "c"));

        Class<? extends DataProvider> key = mock(DataProvider.class).getClass();
        dataMap.put(key, stepDataResult);

        ProcessingContext context = ProcessingContext.builder()
                .gameSaveId(gameSaveId)
                .data(dataMap)
                .build();

        // Act
        List<String> result = context.getListData(key, String.class);

        // Assert
        assertEquals(Arrays.asList("a", "b", "c"), result);
        verify(stepDataResult, times(1)).isList();
        verify(stepDataResult, times(1)).getList();
    }

    @Test
    @SuppressWarnings("unchecked")
    void getListData_resultIsSingle_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        StepDataResult<String> stepDataResult = Mockito.mock(StepDataResult.class);
        when(stepDataResult.isList()).thenReturn(false);

        Class<? extends DataProvider> key = mock(DataProvider.class).getClass();
        dataMap.put(key, stepDataResult);

        ProcessingContext context = ProcessingContext.builder()
                .gameSaveId(gameSaveId)
                .data(dataMap)
                .build();

        // Act
        List<String> result = context.getListData(key, String.class);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(stepDataResult, times(1)).isList();
        verify(stepDataResult, never()).getList();
    }

    @Test
    void getListData_noDataForKey_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        Class<? extends DataProvider> key = mock(DataProvider.class).getClass();

        ProcessingContext context = ProcessingContext.builder()
                .gameSaveId(gameSaveId)
                .data(dataMap)
                .build();

        // Act
        List<String> result = context.getListData(key, String.class);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @SuppressWarnings("unchecked")
    void getListData_incorrectElementType_throwsClassCastException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        StepDataResult<Integer> stepDataResult = Mockito.mock(StepDataResult.class);
        when(stepDataResult.isList()).thenReturn(true);
        when(stepDataResult.getList()).thenReturn(Arrays.asList(1, 2, 3));

        Class<? extends DataProvider> key = mock(DataProvider.class).getClass();
        dataMap.put(key, stepDataResult);

        ProcessingContext context = ProcessingContext.builder()
                .gameSaveId(gameSaveId)
                .data(dataMap)
                .build();

        // Act & Assert
        assertThrows(ClassCastException.class, () -> context.getListData(key, String.class));
        verify(stepDataResult, times(1)).isList();
        verify(stepDataResult, times(1)).getList();
    }

    // --- Tests for getResult ---

    @Test
    void getResult_presentForKey_returnsValue() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Map<Class<? extends DataProvider>, Object> dataMap = new HashMap<>();
        ProcessingContext context = ProcessingContext.builder()
                .gameSaveId(gameSaveId)
                .data(dataMap)
                .build();

        String expected = "value-A";
        context.getResults().put(DummyProcessorA.class, expected);

        // Act
        Object result = context.getResult(DummyProcessorA.class);

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void getResult_noEntryForKey_returnsNull() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        ProcessingContext context = ProcessingContext.builder()
                .gameSaveId(gameSaveId)
                .data(new HashMap<>())
                .build();

        // Act
        Object result = context.getResult(DummyProcessorA.class);

        // Assert
        assertNull(result);
    }

    @Test
    void getResult_multipleKeys_distinctValues() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        ProcessingContext context = ProcessingContext.builder()
                .gameSaveId(gameSaveId)
                .data(new HashMap<>())
                .build();

        context.getResults().put(DummyProcessorA.class, "A");
        context.getResults().put(DummyProcessorB.class, 123);

        // Act & Assert
        assertEquals("A", context.getResult(DummyProcessorA.class));
        assertEquals(123, context.getResult(DummyProcessorB.class));
        assertNull(context.getResult(Mockito.mock(StepProcessor.class).getClass()));
    }

    @Test
    void addData_then_getData_returnsCastedValue() {
        ProcessingContext context = ProcessingContext.builder()
                .gameSaveId(UUID.randomUUID())
                .data(new HashMap<>())
                .build();

        // addData -> covers data.put(key, value)
        context.addData(DataProvider.class, "hello");

        // getData -> covers return type.cast(data.get(key))
        String value = context.getData(DataProvider.class, String.class);
        assertEquals("hello", value);
    }

    @Test
    void getData_withWrongType_throwsClassCastException() {
        HashMap<Class<? extends DataProvider>, Object> data = new HashMap<>();
        data.put(DataProvider.class, 123); // stored as Integer

        ProcessingContext context = ProcessingContext.builder()
                .gameSaveId(UUID.randomUUID())
                .data(data)
                .build();

        // type.cast(...) should throw here
        assertThrows(ClassCastException.class, () -> context.getData(DataProvider.class, String.class));
    }

}
