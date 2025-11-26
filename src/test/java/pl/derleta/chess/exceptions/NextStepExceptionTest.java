package pl.derleta.chess.exceptions;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class NextStepExceptionTest {

    @Test
    void shouldCreateExceptionWithMessage() {
        String message = "Next step error occurred";
        NextStepException exception = new NextStepException(message);

        Assertions.assertEquals(message, exception.getMessage());
    }

    @Test
    void shouldHandleNullMessage() {
        NextStepException exception = new NextStepException(null);

        Assertions.assertNull(exception.getMessage());
    }
}