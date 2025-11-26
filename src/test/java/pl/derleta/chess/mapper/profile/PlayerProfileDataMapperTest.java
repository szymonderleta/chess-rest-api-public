package pl.derleta.chess.mapper.profile;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.model.profile.PlayerProfileData;
import pl.derleta.chess.domain.response.profile.PlayerProfileDataResponse;
import pl.derleta.chess.factory.PlayerProfileDataTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ActiveProfiles("test")
@SpringBootTest
class PlayerProfileDataMapperTest {

    @Autowired
    PlayerProfileDataMapper mapper;

    @Test
    @Transactional
    void toResponse_validEntity_returnsResponseObject() {
        // Arrange
        PlayerProfileData data = PlayerProfileDataTestFactory.createPlayerProfileData();

        // Act
        PlayerProfileDataResponse result = mapper.toResponse(data);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(response -> {
                    assertThat(response.getPlayer())
                            .isNotNull()
                            .satisfies(player -> {
                                assertThat(player.id()).isEqualTo(data.player().id());
                                assertThat(player.gameSaveId()).isEqualTo(data.player().gameSaveId());
                                assertThat(player.playerId()).isEqualTo(data.player().playerId());
                                assertThat(player.firstName()).isEqualTo(data.player().firstName());
                                assertThat(player.lastName()).isEqualTo(data.player().lastName());
                                assertThat(player.nickName()).isEqualTo(data.player().nickName());
                                assertThat(player.birthDate()).isEqualTo(data.player().birthDate());
                                assertThat(player.gender()).isEqualTo(data.player().gender());
                                assertThat(player.nationality()).isEqualTo(data.player().nationality());
                                assertThat(player.birthDate()).isEqualTo(data.player().birthDate());
                                assertThat(player.gameAge()).isEqualTo(data.player().gameAge());
                                assertThat(player.isHuman()).isEqualTo(data.player().isHuman());
                                assertThat(player.titles()).isEqualTo(data.player().titles());
                                assertThat(player.rankingGlobal()).isEqualTo(data.player().rankingGlobal());
                                assertThat(player.createdAt()).isEqualTo(data.player().createdAt());
                                assertThat(player.updatedAt()).isEqualTo(data.player().updatedAt());
                            });
                    assertThat(response.getAchievementProgress())
                            .isNotNull()
                            .satisfies(achievement -> {
                                assertThat(achievement.gameSaveId()).isEqualTo(data.achievementProgress().gameSaveId());
                                assertThat(achievement.totalPoints()).isEqualTo(data.achievementProgress().totalPoints());
                                assertThat(achievement.totalAchievements()).isEqualTo(data.achievementProgress().totalAchievements());
                                assertThat(achievement.calculatedProgress()).isEqualTo(data.achievementProgress().calculatedProgress());
                            });
                    assertThat(response.getRankingGlobal())
                            .isNotNull()
                            .satisfies(ranking -> {
                                assertThat(ranking.id()).isEqualTo(data.rankingGlobal().id());
                                assertThat(ranking.gameSaveId()).isEqualTo(data.rankingGlobal().gameSaveId());
                                assertThat(ranking.gameSavePlayer()).isEqualTo(data.rankingGlobal().gameSavePlayer());
                                assertThat(ranking.position()).isEqualTo(data.rankingGlobal().position());
                                assertThat(ranking.difference()).isEqualTo(data.rankingGlobal().difference());
                                assertThat(ranking.points()).isEqualTo(data.rankingGlobal().points());
                                assertThat(ranking.actualWinInRow()).isEqualTo(data.rankingGlobal().actualWinInRow());
                                assertThat(ranking.bestWinInRow()).isEqualTo(data.rankingGlobal().bestWinInRow());
                                assertThat(ranking.winRatio()).isEqualTo(data.rankingGlobal().winRatio());
                                assertThat(ranking.wins()).isEqualTo(data.rankingGlobal().wins());
                                assertThat(ranking.draws()).isEqualTo(data.rankingGlobal().draws());
                                assertThat(ranking.loses()).isEqualTo(data.rankingGlobal().loses());
                                assertThat(ranking.createdAt()).isEqualTo(data.rankingGlobal().createdAt());
                                assertThat(ranking.updatedAt()).isEqualTo(data.rankingGlobal().updatedAt());
                            });
                    assertThat(response.getRankingSeason())
                            .isNotNull()
                            .satisfies(ranking -> {
                                assertThat(ranking.id()).isEqualTo(data.rankingSeason().id());
                                assertThat(ranking.gameSaveId()).isEqualTo(data.rankingSeason().gameSaveId());
                                assertThat(ranking.rankingId()).isEqualTo(data.rankingSeason().rankingId());
                                assertThat(ranking.gameSavePlayer()).isEqualTo(data.rankingSeason().gameSavePlayer());
                                assertThat(ranking.position()).isEqualTo(data.rankingSeason().position());
                                assertThat(ranking.difference()).isEqualTo(data.rankingSeason().difference());
                                assertThat(ranking.points()).isEqualTo(data.rankingSeason().points());
                                assertThat(ranking.actualWinInRow()).isEqualTo(data.rankingSeason().actualWinInRow());
                                assertThat(ranking.bestWinInRow()).isEqualTo(data.rankingSeason().bestWinInRow());
                                assertThat(ranking.winRatio()).isEqualTo(data.rankingSeason().winRatio());
                                assertThat(ranking.wins()).isEqualTo(data.rankingSeason().wins());
                                assertThat(ranking.draws()).isEqualTo(data.rankingSeason().draws());
                                assertThat(ranking.loses()).isEqualTo(data.rankingSeason().loses());
                                assertThat(ranking.createdAt()).isEqualTo(data.rankingSeason().createdAt());
                                assertThat(ranking.updatedAt()).isEqualTo(data.rankingSeason().updatedAt());
                            });
                    assertThat(response.getAwardTrophyStat())
                            .isNotNull()
                            .satisfies(stat -> {
                                assertThat(stat.gameSaveId()).isEqualTo(data.awardTrophyStat().gameSaveId());
                                assertThat(stat.seasonId()).isEqualTo(data.awardTrophyStat().seasonId());
                                assertThat(stat.playerId()).isEqualTo(data.awardTrophyStat().playerId());
                                assertThat(stat.totalAwards()).isEqualTo(data.awardTrophyStat().totalAwards());
                                assertThat(stat.seasonAwards()).isEqualTo(data.awardTrophyStat().seasonAwards());
                                assertThat(stat.totalTrophies()).isEqualTo(data.awardTrophyStat().totalTrophies());
                                assertThat(stat.seasonTrophies()).isEqualTo(data.awardTrophyStat().seasonTrophies());
                            });
                    assertThat(response.getUniqueTrophies())
                            .isNotNull()
                            .isEqualTo(data.uniqueTrophies());
                    assertThat(response.getUniqueAwards())
                            .isNotNull()
                            .isEqualTo(data.uniqueAwards());
                });
    }

}
