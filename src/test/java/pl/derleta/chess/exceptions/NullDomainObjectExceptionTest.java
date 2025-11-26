package pl.derleta.chess.exceptions;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class NullDomainObjectExceptionTest {

    @Test
    void shouldCreateExceptionWithDefaultMessage() {
        NullDomainObjectException exception = new NullDomainObjectException();

        Assertions.assertEquals(NullDomainObjectException.DEFAULT_MESSAGE, exception.getMessage());
    }

    @Test
    void shouldCreateExceptionWithCustomMessage() {
        String customMessage = "Custom error message";
        NullDomainObjectException exception = new NullDomainObjectException(customMessage);

        Assertions.assertEquals(customMessage, exception.getMessage());
    }

    @Test
    void shouldHandleNullCustomMessage() {
        NullDomainObjectException exception = new NullDomainObjectException(null);

        Assertions.assertNull(exception.getMessage());
    }
}