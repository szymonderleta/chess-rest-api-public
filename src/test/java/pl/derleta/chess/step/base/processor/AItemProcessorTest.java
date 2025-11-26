package pl.derleta.chess.step.base.processor;

import lombok.Setter;
import org.junit.jupiter.api.Test;

import pl.derleta.chess.domain.SaveData;
import pl.derleta.chess.step.base.ProcessingContext;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.service.updater.DataUpdater;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


public class AItemProcessorTest {

    // simple test SaveData subclass
    static class TestData implements SaveData { }

    // concrete test subclass of AItemProcessor
    static class TestItemProcessor extends AItemProcessor<TestData> {
        @Setter
        private TestData processResult;
        Object lastUpdateResult;
        ProcessingContext lastContext;

        public TestItemProcessor(DataUpdater dataUpdater) {
            super(dataUpdater, Collections.emptyList(), mockProcessorOrder());
        }

        private static ProcessorOrder mockProcessorOrder() {
            ProcessorOrder po = mock(ProcessorOrder.class);
            when(po.getOrder()).thenReturn(0);
            return po;
        }

        @Override
        protected TestData processItem(Map<Class<? extends DataProvider>, Object> dataMap,
                                       Map<Class<? extends StepProcessor>, Object> resultMap) {
            return processResult;
        }

        @Override
        protected Map<Class<? extends DataProvider>, Object> getDataMap(ProcessingContext context) {
            return Collections.emptyMap();
        }

        @Override
        protected Map<Class<? extends StepProcessor>, Object> getResultMap(ProcessingContext context) {
            return Collections.emptyMap();
        }

        @Override
        protected void updateContextList(ProcessingContext context, Object result) {
            this.lastContext = context;
            this.lastUpdateResult = result;
        }

        // public wrapper to call protected save(...)
        public Object callSave(TestData d) {
            return save(d);
        }
    }

    @Test
    void processData_callsSaveAndUpdateContext() {
        DataUpdater updater = mock(DataUpdater.class);
        TestItemProcessor proc = new TestItemProcessor(updater);

        TestData td = new TestData();
        proc.setProcessResult(td);
        when(updater.save(td)).thenReturn("SAVED");

        ProcessingContext ctx = mock(ProcessingContext.class);
        proc.processData(ctx);

        verify(updater).save(td);
        assertSame(ctx, proc.lastContext);
        assertEquals("SAVED", proc.lastUpdateResult);
    }

    @Test
    void save_delegatesToDataUpdater() {
        DataUpdater updater = mock(DataUpdater.class);
        TestItemProcessor proc = new TestItemProcessor(updater);

        TestData td = new TestData();
        when(updater.save(td)).thenReturn("OK");

        Object res = proc.callSave(td);

        verify(updater).save(td);
        assertEquals("OK", res);
    }

}
