package pl.derleta.chess.controller.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.domain.response.ErrorResponse;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class ControllerResponsesTest {

    @Mock
    private Function<UUID, Object> finder;

    @Mock
    private Function<Object, Object> toModel;

    @Mock
    private Supplier<ErrorResponse> errorSupplier;

    @Test
    void okOrNotFound_validGameSaveIdAndEntityExists_returnsOkResponse() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Object entity = new Object();
        Object response = new Object();
        when(finder.apply(gameSaveId)).thenReturn(entity);
        when(toModel.apply(entity)).thenReturn(response);

        // Act
        ResponseEntity<?> result = ControllerResponses.okOrNotFound(gameSaveId, finder, toModel, errorSupplier);

        // Assert
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(response, result.getBody());
    }

    @Test
    void okOrNotFound_gameSaveIdIsNull_returnsNotFoundResponse() {
        // Arrange
        ErrorResponse errorResponse = new ErrorResponse("Not Found", "404", LocalDateTime.now());
        when(errorSupplier.get()).thenReturn(errorResponse);

        // Act
        ResponseEntity<?> result = ControllerResponses.okOrNotFound(null, finder, toModel, errorSupplier);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertEquals(errorResponse, result.getBody());
    }

    @Test
    void okOrNotFound_finderReturnsNull_returnsNotFoundResponse() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        ErrorResponse errorResponse = new ErrorResponse("Not Found", "404", LocalDateTime.now());
        when(finder.apply(gameSaveId)).thenReturn(null);
        when(errorSupplier.get()).thenReturn(errorResponse);

        // Act
        ResponseEntity<?> result = ControllerResponses.okOrNotFound(gameSaveId, finder, toModel, errorSupplier);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertEquals(errorResponse, result.getBody());
    }

}