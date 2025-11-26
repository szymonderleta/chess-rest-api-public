package pl.derleta.chess.domain.entity.settings;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import pl.derleta.chess.domain.entity.EntityData;
import pl.derleta.chess.domain.entity.reference.DifficultyEntity;

import java.sql.Timestamp;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "settings_general")
public class SettingsGeneralEntity implements EntityData {

    @Id
    @Column(name = "game_save_id", nullable = false)
    private UUID id;

    @ColumnDefault("0")
    @Column(name = "auto_promotion_queen")
    private Boolean autoPromotionQueen;

    @ManyToOne(fetch = FetchType.LAZY)
    @ColumnDefault("2")
    @JoinColumn(name = "difficulty_id")
    private DifficultyEntity difficulty;

    @ColumnDefault("0")
    @Column(name = "bonus_content")
    private Boolean bonusContent;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "created_at", nullable = false)
    private Timestamp createdAt;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "updated_at", nullable = false)
    private Timestamp updatedAt;

}
