package pl.derleta.chess.repository.reference.achievement;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.reference.achievement.AchievementTypeEntity;


/**
 * Repository interface for managing persistence operations on AchievementTypeEntity.
 * Provides CRUD operations and query execution capabilities for records in the
 * "ref_achievement_type" database table.
 * <p>
 * Extends JpaRepository to leverage Spring Data JPA functionalities for
 * simplifying database access and handling AchievementTypeEntity objects.
 */
@Repository
public interface AchievementTypeRepository extends JpaRepository<AchievementTypeEntity, Integer> {

}
