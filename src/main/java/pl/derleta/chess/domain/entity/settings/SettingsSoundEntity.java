package pl.derleta.chess.domain.entity.settings;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import pl.derleta.chess.domain.entity.EntityData;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "settings_sound")
public class SettingsSoundEntity implements EntityData {

    @Id
    @Column(name = "game_save_id", nullable = false)
    private UUID id;

    @ColumnDefault("0")
    @Column(name = "muted")
    private Boolean muted;

    @ColumnDefault("100")
    @Column(name = "volume_master")
    private Integer volumeMaster;

    @ColumnDefault("100")
    @Column(name = "volume_music")
    private Integer volumeMusic;

    @Column(name = "volume_effects")
    private Integer volumeEffects;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "created_at", nullable = false)
    private Timestamp createdAt;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "updated_at", nullable = false)
    private Timestamp updatedAt;

}
