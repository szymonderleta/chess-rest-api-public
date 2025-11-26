package pl.derleta.chess.domain.raw;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SeasonGroupPlayerRawTest {

    @Test
    void constructor_requiredFields_setsDefaultsAndPreservesValues() {
        // Arrange
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        UUID gameSaveSeasonId = UUID.randomUUID();
        UUID seasonTournamentId = UUID.randomUUID();
        UUID seasonTournamentPhaseId = UUID.randomUUID();
        UUID seasonGroupPhaseId = UUID.randomUUID();
        UUID gameSavePlayerId = UUID.randomUUID();
        Long playerId = 123L;
        Integer position = 5;

        // Act
        SeasonGroupPlayerRaw raw = new SeasonGroupPlayerRaw(
                id,
                gameSaveId,
                gameSaveSeasonId,
                seasonTournamentId,
                seasonTournamentPhaseId,
                seasonGroupPhaseId,
                gameSavePlayerId,
                playerId,
                position
        );

        // Assert
        assertEquals(id, raw.id());
        assertEquals(gameSaveId, raw.gameSaveId());
        assertEquals(gameSaveSeasonId, raw.gameSaveSeasonId());
        assertEquals(seasonTournamentId, raw.seasonTournamentId());
        assertEquals(seasonTournamentPhaseId, raw.seasonTournamentPhaseId());
        assertEquals(seasonGroupPhaseId, raw.seasonGroupPhaseId());
        assertEquals(gameSavePlayerId, raw.gameSavePlayerId());
        assertEquals(playerId, raw.playerId());
        assertEquals(position, raw.position());

        assertEquals(Integer.valueOf(0), raw.points());
        assertEquals(Integer.valueOf(0), raw.wins());
        assertEquals(Integer.valueOf(0), raw.draws());
        assertEquals(Integer.valueOf(0), raw.loses());
        assertEquals(Integer.valueOf(0), raw.matches());
        assertEquals(Integer.valueOf(1), raw.pairId());

        assertNotNull(raw.createdAt());
        assertNotNull(raw.updatedAt());
        long now = System.currentTimeMillis();
        assertTrue(raw.createdAt().getTime() <= now);
        assertTrue(raw.updatedAt().getTime() <= now);
        assertTrue(Math.abs(raw.createdAt().getTime() - raw.updatedAt().getTime()) < 1000,
                "createdAt and updatedAt should be close in time");
    }

    @Test
    void constructor_nullIds_allowsNullsAndSetsDefaults() {
        // Arrange

        // Act
        SeasonGroupPlayerRaw raw = new SeasonGroupPlayerRaw(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );

        // Assert
        assertNull(raw.id());
        assertNull(raw.gameSaveId());
        assertNull(raw.gameSaveSeasonId());
        assertNull(raw.seasonTournamentId());
        assertNull(raw.seasonTournamentPhaseId());
        assertNull(raw.seasonGroupPhaseId());
        assertNull(raw.gameSavePlayerId());
        assertNull(raw.playerId());
        assertNull(raw.position());

        assertEquals(Integer.valueOf(0), raw.points());
        assertEquals(Integer.valueOf(0), raw.wins());
        assertEquals(Integer.valueOf(0), raw.draws());
        assertEquals(Integer.valueOf(0), raw.loses());
        assertEquals(Integer.valueOf(0), raw.matches());
        assertEquals(Integer.valueOf(1), raw.pairId());

        assertNotNull(raw.createdAt());
        assertNotNull(raw.updatedAt());
        assertTrue(raw.createdAt().getTime() <= System.currentTimeMillis());
        assertTrue(raw.updatedAt().getTime() <= System.currentTimeMillis());
    }

}
