package pl.derleta.chess.util;

import java.util.*;


/**
 * Utility class for operations related to UUID generation and manipulation.
 * <p>
 * This class provides static methods to generate UUIDs while ensuring constraints such as uniqueness
 * and excluding specified UUIDs. It is not meant to be instantiated.
 */
public final class UuidUtils {

    private UuidUtils() {
    }

    /**
     * Generates a specified number of unique UUIDs, ensuring the provided UUID is excluded.
     *
     * @param count    the number of unique UUIDs to generate; must be greater than 0
     * @param excluded the UUID to exclude from the generated list; can be null
     * @return a list containing the generated unique UUIDs, excluding the specified UUID
     */
    public static List<UUID> generateUniqueUuids(int count, UUID excluded) {
        Set<UUID> uuids = new HashSet<>();
        while (uuids.size() < count) {
            UUID uuid = UUID.randomUUID();
            if (!uuid.equals(excluded)) {
                uuids.add(uuid);
            }
        }
        return new ArrayList<>(uuids);
    }

}
