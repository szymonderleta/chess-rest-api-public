package pl.derleta.chess.repository.view;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.view.VNationalityCountEntity;

import java.util.List;
import java.util.UUID;


@Repository
public interface VNationalityCountRepository extends JpaRepository<VNationalityCountEntity, Integer> {

    @Query("""
            SELECT nc FROM VNationalityCountEntity nc
            WHERE nc.gameSaveId = :gameSaveId
            """)
    List<VNationalityCountEntity> countForGameSaveId(@Param("gameSaveId") UUID gameSaveId);

}
