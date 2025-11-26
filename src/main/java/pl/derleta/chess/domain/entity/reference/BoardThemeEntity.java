package pl.derleta.chess.domain.entity.reference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import pl.derleta.chess.domain.entity.EntityData;

@Getter
@Setter
@Entity
@Table(name = "ref_board_theme")
public class BoardThemeEntity implements EntityData {

    @Id
    @Column(name = "id", nullable = false)
    private Integer id;

    @Size(max = 50)
    @Column(name = "name", length = 50)
    private String name;

    @Size(max = 7)
    @Column(name = "white_field", length = 7)
    private String whiteField;

    @Size(max = 7)
    @Column(name = "white_field_selected", length = 7)
    private String whiteFieldSelected;

    @Size(max = 7)
    @Column(name = "white_field_possible", length = 7)
    private String whiteFieldPossible;

    @Size(max = 7)
    @Column(name = "white_field_last_move", length = 7)
    private String whiteFieldLastMove;

    @Size(max = 7)
    @Column(name = "white_field_best_move", length = 7)
    private String whiteFieldBestMove;

    @Size(max = 7)
    @Column(name = "black_field", length = 7)
    private String blackField;

    @Size(max = 7)
    @Column(name = "black_field_selected", length = 7)
    private String blackFieldSelected;

    @Size(max = 7)
    @Column(name = "black_field_possible", length = 7)
    private String blackFieldPossible;

    @Size(max = 7)
    @Column(name = "black_field_last_move", length = 7)
    private String blackFieldLastMove;

    @Size(max = 7)
    @Column(name = "black_field_best_move", length = 7)
    private String blackFieldBestMove;

    @Size(max = 7)
    @Column(name = "border_color", length = 7)
    private String borderColor;

    @Size(max = 20)
    @Column(name = "icons_catalog", length = 20)
    private String iconsCatalog;

}
