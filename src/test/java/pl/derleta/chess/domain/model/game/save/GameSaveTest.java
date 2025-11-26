
package pl.derleta.chess.domain.model.game.save;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.factory.GameSaveStepTestFactory;

import java.sql.Timestamp;
import java.time.Month;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class GameSaveTest {

    @Test
    void tournamentId_withStep_returnsExpectedUUID() {
        // Arrange
        GameSaveStep step = GameSaveStepTestFactory.createModel();
        UUID expected = step.tournamentId();
        GameSave game = new GameSave(
                UUID.randomUUID(),
                "Test",
                UUID.randomUUID(),
                1L,
                null,
                null,
                null,
                null,
                step,
                0f,
                new Timestamp(0),
                new Timestamp(0)
        );

        // Act
        UUID result = game.tournamentId();

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void phaseId_withStep_returnsExpectedUUID() {
        // Arrange
        GameSaveStep step = GameSaveStepTestFactory.createModel();
        UUID expected = step.phaseId();
        GameSave game = new GameSave(
                UUID.randomUUID(),
                "Test",
                UUID.randomUUID(),
                1L,
                null,
                null,
                null,
                null,
                step,
                0f,
                new Timestamp(0),
                new Timestamp(0)
        );

        // Act
        UUID result = game.phaseId();

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void seasonId_withStep_returnsExpectedUUID() {
        // Arrange
        GameSaveStep step = GameSaveStepTestFactory.createModel();
        UUID expected = step.seasonId();
        GameSave game = new GameSave(
                UUID.randomUUID(),
                "Test",
                UUID.randomUUID(),
                1L,
                null,
                null,
                null,
                null,
                step,
                0f,
                new Timestamp(0),
                new Timestamp(0)
        );

        // Act
        UUID result = game.seasonId();

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void gameStepMonth_withValidDate_returnsExpectedMonth() {
        // Arrange
        GameSaveStep step = GameSaveStepTestFactory.createModel();
        Month expected = step.date().toLocalDate().getMonth();
        GameSave game = new GameSave(
                UUID.randomUUID(),
                "Test",
                UUID.randomUUID(),
                1L,
                null,
                null,
                null,
                null,
                step,
                0f,
                new Timestamp(0),
                new Timestamp(0)
        );

        // Act
        Month result = game.gameStepMonth();

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void tournamentId_nullStep_throwsNullPointerException() {
        // Arrange
        GameSave game = new GameSave(
                UUID.randomUUID(),
                "Test",
                UUID.randomUUID(),
                1L,
                null,
                null,
                null,
                null,
                null, // null step
                0f,
                new Timestamp(0),
                new Timestamp(0)
        );

        // Act & Assert
        assertThrows(NullPointerException.class, game::tournamentId);
    }

    @Test
    void gameStepMonth_nullDate_throwsNullPointerException() {
        // Arrange
        GameSaveStep stepWithNullDate = mock(GameSaveStep.class);
        when(stepWithNullDate.date()).thenReturn(null);
        GameSave game = new GameSave(
                UUID.randomUUID(),
                "Test",
                UUID.randomUUID(),
                1L,
                null,
                null,
                null,
                null,
                stepWithNullDate,
                0f,
                new Timestamp(0),
                new Timestamp(0)
        );

        // Act & Assert
        assertThrows(NullPointerException.class, game::gameStepMonth);
    }
}
