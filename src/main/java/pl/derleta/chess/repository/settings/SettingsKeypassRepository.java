package pl.derleta.chess.repository.settings;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.settings.SettingsKeypassEntity;

import java.util.List;
import java.util.UUID;


/**
 * Repository interface for managing `SettingsKeypassEntity` entities.
 * Extends the `JpaRepository` to provide CRUD operations and custom query methods.
 */
@Repository
public interface SettingsKeypassRepository extends JpaRepository<SettingsKeypassEntity, UUID> {

    /**
     * Retrieves a list of `SettingsKeypassEntity` objects associated with the specified game save ID.
     * The results are ordered in descending order by the keypass ID.
     *
     * @param gameSaveId the UUID of the game save to filter the entities by.
     * @return a list of `SettingsKeypassEntity` objects matching the specified game save ID.
     */
    @Query("""
            SELECT sk FROM SettingsKeypassEntity sk
            WHERE sk.gameSaveId = :gameSaveId
            ORDER BY sk.keypass.id DESC
            """)
    List<SettingsKeypassEntity> findByGameSaveId(@Param("gameSaveId") UUID gameSaveId);

}
