package pl.derleta.chess.service.step;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.reference.NextStep;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.exceptions.InvalidRequestObjectException;
import pl.derleta.chess.step.base.handler.GameSaveStepHandler;
import pl.derleta.chess.step.base.registry.StepProcessorRegistry;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class GameSaveGameSaveStepServiceImplTest {

    private Map<NextStep, GameSaveStepHandler> handlers;
    private StepProcessorRegistry processorRegistry;
    private GameSaveNextStepServiceImpl service;

    @BeforeEach
    void setUp() {
        handlers = mock(Map.class);
        processorRegistry = mock(StepProcessorRegistry.class);
        service = new GameSaveNextStepServiceImpl(handlers, processorRegistry);
    }

    @Test
    void processNextStep_whenHandlerProcessesRequest_thenReturnsResult() {
        // Arrange
        GameSaveRequest request = mock(GameSaveRequest.class);
        GameSaveStep gameSaveStep = mock(GameSaveStep.class);
        NextStep step = mock(NextStep.class);
        GameSaveStepHandler handler = mock(GameSaveStepHandler.class);
        GameSave expected = mock(GameSave.class);
        List processors = List.of();

        when(request.getGameSaveStep()).thenReturn(gameSaveStep);
        when(request.getGameSaveStep().nextStep()).thenReturn(step);
        when(handlers.get(step)).thenReturn(handler);
        when(processorRegistry.getProcessorsForStep(step)).thenReturn(processors);
        when(handler.handle(request, processors)).thenReturn(expected);

        // Act
        GameSave result = service.processNextStep(request);

        // Assert
        assertThat(result).isEqualTo(expected);
        verify(handler).handle(request, processors);
    }

    @Test
    void processNextStep_whenHandlerNotFound_thenThrowsException() {
        // Arrange
        GameSaveRequest request = mock(GameSaveRequest.class);
        GameSaveStep gameSaveStep = mock(GameSaveStep.class);
        NextStep step = mock(NextStep.class);
        when(request.getGameSaveStep()).thenReturn(gameSaveStep);
        when(request.getGameSaveStep().nextStep()).thenReturn(step);
        when(handlers.get(step)).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> service.processNextStep(request))
                .isInstanceOf(InvalidRequestObjectException.class)
                .hasMessageContaining("Invalid GameSave Next Step");
    }

    @Test
    void processNextStep_whenRequestIsNull_thenThrowsException() {
        // Arrange & Act & Assert
        assertThatThrownBy(() -> service.processNextStep(null))
                .isInstanceOf(InvalidRequestObjectException.class)
                .hasMessageContaining("GameSaveRequest cannot be null");
    }

}
