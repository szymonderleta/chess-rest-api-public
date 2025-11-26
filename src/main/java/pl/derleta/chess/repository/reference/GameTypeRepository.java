package pl.derleta.chess.repository.reference;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.reference.GameTypeEntity;


@Repository
public interface GameTypeRepository extends JpaRepository<GameTypeEntity, Integer> {

}
