package pl.derleta.chess.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.Environment;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.reference.NextStep;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.step.base.ProcessingContext;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for StepMetricsAspect.
 */
class StepMetricsAspectTest {

    private MeterRegistry registry;
    private StepExecutionTracker tracker;
    private Environment envNonProd;
    private Environment envProd;

    @BeforeEach
    void setUp() {
        registry = new SimpleMeterRegistry();
        tracker = mock(StepExecutionTracker.class);

        envNonProd = mock(Environment.class);
        when(envNonProd.getActiveProfiles()).thenReturn(new String[]{});

        envProd = mock(Environment.class);
        when(envProd.getActiveProfiles()).thenReturn(new String[]{"prod"});
    }

    @Test
    void aroundProcessor_nonProd_marksExecuted_andRecordsTimer() throws Throwable {
        // Arrange
        ProceedingJoinPoint pjp = mock(ProceedingJoinPoint.class);
        when(pjp.getTarget()).thenReturn(new DummyProcessor());
        when(pjp.proceed()).thenReturn("ok");

        var step = new GameSaveStep(
                null,
                new NextStep(1, "TEST_STEP", null, 1),
                UUID.randomUUID(), null, null, null, null, null, null, null, null, null, null
        );
        ProcessingContext context = ProcessingContext.builder()
                .gameSaveId(UUID.randomUUID())
                .gameSaveStep(step)
                .data(new java.util.HashMap<>())
                .processFlags(new java.util.HashMap<>())
                .build();

        StepMetricsAspect aspect = new StepMetricsAspect(registry, tracker, envNonProd);

        // Act
        Object result = aspect.aroundProcessor(pjp, context);

        // Assert
        assertThat(result).isEqualTo("ok");
        // Verify tracker call with derived step name and processor simple class name
        verify(tracker).markProcessorExecuted(eq("TEST_STEP"), eq("DummyProcessor"));

        // Verify timer created and recorded
        var timer = registry.find("chess.step.processor.duration").tags("processor", "DummyProcessor", "step", "TEST_STEP").timer();
        assertThat(timer).isNotNull();
        assertThat(timer.count()).isGreaterThan(0);
    }

    @Test
    void aroundProcessor_nullContext_usesUNKNOWN_andStillMarks() throws Throwable {
        // Arrange
        ProceedingJoinPoint pjp = mock(ProceedingJoinPoint.class);
        when(pjp.getTarget()).thenReturn(new DummyProcessor());
        when(pjp.proceed()).thenReturn(null);

        // Context without a step and id
        ProcessingContext context = ProcessingContext.builder()
                .gameSaveId(null)
                .gameSaveStep(null)
                .data(new java.util.HashMap<>())
                .processFlags(new java.util.HashMap<>())
                .build();

        StepMetricsAspect aspect = new StepMetricsAspect(registry, tracker, envNonProd);

        // Act
        Object result = aspect.aroundProcessor(pjp, context);

        // Assert
        assertThat(result).isNull();
        verify(tracker).markProcessorExecuted(eq("UNKNOWN"), eq("DummyProcessor"));
        var timer = registry.find("chess.step.processor.duration").tags("processor", "DummyProcessor", "step", "UNKNOWN").timer();
        assertThat(timer).isNotNull();
        assertThat(timer.count()).isGreaterThan(0);
    }

    @Test
    void aroundProvider_prod_recordsTimer() throws Throwable {
        // Arrange
        ProceedingJoinPoint pjp = mock(ProceedingJoinPoint.class);
        when(pjp.getTarget()).thenReturn(new DummyProvider());
        when(pjp.proceed()).thenReturn("ok");

        StepMetricsAspect aspect = new StepMetricsAspect(registry, tracker, envProd);
        UUID gameSaveId = UUID.randomUUID();

        // Act
        Object result = aspect.aroundProvider(pjp, gameSaveId);

        // Assert
        assertThat(result).isEqualTo("ok");
        var timer = registry.find("chess.step.provider.duration").tags("provider", "DummyProvider").timer();
        assertThat(timer).isNotNull();
        assertThat(timer.count()).isGreaterThan(0);
    }

    @Test
    void aroundProvider_nonProd_recordsTimerAndLogsWithGameSaveId() throws Throwable {
        // Arrange
        ProceedingJoinPoint pjp = mock(ProceedingJoinPoint.class);
        when(pjp.getTarget()).thenReturn(new DummyProvider());
        when(pjp.proceed()).thenReturn("data");

        StepMetricsAspect aspect = new StepMetricsAspect(registry, tracker, envNonProd);
        UUID gameSaveId = UUID.randomUUID();

        // Act
        Object result = aspect.aroundProvider(pjp, gameSaveId);

        // Assert
        assertThat(result).isEqualTo("data");
        var timer = registry.find("chess.step.provider.duration").tags("provider", "DummyProvider").timer();
        assertThat(timer).isNotNull();
        assertThat(timer.count()).isGreaterThan(0);
    }

    @Test
    void aroundHandler_success_startsAndFinishesStep_andRecordsTimer() throws Throwable {
        // Arrange
        ProceedingJoinPoint pjp = mock(ProceedingJoinPoint.class);
        when(pjp.getTarget()).thenReturn(new DummyHandler());
        when(pjp.proceed()).thenReturn(Map.of("result", "ok"));

        var step = new GameSaveStep(
                null,
                new NextStep(1, "HANDLE_STEP", null, 1),
                null, null, null, null, null, null, null, null, null, null, null
        );
        GameSaveRequest request = GameSaveRequest.builder()
                .gameSaveStep(step)
                .build();

        List<Object> processors = List.of(new DummyProcessor(), new DummyProvider());
        StepMetricsAspect aspect = new StepMetricsAspect(registry, tracker, envNonProd);

        // Act
        Object result = aspect.aroundHandler(pjp, request, processors);

        // Assert
        assertThat(result).isInstanceOf(Map.class);
        assertThat(((Map<?, ?>) result).get("result")).isEqualTo("ok");

        // Verify tracker interactions
        verify(tracker).startStep(eq("HANDLE_STEP"), eq(processors));
        verify(tracker).finishStepAndReport(eq("HANDLE_STEP"));

        var timer = registry.find("chess.step.handler.duration").tags("handler", "DummyHandler", "step", "HANDLE_STEP").timer();
        assertThat(timer).isNotNull();
        assertThat(timer.count()).isGreaterThan(0);
    }

    @Test
    void aroundHandler_nullStep_usesUNKNOWN_andStillTracks() throws Throwable {
        // Arrange
        ProceedingJoinPoint pjp = mock(ProceedingJoinPoint.class);
        when(pjp.getTarget()).thenReturn(new DummyHandler());
        when(pjp.proceed()).thenReturn("done");

        GameSaveRequest request = GameSaveRequest.builder().gameSaveStep(null).build();
        List<Object> processors = List.of();
        StepMetricsAspect aspect = new StepMetricsAspect(registry, tracker, envNonProd);

        // Act
        Object result = aspect.aroundHandler(pjp, request, processors);

        // Assert
        assertThat(result).isEqualTo("done");
        verify(tracker).startStep(eq("UNKNOWN"), eq(processors));
        verify(tracker).finishStepAndReport(eq("UNKNOWN"));

        var timer = registry.find("chess.step.handler.duration").tags("handler", "DummyHandler", "step", "UNKNOWN").timer();
        assertThat(timer).isNotNull();
        assertThat(timer.count()).isGreaterThan(0);
    }

    // --- Fake classes used to provide simple class names in tags ---
    private static class DummyProcessor {
    }

    private static class DummyProvider {
    }

    private static class DummyHandler {
    }
}
