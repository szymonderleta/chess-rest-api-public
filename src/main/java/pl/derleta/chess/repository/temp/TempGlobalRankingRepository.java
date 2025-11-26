package pl.derleta.chess.repository.temp;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.temp.TempGlobalRankingEntity;


@Repository
public interface TempGlobalRankingRepository extends JpaRepository<TempGlobalRankingEntity, Long> {

}
