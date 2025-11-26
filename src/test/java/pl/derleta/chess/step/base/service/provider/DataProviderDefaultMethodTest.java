package pl.derleta.chess.step.base.service.provider;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class DataProviderDefaultMethodTest {

    // Simple test provider that records calls to getDataForProcessor(UUID)
    private static class TestProvider implements DataProvider {
        UUID received;
        final StepDataResult<? extends ModelData> toReturn;

        TestProvider(StepDataResult<? extends ModelData> toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
            this.received = gameSaveId;
            return toReturn;
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void defaultMethod_delegates_whenArgsProvided() {
        UUID id = UUID.randomUUID();
        StepDataResult<? extends ModelData> expected = mock(StepDataResult.class);
        TestProvider provider = new TestProvider(expected);

        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(id, "ignored", 123);

        assertSame(expected, result);
        assertEquals(id, provider.received);
    }

    @Test
    @SuppressWarnings("unchecked")
    void defaultMethod_delegates_whenVarargsIsNull() {
        UUID id = UUID.randomUUID();
        StepDataResult<? extends ModelData> expected = mock(StepDataResult.class);
        TestProvider provider = new TestProvider(expected);

        // pass explicit null for varargs
        StepDataResult<? extends ModelData> result = provider.getDataForProcessor(id, (Object[]) null);

        assertSame(expected, result);
        assertEquals(id, provider.received);
    }

}
