package pl.derleta.chess.repository.reference;

import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.reference.TrophyEntity;

import java.util.List;

@Repository
public interface TrophyRepository extends JpaRepository<TrophyEntity, Integer> {

    @NonNull
    @QueryHints(@QueryHint(name = "org.hibernate.cacheable", value = "true"))
    List<TrophyEntity> findAll();

}
