package pl.derleta.chess.step.base.processor;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.SaveData;
import pl.derleta.chess.step.base.ProcessingContext;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.service.updater.DataUpdater;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


class AStepProcessorTest {

    static class TestData implements SaveData {
    }

    // Dummy StepProcessor key
    static class OtherProcessor implements StepProcessor {
        @Override
        public int getOrder() {
            return 0;
        }

        @Override
        public void process(ProcessingContext context) {
        }
    }

    static class TestItemProcessor extends AItemProcessor<TestData> {
        public TestItemProcessor(DataUpdater updater, ProcessorOrder order) {
            super(updater, Collections.emptyList(), order);
        }

        @Override
        protected TestData processItem(Map<Class<? extends DataProvider>, Object> dataMap,
                                       Map<Class<? extends StepProcessor>, Object> resultMap) {
            return null;
        }

        @Override
        protected Map<Class<? extends DataProvider>, Object> getDataMap(ProcessingContext context) {
            return Collections.emptyMap();
        }

        @Override
        protected void updateContextList(ProcessingContext context, Object result) {
        }

        // Call the inherited base implementation
        public Map<Class<? extends StepProcessor>, Object> callGetResultMap(ProcessingContext context) {
            return super.getResultMap(context);
        }
    }

    private static void setResultKeys(Object instance, List<Class<? extends StepProcessor>> keys) throws Exception {
        Field f = AStepProcessor.class.getDeclaredField("resultKeys");
        f.setAccessible(true);
        f.set(instance, keys);
    }

    @Test
    void getOrder_returnsProvidedOrder() {
        DataUpdater updater = mock(DataUpdater.class);
        ProcessorOrder order = mock(ProcessorOrder.class);
        when(order.getOrder()).thenReturn(7);

        TestItemProcessor proc = new TestItemProcessor(updater, order);

        assertEquals(7, proc.getOrder());
    }

    @Test
    void getResultMap_withEmptyResultKeys_returnsEmptyMap() {
        DataUpdater updater = mock(DataUpdater.class);
        ProcessorOrder order = mock(ProcessorOrder.class);
        when(order.getOrder()).thenReturn(0);

        TestItemProcessor proc = new TestItemProcessor(updater, order);

        ProcessingContext ctx = mock(ProcessingContext.class);
        when(ctx.getResults()).thenReturn(Map.of(TestItemProcessor.class, "VALUE"));

        Map<Class<? extends StepProcessor>, Object> result = proc.callGetResultMap(ctx);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getResultMap_withNonEmptyResultKeys_coversLoopAndReturn() throws Exception {
        DataUpdater updater = mock(DataUpdater.class);
        ProcessorOrder order = mock(ProcessorOrder.class);
        when(order.getOrder()).thenReturn(1);

        TestItemProcessor proc = new TestItemProcessor(updater, order);

        // Inject non-empty resultKeys into the base class to exercise the loop
        setResultKeys(proc, List.of(OtherProcessor.class));

        ProcessingContext ctx = mock(ProcessingContext.class);
        when(ctx.getResults()).thenReturn(Map.of(OtherProcessor.class, "EXPECTED"));

        Map<Class<? extends StepProcessor>, Object> result = proc.callGetResultMap(ctx);

        assertEquals(1, result.size());
        assertEquals("EXPECTED", result.get(OtherProcessor.class));
    }

}
