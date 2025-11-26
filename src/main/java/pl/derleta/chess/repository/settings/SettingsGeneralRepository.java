package pl.derleta.chess.repository.settings;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.settings.SettingsGeneralEntity;

import java.util.UUID;


@Repository
public interface SettingsGeneralRepository extends JpaRepository<SettingsGeneralEntity, UUID> {

}
