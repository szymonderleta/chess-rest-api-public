package pl.derleta.chess.step.base.process;

import pl.derleta.chess.step.base.ProcessingContext;

/**
 * Interface for processing a specific step in the game save processing pipeline.
 * Classes implementing this interface define the logic for handling individual steps
 * in the game save operation by manipulating the {@code ProcessingContext}.
 * <p>
 * The {@code process} method should encapsulate the specific behavior of the step,
 * making modifications to the processing context as necessary.
 * The {@code getOrder} method determines the execution priority of the step processor
 * when multiple processors are present for a particular step.
 */
public interface StepProcessor {
    void process(ProcessingContext context);
    int getOrder();
}
