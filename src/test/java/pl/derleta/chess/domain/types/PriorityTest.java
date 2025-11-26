package pl.derleta.chess.domain.types;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class PriorityTests {

    @Test
    void values_allEnumConstants_returnsThreeElements() {
        // Act
        Priority[] priorities = Priority.values();

        // Assert
        Assertions.assertEquals(3, priorities.length);
    }

    @Test
    void valueOf_lowPriority_returnsLowPriorityConstant() {
        // Act
        Priority priority = Priority.valueOf("LOW_PRIORITY");

        // Assert
        Assertions.assertSame(Priority.LOW_PRIORITY, priority);
    }

    @Test
    void valueOf_normalPriority_returnsNormalPriorityConstant() {
        // Act
        Priority priority = Priority.valueOf("NORMAL_PRIORITY");

        // Assert
        Assertions.assertSame(Priority.NORMAL_PRIORITY, priority);
    }

    @Test
    void valueOf_highPriority_returnsHighPriorityConstant() {
        // Act
        Priority priority = Priority.valueOf("HIGH_PRIORITY");

        // Assert
        Assertions.assertSame(Priority.HIGH_PRIORITY, priority);
    }

    @Test
    void valueOf_invalidName_throwsIllegalArgumentException() {
        // Act & Assert
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> Priority.valueOf("INVALID_PRIORITY"));
    }

    @Test
    void valueOf_nullName_throwsNullPointerException() {
        // Act & Assert
        Assertions.assertThrows(NullPointerException.class,
                () -> Priority.valueOf(null));
    }

    @Test
    void getId_lowPriority_returnsOne() {
        // Act
        int id = Priority.LOW_PRIORITY.getId();

        // Assert
        Assertions.assertEquals(1, id);
    }

    @Test
    void getName_lowPriority_returnsLow() {
        // Act
        String name = Priority.LOW_PRIORITY.getName();

        // Assert
        Assertions.assertEquals("Low", name);
    }

    @Test
    void getDescription_lowPriority_returnsLowPriority() {
        // Act
        String description = Priority.LOW_PRIORITY.getDescription();

        // Assert
        Assertions.assertEquals("Low Priority", description);
    }

    @Test
    void getId_normalPriority_returnsOne() {
        // Act
        int id = Priority.NORMAL_PRIORITY.getId();

        // Assert
        Assertions.assertEquals(1, id);
    }

    @Test
    void getName_normalPriority_returnsNormal() {
        // Act
        String name = Priority.NORMAL_PRIORITY.getName();

        // Assert
        Assertions.assertEquals("Normal", name);
    }

    @Test
    void getDescription_normalPriority_returnsNormalPriority() {
        // Act
        String description = Priority.NORMAL_PRIORITY.getDescription();

        // Assert
        Assertions.assertEquals("Normal Priority", description);
    }

    @Test
    void getId_highPriority_returnsOne() {
        // Act
        int id = Priority.HIGH_PRIORITY.getId();

        // Assert
        Assertions.assertEquals(1, id);
    }

    @Test
    void getName_highPriority_returnsHigh() {
        // Act
        String name = Priority.HIGH_PRIORITY.getName();

        // Assert
        Assertions.assertEquals("High", name);
    }

    @Test
    void getDescription_highPriority_returnsHighPriority() {
        // Act
        String description = Priority.HIGH_PRIORITY.getDescription();

        // Assert
        Assertions.assertEquals("High Priority", description);
    }

    @Test
    void enumConstants_comparison_maintainsSingleton() {
        // Act & Assert
        Assertions.assertSame(Priority.LOW_PRIORITY, Priority.valueOf("LOW_PRIORITY"));
        Assertions.assertSame(Priority.NORMAL_PRIORITY, Priority.valueOf("NORMAL_PRIORITY"));
        Assertions.assertSame(Priority.HIGH_PRIORITY, Priority.valueOf("HIGH_PRIORITY"));
    }
}
