package pl.derleta.chess.repository.reference.achievement;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.reference.achievement.AchievementEntity;


@Repository
public interface AchievementRepository extends JpaRepository<AchievementEntity, Integer> {

}
