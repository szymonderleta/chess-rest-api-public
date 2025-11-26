package pl.derleta.chess.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import io.micrometer.core.instrument.Timer;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import pl.derleta.chess.step.base.ProcessingContext;

import java.util.Arrays;

/**
 * Aspect class responsible for tracking and logging metrics related to step execution.
 * This class uses Micrometer's `MeterRegistry` to record metrics and integrates with
 * the `StepExecutionTracker` to manage step lifecycle events.
 *
 * <p>The aspect is marked as a Spring component and is automatically detected and
 * registered by the Spring container. It determines whether the application is running
 * in production mode based on the active Spring profiles.</p>
 */
@Aspect
@Component
public class StepMetricsAspect {
    private static final Logger log = LoggerFactory.getLogger(StepMetricsAspect.class);

    private final MeterRegistry registry; // Micrometer registry for recording metrics
    private final StepExecutionTracker tracker; // Tracker for managing step execution states
    private final boolean prod; // Flag indicating if the application is running in production mode

    /**
     * Constructs a new `StepMetricsAspect` instance.
     *
     * @param registry the `MeterRegistry` used to record metrics; must not be null
     * @param tracker  the `StepExecutionTracker` used to manage step execution states; must not be null
     * @param env      the Spring `Environment` used to determine the active profiles; must not be null
     */
    public StepMetricsAspect(MeterRegistry registry, StepExecutionTracker tracker, Environment env) {
        this.registry = registry;
        this.tracker = tracker;
        this.prod = Arrays.asList(env.getActiveProfiles()).contains("prod");
    }

    /**
     * Aspect method that wraps the execution of the `process` method in the `StepProcessor` class.
     * This method tracks the execution time of the processor, logs the duration, and records
     * metrics using the `MeterRegistry`. It also marks the processor as executed in the
     * `StepExecutionTracker`.
     *
     * <p>The method is triggered around the execution of `StepProcessor.process` and expects
     * the `ProcessingContext` as an argument. It uses tags to differentiate between processors
     * and steps, and in non-production environments, includes the `gameSaveId` for additional context.</p>
     *
     * @param pjp     the join point representing the method being intercepted
     * @param context the `ProcessingContext` object containing details about the step and game save
     * @return the result of the intercepted method execution
     * @throws Throwable if the intercepted method throws any exception
     */
    @Around(value = "execution(* pl.derleta.chess.step.base.process.StepProcessor.process(..)) && args(context)")
    public Object aroundProcessor(ProceedingJoinPoint pjp, ProcessingContext context) throws Throwable {
        String processor = pjp.getTarget().getClass().getSimpleName();
        String step = context.getGameSaveStep() != null ? context.getGameSaveStep().nextStep().name() : "UNKNOWN";
        String gameSaveId = context.getGameSaveId() != null ? context.getGameSaveId().toString() : "UNKNOWN";

        Timer.Sample sample = Timer.start(registry);
        long start = System.nanoTime();
        try {
            return pjp.proceed();
        } finally {
            Tags tags = Tags.of("processor", processor, "step", step);
            // in DEV can be added gameSaveId (carefully), in PROD skipped for privacy
            if (!prod) tags = tags.and("gameSaveId", gameSaveId);

            Timer timer = Timer.builder("chess.step.processor.duration")
                    .description("Execution Time StepProcessor.process")
                    .tags(tags)
                    .publishPercentileHistogram()
                    .register(registry);
            sample.stop(timer);

            long durationMs = (System.nanoTime() - start) / 1_000_000;
            log.info("Processor executed: step={}, processor={}, durationMs={}", step, processor, durationMs);

            tracker.markProcessorExecuted(step, processor);
        }
    }

    /**
     * Aspect method that wraps the execution of the `getDataForProcessor` method in the `DataProvider` class.
     * This method tracks the execution time of the data retrieval process, logs the duration, and records
     * metrics using the `MeterRegistry`.
     *
     * <p>The method is triggered around the execution of `DataProvider.getDataForProcessor` and expects
     * the `gameSaveId` as an argument. It uses tags to differentiate between providers and, in non-production
     * environments, includes the `gameSaveId` for additional context.</p>
     *
     * @param pjp        the join point representing the method being intercepted
     * @param gameSaveId the unique identifier of the game save for which data is being retrieved
     * @return the result of the intercepted method execution
     * @throws Throwable if the intercepted method throws any exception
     */
    @Around(value = "execution(* pl.derleta.chess.step.base.service.provider.DataProvider.getDataForProcessor(..)) && args(gameSaveId,..)")
    public Object aroundProvider(ProceedingJoinPoint pjp, java.util.UUID gameSaveId) throws Throwable {
        String provider = pjp.getTarget().getClass().getSimpleName();
        Timer.Sample sample = Timer.start(registry);
        long start = System.nanoTime();
        try {
            return pjp.proceed();
        } finally {
            Timer timer = Timer.builder("chess.step.provider.duration")
                    .description("Execution time DataProvider.getDataForProcessor")
                    .tag("provider", provider)
                    .publishPercentileHistogram()
                    .register(registry);
            sample.stop(timer);

            long durationMs = (System.nanoTime() - start) / 1_000_000;
            if (prod) {
                log.info("Provider executed: provider={}, durationMs={}", provider, durationMs);
            } else {
                log.info("Provider executed: provider={}, gameSaveId={}, durationMs={}", provider, gameSaveId, durationMs);
            }
        }
    }

    /**
     * Aspect method that wraps the execution of the `handle` method in the `GameSaveStepHandler` class.
     * This method tracks the execution time of the handler, logs the duration, and manages the step's
     * lifecycle by starting and finishing the step in the `StepExecutionTracker`.
     *
     * <p>The method is triggered around the execution of `GameSaveStepHandler.handle` and expects
     * the request and processors as arguments. It uses the `MeterRegistry` to record metrics and
     * logs execution details.</p>
     *
     * @param pjp        the join point representing the method being intercepted
     * @param request    the `GameSaveRequest` object containing details about the game save step
     * @param processors the list of processors involved in handling the step
     * @return the result of the intercepted method execution
     * @throws Throwable if the intercepted method throws any exception
     */
    @Around(value = "execution(* pl.derleta.chess.step.base.handler.GameSaveStepHandler.handle(..)) && args(request, processors)", argNames = "pjp,request,processors")
    public Object aroundHandler(ProceedingJoinPoint pjp,
                                pl.derleta.chess.domain.request.game.save.GameSaveRequest request,
                                java.util.List<?> processors) throws Throwable {
        String handler = pjp.getTarget().getClass().getSimpleName();
        String step = request.getGameSaveStep() != null ? request.getGameSaveStep().nextStep().name() : "UNKNOWN";

        tracker.startStep(step, processors);

        Timer.Sample sample = Timer.start(registry);
        long start = System.nanoTime();
        try {
            return pjp.proceed();
        } finally {
            Timer timer = Timer.builder("chess.step.handler.duration")
                    .description("Execution time GameSaveStepHandler.handle")
                    .tag("handler", handler)
                    .tag("step", step)
                    .publishPercentileHistogram()
                    .register(registry);
            sample.stop(timer);

            long durationMs = (System.nanoTime() - start) / 1_000_000;
            log.info("Handler executed: step={}, handler={}, durationMs={}", step, handler, durationMs);

            tracker.finishStepAndReport(step);
        }
    }
}
