package pl.derleta.chess.repository.reference;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.reference.player.PlayerCpuEntity;


@Repository
public interface PlayerCpuRepository extends JpaRepository<PlayerCpuEntity, Long> {

}
