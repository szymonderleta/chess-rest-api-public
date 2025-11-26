package pl.derleta.chess.step.base.registry;

import pl.derleta.chess.step.base.domain.type.StepType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


/**
 * Annotation indicating that a class implements the processing logic for a specific step type
 * within the application's pipeline. The step type is defined by the {@code StepType} enumeration.
 * <p>
 * Classes annotated with {@code StepProcessorFor} are registered in the application's
 * {@code StepProcessorRegistry} to handle specific steps as determined by the step type
 * provided in the annotation.
 * <p>
 * The annotated class's step type is used during the configuration of the step processing
 * pipeline, ensuring that the correct processor is invoked for each corresponding step.
 * <p>
 * This annotation is typically applied to components implementing the {@code StepProcessor}
 * interface to associate them with a specific step type.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface StepProcessorFor {
    StepType value();
}
