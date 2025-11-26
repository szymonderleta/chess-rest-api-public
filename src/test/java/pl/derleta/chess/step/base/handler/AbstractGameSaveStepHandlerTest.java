package pl.derleta.chess.step.base.handler;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.game.save.GameSaveEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;
import pl.derleta.chess.domain.entity.reference.NextStepEntity;
import pl.derleta.chess.domain.entity.view.VAchievementProgressEntity;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;
import pl.derleta.chess.repository.game.save.GameSaveAchievementRepository;
import pl.derleta.chess.repository.game.save.GameSaveRepository;
import pl.derleta.chess.repository.game.save.GameSaveStepRepository;
import pl.derleta.chess.step.base.ProcessingContext;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.registry.StepDataCollector;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


/**
 * Unit tests for AbstractGameSaveStepHandler covering maximum execution paths.
 * Naming convention: testedMethod_case_result. AAA style.
 */
class AbstractGameSaveStepHandlerTest {

    // Test double: minimal concrete implementation exposing protected methods
    static class TestHandler extends AbstractGameSaveStepHandler {
        public TestHandler(GameSaveRepository gameSaveRepository,
                           GameSaveMapper gameSaveMapper,
                           GameSaveStepRepository gameSaveStepRepository,
                           GameSaveAchievementRepository gameSaveAchievementRepository,
                           StepDataCollector dataCollector) {
            super(gameSaveRepository, gameSaveMapper, gameSaveStepRepository, gameSaveAchievementRepository, dataCollector);
            this.dataProviders = List.of();
        }

        @Override
        public pl.derleta.chess.domain.model.reference.NextStep getStep() {
            return null; // not relevant for these tests
        }

        // Expose for direct testing
        public ProcessingContext callCreateContext(GameSaveRequest request) {
            return super.createContext(request);
        }

        public GameSave callSaveGameState(ProcessingContext ctx) {
            return super.saveGameState(ctx);
        }

        public void callValidateRequest(GameSaveRequest request) {
            super.validateRequest(request);
        }
    }

    private GameSaveRepository gameSaveRepository;
    private GameSaveMapper gameSaveMapper;
    private GameSaveStepRepository gameSaveStepRepository;
    private GameSaveAchievementRepository gameSaveAchievementRepository;
    private StepDataCollector dataCollector;
    private TestHandler handler;

    @BeforeEach
    void setUp() {
        gameSaveRepository = mock(GameSaveRepository.class);
        gameSaveMapper = mock(GameSaveMapper.class);
        gameSaveStepRepository = mock(GameSaveStepRepository.class);
        gameSaveAchievementRepository = mock(GameSaveAchievementRepository.class);
        dataCollector = mock(StepDataCollector.class);
        handler = new TestHandler(
                gameSaveRepository,
                gameSaveMapper,
                gameSaveStepRepository,
                gameSaveAchievementRepository,
                dataCollector
        );
    }

