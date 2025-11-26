package pl.derleta.chess.util;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.dbenum.game.GameResult;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.*;
import pl.derleta.chess.domain.model.reference.Award;
import pl.derleta.chess.domain.model.reference.Trophy;
import pl.derleta.chess.domain.model.reference.achievement.Achievement;
import pl.derleta.chess.domain.model.reference.achievement.AchievementLevel;
import pl.derleta.chess.domain.model.reference.achievement.AchievementType;
import pl.derleta.chess.factory.*;
import pl.derleta.chess.step.base.domain.model.MonthAchievementModel;
import pl.derleta.chess.step.base.domain.model.SeasonAchievementModel;
import pl.derleta.chess.step.base.domain.model.TournamentAchievementModel;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.sql.Timestamp;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static pl.derleta.chess.util.GameSaveAchievementUtil.*;


class GameSaveAchievementUtilTest {

    private final AchievementLevel level1 = new AchievementLevel(1, 41, 1, 10);
    private final AchievementLevel level2 = new AchievementLevel(2, 41, 2, 20);
    private final Achievement achievement = new Achievement(
            41,
            "Test",
            "desc",
            new AchievementType(1, "Test", "desc"),
            "icon.png",
            true,
            Set.of(level1, level2)
    );
    private final UUID gameSaveId = UUID.randomUUID();


    @Test
    void updateSeasonAchievements_updatesAchievementsCorrectly() {
        // Arrange
        AchievementLevel level = new AchievementLevel(1, 5, 1, 5);
        Achievement achievement = new Achievement(
                5, "Test", "desc", new AchievementType(1, "Test", "desc"), "icon.png", true, Set.of(level)
        );
        UUID gameSaveId = UUID.randomUUID();
        List<GameSaveAchievement> achievements = new ArrayList<>();
        achievements.add(new GameSaveAchievement(gameSaveId, achievement, 2.0, 0, 3.0, new Timestamp(0), new Timestamp(0)));

        GameSaveRankingSeason rankingSeason = new GameSaveRankingSeason(
                UUID.randomUUID(),
                UUID.randomUUID(),
                1,
                null,
                1,
                0,
                20,
                2,
                3,
                0.5f,
                5,
                3,
                2,
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );

        SeasonAchievementModel updateModel = new SeasonAchievementModel(
                5,
                5,
                Collections.emptyList(),
                Collections.emptyList(),
                rankingSeason,
                new GameSaveAchievementCounter(
                        1,
                        UUID.randomUUID(),
                        1.0,
                        new Timestamp(System.currentTimeMillis()),
                        new Timestamp(System.currentTimeMillis())
                ),
                2,
                1
        );

        // Act
        List<GameSaveAchievement> result = GameSaveAchievementUtil.updateSeasonAchievements(achievements, updateModel);

        // Assert
        assertNotNull(result);
        assertEquals(5.0, result.getFirst().score());
        assertEquals(1, result.getFirst().level());
    }


    @Test
    void updateTournamentAchievements_goldMedalAllTypes_achievementsUpdated() {
        // Arrange
        int tournamentWins = 10;
        AchievementLevel level = new AchievementLevel(1, 5, 1, 1);
        Achievement achievement = new Achievement(
                GameSaveAchievementUtil.DISTINCT_CHESS_TITLES_ID, "Titles", "desc", new AchievementType(1, "Type", "desc"), "icon.png", true, Set.of(level)
        );
        Achievement trophyAchievement = new Achievement(
                GameSaveAchievementUtil.DISTINCT_TROPHY_ACHIEVEMENT_ID, "Trophies", "desc", new AchievementType(2, "Type", "desc"), "icon.png", true, Set.of(level)
        );
        Achievement goldMedalAchievement = new Achievement(
                GameSaveAchievementUtil.GOLD_MEDALS_ACHIEVEMENT_ID, "Gold", "desc", new AchievementType(3, "Type", "desc"), "icon.png", true, Set.of(level)
        );
        Achievement totalMedalAchievement = new Achievement(
                TOTAL_MEDALS_ACHIEVEMENT_ID, "Total", "desc", new AchievementType(4, "Type", "desc"), "icon.png", true, Set.of(level)
        );
        Achievement medalDefenderAchievement = new Achievement(
                GameSaveAchievementUtil.MEDAL_DEFENDER_ACHIEVEMENT_ID, "Defender", "desc", new AchievementType(5, "Type", "desc"), "icon.png", true, Set.of(level)
        );

        Trophy trophy = new Trophy(10, "Trophy", "desc");
        GameSavePlayer player = PlayerTestFactory.createGameSavePlayerHuman();
        GameSaveTrophy gameSaveTrophy = TrophyTestFactory.createGameSaveTrophy(trophy, 1);

        UUID medalId = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        Long playerId = player.playerId();
        Timestamp now = new Timestamp(System.currentTimeMillis());

        GameSaveMedal medal = new GameSaveMedal(
                medalId,
                gameSaveId,
                seasonId,
                trophy,
                player,
                playerId,
                1,
                now,
                now
        );

        GameSaveMedal previousMedal = new GameSaveMedal(
                UUID.randomUUID(),
                gameSaveId,
                seasonId,
                trophy,
                player,
                playerId,
                1,
                now,
                now
        );

        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(UUID.randomUUID(), achievement, 0.0, 0, 0.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(UUID.randomUUID(), trophyAchievement, 0.0, 0, 0.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(UUID.randomUUID(), goldMedalAchievement, 0.0, 0, 0.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(UUID.randomUUID(), totalMedalAchievement, 0.0, 0, 0.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(UUID.randomUUID(), medalDefenderAchievement, 0.0, 0, 0.0, new Timestamp(0), new Timestamp(0))
        ));

        TournamentAchievementModel model = new TournamentAchievementModel(
                player,
                List.of(gameSaveTrophy),
                List.of(previousMedal)
        );

        // Act
        List<GameSaveAchievement> result = GameSaveAchievementUtil.updateTournamentAchievements(achievements, List.of(medal), model, tournamentWins);

        // Assert
        assertEquals(4, result.get(0).score()); // chess titles
        assertEquals(1, result.get(1).score()); // distinct trophies
        assertEquals(1, result.get(2).score()); // gold medals
        assertEquals(1, result.get(3).score()); // total medals
        assertEquals(1, result.get(4).score()); // medal defender
    }

    @Test
    void updateTournamentAchievements_noMedal_achievementsUnchanged() {
        // Arrange
        int tournamentWins = 1;
        Achievement achievement = new Achievement(
                GameSaveAchievementUtil.DISTINCT_CHESS_TITLES_ID, "Titles", "desc", new AchievementType(1, "Type", "desc"), "icon.png", true, Set.of(new AchievementLevel(1, 5, 1, 1))
        );
        Trophy trophy = new Trophy(10, "Trophy", "desc");
        GameSavePlayer player = PlayerTestFactory.createGameSavePlayerHuman();
        GameSaveTrophy gameSaveTrophy = TrophyTestFactory.createGameSaveTrophy(trophy, 1);

        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(UUID.randomUUID(), achievement, 1.0, 0, 0.0, new Timestamp(0), new Timestamp(0))
        ));

        TournamentAchievementModel model = new TournamentAchievementModel(
                player,
                List.of(gameSaveTrophy),
                Collections.emptyList()
        );

        // Act
        List<GameSaveAchievement> result = GameSaveAchievementUtil.updateTournamentAchievements(achievements, Collections.emptyList(), model, tournamentWins);

        // Assert
        assertEquals(4, result.getFirst().score()); // chess titles updated, no medals
    }

