package pl.derleta.chess.domain.entity.game.save;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.SQLRestriction;
import pl.derleta.chess.domain.entity.EntityData;
import pl.derleta.chess.domain.entity.reference.ChessTitleEntity;
import pl.derleta.chess.domain.entity.reference.GenderEntity;
import pl.derleta.chess.domain.entity.reference.nationality.NationalityEntity;
import pl.derleta.chess.domain.entity.reference.player.PlayerCpuEntity;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Getter
@Setter
@Entity
@Table(name = "game_save_player")
public class GameSavePlayerEntity implements EntityData {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @Column(name = "game_save_id", nullable = false)
    private UUID gameSaveId;

    @NotNull
    @Column(name = "player_id", nullable = false)
    private Long playerId;

    @Size(max = 50)
    @Column(name = "first_name", length = 50)
    private String firstName;

    @Size(max = 50)
    @Column(name = "last_name", length = 50)
    private String lastName;

    @Size(max = 50)
    @Column(name = "nick_name", length = 50)
    private String nickName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gender_id")
    private GenderEntity gender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nationality_id")
    private NationalityEntity nationality;

    @Column(name = "birth_date")
    private Date birthDate;

    @Column(name = "game_age")
    private Integer gameAge;

    @ColumnDefault("0")
    @Column(name = "is_human")
    private Boolean isHuman;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", insertable = false, updatable = false)
    @SQLRestriction("is_human = false")
    private PlayerCpuEntity cpu;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "game_save_chess_title",
            joinColumns = {
                    @JoinColumn(name = "game_save_id", referencedColumnName = "game_save_id"),
                    @JoinColumn(name = "player_id", referencedColumnName = "player_id")
            },
            inverseJoinColumns = @JoinColumn(name = "chess_title_id")
    )
    private List<ChessTitleEntity> titles = new ArrayList<>();

    @OneToOne(mappedBy = "gameSavePlayer")
    private GameSaveRankingGlobalEntity rankingGlobal;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "created_at", nullable = false)
    private Timestamp createdAt;

    @NotNull
    @ColumnDefault("current_timestamp()")
    @Column(name = "updated_at", nullable = false)
    private Timestamp updatedAt;

}
