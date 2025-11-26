package pl.derleta.chess.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * A Spring component that tracks the execution of steps and their associated processors.
 * This class uses thread-local storage to maintain the state for expected and executed processors
 * for each step and integrates with a metrics registry to report execution statistics.
 */
@Component
public class StepExecutionTracker {
    private final MeterRegistry registry;

    // Thread-local storage for executed processors by step
    private final ThreadLocal<Map<String, Set<String>>> executedByStep = ThreadLocal.withInitial(HashMap::new);

    // Thread-local storage for expected processors by step
    private final ThreadLocal<Map<String, Set<String>>> expectedByStep = ThreadLocal.withInitial(HashMap::new);

    /**
     * Constructs a new StepExecutionTracker with the given metrics registry.
     *
     * @param registry the MeterRegistry used to record metrics; must not be null
     */
    public StepExecutionTracker(MeterRegistry registry) {
        this.registry = registry;
    }

    /**
     * Starts tracking a step by initializing the expected processors and clearing any previous state.
     *
     * @param step the name of the step to start tracking; must not be null
     * @param processors a list of processor objects whose simple class names will be tracked as expected; must not be null
     */
    public void startStep(String step, List<?> processors) {
        Set<String> expected = new HashSet<>();
        for (Object p : processors) expected.add(p.getClass().getSimpleName());
        expectedByStep.get().put(step, expected);
        executedByStep.get().put(step, new HashSet<>());
    }

    /**
     * Marks a processor as executed for the given step.
     *
     * @param step the name of the step for which the processor was executed; must not be null
     * @param processorName the name of the processor to mark as executed; must not be null
     */
    public void markProcessorExecuted(String step, String processorName) {
        executedByStep.get().computeIfAbsent(step, _ -> new HashSet<>()).add(processorName);
    }

    /**
     * Finalizes the processing of a step by reporting metrics and cleaning up resources.
     *
     * <p>This method calculates the number of expected, executed, and missing processors
     * for the given step. It then increments the corresponding counters in the metrics
     * registry with the calculated values. Finally, it removes the step's data from the
     * thread-local storage to free up resources.</p>
     *
     * @param step the name of the step being finalized; must not be null
     */
    public void finishStepAndReport(String step) {
        Set<String> expected = expectedByStep.get().getOrDefault(step, Set.of());
        Set<String> executed = executedByStep.get().getOrDefault(step, Set.of());
        int expectedCount = expected.size();
        int executedCount = executed.size();
        int missing = Math.max(0, expectedCount - executedCount);

        registry.counter("chess.step.processors.expected", Tags.of("step", step)).increment(expectedCount);
        registry.counter("chess.step.processors.executed", Tags.of("step", step)).increment(executedCount);
        registry.counter("chess.step.processors.missing", Tags.of("step", step)).increment(missing);

        expectedByStep.get().remove(step);
        executedByStep.get().remove(step);
    }
}
