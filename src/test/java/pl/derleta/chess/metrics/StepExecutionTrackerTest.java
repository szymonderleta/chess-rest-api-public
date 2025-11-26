package pl.derleta.chess.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class StepExecutionTrackerTest {

    // Helpers for distinct processor simple names
    private static class ProcessorA {
    }

    private static class ProcessorB {
    }

    private static class ProcessorC {
    }


    @Test
    void startStep_processorsWithDuplicates_expectedSetUnique() {
        // Arrange
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        StepExecutionTracker tracker = new StepExecutionTracker(registry);
        String step = "dupProc";
        List<Object> processors = List.of(new ProcessorA(), new ProcessorA(), new ProcessorB());

        // Act
        tracker.startStep(step, processors);
        tracker.finishStepAndReport(step);

        // Assert
        Counter expected = registry.find("chess.step.processors.expected").tags("step", step).counter();
        Counter executed = registry.find("chess.step.processors.executed").tags("step", step).counter();
        Counter missing = registry.find("chess.step.processors.missing").tags("step", step).counter();

        assertNotNull(expected);
        assertNotNull(executed);
        assertNotNull(missing);

        assertEquals(2.0, expected.count(), 1e-9); // ProcessorA, ProcessorB
        assertEquals(0.0, executed.count(), 1e-9);
        assertEquals(2.0, missing.count(), 1e-9);
    }

    @Test
    void startStep_calledSecondTime_overwritesState() {
        // Arrange
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        StepExecutionTracker tracker = new StepExecutionTracker(registry);
        String step = "overwrite";

        // Act
        tracker.startStep(step, List.of(new ProcessorA(), new ProcessorB())); // first start (2 expected)
        tracker.markProcessorExecuted(step, "ProcessorA"); // executed once
        tracker.startStep(step, List.of(new ProcessorC())); // restart (should reset to 1 expected, 0 executed)
        tracker.markProcessorExecuted(step, "ProcessorC"); // executed after restart
        tracker.finishStepAndReport(step);

        // Assert
        Counter expected = registry.find("chess.step.processors.expected").tags("step", step).counter();
        Counter executed = registry.find("chess.step.processors.executed").tags("step", step).counter();
        Counter missing = registry.find("chess.step.processors.missing").tags("step", step).counter();

        assertNotNull(expected);
        assertNotNull(executed);
        assertNotNull(missing);

        assertEquals(1.0, expected.count(), 1e-9);
        assertEquals(1.0, executed.count(), 1e-9);
        assertEquals(0.0, missing.count(), 1e-9);
    }

    @Test
    void markProcessorExecuted_withoutStart_createsExecutedEntry() {
        // Arrange
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        StepExecutionTracker tracker = new StepExecutionTracker(registry);
        String step = "noStart";

        // Act
        tracker.markProcessorExecuted(step, "SomeProcessor");
        tracker.finishStepAndReport(step);

        // Assert
        Counter expected = registry.find("chess.step.processors.expected").tags("step", step).counter();
        Counter executed = registry.find("chess.step.processors.executed").tags("step", step).counter();
        Counter missing = registry.find("chess.step.processors.missing").tags("step", step).counter();

        assertNotNull(expected);
        assertNotNull(executed);
        assertNotNull(missing);

        assertEquals(0.0, expected.count(), 1e-9);
        assertEquals(1.0, executed.count(), 1e-9);
        assertEquals(0.0, missing.count(), 1e-9);
    }

    @Test
    void startStep_emptyProcessors_zeroExpected() {
        // Arrange
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        StepExecutionTracker tracker = new StepExecutionTracker(registry);
        String step = "empty";

        // Act
        tracker.startStep(step, List.of());
        tracker.finishStepAndReport(step);

        // Assert
        Counter expected = registry.find("chess.step.processors.expected").tags("step", step).counter();
        Counter executed = registry.find("chess.step.processors.executed").tags("step", step).counter();
        Counter missing = registry.find("chess.step.processors.missing").tags("step", step).counter();

        assertNotNull(expected);
        assertNotNull(executed);
        assertNotNull(missing);

        assertEquals(0.0, expected.count(), 1e-9);
        assertEquals(0.0, executed.count(), 1e-9);
        assertEquals(0.0, missing.count(), 1e-9);
    }

    @Test
    void markProcessorExecuted_duplicateNames_onlyCountedOnce() {
        // Arrange
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        StepExecutionTracker tracker = new StepExecutionTracker(registry);
        String step = "dupExec";
        tracker.startStep(step, List.of(new ProcessorA(), new ProcessorB()));

        // Act
        tracker.markProcessorExecuted(step, "ProcessorA");
        tracker.markProcessorExecuted(step, "ProcessorA"); // duplicate
        tracker.finishStepAndReport(step);

        // Assert
        Counter expected = registry.find("chess.step.processors.expected").tags("step", step).counter();
        Counter executed = registry.find("chess.step.processors.executed").tags("step", step).counter();
        Counter missing = registry.find("chess.step.processors.missing").tags("step", step).counter();

        assertNotNull(expected);
        assertNotNull(executed);
        assertNotNull(missing);

        assertEquals(2.0, expected.count(), 1e-9);
        assertEquals(1.0, executed.count(), 1e-9); // set semantics
        assertEquals(1.0, missing.count(), 1e-9);
    }

    @Test
    void finishStepAndReport_startedWithThreeProcessorsTwoExecuted_countersUpdated() {
        // Arrange
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        StepExecutionTracker tracker = new StepExecutionTracker(registry);
        String step = "load";
        tracker.startStep(step, List.of(new ProcessorA(), new ProcessorB(), new ProcessorC()));
        tracker.markProcessorExecuted(step, "ProcessorA");
        tracker.markProcessorExecuted(step, "ProcessorC");

        // Act
        tracker.finishStepAndReport(step);

        // Assert
        Counter expected = registry.find("chess.step.processors.expected").tags("step", step).counter();
        Counter executed = registry.find("chess.step.processors.executed").tags("step", step).counter();
        Counter missing = registry.find("chess.step.processors.missing").tags("step", step).counter();

        assertNotNull(expected);
        assertNotNull(executed);
        assertNotNull(missing);

        assertEquals(3.0, expected.count(), 1e-9);
        assertEquals(2.0, executed.count(), 1e-9);
        assertEquals(1.0, missing.count(), 1e-9);
    }

    @Test
    void finishStepAndReport_stepNotStarted_zeroesReported() {
        // Arrange
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        StepExecutionTracker tracker = new StepExecutionTracker(registry);
        String step = "unstarted";

        // Act
        tracker.finishStepAndReport(step);

        // Assert
        Counter expected = registry.find("chess.step.processors.expected").tags("step", step).counter();
        Counter executed = registry.find("chess.step.processors.executed").tags("step", step).counter();
        Counter missing = registry.find("chess.step.processors.missing").tags("step", step).counter();

        assertNotNull(expected);
        assertNotNull(executed);
        assertNotNull(missing);

        assertEquals(0.0, expected.count(), 1e-9);
        assertEquals(0.0, executed.count(), 1e-9);
        assertEquals(0.0, missing.count(), 1e-9);
    }

    @Test
    void finishStepAndReport_duplicateExecutionNames_countedOnce() {
        // Arrange
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        StepExecutionTracker tracker = new StepExecutionTracker(registry);
        String step = "dup";
        tracker.startStep(step, List.of(new ProcessorA(), new ProcessorB()));
        tracker.markProcessorExecuted(step, "ProcessorA");
        tracker.markProcessorExecuted(step, "ProcessorA"); // duplicate execution

        // Act
        tracker.finishStepAndReport(step);

        // Assert
        Counter expected = registry.find("chess.step.processors.expected").tags("step", step).counter();
        Counter executed = registry.find("chess.step.processors.executed").tags("step", step).counter();
        Counter missing = registry.find("chess.step.processors.missing").tags("step", step).counter();

        assertNotNull(expected);
        assertNotNull(executed);
        assertNotNull(missing);

        assertEquals(2.0, expected.count(), 1e-9);
        assertEquals(1.0, executed.count(), 1e-9); // set semantics: counted once
        assertEquals(1.0, missing.count(), 1e-9);
    }

    @Test
    void finishStepAndReport_moreExecutedThanExpected_missingZero() {
        // Arrange
        SimpleMeterRegistry registry = new SimpleMeterRegistry();
        StepExecutionTracker tracker = new StepExecutionTracker(registry);
        String step = "over";
        tracker.startStep(step, List.of(new ProcessorA())); // expected = 1
        tracker.markProcessorExecuted(step, "ProcessorA");  // expected processor
        tracker.markProcessorExecuted(step, "UnexpectedOne"); // unexpected processor
        tracker.markProcessorExecuted(step, "UnexpectedTwo"); // unexpected processor

        // Act
        tracker.finishStepAndReport(step);

        // Assert
        Counter expected = registry.find("chess.step.processors.expected").tags("step", step).counter();
        Counter executed = registry.find("chess.step.processors.executed").tags("step", step).counter();
        Counter missing = registry.find("chess.step.processors.missing").tags("step", step).counter();

        assertNotNull(expected);
        assertNotNull(executed);
        assertNotNull(missing);

        assertEquals(1.0, expected.count(), 1e-9);
        assertEquals(3.0, executed.count(), 1e-9);
        assertEquals(0.0, missing.count(), 1e-9); // max(0, 1 - 3) = 0
    }

}