package pl.derleta.chess.repository.view;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.view.VAchievementProgressEntity;

import java.util.UUID;


@Repository
public interface VAchievementProgressRepository extends JpaRepository<VAchievementProgressEntity, UUID> {

}
