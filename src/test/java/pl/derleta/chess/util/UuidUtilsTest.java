package pl.derleta.chess.util;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


class UuidUtilsTest {

    @Test
    void generateUniqueUuids_returnsCorrectCount() {
        int count = 5;
        UUID excluded = UUID.randomUUID();

        List<UUID> uuids = UuidUtils.generateUniqueUuids(count, excluded);

        assertEquals(count, uuids.size());
    }

    @Test
    void generateUniqueUuids_excludesGivenUuid() {
        int count = 10;
        UUID excluded = UUID.randomUUID();

        List<UUID> uuids = UuidUtils.generateUniqueUuids(count, excluded);

        assertFalse(uuids.contains(excluded));
    }

    @Test
    void generateUniqueUuids_returnsUniqueUuids() {
        int count = 20;
        UUID excluded = UUID.randomUUID();

        List<UUID> uuids = UuidUtils.generateUniqueUuids(count, excluded);

        Set<UUID> uniqueSet = new HashSet<>(uuids);
        assertEquals(count, uniqueSet.size());
    }

    @Test
    void generateUniqueUuids_zeroCount_returnsEmptyList() {
        UUID excluded = UUID.randomUUID();

        List<UUID> uuids = UuidUtils.generateUniqueUuids(0, excluded);

        assertTrue(uuids.isEmpty());
    }
}
