package pl.derleta.chess.step.base.registry;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.reference.NextStep;
import pl.derleta.chess.step.base.ProcessingContext;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.StepProcessor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


class StepProcessorConfigTest {

    @StepProcessorFor(StepType.CREATE_SEASON)
    static class AnnotatedProcessor implements StepProcessor {
        @Override
        public void process(ProcessingContext context) {

        }

        @Override
        public int getOrder() {
            return 0;
        }
        // empty implementation; StepProcessor is treated as a marker in tests
    }

    @Test
    void stepProcessorRegistry_annotatedProcessor_registeredInRegistry_result() {
        // Arrange
        StepProcessorConfig config = new StepProcessorConfig();
        StepProcessor processor = new AnnotatedProcessor();

        // Act
        StepProcessorRegistry registry = config.stepProcessorRegistry(List.of(processor));

        // Assert
        // create a mocked NextStep that returns the expected name
        NextStep createSeasonStep = mock(NextStep.class);
        when(createSeasonStep.name()).thenReturn("CREATE_SEASON");

        var processors = registry.getProcessorsForStep(createSeasonStep);
        assertNotNull(processors);
        assertTrue(processors.contains(processor), "registry should contain the annotated processor for CREATE_SEASON");
    }

}