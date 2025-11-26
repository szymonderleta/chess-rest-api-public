package pl.derleta.chess.step.base.registry;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pl.derleta.chess.step.base.process.StepProcessor;

import java.util.List;


/**
 * Configuration class for the StepProcessorRegistry, responsible for setting up
 * and managing the processors required to handle specific steps in a processing pipeline.
 * <p>
 * This class leverages Spring's dependency injection to gather all beans implementing
 * the StepProcessor interface and then registers them into the StepProcessorRegistry.
 * Each processor is annotated with @StepProcessorFor to specify the type of step it can handle.
 * <p>
 * The StepProcessorRegistry bean is constructed by iterating over all available StepProcessor
 * implementations, retrieving their respective step types through their @StepProcessorFor
 * annotations, and registering them for later use within the registry.
 */
@Configuration
public class StepProcessorConfig {

    /**
     * Creates and configures a {@code StepProcessorRegistry} bean by registering all available
     * {@code StepProcessor} instances. The processors are gathered from the provided list and
     * registered in the registry using their associated {@code StepType}, which is defined by
     * the {@code @StepProcessorFor} annotation on each processor implementation.
     *
     * @param allProcessors a list of all {@code StepProcessor} implementations available in the application
     * @return an instance of {@code StepProcessorRegistry} containing all registered step processors
     */
    @Bean
    public StepProcessorRegistry stepProcessorRegistry(List<StepProcessor> allProcessors) {
        var registry = new StepProcessorRegistry();

        allProcessors.forEach(processor -> {
            StepProcessorFor annotation = processor.getClass().getAnnotation(StepProcessorFor.class);
            if (annotation != null) {
                registry.registerProcessor(annotation.value(), processor);
            }
        });

        return registry;
    }

}
