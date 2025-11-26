package pl.derleta.chess.repository.temp;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.temp.TempPlayerEntity;


@Repository
public interface TempPlayerRepository extends JpaRepository<TempPlayerEntity, Long> {

}
