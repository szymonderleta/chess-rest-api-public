package pl.derleta.chess.repository.game.save;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Repository
public interface GameSavePlayerRepository extends JpaRepository<GameSavePlayerEntity, UUID> {

    /**
     * Retrieves all GameSavePlayerEntity records associated with the specified game save ID.
     *
     * @param gameSaveId the unique identifier of the game save
     * @return a list of GameSavePlayerEntity objects associated with the given game save ID
     */
    @Query("""
                SELECT p FROM GameSavePlayerEntity p
                WHERE p.gameSaveId = :gameSaveId
            """)
    List<GameSavePlayerEntity> findAllByGameSaveId(@Param("gameSaveId") UUID gameSaveId);

    /**
     * Retrieves a specific GameSavePlayerEntity record based on the game save ID and player ID.
     *
     * @param gameSaveId       the unique identifier of the game save
     * @param gameSavePlayerId the unique identifier of the game save player
     * @return an Optional containing the GameSavePlayerEntity if found, or empty if not found
     */
    @Query("""
                SELECT gsp FROM GameSavePlayerEntity gsp
                WHERE gsp.gameSaveId = :gameSaveId
                AND gsp.id = :gameSavePlayerId
            """)
    Optional<GameSavePlayerEntity> findByGameSaveIdAndPlayerId(@Param("gameSaveId") UUID gameSaveId,
                                                               @Param("gameSavePlayerId") UUID gameSavePlayerId);
}
