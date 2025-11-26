package pl.derleta.chess.repository.game;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.game.GameScoreEntity;
import pl.derleta.chess.domain.entity.game.id.GameScoreId;


@Repository
public interface GameScoreRepository extends JpaRepository<GameScoreEntity, GameScoreId> {

}
