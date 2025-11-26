package pl.derleta.chess.domain.model.game.save;

import org.junit.jupiter.api.Test;

import pl.derleta.chess.domain.model.reference.Ranking;
import pl.derleta.chess.domain.model.reference.Status;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class GameSaveSeasonTest {

    private GameSaveSeason makeSeason(UUID id, GameSave gameSave, Status status,
                                      Ranking ranking) {
        return new GameSaveSeason(id, gameSave, "s", status, 2025, ranking, null, null);
    }

    @Test
    void gameSaveId_valid_returnsUuid() {
        // Arrange
        UUID expected = UUID.randomUUID();
        GameSave gs = mock(GameSave.class);
        when(gs.id()).thenReturn(expected);
        GameSaveSeason season = makeSeason(UUID.randomUUID(), gs, mock(Status.class), mock(Ranking.class));

        // Act
        UUID result = season.gameSaveId();

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void gameSaveId_nullGameSave_throwsNullPointerException() {
        // Arrange
        GameSaveSeason season = makeSeason(UUID.randomUUID(), null, mock(Status.class), mock(Ranking.class));

        // Act / Assert
        assertThrows(NullPointerException.class, season::gameSaveId);
    }

    @Test
    void gameSavePlayerLongId_valid_returnsLong() {
        // Arrange
        Long expected = 42L;
        GameSave gs = mock(GameSave.class);
        when(gs.playerId()).thenReturn(expected);
        GameSaveSeason season = makeSeason(UUID.randomUUID(), gs, mock(Status.class), mock(Ranking.class));

        // Act
        Long result = season.gameSavePlayerLongId();

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void gameSavePlayerLongId_nullGameSave_throwsNullPointerException() {
        // Arrange
        GameSaveSeason season = makeSeason(UUID.randomUUID(), null, mock(Status.class), mock(Ranking.class));

        // Act / Assert
        assertThrows(NullPointerException.class, season::gameSavePlayerLongId);
    }

    @Test
    void gameSavePlayerUUID_valid_returnsUuid() {
        // Arrange
        UUID expected = UUID.randomUUID();
        GameSave gs = mock(GameSave.class);
        when(gs.gameSavePlayerId()).thenReturn(expected);
        GameSaveSeason season = makeSeason(UUID.randomUUID(), gs, mock(Status.class), mock(Ranking.class));

        // Act
        UUID result = season.gameSavePlayerUUID();

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void gameSavePlayerUUID_nullGameSave_throwsNullPointerException() {
        // Arrange
        GameSaveSeason season = makeSeason(UUID.randomUUID(), null, mock(Status.class), mock(Ranking.class));

        // Act / Assert
        assertThrows(NullPointerException.class, season::gameSavePlayerUUID);
    }

    @Test
    void rankingId_valid_returnsInteger() {
        // Arrange
        Integer expected = 7;
        Ranking ranking = mock(Ranking.class);
        when(ranking.id()).thenReturn(expected);
        GameSaveSeason season = makeSeason(UUID.randomUUID(), mock(GameSave.class), mock(Status.class), ranking);

        // Act
        Integer result = season.rankingId();

        // Assert
        assertEquals(expected, result);
    }

    @Test
    void rankingId_nullRanking_throwsNullPointerException() {
        // Arrange
        GameSaveSeason season = makeSeason(UUID.randomUUID(), mock(GameSave.class), mock(Status.class), null);

        // Act / Assert
        assertThrows(NullPointerException.class, season::rankingId);
    }
}