package pl.derleta.chess.domain.entity.game.save.id;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class GameSaveAchievementIdTest {

    // Helper to build a populated id
    private GameSaveAchievementId build(Integer achievementId, UUID gameSaveId) {
        GameSaveAchievementId id = new GameSaveAchievementId();
        id.setAchievementId(achievementId);
        id.setGameSaveId(gameSaveId);
        return id;
    }

    // Subclass to verify getClass() strict comparison
    static class GameSaveAchievementIdSubclass extends GameSaveAchievementId {
    }

    @Test
    void equals_sameInstance_true() {
        // Arrange
        GameSaveAchievementId id = build(1, UUID.randomUUID());
        // Act
        boolean result = id.equals(id);
        // Assert
        Assertions.assertTrue(result);
    }

    @Test
    void equals_null_false() {
        // Arrange
        GameSaveAchievementId id = build(1, UUID.randomUUID());
        // Act
        boolean result = id.equals(null);
        // Assert
        Assertions.assertFalse(result);
    }

    @Test
    void equals_differentClass_false() {
        // Arrange
        GameSaveAchievementId id = build(1, UUID.randomUUID());
        Object other = new Object();
        // Act
        boolean result = id.equals(other);
        // Assert
        Assertions.assertFalse(result);
    }

    @Test
    void equals_subclass_false() {
        // Arrange
        GameSaveAchievementId base = build(2, UUID.randomUUID());
        GameSaveAchievementIdSubclass sub = new GameSaveAchievementIdSubclass();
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
        GameSaveAchievementId a = build(3, gs);
        GameSaveAchievementId b = build(3, gs);
        // Act
        boolean result = a.equals(b);
        // Assert
        Assertions.assertTrue(result);
        Assertions.assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void equals_differentAchievementId_false() {
        // Arrange
        UUID gs = UUID.randomUUID();
        GameSaveAchievementId a = build(4, gs);
        GameSaveAchievementId b = build(5, gs);
        // Act
        boolean result = a.equals(b);
        // Assert
        Assertions.assertFalse(result);
    }

    @Test
    void equals_differentGameSaveId_false() {
        // Arrange
        GameSaveAchievementId a = build(6, UUID.randomUUID());
        GameSaveAchievementId b = build(6, UUID.randomUUID());
        // Act
        boolean result = a.equals(b);
        // Assert
        Assertions.assertFalse(result);
    }

    @Test
    void equals_nullField_throwsNullPointerException() {
        // Arrange
        GameSaveAchievementId a = new GameSaveAchievementId(); // fields null
        GameSaveAchievementId b = build(7, UUID.randomUUID());
        // Act & Assert
        Assertions.assertThrows(NullPointerException.class, () -> a.equals(b));
    }

    @Test
    void hashCode_equalObjects_sameValue() {
        // Arrange
        UUID gs = UUID.randomUUID();
        GameSaveAchievementId a = build(8, gs);
        GameSaveAchievementId b = build(8, gs);
        // Act
        int h1 = a.hashCode();
        int h2 = b.hashCode();
        // Assert
        Assertions.assertEquals(h1, h2);
    }

    @Test
    void hashCode_differentObjects_probablyDifferent() {
        // Arrange
        GameSaveAchievementId a = build(9, UUID.randomUUID());
        GameSaveAchievementId b = build(10, UUID.randomUUID());
        // Act
        int h1 = a.hashCode();
        int h2 = b.hashCode();
        // Assert
        Assertions.assertNotEquals(h1, h2);
    }

    @Test
    void hashCode_consistency_sameInstance_equal() {
        // Arrange
        GameSaveAchievementId a = build(11, UUID.randomUUID());
        // Act
        int h1 = a.hashCode();
        int h2 = a.hashCode();
        // Assert
        Assertions.assertEquals(h1, h2);
    }
}
