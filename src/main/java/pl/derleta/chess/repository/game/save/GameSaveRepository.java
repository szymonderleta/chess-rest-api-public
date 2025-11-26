package pl.derleta.chess.repository.game.save;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.game.save.GameSaveEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


/**
 * Repository interface for managing persistence operations on GameSaveEntity.
 * Extends JpaRepository to provide basic CRUD operations and custom query capabilities.
 * This repository is responsible for interacting with the database layer,
 * specifically managing game save data for players.
 */
@Repository
public interface GameSaveRepository extends JpaRepository<GameSaveEntity, UUID> {

    /**
     * Retrieves the most recently updated GameSaveEntity for the specified player ID.
     * The retrieval is based on the `updatedAt` timestamp in descending order, ensuring
     * that the latest save is returned if available.
     *
     * @param playerId the ID of the player for whom the game save is being retrieved; must not be null
     * @return an Optional containing the latest GameSaveEntity if found, or an empty Optional if no matching save exists
     */
    @Query("""
            SELECT gs FROM GameSaveEntity gs
            WHERE gs.playerId = :playerId
            ORDER BY gs.updatedAt DESC LIMIT 1
            """)
    Optional<GameSaveEntity> findFirstByPlayerIdOrderByUpdatedAtDesc(@Param("playerId") Long playerId);

    /**
     * Retrieves all GameSaveEntity records associated with the specified player ID,
     * sorted by the `updatedAt` timestamp in descending order. This method is used
     * to fetch all game saves for a player, ensuring the most recently updated saves
     * are prioritized in the list.
     *
     * @param playerId the ID of the player for whom the game saves are to be retrieved; must not be null
     * @return a list of GameSaveEntity records belonging to the specified player, ordered by `updatedAt` descending
     */
    @Query("""
                        SELECT gs FROM GameSaveEntity gs
                        WHERE gs.playerId = :playerId
                        ORDER BY gs.updatedAt DESC
            """)
    List<GameSaveEntity> findAllByPlayerIdOrderByUpdatedAtDesc(@Param("playerId") Long playerId);

}
