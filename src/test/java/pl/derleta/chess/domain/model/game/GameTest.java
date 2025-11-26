package pl.derleta.chess.domain.model.game;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.reference.tournament.Tournament;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


class GameTest {

    private Game makeGame(UUID id,
                          GameSavePlayer white, GameSavePlayer black,
                          Tournament tournament) {
        // minimal constructor: other fields are not used in these tests -> pass nulls
        return new Game(
                id,
                "g",
                null,
                null,
                white,
                black,
                null, // status
                null, // rules
                null, // gameType
                tournament,
                null, // phaseId
                null, // groupId
                null, // round
                null, // date
                null, // whitePlayerScore
                null, // blackPlayerScore
                null, // updatedAt
                null  // createdAt
        );
    }

    @Test
    void whitePlayerId_valid_returnsId() {
        // Arrange
        UUID expected = UUID.randomUUID();
        GameSavePlayer white = mock(GameSavePlayer.class);
        when(white.id()).thenReturn(expected);
        Game g = makeGame(UUID.randomUUID(), white, mock(GameSavePlayer.class), null);

        // Act
        UUID result = g.whitePlayerId();

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void whitePlayerId_nullWhitePlayer_throwsNullPointerException() {
        // Arrange
        Game g = makeGame(UUID.randomUUID(), null, mock(GameSavePlayer.class), null);

        // Act / Assert
        assertThrows(NullPointerException.class, g::whitePlayerId);
    }

    @Test
    void blackPlayerId_valid_returnsId() {
        // Arrange
        UUID expected = UUID.randomUUID();
        GameSavePlayer black = mock(GameSavePlayer.class);
        when(black.id()).thenReturn(expected);
        Game g = makeGame(UUID.randomUUID(), mock(GameSavePlayer.class), black, null);

        // Act
        UUID result = g.blackPlayerId();

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void blackPlayerId_nullBlackPlayer_throwsNullPointerException() {
        // Arrange
        Game g = makeGame(UUID.randomUUID(), mock(GameSavePlayer.class), null, null);

        // Act / Assert
        assertThrows(NullPointerException.class, g::blackPlayerId);
    }

    @Test
    void hasPlayer_whiteMatch_returnsTrue() {
        // Arrange
        UUID whiteId = UUID.randomUUID();
        GameSavePlayer white = mock(GameSavePlayer.class);
        when(white.id()).thenReturn(whiteId);
        GameSavePlayer black = mock(GameSavePlayer.class);
        when(black.id()).thenReturn(UUID.randomUUID());
        Game g = makeGame(UUID.randomUUID(), white, black, null);

        // Act
        boolean result = g.hasPlayer(whiteId);

        // Assert
        assertTrue(result);
    }

    @Test
    void hasPlayer_blackMatch_returnsTrue() {
        // Arrange
        UUID blackId = UUID.randomUUID();
        GameSavePlayer white = mock(GameSavePlayer.class);
        when(white.id()).thenReturn(UUID.randomUUID());
        GameSavePlayer black = mock(GameSavePlayer.class);
        when(black.id()).thenReturn(blackId);
        Game g = makeGame(UUID.randomUUID(), white, black, null);

        // Act
        boolean result = g.hasPlayer(blackId);

        // Assert
        assertTrue(result);
    }

    @Test
    void hasPlayer_noMatch_returnsFalse() {
        // Arrange
        GameSavePlayer white = mock(GameSavePlayer.class);
        when(white.id()).thenReturn(UUID.randomUUID());
        GameSavePlayer black = mock(GameSavePlayer.class);
        when(black.id()).thenReturn(UUID.randomUUID());
        Game g = makeGame(UUID.randomUUID(), white, black, null);
        UUID search = UUID.randomUUID();

        // Act
        boolean result = g.hasPlayer(search);

        // Assert
        assertFalse(result);
    }

    @Test
    void hasPlayer_nullArgument_returnsFalse() {
        // Arrange
        UUID whiteId = UUID.randomUUID();
        GameSavePlayer white = mock(GameSavePlayer.class);
        when(white.id()).thenReturn(whiteId);
        GameSavePlayer black = mock(GameSavePlayer.class);
        when(black.id()).thenReturn(UUID.randomUUID());
        Game g = makeGame(UUID.randomUUID(), white, black, null);

        // Act
        boolean result = g.hasPlayer(null);

        // Assert
        assertFalse(result);
    }

    @Test
    void tournamentId_valid_returnsId() {
        // Arrange
        Tournament t = mock(Tournament.class);
        when(t.id()).thenReturn(123);
        Game g = makeGame(UUID.randomUUID(), mock(GameSavePlayer.class), mock(GameSavePlayer.class), t);

        // Act
        int result = g.tournamentId();

        // Assert
        assertEquals(123, result);
    }

    @Test
    void tournamentId_nullTournament_throwsNullPointerException() {
        // Arrange
        Game g = makeGame(UUID.randomUUID(), mock(GameSavePlayer.class), mock(GameSavePlayer.class), null);

        // Act / Assert
        assertThrows(NullPointerException.class, g::tournamentId);
    }

}
