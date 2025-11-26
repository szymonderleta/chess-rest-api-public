package pl.derleta.chess.domain.response.profile;

import lombok.*;
import org.springframework.hateoas.RepresentationModel;
import pl.derleta.chess.domain.model.game.save.*;
import pl.derleta.chess.domain.model.view.VAchievementProgress;
import pl.derleta.chess.domain.model.view.VPlayerAwardTrophyStat;
import pl.derleta.chess.domain.response.Response;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public final class PlayerProfileDataResponse extends RepresentationModel<PlayerProfileDataResponse> implements Response {

    private GameSavePlayer player;
    private VAchievementProgress achievementProgress;
    private GameSaveRankingGlobal rankingGlobal;
    private GameSaveRankingSeason rankingSeason;
    private VPlayerAwardTrophyStat awardTrophyStat;
    private List<GameSaveTrophy> uniqueTrophies;
    private List<GameSaveAward> uniqueAwards;

}
