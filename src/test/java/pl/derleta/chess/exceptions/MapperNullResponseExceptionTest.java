package pl.derleta.chess.exceptions;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MapperNullResponseExceptionTest {

    @Test
    void shouldCreateExceptionWithDefaultMessage() {
        MapperNullResponseException exception = new MapperNullResponseException();

        Assertions.assertEquals("Mapper returned null response", exception.getMessage());
    }

    @Test
    void shouldCreateExceptionWithEntityIdMessage() {
        String entityId = "12345";
        MapperNullResponseException exception = new MapperNullResponseException(entityId);

        Assertions.assertEquals("Mapper failed to create response for entity with ID: 12345", exception.getMessage());
    }

    @Test
    void shouldHandleNullEntityId() {
        MapperNullResponseException exception = new MapperNullResponseException(null);

        Assertions.assertEquals("Mapper failed to create response for entity with ID: null", exception.getMessage());
    }
}
