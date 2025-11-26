package pl.derleta.chess.repository.temp;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.temp.TempChessTitleEntity;

import java.util.UUID;


@Repository
public interface TempChessTitleRepository extends JpaRepository<TempChessTitleEntity, UUID> {

}
