package pl.derleta.chess.util;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.domain.request.game.save.GameSaveCreateDataRequest;
import pl.derleta.chess.domain.request.game.save.UserDataRequest;
import pl.derleta.chess.step.base.factory.NextStepFactory;
import pl.derleta.chess.util.factory.GameSaveFactory;

import java.sql.Date;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


class GameSaveFactoryTest {

    @Test
    void startingDate_isCorrect() {
        assertEquals(Date.valueOf("2023-01-01"), GameSaveFactory.STARTING_DATE);
    }

    @Test
    void getFirstGameSaveStatus_returnsExpectedStatus() {
        // Arrange

        // Act
        Status status = GameSaveFactory.getFirstGameSaveStatus();

        // Assert
        assertNotNull(status);
        assertEquals(1, status.id());
        assertEquals("Not started", status.name());
        assertEquals("Used to mark not started items, tasks, games, tournament, phases etc.", status.description());
    }

    @Test
    void getFirstGameSaveNextStep_returnsExpectedNextStep() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act
        GameSaveStep gameSaveStep = GameSaveFactory.getFirstGameSaveNextStep(gameSaveId);

        // Assert
        assertNotNull(gameSaveStep);
        assertEquals(gameSaveId, gameSaveStep.gameSaveId());
        assertEquals(NextStepFactory.CREATE_SEASON.priority(), gameSaveStep.priority());
        assertEquals(1, gameSaveStep.order());
        assertEquals(GameSaveFactory.STARTING_DATE, gameSaveStep.date());
        assertEquals(false, gameSaveStep.completed());
        assertEquals(GameSaveFactory.getFirstNextStep().id(), gameSaveStep.nextStep().id());
        assertEquals(GameSaveFactory.getFirstNextStep().name(), gameSaveStep.nextStep().name());
        assertEquals(GameSaveFactory.getFirstNextStep().description(), gameSaveStep.nextStep().description());
    }

    @Test
    void createFromRequest_shouldMapFieldsCorrectly() {
        // Arrange
        String name = "Test Save";
        long userId = 42L;
        UUID gameSavePlayerId = UUID.randomUUID();
        UserDataRequest userData = mock(UserDataRequest.class);
        when(userData.getId()).thenReturn(userId);

        GameSaveCreateDataRequest request = mock(GameSaveCreateDataRequest.class);
        when(request.getName()).thenReturn(name);
        when(request.getUserData()).thenReturn(userData);

        // Act
        GameSave result = GameSaveFactory.createFromRequest(request, gameSavePlayerId);
        GameSaveStep fromFactory = GameSaveFactory.getFirstGameSaveNextStep(result.id());

        // Assert
        assertNotNull(result);
        assertEquals(name, result.name());
        assertEquals(userId, result.playerId());
        assertEquals(GameSaveFactory.getFirstGameSaveStatus(), result.status());
        assertEquals(GameSaveFactory.STARTING_DATE, result.currentGameDate());
        assertEquals(GameSaveFactory.STARTING_DATE.toLocalDate().getYear(), result.currentGameYear());
        assertEquals(GameSaveFactory.STARTING_DATE.toLocalDate().getMonthValue(), result.currentGameMonth());
        assertThat(result.gameSaveStep()).isNotNull()
                .satisfies(step -> {
                            // id, createdAt and updatedAt fields should be different
                            assertEquals(fromFactory.nextStep(), step.nextStep());
                            assertEquals(fromFactory.gameSaveId(), step.gameSaveId());
                            assertEquals(fromFactory.seasonId(), step.seasonId());
                            assertEquals(fromFactory.tournamentId(), step.tournamentId());
                            assertEquals(fromFactory.phaseId(), step.phaseId());
                            assertEquals(fromFactory.round(), step.round());
                            assertEquals(fromFactory.priority(), step.priority());
                            assertEquals(fromFactory.order(), step.order());
                            assertEquals(fromFactory.date(), step.date());
                            assertEquals(fromFactory.completed(), step.completed());
                            assertEquals(fromFactory.gameSaveId(), step.gameSaveId());
                        }
                );
        assertEquals(0f, result.achievementProgress());
        assertNotNull(result.createdAt());
        assertNotNull(result.updatedAt());
        assertNotNull(result.id());
    }

    @Test
    void createFromRequest_shouldGenerateUniqueIdAndTimestamps() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();

        GameSaveCreateDataRequest request = mock(GameSaveCreateDataRequest.class);
        UserDataRequest userData = mock(UserDataRequest.class);
        when(request.getUserData()).thenReturn(userData);
        when(userData.getId()).thenReturn(1L);

        // Act
        GameSave result1 = GameSaveFactory.createFromRequest(request, gameSavePlayerId);
        GameSave result2 = GameSaveFactory.createFromRequest(request, gameSavePlayerId);

        // Assert
        assertNotEquals(result1.id(), result2.id());
        assertTrue(result1.createdAt().getTime() <= System.currentTimeMillis());
        assertTrue(result2.createdAt().getTime() <= System.currentTimeMillis());
    }

}