    @Test
    void validateRequest_nullId_throwsInvalidQueryParameterException() {
        // Arrange
        GameSaveRequest request = GameSaveRequest.builder().id(null).build();

        // Act + Assert
        assertThrows(InvalidQueryParameterException.class, () -> handler.callValidateRequest(request));
        assertThrows(InvalidQueryParameterException.class, () -> handler.handle(request, Collections.emptyList()));
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void createContext_validRequest_contextBuiltWithCollectedData() {
        // Arrange
        UUID id = UUID.randomUUID();
        var request = GameSaveRequest.builder()
                .id(id)
                .gameSaveStep(null)
                .build();
        Map<Class<?>, Object> collected = Map.of(String.class, "value");
        when(dataCollector.collectData(eq(request), any())).thenReturn((Map) collected);

        // Act
        ProcessingContext ctx = handler.callCreateContext(request);

        // Assert
        assertEquals(id, ctx.getGameSaveId());
        assertNull(ctx.getGameSaveStep());
        assertEquals(collected, ctx.getData());
        assertNotNull(ctx.getProcessFlags());
        assertTrue(ctx.getProcessFlags().isEmpty());
    }

    @Test
    void handle_validRequest_executesProcessorsAndReturnsMappedModel() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        var request = GameSaveRequest.builder().id(gameSaveId).build();
        when(dataCollector.collectData(eq(request), any())).thenReturn(Collections.emptyMap());

        GameSaveStepEntity currentStep = new GameSaveStepEntity();
        currentStep.setGameSaveId(gameSaveId);
        currentStep.setDate(Date.valueOf(LocalDate.of(2024, 1, 1)));
        currentStep.setPriority(1);
        currentStep.setOrder(1);
        currentStep.setCompleted(false);

        GameSaveEntity entity = new GameSaveEntity();
        entity.setId(gameSaveId);
        entity.setGameSaveStep(currentStep);

        GameSaveStepEntity nextStep = new GameSaveStepEntity();
        nextStep.setGameSaveId(gameSaveId);
        nextStep.setDate(Date.valueOf(LocalDate.of(2024, 2, 10)));
        nextStep.setPriority(2);
        nextStep.setOrder(1);
        nextStep.setNextStep(new NextStepEntity());

        when(gameSaveRepository.findById(gameSaveId)).thenReturn(Optional.of(entity));
        when(gameSaveStepRepository.findNext(gameSaveId, currentStep.getDate(), currentStep.getPriority(), currentStep.getOrder()))
                .thenReturn(Optional.of(nextStep));

        VAchievementProgressEntity progress = new VAchievementProgressEntity();
        progress.setGameSaveId(gameSaveId);
        progress.setCalculatedProgress(new BigDecimal("0.75"));
        when(gameSaveAchievementRepository.findProgressByGameSaveId(gameSaveId)).thenReturn(progress);

        GameSave mapped = mock(GameSave.class);
        when(gameSaveRepository.save(any(GameSaveEntity.class))).thenAnswer(inv -> inv.getArgument(0));
        when(gameSaveMapper.toModel(any(GameSaveEntity.class))).thenReturn(mapped);

        StepProcessor processor = mock(StepProcessor.class);

        // Act
        GameSave result = handler.handle(request, List.of(processor));

        // Assert
        assertSame(mapped, result);
        verify(processor, times(1)).process(any(ProcessingContext.class));
        verify(gameSaveStepRepository).save(currentStep);
        assertEquals(Boolean.TRUE, currentStep.getCompleted());
        assertNotNull(currentStep.getUpdatedAt());
        // Verify that the entity passed to save has updated fields
        var captor = org.mockito.ArgumentCaptor.forClass(GameSaveEntity.class);
        verify(gameSaveRepository).save(captor.capture());
        GameSaveEntity saved = captor.getValue();
        assertSame(nextStep, saved.getGameSaveStep());
        assertEquals(nextStep.getDate(), saved.getCurrentGameDate());
        assertEquals(Integer.valueOf(nextStep.getDate().toLocalDate().getYear()), saved.getCurrentGameYear());
        assertEquals(Integer.valueOf(nextStep.getDate().toLocalDate().getMonthValue()), saved.getCurrentGameMonth());
        assertEquals(0.75f, saved.getAchievementProgress());
        assertNotNull(saved.getUpdatedAt());
    }

