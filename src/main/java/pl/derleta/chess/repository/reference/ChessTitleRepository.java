package pl.derleta.chess.repository.reference;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.reference.ChessTitleEntity;


@Repository
public interface ChessTitleRepository extends JpaRepository<ChessTitleEntity, Integer> {

}
