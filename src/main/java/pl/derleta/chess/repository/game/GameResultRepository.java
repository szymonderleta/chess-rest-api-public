package pl.derleta.chess.repository.game;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.dbenum.game.GameResultEntity;


@Repository
public interface GameResultRepository extends JpaRepository<GameResultEntity, Byte> {

}
