package pl.derleta.chess.step.base.registry;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.reference.NextStep;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.StepProcessor;

import java.util.*;
import java.util.stream.Collectors;


/**
 * Service class responsible for managing and retrieving step processors
 * based on the step type. It allows registering processors, retrieving
 * processors for a specific step, and checking if processors exist for a step.
 */
@Service
@RequiredArgsConstructor
public class StepProcessorRegistry {
    /**
     * A map that holds the list of processors for each step type.
     */
    private final Map<StepType, List<StepProcessor>> processorsMap = new HashMap<>();

    /**
     * Retrieves the list of processors for the given step, sorted by their order.
     *
     * @param step The step for which processors are to be retrieved.
     * @return A sorted list of step processors for the given step. If no processors
     * are registered for the step, an empty list is returned.
     */
    public List<StepProcessor> getProcessorsForStep(NextStep step) {
        StepType stepType = mapStepToProcessorType(step);
        return processorsMap.getOrDefault(stepType, List.of())
                .stream()
                .sorted(Comparator.comparingInt(StepProcessor::getOrder))
                .collect(Collectors.toList());
    }

    /**
     * Maps a NextStep instance to its corresponding StepType.
     *
     * @param step The NextStep instance to be mapped.
     * @return The corresponding StepType for the given NextStep.
     * @throws IllegalArgumentException if the step name does not match any known step type.
     */
    private StepType mapStepToProcessorType(NextStep step) {
        return switch (step.name()) {
            case "CREATE_SEASON" -> StepType.CREATE_SEASON;
            case "CLOSE_SEASON" -> StepType.CLOSE_SEASON;
            case "CREATE_PHASES" -> StepType.CREATE_PHASES;
            case "START_MONTH" -> StepType.START_MONTH;
            case "UPDATE_PHASE" -> StepType.UPDATE_PHASE;
            case "START_EVENT" -> StepType.START_EVENT;
            case "PLAYER_GAME" -> StepType.PLAYER_GAME;
            case "COMPLETE_EVENT" -> StepType.COMPLETE_EVENT;
            case "CLOSE_PHASE" -> StepType.CLOSE_PHASE;
            case "CLOSE_TOURNAMENT" -> StepType.CLOSE_TOURNAMENT;
            case "CLOSE_MONTH" -> StepType.CLOSE_MONTH;
            default -> throw new IllegalArgumentException("Illegal step type: %s".formatted(step.name()));
        };
    }

    /**
     * Registers a step processor for a specific step type.
     *
     * @param type      The step type for which the processor is to be registered.
     * @param processor The step processor to be registered.
     */
    public void registerProcessor(StepType type, StepProcessor processor) {
        processorsMap.computeIfAbsent(type, _ -> new ArrayList<>()).add(processor);
    }

    /**
     * Checks if there are any processors registered for the given step.
     *
     * @param step The step to check for registered processors.
     * @return True if there are processors registered for the step, false otherwise.
     */
    public boolean hasProcessors(NextStep step) {
        StepType stepType = mapStepToProcessorType(step);
        return !processorsMap.getOrDefault(stepType, List.of()).isEmpty();
    }
}
