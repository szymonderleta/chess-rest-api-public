package pl.derleta.chess.domain.response.game.save;

import lombok.*;
import org.springframework.hateoas.RepresentationModel;
import pl.derleta.chess.domain.model.game.save.GameSaveAward;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.response.Response;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public final class GameSaveHistorySeasonResponse extends RepresentationModel<GameSaveHistorySeasonResponse> implements Response {

    private GameSaveRankingSeason rankingSeason;
    private List<GameSaveAward> awards;
    private List<GameSaveMedal> medals;
    private Integer totalGames;
    private Integer totalPrizes;

}
