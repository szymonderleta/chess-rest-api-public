package pl.derleta.chess.repository.view;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.view.VPlayerAwardTrophyStatEntity;
import pl.derleta.chess.domain.entity.view.id.VPlayerAwardTrophyStatId;


@Repository
public interface VPlayerAwardTrophyStatRepository extends JpaRepository<VPlayerAwardTrophyStatEntity, VPlayerAwardTrophyStatId> {

}
