package pl.derleta.chess.domain.model.profile;

import pl.derleta.chess.domain.model.game.save.*;
import pl.derleta.chess.domain.model.view.VAchievementProgress;
import pl.derleta.chess.domain.model.view.VPlayerAwardTrophyStat;
import pl.derleta.chess.domain.model.ModelData;

import java.util.List;

public record PlayerProfileData(
        GameSavePlayer player,
        VAchievementProgress achievementProgress,
        GameSaveRankingGlobal rankingGlobal,
        GameSaveRankingSeason rankingSeason,
        VPlayerAwardTrophyStat awardTrophyStat,
        List<GameSaveTrophy> uniqueTrophies,
        List<GameSaveAward> uniqueAwards
) implements ModelData {
}
