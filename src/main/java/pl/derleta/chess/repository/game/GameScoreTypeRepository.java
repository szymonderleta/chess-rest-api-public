package pl.derleta.chess.repository.game;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.dbenum.game.GameScoreTypeEntity;


@Repository
public interface GameScoreTypeRepository extends JpaRepository<GameScoreTypeEntity, Byte> {

}
