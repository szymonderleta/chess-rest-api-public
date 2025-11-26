package pl.derleta.chess.repository.reference;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.reference.tournament.TournamentEntity;


@Repository
public interface TournamentRepository extends JpaRepository<TournamentEntity, Integer> {

}