    @Test
    void saveGameState_entityNotFound_throwsEntityNotFoundException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        ProcessingContext ctx = ProcessingContext.builder()
                .gameSaveId(gameSaveId)
                .data(Collections.emptyMap())
                .processFlags(new HashMap<>())
                .build();
        when(gameSaveRepository.findById(gameSaveId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(EntityNotFoundException.class, () -> handler.callSaveGameState(ctx));
    }

    @Test
    void saveGameState_nextStepNotFound_throwsEntityNotFoundException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveStepEntity currentStep = new GameSaveStepEntity();
        currentStep.setGameSaveId(gameSaveId);
        currentStep.setDate(Date.valueOf(LocalDate.of(2023, 12, 31)));
        currentStep.setPriority(5);
        currentStep.setOrder(7);
        GameSaveEntity entity = new GameSaveEntity();
        entity.setId(gameSaveId);
        entity.setGameSaveStep(currentStep);

        when(gameSaveRepository.findById(gameSaveId)).thenReturn(Optional.of(entity));
        when(gameSaveStepRepository.findNext(gameSaveId, currentStep.getDate(), currentStep.getPriority(), currentStep.getOrder()))
                .thenReturn(Optional.empty());

        ProcessingContext ctx = ProcessingContext.builder()
                .gameSaveId(gameSaveId)
                .data(Collections.emptyMap())
                .processFlags(new HashMap<>())
                .build();

        // Act + Assert
        assertThrows(EntityNotFoundException.class, () -> handler.callSaveGameState(ctx));
        // Also ensure the current step was markedly completed before failure
        verify(gameSaveStepRepository).save(currentStep);
        assertEquals(Boolean.TRUE, currentStep.getCompleted());
        assertNotNull(currentStep.getUpdatedAt());
    }

    @Test
    void saveGameState_updatesFieldsAndPersistsEntity() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveStepEntity currentStep = new GameSaveStepEntity();
        currentStep.setGameSaveId(gameSaveId);
        currentStep.setDate(Date.valueOf(LocalDate.of(2024, 3, 1)));
        currentStep.setPriority(10);
        currentStep.setOrder(2);
        GameSaveEntity entity = new GameSaveEntity();
        entity.setId(gameSaveId);
        entity.setGameSaveStep(currentStep);

        GameSaveStepEntity nextStep = new GameSaveStepEntity();
        nextStep.setGameSaveId(gameSaveId);
        nextStep.setDate(Date.valueOf(LocalDate.of(2024, 4, 15)));
        nextStep.setPriority(11);
        nextStep.setOrder(1);
        nextStep.setNextStep(new NextStepEntity());

        when(gameSaveRepository.findById(gameSaveId)).thenReturn(Optional.of(entity));
        when(gameSaveStepRepository.findNext(gameSaveId, currentStep.getDate(), currentStep.getPriority(), currentStep.getOrder()))
                .thenReturn(Optional.of(nextStep));

        VAchievementProgressEntity progress = new VAchievementProgressEntity();
        progress.setGameSaveId(gameSaveId);
        progress.setCalculatedProgress(new BigDecimal("0.50"));
        when(gameSaveAchievementRepository.findProgressByGameSaveId(gameSaveId)).thenReturn(progress);

        when(gameSaveRepository.save(any(GameSaveEntity.class))).thenAnswer(inv -> inv.getArgument(0));
        when(gameSaveMapper.toModel(any(GameSaveEntity.class))).thenReturn(mock(GameSave.class));

        ProcessingContext ctx = ProcessingContext.builder()
                .gameSaveId(gameSaveId)
                .data(Collections.emptyMap())
                .processFlags(new HashMap<>())
                .build();

        // Act
        GameSave res = handler.callSaveGameState(ctx);

        // Assert
        assertNotNull(res);
        verify(gameSaveStepRepository).save(currentStep);
        var captor = org.mockito.ArgumentCaptor.forClass(GameSaveEntity.class);
        verify(gameSaveRepository).save(captor.capture());
        GameSaveEntity saved = captor.getValue();
        assertSame(nextStep, saved.getGameSaveStep());
        assertEquals(nextStep.getDate(), saved.getCurrentGameDate());
        assertEquals(Integer.valueOf(2024), saved.getCurrentGameYear());
        assertEquals(Integer.valueOf(4), saved.getCurrentGameMonth());
        assertEquals(0.5f, saved.getAchievementProgress());
        assertNotNull(saved.getUpdatedAt());
    }
}
