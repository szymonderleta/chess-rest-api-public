package pl.derleta.chess.factory;

import pl.derleta.chess.domain.model.profile.PlayerProfileData;

import java.util.List;

public class PlayerProfileDataTestFactory {

    public static PlayerProfileData createPlayerProfileData() {
        return new PlayerProfileData(
                PlayerTestFactory.createGameSavePlayerHuman(),
                AchievementTestFactory.createVAchievementProgress(),
                RankingTestFactory.createGameSaveRankingGlobal(),
                RankingTestFactory.createGameSaveRankingSeason(),
                ViewsTestFactory.createVPlayerAwardTrophyStat(),
                List.of(TrophyTestFactory.createGameSaveTrophy()),
                List.of(AwardTestFactory.createGameSaveAward())
        );
    }

}
