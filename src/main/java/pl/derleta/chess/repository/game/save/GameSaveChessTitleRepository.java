package pl.derleta.chess.repository.game.save;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.game.save.GameSaveChessTitleEntity;

import java.util.UUID;


@Repository
public interface GameSaveChessTitleRepository extends JpaRepository<GameSaveChessTitleEntity, UUID> {

}
