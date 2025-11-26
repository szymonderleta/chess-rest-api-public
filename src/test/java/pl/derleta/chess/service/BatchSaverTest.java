package pl.derleta.chess.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import org.junit.jupiter.api.Test;


class BatchSaverTest {

    @Test
    void saveAll_nullInput_returnsEmptyList() {
        // Arrange
        Collection<String> raw = null;
        Function<String, String> toEntity = value -> {
            fail("toEntity should not be invoked when raw is null");
            return value;
        };
        Function<Collection<String>, List<String>> persister = entities -> {
            fail("persister should not be invoked when raw is null");
            return List.of();
        };
        Function<String, String> toModel = value -> {
            fail("toModel should not be invoked when raw is null");
            return value;
        };

        // Act
        var result = BatchSaver.saveAll(raw, toEntity, persister, toModel);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void saveAll_emptyInput_returnsEmptyList() {
        // Arrange
        Collection<String> raw = List.of();
        Function<String, String> toEntity = value -> {
            fail("toEntity should not be invoked when raw is empty");
            return value;
        };
        Function<Collection<String>, List<String>> persister = entities -> {
            fail("persister should not be invoked when raw is empty");
            return List.of();
        };
        Function<String, String> toModel = value -> {
            fail("toModel should not be invoked when raw is empty");
            return value;
        };

        // Act
        var result = BatchSaver.saveAll(raw, toEntity, persister, toModel);

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void saveAll_validInput_persistsAndMaps() {
        // Arrange
        var raw = List.of("a", "bb", "ccc");
        var toEntityInvocations = new AtomicInteger();
        var toModelInvocations = new AtomicInteger();
        var persisterInput = new AtomicReference<List<String>>();

        Function<String, String> toEntity = value -> {
            toEntityInvocations.incrementAndGet();
            return value.toUpperCase(Locale.ROOT);
        };
        Function<Collection<String>, List<String>> persister = entities -> {
            persisterInput.set(List.copyOf(entities));
            return entities.stream()
                    .map(entity -> entity + "_SAVED")
                    .toList();
        };
        Function<String, Integer> toModel = entity -> {
            toModelInvocations.incrementAndGet();
            return entity.length();
        };

        // Act
        var result = BatchSaver.saveAll(raw, toEntity, persister, toModel);

        // Assert
        assertEquals(List.of("A", "BB", "CCC"), persisterInput.get());
        assertEquals(List.of(7, 8, 9), result);
        assertEquals(raw.size(), toEntityInvocations.get());
        assertEquals(raw.size(), toModelInvocations.get());
    }
}
