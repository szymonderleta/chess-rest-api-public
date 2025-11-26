package pl.derleta.chess.domain.entity.game.save.id;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class GameSaveAchievementCounterIdTest {

    // Helper to build a populated id
    private GameSaveAchievementCounterId build(Integer achievementId, UUID gameSaveId) {
        GameSaveAchievementCounterId id = new GameSaveAchievementCounterId();
        id.setAchievementId(achievementId);
        id.setGameSaveId(gameSaveId);
        return id;
    }

    static class GameSaveAchievementCounterIdSubclass extends GameSaveAchievementCounterId {}

    @Test
    void equals_sameInstance_true() {
        // Arrange
        GameSaveAchievementCounterId id = build(1, UUID.randomUUID());
        // Act
        boolean result = id.equals(id);
        // Assert
        Assertions.assertTrue(result);
    }

    @Test
    void equals_null_false() {
        // Arrange
        GameSaveAchievementCounterId id = build(1, UUID.randomUUID());
        // Act
        boolean result = id.equals(null);
        // Assert
        Assertions.assertFalse(result);
    }

    @Test
    void equals_differentClass_false() {
        // Arrange
        GameSaveAchievementCounterId id = build(1, UUID.randomUUID());
        Object other = new Object();
        // Act
        boolean result = id.equals(other);
        // Assert
        Assertions.assertFalse(result);
    }

    @Test
    void equals_subclass_false() {
        // Arrange
        GameSaveAchievementCounterId base = build(1, UUID.randomUUID());
        GameSaveAchievementCounterIdSubclass sub = new GameSaveAchievementCounterIdSubclass();
        sub.setAchievementId(base.getAchievementId());
        sub.setGameSaveId(base.getGameSaveId());
        // Act
        boolean result = base.equals(sub);
        // Assert
        Assertions.assertFalse(result);
    }

    @Test
    void equals_equalFields_true() {
        // Arrange
        UUID gs = UUID.randomUUID();
        GameSaveAchievementCounterId a = build(5, gs);
        GameSaveAchievementCounterId b = build(5, gs);
        // Act
        boolean result = a.equals(b);
        // Assert
        Assertions.assertTrue(result);
    }

    @Test
    void equals_equalFields_symmetryMaintained() {
        // Arrange
        UUID gs = UUID.randomUUID();
        GameSaveAchievementCounterId a = build(7, gs);
        GameSaveAchievementCounterId b = build(7, gs);
        // Act
        boolean ab = a.equals(b);
        boolean ba = b.equals(a);
        // Assert
        Assertions.assertTrue(ab && ba);
    }

    @Test
    void equals_differentAchievementId_false() {
        // Arrange
        UUID gs = UUID.randomUUID();
        GameSaveAchievementCounterId a = build(1, gs);
        GameSaveAchievementCounterId b = build(2, gs);
        // Act
        boolean result = a.equals(b);
        // Assert
        Assertions.assertFalse(result);
    }

    @Test
    void equals_differentGameSaveId_false() {
        // Arrange
        GameSaveAchievementCounterId a = build(3, UUID.randomUUID());
        GameSaveAchievementCounterId b = build(3, UUID.randomUUID());
        // Act
        boolean result = a.equals(b);
        // Assert
        Assertions.assertFalse(result);
    }

    @Test
    void equals_nullField_throwsNullPointerException() {
        // Arrange
        GameSaveAchievementCounterId a = new GameSaveAchievementCounterId();
        GameSaveAchievementCounterId b = build(1, UUID.randomUUID());
        // Act & Assert
        Assertions.assertThrows(NullPointerException.class, () -> a.equals(b));
    }

    @Test
    void hashCode_equalObjects_sameValue() {
        // Arrange
        UUID gs = UUID.randomUUID();
        GameSaveAchievementCounterId a = build(9, gs);
        GameSaveAchievementCounterId b = build(9, gs);
        // Act
        int h1 = a.hashCode();
        int h2 = b.hashCode();
        // Assert
        Assertions.assertEquals(h1, h2);
    }

    @Test
    void hashCode_differentObjects_probablyDifferent() {
        // Arrange
        GameSaveAchievementCounterId a = build(10, UUID.randomUUID());
        GameSaveAchievementCounterId b = build(11, UUID.randomUUID());
        // Act
        int h1 = a.hashCode();
        int h2 = b.hashCode();
        // Assert
        Assertions.assertNotEquals(h1, h2);
    }
}