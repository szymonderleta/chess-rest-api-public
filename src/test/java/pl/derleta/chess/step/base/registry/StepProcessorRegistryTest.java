package pl.derleta.chess.step.base.registry;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.reference.NextStep;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.factory.NextStepFactory;
import pl.derleta.chess.step.base.process.StepProcessor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StepProcessorRegistryTest {

    @Test
    void getProcessorsForStep_noProcessors_emptyList() {
        // Arrange
        StepProcessorRegistry registry = new StepProcessorRegistry();

        // Act
        List<StepProcessor> result = registry.getProcessorsForStep(NextStepFactory.CREATE_SEASON);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void registerProcessor_step_hasProcessorsTrue() {
        // Arrange
        StepProcessorRegistry registry = new StepProcessorRegistry();
        StepProcessor processor = Mockito.mock(StepProcessor.class);

        // Act
        registry.registerProcessor(StepType.CREATE_SEASON, processor);

        // Assert
        assertTrue(registry.hasProcessors(NextStepFactory.CREATE_SEASON));
        List<StepProcessor> processors = registry.getProcessorsForStep(NextStepFactory.CREATE_SEASON);
        assertEquals(1, processors.size());
        assertSame(processor, processors.getFirst());
    }

    @Test
    void getProcessorsForStep_multipleProcessors_sortedByOrder() {
        // Arrange
        StepProcessorRegistry registry = new StepProcessorRegistry();
        StepProcessor p1 = Mockito.mock(StepProcessor.class);
        StepProcessor p2 = Mockito.mock(StepProcessor.class);
        StepProcessor p3 = Mockito.mock(StepProcessor.class);

        when(p1.getOrder()).thenReturn(5);
        when(p2.getOrder()).thenReturn(1);
        when(p3.getOrder()).thenReturn(3);

        registry.registerProcessor(StepType.START_EVENT, p1);
        registry.registerProcessor(StepType.START_EVENT, p2);
        registry.registerProcessor(StepType.START_EVENT, p3);

        // Act
        List<StepProcessor> sorted = registry.getProcessorsForStep(NextStepFactory.START_EVENT);

        // Assert
        assertEquals(3, sorted.size());
        assertSame(p2, sorted.get(0), "Lowest order should come first");
        assertSame(p3, sorted.get(1), "Middle order should come second");
        assertSame(p1, sorted.get(2), "Highest order should come last");
    }

    @Test
    void getProcessorsForStep_nullStep_throwsNullPointerException() {
        // Arrange
        StepProcessorRegistry registry = new StepProcessorRegistry();

        // Act & Assert
        assertThrows(NullPointerException.class, () -> registry.getProcessorsForStep(null));
    }

    @Test
    void mapStepToProcessorType_unknownStep_throwsIllegalArgumentException() {
        // Arrange
        StepProcessorRegistry registry = new StepProcessorRegistry();
        NextStep unknown = Mockito.mock(NextStep.class);
        Mockito.when(unknown.name()).thenReturn("UNKNOWN_STEP");

        // Act & Assert
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> registry.getProcessorsForStep(unknown)
        );
        assertEquals("Illegal step type: UNKNOWN_STEP", ex.getMessage());
    }

    @Test
    void getProcessorsForStep_variousMappedSteps_returnsEmptyList() {
        // Arrange
        StepProcessorRegistry registry = new StepProcessorRegistry();
        List<NextStep> steps = List.of(
                NextStepFactory.CLOSE_SEASON,
                NextStepFactory.CREATE_PHASES,
                NextStepFactory.START_MONTH,
                NextStepFactory.UPDATE_PHASE,
                NextStepFactory.PLAYER_GAME,
                NextStepFactory.COMPLETE_EVENT,
                NextStepFactory.CLOSE_PHASE,
                NextStepFactory.CLOSE_TOURNAMENT,
                NextStepFactory.CLOSE_MONTH
        );

        // Act & Assert: call the public method for each step to exercise the private mapping
        for (NextStep step : steps) {
            List<StepProcessor> result = registry.getProcessorsForStep(step);
            assertNotNull(result, "result must not be null for %s".formatted(step.name()));
            assertTrue(result.isEmpty(), "expected empty processors for %s".formatted(step.name()));
        }
    }

}
