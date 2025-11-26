package pl.derleta.chess.step.base.util;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


class DataForProcessorUtilTest {

    @Test
    void extractSingleUuidArg_validUuid_returnsSameUuid() {
        // Arrange
        UUID uuid = UUID.randomUUID();
        Object[] args = {uuid};

        // Act
        UUID result = DataForProcessorUtil.extractSingleUuidArg(args);

        // Assert
        assertNotNull(result);
        assertEquals(uuid, result);
    }

    @Test
    void extractSingleUuidArg_noArguments_throwsException() {
        // Arrange
        Object[] args = {};

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DataForProcessorUtil.extractSingleUuidArg(args)
        );
        assertEquals("Exactly one argument of type UUID is required", exception.getMessage());
    }

    @Test
    void extractSingleUuidArg_nullArguments_throwsException() {
        // Arrange

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DataForProcessorUtil.extractSingleUuidArg((Object) null)
        );
        assertEquals("Exactly one argument of type UUID is required", exception.getMessage());
    }

    @Test
    void extractSingleUuidArg_multipleArguments_throwsException() {
        // Arrange
        UUID uuid = UUID.randomUUID();
        Object[] args = {uuid, UUID.randomUUID()};

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DataForProcessorUtil.extractSingleUuidArg(args)
        );
        assertEquals("Exactly one argument of type UUID is required", exception.getMessage());
    }

    @Test
    void extractSingleUuidArg_nonUuidArgument_throwsException() {
        // Arrange
        Object[] args = {"not-a-uuid"};

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DataForProcessorUtil.extractSingleUuidArg(args)
        );
        assertEquals("Exactly one argument of type UUID is required", exception.getMessage());
    }

    @Test
    void extractSingleUuidArg_nullArgument_throwsException() {
        // Arrange
        Object[] args = {null};

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> DataForProcessorUtil.extractSingleUuidArg(args)
        );
        assertEquals("Exactly one argument of type UUID is required", exception.getMessage());
    }

    @Test
    void extractSingleGameSaveSeasonArg_wrongType_throwsException() {
        // Arrange
        Object[] args = {"not-a-season"};

        // Act & Assert
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> DataForProcessorUtil.extractSingleGameSaveSeasonArg(args)
        );
        assertEquals("Exactly one argument of type GameSaveSeason is required", ex.getMessage());
    }

    @Test
    void extractSingleGameSaveSeasonArg_nullElement_throwsException() {
        // Arrange
        Object[] args = {null};

        // Act & Assert
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> DataForProcessorUtil.extractSingleGameSaveSeasonArg(args)
        );
        assertEquals("Exactly one argument of type GameSaveSeason is required", ex.getMessage());
    }

}