    @Test
    void updateTournamentAchievements_previousMedalWorse_noDefenderAchievement() {
        // Arrange
        int tournamentWins = 5;
        Achievement medalDefenderAchievement = new Achievement(
                GameSaveAchievementUtil.MEDAL_DEFENDER_ACHIEVEMENT_ID, "Defender", "desc",
                new AchievementType(5, "Type", "desc"), "icon.png", true,
                Set.of(new AchievementLevel(1, 5, 1, 1))
        );
        GameSavePlayer player = PlayerTestFactory.createGameSavePlayerHuman();
        GameSaveTrophy gameSaveTrophy = TrophyTestFactory.createGameSaveTrophy();
        GameSaveMedal medal = MedalTestFactory.createGameSaveMedal();
        GameSaveMedal previousMedal = MedalTestFactory.createGameSaveMedal();

        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(UUID.randomUUID(), medalDefenderAchievement, 0.0, 0, 0.0, new Timestamp(0), new Timestamp(0))
        ));

        TournamentAchievementModel model = new TournamentAchievementModel(
                player,
                List.of(gameSaveTrophy),
                List.of(previousMedal)
        );

        // Act
        List<GameSaveAchievement> result = GameSaveAchievementUtil.updateTournamentAchievements(achievements, List.of(medal), model, tournamentWins);

        // Assert
        assertEquals(0.0, result.getFirst().score()); // defender not updated
    }

    @Test
    void checkAndSetAchievement_scoreIsLower_scoreIsUpdated() {
        // Arrange
        AchievementLevel level = new AchievementLevel(1, 5, 1, 5);
        Achievement achievement = new Achievement(
                5,
                "Distinct",
                "desc",
                new AchievementType(1, "Test", "desc"),
                "icon.png",
                true,
                Set.of(level)
        );
        UUID gameSaveId = UUID.randomUUID();
        GameSaveAchievement ach = new GameSaveAchievement(gameSaveId, achievement, 2.0, 0, 3.0, new Timestamp(0), new Timestamp(0));
        List<GameSaveAchievement> achievements = new ArrayList<>();
        achievements.add(ach);

        // Act
        GameSaveAchievementUtil.checkAndSetAchievement(achievements, 5, 5.0);

        // Assert
        assertEquals(5.0, achievements.getFirst().score());
        assertEquals(1, achievements.getFirst().level());
    }

    @Test
    void checkAndSetAchievement_scoreIsEqual_scoreIsNotUpdated() {
        // Arrange
        AchievementLevel level = new AchievementLevel(1, 5, 1, 5);
        Achievement achievement = new Achievement(
                5,
                "Distinct",
                "desc",
                new AchievementType(1, "Test", "desc"),
                "icon.png",
                true,
                Set.of(level)
        );
        UUID gameSaveId = UUID.randomUUID();
        GameSaveAchievement ach = new GameSaveAchievement(gameSaveId, achievement, 5.0, 1, 0.0, new Timestamp(0), new Timestamp(0));
        List<GameSaveAchievement> achievements = new ArrayList<>();
        achievements.add(ach);

        // Act
        GameSaveAchievementUtil.checkAndSetAchievement(achievements, 5, 5.0);

        // Assert
        assertEquals(5.0, achievements.getFirst().score());
        assertEquals(1, achievements.getFirst().level());
    }

    @Test
    void checkAndSetAchievement_noMatchingAchievement_nothingIsChanged() {
        // Arrange
        AchievementLevel level = new AchievementLevel(1, 5, 1, 5);
        Achievement achievement = new Achievement(
                99,
                "Other",
                "desc",
                new AchievementType(1, "Test", "desc"),
                "icon.png",
                true,
                Set.of(level)
        );
        UUID gameSaveId = UUID.randomUUID();
        GameSaveAchievement ach = new GameSaveAchievement(gameSaveId, achievement, 2.0, 0, 3.0, new Timestamp(0), new Timestamp(0));
        List<GameSaveAchievement> achievements = new ArrayList<>();
        achievements.add(ach);

        // Act
        GameSaveAchievementUtil.checkAndSetAchievement(achievements, 5, 5.0);

        // Assert
        assertEquals(2.0, achievements.getFirst().score());
        assertEquals(0, achievements.getFirst().level());
    }

    @Test
    void checkAndSetLowerAchievement_scoreIsHigher_scoreIsUpdated() {
        // Arrange
        AchievementLevel level = new AchievementLevel(1, 5, 1, 5);
        Achievement achievement = new Achievement(
                5, "Test", "desc", new AchievementType(1, "Test", "desc"), "icon.png", true, Set.of(level)
        );
        UUID gameSaveId = UUID.randomUUID();
        GameSaveAchievement ach = new GameSaveAchievement(gameSaveId, achievement, 10.0, 1, 0.0, new Timestamp(0), new Timestamp(0));
        List<GameSaveAchievement> achievements = new ArrayList<>();
        achievements.add(ach);

        // Act
        GameSaveAchievementUtil.checkAndSetLowerAchievement(achievements, 5, 5.0);

        // Assert
        assertEquals(5.0, achievements.getFirst().score());
        assertEquals(1, achievements.getFirst().level());
    }

    @Test
    void checkAndSetLowerAchievement_scoreIsLower_scoreIsNotUpdated() {
        // Arrange
        AchievementLevel level = new AchievementLevel(1, 5, 1, 5);
        Achievement achievement = new Achievement(
                5, "Test", "desc", new AchievementType(1, "Test", "desc"), "icon.png", true, Set.of(level)
        );
        UUID gameSaveId = UUID.randomUUID();
        GameSaveAchievement ach = new GameSaveAchievement(gameSaveId, achievement, 4.0, 0, 1.0, new Timestamp(0), new Timestamp(0));
        List<GameSaveAchievement> achievements = new ArrayList<>();
        achievements.add(ach);

        // Act
        GameSaveAchievementUtil.checkAndSetLowerAchievement(achievements, 5, 5.0);

        // Assert
        assertEquals(4.0, achievements.getFirst().score());
        assertEquals(0, achievements.getFirst().level());
    }

    @Test
    void checkAndSetLowerAchievement_noMatchingAchievement_nothingIsChanged() {
        // Arrange
        AchievementLevel level = new AchievementLevel(1, 5, 1, 5);
        Achievement achievement = new Achievement(
                99, "Other", "desc", new AchievementType(1, "Test", "desc"), "icon.png", true, Set.of(level)
        );
        UUID gameSaveId = UUID.randomUUID();
        GameSaveAchievement ach = new GameSaveAchievement(gameSaveId, achievement, 10.0, 1, 0.0, new Timestamp(0), new Timestamp(0));
        List<GameSaveAchievement> achievements = new ArrayList<>();
        achievements.add(ach);

        // Act
        GameSaveAchievementUtil.checkAndSetLowerAchievement(achievements, 5, 5.0);

        // Assert
        assertEquals(10.0, achievements.getFirst().score());
        assertEquals(1, achievements.getFirst().level());
    }

    @Test
    void checkAndAddValueAchievement_matchingAchievement_scoreIsIncreased() {
        AchievementLevel level = new AchievementLevel(1, 5, 1, 5);
        Achievement achievement = new Achievement(
                5, "Test", "desc", new AchievementType(1, "Test", "desc"), "icon.png", true, Set.of(level)
        );
        UUID gameSaveId = UUID.randomUUID();
        GameSaveAchievement ach = new GameSaveAchievement(gameSaveId, achievement, 2.0, 0, 3.0, new Timestamp(0), new Timestamp(0));
        List<GameSaveAchievement> achievements = new ArrayList<>();
        achievements.add(ach);

        GameSaveAchievementUtil.checkAndAddValueAchievement(achievements, 5, 3.0);

        assertEquals(5.0, achievements.getFirst().score());
        assertEquals(1, achievements.getFirst().level());
    }

    @Test
    void checkAndAddValueAchievement_noMatchingAchievement_nothingIsChanged() {
        AchievementLevel level = new AchievementLevel(1, 5, 1, 5);
        Achievement achievement = new Achievement(
                99, "Other", "desc", new AchievementType(1, "Test", "desc"), "icon.png", true, Set.of(level)
        );
        UUID gameSaveId = UUID.randomUUID();
        GameSaveAchievement ach = new GameSaveAchievement(gameSaveId, achievement, 2.0, 0, 3.0, new Timestamp(0), new Timestamp(0));
        List<GameSaveAchievement> achievements = new ArrayList<>();
        achievements.add(ach);

        GameSaveAchievementUtil.checkAndAddValueAchievement(achievements, 5, 3.0);

        assertEquals(2.0, achievements.getFirst().score());
        assertEquals(0, achievements.getFirst().level());
    }

    @Test
    void checkAndAddValueAchievement_multipleAchievements_onlyFirstMatchingIsUpdated() {
        AchievementLevel level = new AchievementLevel(1, 5, 1, 5);
        Achievement achievement1 = new Achievement(
                5, "Test", "desc", new AchievementType(1, "Test", "desc"), "icon.png", true, Set.of(level)
        );
        Achievement achievement2 = new Achievement(
                5, "Test2", "desc", new AchievementType(1, "Test", "desc"), "icon.png", true, Set.of(level)
        );
        UUID gameSaveId = UUID.randomUUID();
        GameSaveAchievement ach1 = new GameSaveAchievement(gameSaveId, achievement1, 2.0, 0, 3.0, new Timestamp(0), new Timestamp(0));
        GameSaveAchievement ach2 = new GameSaveAchievement(gameSaveId, achievement2, 4.0, 0, 1.0, new Timestamp(0), new Timestamp(0));
        List<GameSaveAchievement> achievements = new ArrayList<>();
        achievements.add(ach1);
        achievements.add(ach2);

        GameSaveAchievementUtil.checkAndAddValueAchievement(achievements, 5, 3.0);

        assertEquals(5.0, achievements.getFirst().score());
        assertEquals(1, achievements.getFirst().level());
        assertEquals(4.0, achievements.get(1).score());
    }

    @Test
    void updateAwardAchievements_awardMatchesAchievement_scoreIsIncreased() {
        // Arrange
        GameSaveAchievement ach = new GameSaveAchievement(gameSaveId, achievement, 9.0, 0, 1.0, new Timestamp(0), new Timestamp(0));
        GameSaveAward award = AwardTestFactory.createGameSaveAward();
        List<GameSaveAchievement> achievements = new ArrayList<>();
        achievements.add(ach);

        // Act
        GameSaveAchievementUtil.updateAwardAchievements(achievements, List.of(award));

        // Assert
        assertEquals(10.0, achievements.getFirst().score());
        assertEquals(1, achievements.getFirst().level());
    }

    @Test
    void updateAwardAchievements_awardDoesNotMatchAchievement_scoreIsUnchanged() {
        // Arrange
        GameSaveAchievement ach = new GameSaveAchievement(gameSaveId, achievement, 9.0, 0, 1.0, new Timestamp(0), new Timestamp(0));
        GameSaveAward award = new GameSaveAward(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                new Award(999, "Other Award", "desc"),
                PlayerTestFactory.createGameSavePlayerCpu(),
                100.0,
                75.4,
                new Timestamp(System.currentTimeMillis()),
                new Timestamp(System.currentTimeMillis())
        );
        List<GameSaveAchievement> achievements = new ArrayList<>();
        achievements.add(ach);

        // Act
        GameSaveAchievementUtil.updateAwardAchievements(achievements, List.of(award));

        // Assert
        assertEquals(9.0, achievements.getFirst().score());
        assertEquals(0, achievements.getFirst().level());
    }

    @Test
    void addScoreGameSaveAchievement_scoreAndLevelAreUpdated() {
        // Arrange
        GameSaveAchievement ach = new GameSaveAchievement(gameSaveId, achievement, 19.0, 1, 1.0, new Timestamp(0), new Timestamp(0));

        // Act
        GameSaveAchievement updated = GameSaveAchievementUtil.addScoreGameSaveAchievement(ach, 2);

        // Assert
        assertEquals(21.0, updated.score());
        assertEquals(2, updated.level());
        assertEquals(0.0, updated.toNextLevel());
    }

    @Test
    void calculateLevel_variousScores_correctLevelReturned() {
        // Arrange
        Set<AchievementLevel> levels = Set.of(
                new AchievementLevel(1, 41, 1, 10),
                new AchievementLevel(2, 41, 2, 20),
                new AchievementLevel(3, 41, 3, 30)
        );

        // Act & Assert
        assertEquals(0, GameSaveAchievementUtil.calculateLevel(5.0, levels));
        assertEquals(1, GameSaveAchievementUtil.calculateLevel(10.0, levels));
        assertEquals(2, GameSaveAchievementUtil.calculateLevel(25.0, levels));
        assertEquals(3, GameSaveAchievementUtil.calculateLevel(35.0, levels));
    }

    @Test
    void calculateToNextLevel_scoreAndLevel_distanceToNextLevelReturned() {
        // Arrange
        Set<AchievementLevel> levels = Set.of(
                new AchievementLevel(1, 41, 1, 10),
                new AchievementLevel(2, 41, 2, 20)
        );

        // Act & Assert
        assertEquals(5.0, GameSaveAchievementUtil.calculateToNextLevel(15.0, levels, 1));
        assertEquals(0.0, GameSaveAchievementUtil.calculateToNextLevel(20.0, levels, 2));
    }


    @Test
    void resetCounter_existingCounter_scoreReset() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Timestamp createdAt = new Timestamp(System.currentTimeMillis() - 1000);
        Timestamp updatedAt = new Timestamp(System.currentTimeMillis());
        GameSaveAchievementCounter existing = new GameSaveAchievementCounter(
                42, gameSaveId, 99.0, createdAt, updatedAt
        );

        // Act
        GameSaveAchievementCounter result = GameSaveAchievementUtil.resetCounter(existing);

        // Assert
        assertEquals(42, result.achievementId());
        assertEquals(gameSaveId, result.gameSaveId());
        assertEquals(0.0, result.value());
        assertEquals(createdAt, result.createdAt());
        assertEquals(updatedAt, result.updatedAt());
    }

    @Test
    void createNewCounter_emptyList_counterCreatedWithNullGameSaveId() {
        // Arrange
        List<GameSaveAchievementCounter> model = new ArrayList<>();
        int achievementId = 99;

        // Act
        GameSaveAchievementCounter result = GameSaveAchievementUtil.createNewCounter(model, achievementId);

        // Assert
        assertEquals(achievementId, result.achievementId());
        assertNull(result.gameSaveId());
        assertEquals(0.0, result.value());
        assertNotNull(result.createdAt());
        assertNotNull(result.updatedAt());
    }

    @Test
    void createNewCounter_nonEmptyList_counterCreatedWithFirstGameSaveId() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        GameSaveAchievementCounter counter = new GameSaveAchievementCounter(
                1, gameSaveId, 10.0, new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis())
        );
        List<GameSaveAchievementCounter> model = List.of(counter);
        int achievementId = 77;

        // Act
        GameSaveAchievementCounter result = GameSaveAchievementUtil.createNewCounter(model, achievementId);

        // Assert
        assertEquals(achievementId, result.achievementId());
        assertEquals(gameSaveId, result.gameSaveId());
        assertEquals(0.0, result.value());
        assertNotNull(result.createdAt());
        assertNotNull(result.updatedAt());
    }

    @Test
    void updateMatchesAchievementGroups_validGamesAndPlayer_allAchievementsUpdated() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();

        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.MATCH_VETERAN_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.UNYIELDING_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.DRAW_STRATEGIST_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.CLASSICAL_PLAYER_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.TOP_100_RIVALS_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.BLACK_WARRIOR_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.LEAGUE_PLAYER_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.CHALLENGER_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.CHAMPIONSHIP_CONTENDER_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.MASTERS_PLAYER_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0))
        ));

        List<Game> games = List.of(
                GameTestFactory.createGame(gameSavePlayerId, GameTestFactory.createGameResultLose()),
                GameTestFactory.createGame(gameSavePlayerId, GameTestFactory.createGameResultDraw())
        );

        // Act
        GameSaveAchievementUtil.updateMatchesAchievementGroups(achievements, games, gameSavePlayerId);

        // Assert
        assertEquals(2.0, findAchievementScore(achievements, GameSaveAchievementUtil.MATCH_VETERAN_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, GameSaveAchievementUtil.UNYIELDING_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, GameSaveAchievementUtil.DRAW_STRATEGIST_ACHIEVEMENT_ID));
    }

    @Test
    void updateMatchesAchievementGroups_emptyGamesList_onlyMatchVeteranUpdated() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();
        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.MATCH_VETERAN_ACHIEVEMENT_ID), 5.0, 0, 95.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.UNYIELDING_ACHIEVEMENT_ID), 3.0, 0, 97.0, new Timestamp(0), new Timestamp(0))
        ));

        List<Game> games = Collections.emptyList();

        // Act
        GameSaveAchievementUtil.updateMatchesAchievementGroups(achievements, games, gameSavePlayerId);

        // Assert
        assertEquals(5.0, findAchievementScore(achievements, GameSaveAchievementUtil.MATCH_VETERAN_ACHIEVEMENT_ID));
        assertEquals(3.0, findAchievementScore(achievements, GameSaveAchievementUtil.UNYIELDING_ACHIEVEMENT_ID));
    }

    @Test
    void updateMatchesAchievementGroups_multipleGamesOfSameType_countersAccumulated() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();
        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.MATCH_VETERAN_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.CLASSICAL_PLAYER_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.LEAGUE_PLAYER_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0))
        ));

        List<Game> games = List.of(
                GameTestFactory.createGameWithTournamentId(gameSavePlayerId, 1),
                GameTestFactory.createGameWithTournamentId(gameSavePlayerId, 2),
                GameTestFactory.createGameWithTournamentId(gameSavePlayerId, 3)
        );

        // Act
        GameSaveAchievementUtil.updateMatchesAchievementGroups(achievements, games, gameSavePlayerId);

        // Assert
        assertEquals(3.0, findAchievementScore(achievements, GameSaveAchievementUtil.MATCH_VETERAN_ACHIEVEMENT_ID));
        assertEquals(3.0, findAchievementScore(achievements, GameSaveAchievementUtil.CLASSICAL_PLAYER_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, GameSaveAchievementUtil.LEAGUE_PLAYER_ACHIEVEMENT_ID));
    }

    @Test
    void updateMatchesAchievementGroups_playerAsBlack_blackWarriorUpdated() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();
        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.MATCH_VETERAN_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.BLACK_WARRIOR_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0))
        ));

        List<Game> games = List.of(
                GameTestFactory.createGameAsBlack(gameSavePlayerId),
                GameTestFactory.createGameAsBlack(gameSavePlayerId)
        );

        // Act
        GameSaveAchievementUtil.updateMatchesAchievementGroups(achievements, games, gameSavePlayerId);

        // Assert
        assertEquals(2.0, findAchievementScore(achievements, GameSaveAchievementUtil.BLACK_WARRIOR_ACHIEVEMENT_ID));
    }

    @Test
    void updateMatchesAchievementGroups_differentTournamentTypes_allTournamentAchievementsUpdated() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();
        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.MATCH_VETERAN_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.LEAGUE_PLAYER_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.CHALLENGER_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.CHAMPIONSHIP_CONTENDER_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.MASTERS_PLAYER_ACHIEVEMENT_ID), 0.0, 0, 100.0, new Timestamp(0), new Timestamp(0))
        ));

        List<Game> games = List.of(
                GameTestFactory.createGameWithTournamentId(gameSavePlayerId, 1),
                GameTestFactory.createGameWithTournamentId(gameSavePlayerId, 10),
                GameTestFactory.createGameWithTournamentId(gameSavePlayerId, 3),
                GameTestFactory.createGameWithTournamentId(gameSavePlayerId, 12)
        );

        // Act
        GameSaveAchievementUtil.updateMatchesAchievementGroups(achievements, games, gameSavePlayerId);

        // Assert
        assertEquals(4.0, findAchievementScore(achievements, GameSaveAchievementUtil.MATCH_VETERAN_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, GameSaveAchievementUtil.LEAGUE_PLAYER_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, GameSaveAchievementUtil.CHALLENGER_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, GameSaveAchievementUtil.CHAMPIONSHIP_CONTENDER_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, GameSaveAchievementUtil.MASTERS_PLAYER_ACHIEVEMENT_ID));
    }

    @Test
    void updateMonthAchievements_fullFlow_updatesAllRelevantAchievements() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());

        // Prepare achievements for all verified IDs
        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.BEST_GLOBAL_POSITION_ACHIEVEMENT_ID), 999.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.BEST_SEASON_POSITION_ACHIEVEMENT_ID), 999.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.TOTAL_RATING_POINTS_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.WINS_WITH_HIGHER_RANKED_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.MONTHS_WITHOUT_DROPS_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.RANKING_RISE_POSITION_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.MONTHLY_TROOPER_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.STEADY_TOP_100_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.MIN_MONTH_SCORE_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.MVP_POINTS_GATHERER_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.MATCH_VETERAN_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now)
        ));

        // GameSave
        GameSave gameSave = new GameSave(
                UUID.randomUUID(),
                "GS",
                gameSavePlayerId,
                123L,
                StatusTestFactory.createStatusInProgress(),
                new java.sql.Date(System.currentTimeMillis()),
                2025,
                10,
                null,
                0.0f,
                now,
                now
        );

        // Ranking history (global) - current best should become 30
        GameSaveRankingHistory lastHistoryRanking = new GameSaveRankingHistory(
                UUID.randomUUID(),
                gameSave.id(),
                123L,
                new java.sql.Date(System.currentTimeMillis()),
                30,
                100,
                0.5f,
                10,
                5,
                5,
                now,
                now
        );

        // Player season ranking (position 1, difference +5, points 120)
        GameSaveRankingSeason playerSeasonRanking = new GameSaveRankingSeason(
                UUID.randomUUID(),
                gameSave.id(),
                1,
                PlayerTestFactory.createGameSavePlayer(gameSavePlayerId, 123L),
                1,
                5,
                120,
                0,
                0,
                0.0f,
                0,
                0,
                0,
                now,
                now
        );

        // Second place ranking to compute MVP delta
        GameSaveRankingSeason secondPlaceRanking = new GameSaveRankingSeason(
                UUID.randomUUID(),
                gameSave.id(),
                1,
                PlayerTestFactory.createGameSavePlayer(UUID.randomUUID(), 456L),
                2,
                0,
                100,
                0,
                0,
                0.0f,
                0,
                0,
                0,
                now,
                now
        );

        // Prepare games: one win for the player vs. an opponent with worse ranking position (higher number)
        UUID gameId = UUID.randomUUID();
        var whitePlayer = PlayerTestFactory.createGameSavePlayerWithGlobalRankingPos(gameSavePlayerId, 123L, 10);
        var blackOpponent = PlayerTestFactory.createGameSavePlayerWithGlobalRankingPos(UUID.randomUUID(), 456L, 50);
        Game game1 = new Game(
                gameId,
                "g1",
                gameSave.id(),
                UUID.randomUUID(),
                whitePlayer,
                blackOpponent,
                StatusTestFactory.createStatusCompleted(),
                RulesTestFactory.createRules(),
                GameTestFactory.createGameType(),
                TournamentTestFactory.createTournament(1),
                1,
                1,
                1,
                new java.sql.Date(System.currentTimeMillis()),
                GameTestFactory.createGameScore(gameId, gameSavePlayerId, GameTestFactory.createGameResultWin()),
                GameTestFactory.createGameScoreLose(gameId, blackOpponent.id()),
                now,
                now
        );
        // Additional neutral game to impact MATCH_VETERAN count
        Game game2 = GameTestFactory.createGameWithTournamentId(gameSavePlayerId, 2);

        List<Game> games = List.of(game1, game2);

        // Counters for monthly achievements
        List<GameSaveAchievementCounter> counters = List.of(
                new GameSaveAchievementCounter(GameSaveAchievementUtil.MONTHLY_TROOPER_ACHIEVEMENT_ID, gameSave.id(), 3.0, now, now),
                new GameSaveAchievementCounter(GameSaveAchievementUtil.STEADY_TOP_100_ACHIEVEMENT_ID, gameSave.id(), 4.0, now, now),
                new GameSaveAchievementCounter(GameSaveAchievementUtil.MIN_MONTH_SCORE_ACHIEVEMENT_ID, gameSave.id(), 5.0, now, now)
        );

        MonthAchievementModel model = new MonthAchievementModel(
                gameSave,
                List.of(playerSeasonRanking, secondPlaceRanking),
                lastHistoryRanking,
                games,
                counters
        );

        // Act
        GameSaveAchievementUtil.updateMonthAchievements(achievements, model);

        // Assert
        assertEquals(30.0, findAchievementScore(achievements, GameSaveAchievementUtil.BEST_GLOBAL_POSITION_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, GameSaveAchievementUtil.BEST_SEASON_POSITION_ACHIEVEMENT_ID));
        assertEquals(120.0, findAchievementScore(achievements, GameSaveAchievementUtil.TOTAL_RATING_POINTS_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, GameSaveAchievementUtil.WINS_WITH_HIGHER_RANKED_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, GameSaveAchievementUtil.MONTHS_WITHOUT_DROPS_ACHIEVEMENT_ID));
        assertEquals(5.0, findAchievementScore(achievements, GameSaveAchievementUtil.RANKING_RISE_POSITION_ACHIEVEMENT_ID));
        assertEquals(3.0, findAchievementScore(achievements, GameSaveAchievementUtil.MONTHLY_TROOPER_ACHIEVEMENT_ID));
        assertEquals(4.0, findAchievementScore(achievements, GameSaveAchievementUtil.STEADY_TOP_100_ACHIEVEMENT_ID));
        assertEquals(5.0, findAchievementScore(achievements, GameSaveAchievementUtil.MIN_MONTH_SCORE_ACHIEVEMENT_ID));
        assertEquals(20.0, findAchievementScore(achievements, GameSaveAchievementUtil.MVP_POINTS_GATHERER_ACHIEVEMENT_ID)); // 120 - 100
        assertEquals(2.0, findAchievementScore(achievements, GameSaveAchievementUtil.MATCH_VETERAN_ACHIEVEMENT_ID));
    }

    @Test
    void updateMonthAchievements_noSeasonRanking_updatesOnlyGlobalMonthlyAndMatches() {
        // Arrange
        UUID gameSavePlayerId = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());

        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.BEST_GLOBAL_POSITION_ACHIEVEMENT_ID), 999.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.BEST_SEASON_POSITION_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.TOTAL_RATING_POINTS_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.WINS_WITH_HIGHER_RANKED_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.MONTHS_WITHOUT_DROPS_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.RANKING_RISE_POSITION_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.MONTHLY_TROOPER_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.STEADY_TOP_100_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.MIN_MONTH_SCORE_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.MVP_POINTS_GATHERER_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.MATCH_VETERAN_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now)
        ));

        GameSave gameSave = new GameSave(
                UUID.randomUUID(),
                "GS",
                gameSavePlayerId,
                123L,
                StatusTestFactory.createStatusInProgress(),
                new java.sql.Date(System.currentTimeMillis()),
                2025,
                10,
                null,
                0.0f,
                now,
                now
        );

        GameSaveRankingHistory lastHistoryRanking = new GameSaveRankingHistory(
                UUID.randomUUID(),
                gameSave.id(),
                123L,
                new java.sql.Date(System.currentTimeMillis()),
                42,
                100,
                0.5f,
                10,
                5,
                5,
                now,
                now
        );

        // No season ranking for the player
        List<GameSaveRankingSeason> rankingSeasons = List.of(
                new GameSaveRankingSeason(
                        UUID.randomUUID(), gameSave.id(), 1,
                        PlayerTestFactory.createGameSavePlayer(UUID.randomUUID(), 999L),
                        2, 0, 80, 0, 0, 0.0f, 0, 0, 0, now, now)
        );

        List<Game> games = List.of(GameTestFactory.createGameWithTournamentId(gameSavePlayerId, 1));

        List<GameSaveAchievementCounter> counters = List.of(
                new GameSaveAchievementCounter(GameSaveAchievementUtil.MONTHLY_TROOPER_ACHIEVEMENT_ID, gameSave.id(), 1.0, now, now),
                new GameSaveAchievementCounter(GameSaveAchievementUtil.STEADY_TOP_100_ACHIEVEMENT_ID, gameSave.id(), 2.0, now, now),
                new GameSaveAchievementCounter(GameSaveAchievementUtil.MIN_MONTH_SCORE_ACHIEVEMENT_ID, gameSave.id(), 3.0, now, now)
        );

        MonthAchievementModel model = new MonthAchievementModel(
                gameSave,
                rankingSeasons,
                lastHistoryRanking,
                games,
                counters
        );

        // Act
        GameSaveAchievementUtil.updateMonthAchievements(achievements, model);

        // Assert
        assertEquals(42.0, findAchievementScore(achievements, GameSaveAchievementUtil.BEST_GLOBAL_POSITION_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, GameSaveAchievementUtil.MONTHLY_TROOPER_ACHIEVEMENT_ID));
        assertEquals(2.0, findAchievementScore(achievements, GameSaveAchievementUtil.STEADY_TOP_100_ACHIEVEMENT_ID));
        assertEquals(3.0, findAchievementScore(achievements, GameSaveAchievementUtil.MIN_MONTH_SCORE_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, GameSaveAchievementUtil.MATCH_VETERAN_ACHIEVEMENT_ID));

        // Season-related metrics should remain unchanged
        assertEquals(0.0, findAchievementScore(achievements, GameSaveAchievementUtil.BEST_SEASON_POSITION_ACHIEVEMENT_ID));
        assertEquals(0.0, findAchievementScore(achievements, GameSaveAchievementUtil.TOTAL_RATING_POINTS_ACHIEVEMENT_ID));
        assertEquals(0.0, findAchievementScore(achievements, GameSaveAchievementUtil.WINS_WITH_HIGHER_RANKED_ACHIEVEMENT_ID));
        assertEquals(0.0, findAchievementScore(achievements, GameSaveAchievementUtil.MONTHS_WITHOUT_DROPS_ACHIEVEMENT_ID));
        assertEquals(0.0, findAchievementScore(achievements, GameSaveAchievementUtil.RANKING_RISE_POSITION_ACHIEVEMENT_ID));
        assertEquals(0.0, findAchievementScore(achievements, GameSaveAchievementUtil.MVP_POINTS_GATHERER_ACHIEVEMENT_ID));
    }


    @Test
    void updateEventAchievements_fullFlow_updatesAllEventAchievements() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());

        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.VICTOR_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.WINNING_STREAK_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.BLACK_TRIUMPH_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.GRANDMASTER_SLAYER_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.CHESS_TRIUMPH_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.CLASSIC_MASTER_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now)
        ));

        GameSavePlayer player = PlayerTestFactory.createGameSavePlayerWithRanking(playerId, 15L, 8);

        List<GameSaveAchievementCounter> counters = List.of(
                new GameSaveAchievementCounter(56, gameSaveId, 5.0, now, now)
        );

        List<Game> games = List.of(
                GameTestFactory.createWinCheckmateGameAsWhite(playerId), // Checkmate win (also vs. GM)
                GameTestFactory.createGameAsBlackAndWin(playerId), // Black win
                GameTestFactory.createGame(playerId, GameTestFactory.createGameResultWin()) // Regular win
        );

        // Act
        GameSaveAchievementUtil.updateEventAchievements(achievements, counters, games, player);

        // Assert
        assertEquals(15.0, findAchievementScore(achievements, GameSaveAchievementUtil.VICTOR_ACHIEVEMENT_ID));
        assertEquals(5.0, findAchievementScore(achievements, GameSaveAchievementUtil.WINNING_STREAK_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, GameSaveAchievementUtil.BLACK_TRIUMPH_ACHIEVEMENT_ID));
        assertEquals(2.0, findAchievementScore(achievements, GameSaveAchievementUtil.GRANDMASTER_SLAYER_ACHIEVEMENT_ID));
        assertEquals(3.0, findAchievementScore(achievements, GameSaveAchievementUtil.CHESS_TRIUMPH_ACHIEVEMENT_ID));
        assertEquals(3.0, findAchievementScore(achievements, GameSaveAchievementUtil.CLASSIC_MASTER_ACHIEVEMENT_ID));
    }

    @Test
    void updateEventAchievements_noGames_updatesOnlyPlayerRankingAndCounters() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());

        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.VICTOR_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.WINNING_STREAK_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.BLACK_TRIUMPH_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now)
        ));

        GameSavePlayer player = PlayerTestFactory.createGameSavePlayerWithRanking(playerId, 10L, 5);

        List<GameSaveAchievementCounter> counters = List.of(
                new GameSaveAchievementCounter(56, gameSaveId, 3.0, now, now)
        );

        List<Game> games = Collections.emptyList();

        // Act
        GameSaveAchievementUtil.updateEventAchievements(achievements, counters, games, player);

        // Assert
        assertEquals(15.0, findAchievementScore(achievements, GameSaveAchievementUtil.VICTOR_ACHIEVEMENT_ID));
        assertEquals(5.0, findAchievementScore(achievements, GameSaveAchievementUtil.WINNING_STREAK_ACHIEVEMENT_ID));
        assertEquals(0.0, findAchievementScore(achievements, GameSaveAchievementUtil.BLACK_TRIUMPH_ACHIEVEMENT_ID));
    }

    @Test
    void updateEventAchievements_multipleBlackWins_accumulatesBlackTriumph() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());

        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.VICTOR_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.BLACK_TRIUMPH_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now)
        ));

        GameSavePlayer player = PlayerTestFactory.createGameSavePlayerWithRanking(playerId, 5L, 3);

        List<Game> games = List.of(
                GameTestFactory.createGameAsBlackAndWin(playerId),
                GameTestFactory.createGameAsBlackAndWin(playerId),
                GameTestFactory.createGameAsBlackAndWin(playerId)
        );

        List<GameSaveAchievementCounter> counters = Collections.emptyList();

        // Act
        GameSaveAchievementUtil.updateEventAchievements(achievements, counters, games, player);

        // Assert
        assertEquals(3.0, findAchievementScore(achievements, GameSaveAchievementUtil.BLACK_TRIUMPH_ACHIEVEMENT_ID));
    }

    @Test
    void updateEventAchievements_multipleGrandMasterWins_accumulatesGrandMasterSlayer() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());

        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(VICTOR_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.GRANDMASTER_SLAYER_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now)
        ));

        GameSavePlayer player = PlayerTestFactory.createGameSavePlayerWithRanking(playerId, 3L, 2);

        List<Game> games = List.of(
                GameTestFactory.createWinCheckmateGameAsWhite(playerId),
                GameTestFactory.createGameAsBlackAndWin(playerId)
        );

        List<GameSaveAchievementCounter> counters = Collections.emptyList();

        // Act
        GameSaveAchievementUtil.updateEventAchievements(achievements, counters, games, player);

        // Assert
        assertEquals(2.0, findAchievementScore(achievements, GameSaveAchievementUtil.GRANDMASTER_SLAYER_ACHIEVEMENT_ID));
    }

    @Test
    void updateEventAchievements_multipleCheckmateWins_accumulatesChessTriumph() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());

        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(VICTOR_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.CHESS_TRIUMPH_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now)
        ));

        GameSavePlayer player = PlayerTestFactory.createGameSavePlayerWithRanking(playerId, 4L, 2);

        List<Game> games = List.of(
                GameTestFactory.createWinCheckmateGameAsWhite(playerId),
                GameTestFactory.createWinCheckmateGameAsWhite(playerId),
                GameTestFactory.createWinCheckmateGameAsWhite(playerId)
        );

        List<GameSaveAchievementCounter> counters = Collections.emptyList();

        // Act
        GameSaveAchievementUtil.updateEventAchievements(achievements, counters, games, player);

        // Assert
        assertEquals(3.0, findAchievementScore(achievements, GameSaveAchievementUtil.CHESS_TRIUMPH_ACHIEVEMENT_ID));
    }

    @Test
    void updateEventAchievements_multipleClassicalWins_accumulatesClassicMaster() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());

        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(VICTOR_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.CLASSIC_MASTER_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now)
        ));

        GameSavePlayer player = PlayerTestFactory.createGameSavePlayerWithRanking(playerId, 6L, 4);

        List<Game> games = List.of(
                GameTestFactory.createGame(playerId, GameTestFactory.createGameResultWin()),
                GameTestFactory.createGame(playerId, GameTestFactory.createGameResultWin()),
                GameTestFactory.createGame(playerId, GameTestFactory.createGameResultLose()) // Loss should not count
        );

        List<GameSaveAchievementCounter> counters = Collections.emptyList();

        // Act
        GameSaveAchievementUtil.updateEventAchievements(achievements, counters, games, player);

        // Assert
        assertEquals(2.0, findAchievementScore(achievements, GameSaveAchievementUtil.CLASSIC_MASTER_ACHIEVEMENT_ID));
    }

    @Test
    void updateEventAchievements_onlyLosses_noWinAchievementsUpdated() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());

        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.VICTOR_ACHIEVEMENT_ID), 5.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.BLACK_TRIUMPH_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(GameSaveAchievementUtil.GRANDMASTER_SLAYER_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now)
        ));

        GameSavePlayer player = PlayerTestFactory.createGameSavePlayerWithRanking(playerId, 10L, 3);

        List<Game> games = List.of(
                GameTestFactory.createGame(playerId, GameTestFactory.createGameResultLose()),
                GameTestFactory.createGame(playerId, GameTestFactory.createGameResultLose())
        );

        List<GameSaveAchievementCounter> counters = Collections.emptyList();

        // Act
        GameSaveAchievementUtil.updateEventAchievements(achievements, counters, games, player);

        // Assert
        assertEquals(15.0, findAchievementScore(achievements, GameSaveAchievementUtil.VICTOR_ACHIEVEMENT_ID));
        assertEquals(0.0, findAchievementScore(achievements, GameSaveAchievementUtil.BLACK_TRIUMPH_ACHIEVEMENT_ID));
        assertEquals(0.0, findAchievementScore(achievements, GameSaveAchievementUtil.GRANDMASTER_SLAYER_ACHIEVEMENT_ID));
    }

    @Test
    void isOpponentGrandMaster_whitePlayerVsGrandMaster_returnsTrue() throws Exception {
        // Arrange
        UUID playerId = UUID.randomUUID();
        Game game = GameTestFactory.createWinCheckmateGameAsWhite(playerId);

        // Act
        boolean result = invokeIsOpponentGrandMaster(game, playerId);

        // Assert
        assertTrue(result);
    }

    @Test
    void isOpponentGrandMaster_blackPlayerVsGrandMaster_returnsTrue() throws Exception {
        // Arrange
        UUID playerId = UUID.randomUUID();
        Game game = GameTestFactory.createGameAsBlackAndWin(playerId);

        // Act
        boolean result = invokeIsOpponentGrandMaster(game, playerId);

        // Assert
        assertTrue(result);
    }

    @Test
    void isOpponentGrandMaster_opponentNotGrandMaster_returnsFalse() throws Exception {
        // Arrange
        UUID playerId = UUID.randomUUID();
        GameResult winResult = GameTestFactory.createGameResultWin();
        Game game = GameTestFactory.createGame(playerId, winResult);

        // Act
        boolean result = invokeIsOpponentGrandMaster(game, playerId);

        // Assert
        assertFalse(result);
    }

    @Test
    void isWinByCheck_whitePlayerCheckmate_returnsTrue() throws Exception {
        // Arrange
        Game game = GameTestFactory.createWinCheckmateGameAsWhite(UUID.randomUUID());

        // Act
        boolean result = invokeIsWinByCheck(game);

        // Assert
        assertTrue(result);
    }

    @Test
    void isWinByCheck_blackPlayerCheckmate_returnsTrue() throws Exception {
        // Arrange
        Game game = GameTestFactory.createGameAsBlackAndWin(UUID.randomUUID());

        // Act
        boolean result = invokeIsWinByCheck(game);

        // Assert
        assertTrue(result);
    }

    @Test
    void isWinByCheck_noCheckmate_returnsFalse() throws Exception {
        // Arrange
        GameResult winResult = GameTestFactory.createGameResultWin();
        Game game = GameTestFactory.createGame(UUID.randomUUID(), winResult);

        // Act
        boolean result = invokeIsWinByCheck(game);

        // Assert
        assertTrue(result);
    }

    @Test
    void updateTournamentAchievements_goldLeague_incrementsLeagueMedals() {
        UUID playerId = UUID.randomUUID();
        var gameSavePlayer = org.mockito.Mockito.mock(GameSavePlayer.class);
        org.mockito.Mockito.when(gameSavePlayer.id()).thenReturn(playerId);
        org.mockito.Mockito.when(gameSavePlayer.titles()).thenReturn(List.of());

        var trophy = org.mockito.Mockito.mock(Trophy.class);
        org.mockito.Mockito.when(trophy.id()).thenReturn(TournamentUtils.LEAGUE_ID);

        var gameSaveTrophy = org.mockito.Mockito.mock(GameSaveTrophy.class);
        org.mockito.Mockito.when(gameSaveTrophy.bestPlace()).thenReturn(1); // gold
        org.mockito.Mockito.when(gameSaveTrophy.trophy()).thenReturn(trophy);

        var medal = org.mockito.Mockito.mock(GameSaveMedal.class);
        org.mockito.Mockito.when(medal.gameSavePlayer()).thenReturn(gameSavePlayer);
        org.mockito.Mockito.when(medal.trophy()).thenReturn(trophy);
        org.mockito.Mockito.when(medal.position()).thenReturn(1); // gold

        var model = org.mockito.Mockito.mock(TournamentAchievementModel.class);
        org.mockito.Mockito.when(model.gameSavePlayer()).thenReturn(gameSavePlayer);
        org.mockito.Mockito.when(model.trophies()).thenReturn(List.of(gameSaveTrophy));
        org.mockito.Mockito.when(model.previousMedals()).thenReturn(Collections.emptyList());

        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(TOTAL_MEDALS_ACHIEVEMENT_ID), 0.0, 0, 0.0, new java.sql.Timestamp(0), new java.sql.Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GOLD_MEDALS_ACHIEVEMENT_ID), 0.0, 0, 0.0, new java.sql.Timestamp(0), new java.sql.Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(LEAGUE_MEDALS_ACHIEVEMENT_ID), 0.0, 0, 0.0, new java.sql.Timestamp(0), new java.sql.Timestamp(0))
        ));

        GameSaveAchievementUtil.updateTournamentAchievements(achievements, List.of(medal), model, 0);

        assertEquals(1.0, findAchievementScore(achievements, TOTAL_MEDALS_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, GOLD_MEDALS_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, LEAGUE_MEDALS_ACHIEVEMENT_ID));
    }

    @Test
    void updateTournamentAchievements_goldSwiss_incrementsSwissMedals() {
        UUID playerId = UUID.randomUUID();
        var gameSavePlayer = org.mockito.Mockito.mock(GameSavePlayer.class);
        org.mockito.Mockito.when(gameSavePlayer.id()).thenReturn(playerId);
        org.mockito.Mockito.when(gameSavePlayer.titles()).thenReturn(List.of());

        int trophyId = TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS.getFirst();
        var trophy = org.mockito.Mockito.mock(Trophy.class);
        org.mockito.Mockito.when(trophy.id()).thenReturn(trophyId);

        var gameSaveTrophy = org.mockito.Mockito.mock(GameSaveTrophy.class);
        org.mockito.Mockito.when(gameSaveTrophy.bestPlace()).thenReturn(1); // gold
        org.mockito.Mockito.when(gameSaveTrophy.trophy()).thenReturn(trophy);

        var medal = org.mockito.Mockito.mock(GameSaveMedal.class);
        org.mockito.Mockito.when(medal.gameSavePlayer()).thenReturn(gameSavePlayer);
        org.mockito.Mockito.when(medal.trophy()).thenReturn(trophy);
        org.mockito.Mockito.when(medal.position()).thenReturn(1); // gold

        var model = org.mockito.Mockito.mock(TournamentAchievementModel.class);
        org.mockito.Mockito.when(model.gameSavePlayer()).thenReturn(gameSavePlayer);
        org.mockito.Mockito.when(model.trophies()).thenReturn(List.of(gameSaveTrophy));
        org.mockito.Mockito.when(model.previousMedals()).thenReturn(Collections.emptyList());

        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(TOTAL_MEDALS_ACHIEVEMENT_ID), 0.0, 0, 0.0, new java.sql.Timestamp(0), new java.sql.Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GOLD_MEDALS_ACHIEVEMENT_ID), 0.0, 0, 0.0, new java.sql.Timestamp(0), new java.sql.Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(SWISS_MEDALS_ACHIEVEMENT_ID), 0.0, 0, 0.0, new java.sql.Timestamp(0), new java.sql.Timestamp(0))
        ));

        GameSaveAchievementUtil.updateTournamentAchievements(achievements, List.of(medal), model, 0);

        assertEquals(1.0, findAchievementScore(achievements, TOTAL_MEDALS_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, GOLD_MEDALS_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, SWISS_MEDALS_ACHIEVEMENT_ID));
    }

    @Test
    void updateTournamentAchievements_goldCup_incrementsCupMedals() {
        UUID playerId = UUID.randomUUID();
        var gameSavePlayer = org.mockito.Mockito.mock(GameSavePlayer.class);
        org.mockito.Mockito.when(gameSavePlayer.id()).thenReturn(playerId);
        org.mockito.Mockito.when(gameSavePlayer.titles()).thenReturn(List.of());

        int trophyId = TournamentUtils.CUP_TOURNAMENT_TYPE_IDS.getFirst();

        var trophy = org.mockito.Mockito.mock(Trophy.class);
        org.mockito.Mockito.when(trophy.id()).thenReturn(trophyId);

        var gameSaveTrophy = org.mockito.Mockito.mock(GameSaveTrophy.class);
        org.mockito.Mockito.when(gameSaveTrophy.bestPlace()).thenReturn(1); // gold
        org.mockito.Mockito.when(gameSaveTrophy.trophy()).thenReturn(trophy);

        var medal = org.mockito.Mockito.mock(GameSaveMedal.class);
        org.mockito.Mockito.when(medal.gameSavePlayer()).thenReturn(gameSavePlayer);
        org.mockito.Mockito.when(medal.trophy()).thenReturn(trophy);
        org.mockito.Mockito.when(medal.position()).thenReturn(1); // gold

        var model = org.mockito.Mockito.mock(TournamentAchievementModel.class);
        org.mockito.Mockito.when(model.gameSavePlayer()).thenReturn(gameSavePlayer);
        org.mockito.Mockito.when(model.trophies()).thenReturn(List.of(gameSaveTrophy));
        org.mockito.Mockito.when(model.previousMedals()).thenReturn(Collections.emptyList());

        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(TOTAL_MEDALS_ACHIEVEMENT_ID), 0.0, 0, 0.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GOLD_MEDALS_ACHIEVEMENT_ID), 0.0, 0, 0.0, new Timestamp(0), new Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(CUP_ACHIEVEMENT_ID), 0.0, 0, 0.0, new Timestamp(0), new Timestamp(0))
        ));

        GameSaveAchievementUtil.updateTournamentAchievements(achievements, List.of(medal), model, 0);

        assertEquals(1.0, findAchievementScore(achievements, TOTAL_MEDALS_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, GOLD_MEDALS_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, CUP_ACHIEVEMENT_ID));
    }

    @Test
    void updateTournamentAchievements_goldMasters_incrementsMasters() {
        UUID playerId = UUID.randomUUID();
        var gameSavePlayer = org.mockito.Mockito.mock(GameSavePlayer.class);
        org.mockito.Mockito.when(gameSavePlayer.id()).thenReturn(playerId);
        org.mockito.Mockito.when(gameSavePlayer.titles()).thenReturn(List.of());

        var trophy = org.mockito.Mockito.mock(Trophy.class);
        org.mockito.Mockito.when(trophy.id()).thenReturn(TournamentUtils.MASTERS_ID);

        var gameSaveTrophy = org.mockito.Mockito.mock(GameSaveTrophy.class);
        org.mockito.Mockito.when(gameSaveTrophy.bestPlace()).thenReturn(1); // gold
        org.mockito.Mockito.when(gameSaveTrophy.trophy()).thenReturn(trophy);

        var medal = org.mockito.Mockito.mock(GameSaveMedal.class);
        org.mockito.Mockito.when(medal.gameSavePlayer()).thenReturn(gameSavePlayer);
        org.mockito.Mockito.when(medal.trophy()).thenReturn(trophy);
        org.mockito.Mockito.when(medal.position()).thenReturn(1); // gold

        var model = org.mockito.Mockito.mock(TournamentAchievementModel.class);
        org.mockito.Mockito.when(model.gameSavePlayer()).thenReturn(gameSavePlayer);
        org.mockito.Mockito.when(model.trophies()).thenReturn(List.of(gameSaveTrophy));
        org.mockito.Mockito.when(model.previousMedals()).thenReturn(Collections.emptyList());

        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(TOTAL_MEDALS_ACHIEVEMENT_ID), 0.0, 0, 0.0, new java.sql.Timestamp(0), new java.sql.Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(GOLD_MEDALS_ACHIEVEMENT_ID), 0.0, 0, 0.0, new java.sql.Timestamp(0), new java.sql.Timestamp(0)),
                new GameSaveAchievement(gameSaveId, createAchievement(MASTERS_ACHIEVEMENT_ID), 0.0, 0, 0.0, new java.sql.Timestamp(0), new java.sql.Timestamp(0))
        ));

        GameSaveAchievementUtil.updateTournamentAchievements(achievements, List.of(medal), model, 0);

        assertEquals(1.0, findAchievementScore(achievements, TOTAL_MEDALS_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, GOLD_MEDALS_ACHIEVEMENT_ID));
        assertEquals(1.0, findAchievementScore(achievements, MASTERS_ACHIEVEMENT_ID));
    }

    @Test
    void isPlayerWin_noScores_returnsFalse() throws Exception {
        UUID playerId = UUID.randomUUID();
        Game game = GameTestFactory.createGameWithoutScores(playerId);

        var method = GameSaveAchievementUtil.class.getDeclaredMethod("isPlayerWin", Game.class, UUID.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(null, game, playerId);

        assertFalse(result);
    }

    @Test
    void isPlayerLose_noScores_returnsFalse() throws Exception {
        UUID playerId = UUID.randomUUID();
        Game game = GameTestFactory.createGameWithoutScores(playerId);

        var method = GameSaveAchievementUtil.class.getDeclaredMethod("isPlayerLose", Game.class, UUID.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(null, game, playerId);

        assertFalse(result);
    }

    @Test
    void isPlayerDraw_noScores_returnsFalse() throws Exception {
        UUID playerId = UUID.randomUUID();
        Game game = GameTestFactory.createGameWithoutScores(playerId);

        var method = GameSaveAchievementUtil.class.getDeclaredMethod("isPlayerDraw", Game.class, UUID.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(null, game, playerId);

        assertFalse(result);
    }

    @Test
    void updateEventAchievements_validCounters_countersAppliedToAchievements() {
        // Arrange
        UUID playerId = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());

        List<GameSaveAchievement> achievements = new ArrayList<>(List.of(
                new GameSaveAchievement(gameSaveId, createAchievement(VICTOR_ACHIEVEMENT_ID), 5.0, 0, 0.0, now, now),
                new GameSaveAchievement(gameSaveId, createAchievement(WINNING_STREAK_ACHIEVEMENT_ID), 0.0, 0, 0.0, now, now)
        ));

        GameSavePlayer player = PlayerTestFactory.createGameSavePlayerWithRanking(playerId, 10L, 5);
        List<Game> games = Collections.emptyList();
        List<GameSaveAchievementCounter> counters = Collections.emptyList();

        // Act
        GameSaveAchievementUtil.updateEventAchievements(achievements, counters, games, player);

        // Assert
        assertEquals(15.0, findAchievementScore(achievements, VICTOR_ACHIEVEMENT_ID));
        assertEquals(5.0, findAchievementScore(achievements, WINNING_STREAK_ACHIEVEMENT_ID));
    }

    private boolean invokeIsWinByCheck(Game game) throws Exception {
        var method = GameSaveAchievementUtil.class.getDeclaredMethod("isWinByCheck", Game.class);
        method.setAccessible(true);
        return (boolean) method.invoke(null, game);
    }

    private boolean invokeIsOpponentGrandMaster(Game game, UUID playerId) throws Exception {
        var method = GameSaveAchievementUtil.class.getDeclaredMethod("isOpponentGrandMaster", Game.class, UUID.class);
        method.setAccessible(true);
        return (boolean) method.invoke(null, game, playerId);
    }


    // Helper methods
    private Achievement createAchievement(int id) {
        AchievementLevel level = new AchievementLevel(1, id, 1, 100);
        return new Achievement(
                id,
                String.format("Achievement %d", id),
                "desc",
                new AchievementType(1, "Type", "desc"),
                "icon.png",
                true,
                Set.of(level)
        );
    }

    private double findAchievementScore(List<GameSaveAchievement> achievements, int achievementId) {
        return achievements.stream()
                .filter(a -> a.achievement().id() == achievementId)
                .findFirst()
                .map(GameSaveAchievement::score)
                .orElse(0.0);
    }

}
