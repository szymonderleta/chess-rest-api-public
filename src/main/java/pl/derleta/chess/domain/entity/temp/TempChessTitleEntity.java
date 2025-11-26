package pl.derleta.chess.domain.entity.temp;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import pl.derleta.chess.domain.entity.EntityData;
import pl.derleta.chess.domain.entity.reference.ChessTitleEntity;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "temp_chess_title")
public class TempChessTitleEntity implements EntityData {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @NotNull
    @Column(name = "player_id", nullable = false)
    private Long playerId;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "chess_title_id", referencedColumnName = "id", nullable = false)
    private ChessTitleEntity chessTitle;

}
