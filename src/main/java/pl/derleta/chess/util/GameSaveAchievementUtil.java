package pl.derleta.chess.util;

import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.save.*;
import pl.derleta.chess.domain.model.reference.achievement.AchievementLevel;
import pl.derleta.chess.step.base.domain.model.MonthAchievementModel;
import pl.derleta.chess.step.base.domain.model.SeasonAchievementModel;
import pl.derleta.chess.step.base.domain.model.TournamentAchievementModel;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;


/**
 * Utility class for handling operations related to GameSaveAchievements.
 */
public final class GameSaveAchievementUtil {

    private static final int GOLD_POSITION = 1;
    private static final int MIN_TOP_RANKED_POSITION_FOR_ACHIEVEMENT_15 = 100;

    private GameSaveAchievementUtil() {
    }

    public static final int SEASON_AWARD_ACHIEVEMENT_START_POINT = 40;

    // Achievement IDs that have counters
    public static final int[] SEASON_ACHIEVEMENT_COUNTERS = {56};

    // Achievement IDs
    public static final int DISTINCT_CHESS_TITLES_ID = 1;

    public static final int DISTINCT_AWARD_ACHIEVEMENT_ID = 5;

    public static final int BEST_GLOBAL_POSITION_ACHIEVEMENT_ID = 8;

    public static final int MATCH_VETERAN_ACHIEVEMENT_ID = 11;
    public static final int UNYIELDING_ACHIEVEMENT_ID = 12;
    public static final int DRAW_STRATEGIST_ACHIEVEMENT_ID = 13;
    public static final int CLASSICAL_PLAYER_ACHIEVEMENT_ID = 14;
    public static final int TOP_100_RIVALS_ACHIEVEMENT_ID = 15;
    public static final int BLACK_WARRIOR_ACHIEVEMENT_ID = 16;
    public static final int LEAGUE_PLAYER_ACHIEVEMENT_ID = 17;
    public static final int CHALLENGER_ACHIEVEMENT_ID = 18;
    public static final int CHAMPIONSHIP_CONTENDER_ACHIEVEMENT_ID = 19;
    public static final int MASTERS_PLAYER_ACHIEVEMENT_ID = 20;

    public static final int VICTOR_ACHIEVEMENT_ID = 21;
    public static final int WINNING_STREAK_ACHIEVEMENT_ID = 22;
    public static final int BLACK_TRIUMPH_ACHIEVEMENT_ID = 23;
    public static final int TOURNAMENT_CHAMPION_ACHIEVEMENT_ID = 24;
    public static final int GRANDMASTER_SLAYER_ACHIEVEMENT_ID = 25;
    public static final int CHESS_TRIUMPH_ACHIEVEMENT_ID = 26;
    public static final int CLASSIC_MASTER_ACHIEVEMENT_ID = 27;

    public static final int TOTAL_MEDALS_ACHIEVEMENT_ID = 31;
    public static final int DISTINCT_TROPHY_ACHIEVEMENT_ID = 32;
    public static final int GOLD_MEDALS_ACHIEVEMENT_ID = 33;
    public static final int MEDAL_DEFENDER_ACHIEVEMENT_ID = 34;
    public static final int KO_MEDALS_ACHIEVEMENT_ID = 35;
    public static final int LEAGUE_MEDALS_ACHIEVEMENT_ID = 36;
    public static final int CHALLENGE_MEDALS_ACHIEVEMENT_ID = 37;
    public static final int SWISS_MEDALS_ACHIEVEMENT_ID = 38;
    public static final int CUP_ACHIEVEMENT_ID = 39;
    public static final int MASTERS_ACHIEVEMENT_ID = 40;

    public static final int COMPLETED_SEASONS_ACHIEVEMENT_ID = 51;
    public static final int MEDALS_IN_SINGLE_SEASON_ACHIEVEMENT_ID = 52;
    public static final int AWARDS_IN_SINGLE_SEASON_ACHIEVEMENT_ID = 53;
    public static final int GAMES_IN_SINGLE_SEASON_ACHIEVEMENT_ID = 54;
    public static final int WINS_IN_SINGLE_SEASON_ACHIEVEMENT_ID = 55;
    public static final int MVP_IN_SINGLE_SEASON_ACHIEVEMENT_ID = 56;
    public static final int LOSSES_IN_SINGLE_SEASON_ACHIEVEMENT_ID = 57;
    public static final int DRAWS_IN_SINGLE_SEASON_ACHIEVEMENT_ID = 58;
    public static final int GRANDMASTERS_VS_IN_SINGLE_SEASON_ACHIEVEMENT_ID = 59;
    public static final int SWISS_WINS_IN_SINGLE_SEASON_ACHIEVEMENT_ID = 60;

    public static final int BEST_SEASON_POSITION_ACHIEVEMENT_ID = 81;
    public static final int TOTAL_RATING_POINTS_ACHIEVEMENT_ID = 82;
    public static final int WINS_WITH_HIGHER_RANKED_ACHIEVEMENT_ID = 83;
    public static final int MONTHS_WITHOUT_DROPS_ACHIEVEMENT_ID = 84;
    public static final int RANKING_RISE_POSITION_ACHIEVEMENT_ID = 85;
    public static final int POINTS_IN_SINGLE_SEASON_ACHIEVEMENT_ID = 86;
    public static final int MONTHLY_TROOPER_ACHIEVEMENT_ID = 87;
    public static final int STEADY_TOP_100_ACHIEVEMENT_ID = 88;
    public static final int MIN_MONTH_SCORE_ACHIEVEMENT_ID = 89;
    public static final int MVP_POINTS_GATHERER_ACHIEVEMENT_ID = 90;

    /**
     * Updates the list of season achievements based on the provided update model.
     *
     * @param achievements The list of existing `GameSaveAchievement` objects to update.
     * @param updateModel  The `SeasonAchievementModel` containing the updated data for the season.
     * @return The updated list of `GameSaveAchievement` objects.
     */
    public static List<GameSaveAchievement> updateSeasonAchievements(List<GameSaveAchievement> achievements, SeasonAchievementModel updateModel) {
        checkAndSetAchievement(achievements, DISTINCT_CHESS_TITLES_ID, updateModel.distinctChessTitles());
        checkAndSetAchievement(achievements, DISTINCT_AWARD_ACHIEVEMENT_ID, updateModel.distinctPlayerAwards());
        updateAwardAchievements(achievements, updateModel.playerAwards());
        checkAndAddValueAchievement(achievements, COMPLETED_SEASONS_ACHIEVEMENT_ID, 1);
        checkAndSetAchievement(achievements, MEDALS_IN_SINGLE_SEASON_ACHIEVEMENT_ID, updateModel.playerMedals().size());
        checkAndSetAchievement(achievements, AWARDS_IN_SINGLE_SEASON_ACHIEVEMENT_ID, updateModel.playerAwards().size());
        checkAndSetAchievement(achievements, GAMES_IN_SINGLE_SEASON_ACHIEVEMENT_ID, updateModel.seasonRanking().totalGames());
        checkAndSetAchievement(achievements, WINS_IN_SINGLE_SEASON_ACHIEVEMENT_ID, updateModel.seasonRanking().wins());
        checkAndSetAchievement(achievements, MVP_IN_SINGLE_SEASON_ACHIEVEMENT_ID, updateModel.mvpAchievementCounter().value());
        checkAndSetLowerAchievement(achievements, LOSSES_IN_SINGLE_SEASON_ACHIEVEMENT_ID, updateModel.seasonRanking().loses());
        checkAndSetLowerAchievement(achievements, DRAWS_IN_SINGLE_SEASON_ACHIEVEMENT_ID, updateModel.seasonRanking().draws());
        checkAndSetAchievement(achievements, GRANDMASTERS_VS_IN_SINGLE_SEASON_ACHIEVEMENT_ID, updateModel.gamesAgainstGrandMaster());
        checkAndSetAchievement(achievements, SWISS_WINS_IN_SINGLE_SEASON_ACHIEVEMENT_ID, updateModel.winsInSwissGames());
        checkAndSetAchievement(achievements, POINTS_IN_SINGLE_SEASON_ACHIEVEMENT_ID, updateModel.seasonRanking().points());
        return achievements;
    }

    /**
     * Updates the list of tournament achievements based on the provided medals and tournament model.
     * <p>
     * This method processes the achievements of a player in a tournament, updating their scores
     * based on the number of distinct chess titles, distinct trophies, tournament wins, and medals earned. It also
     * handles specific achievements related to the type of tournament (e.g., league, knockout, etc.)
     * and checks for medal defender achievements.
     *
     * @param achievements The list of existing `GameSaveAchievement` objects to update.
     * @param medals       The list of `GameSaveMedal` objects representing the medals earned in the tournament.
     * @param model        The `TournamentAchievementModel` containing the player, trophies, and previous medals.
     * @return The updated list of `GameSaveAchievement` objects.
     */
    public static List<GameSaveAchievement> updateTournamentAchievements(List<GameSaveAchievement> achievements, List<GameSaveMedal> medals, TournamentAchievementModel model, int tournamentWinsCount) {
        // Retrieve the player from the tournament model
        var gameSavePlayer = model.gameSavePlayer();
        int chessTitles = gameSavePlayer.titles().size();
        // Update the distinct chess titles achievement
        checkAndSetAchievement(achievements, DISTINCT_CHESS_TITLES_ID, chessTitles);
        // Update the tournament champion achievement
        checkAndSetAchievement(achievements, TOURNAMENT_CHAMPION_ACHIEVEMENT_ID, tournamentWinsCount);

        // Calculate the number of distinct trophies with a gold position
        var distinctTrophies = model.trophies().stream()
                .filter(trophy -> trophy.bestPlace() == GOLD_POSITION)
                .distinct()
                .count();
        // Update the distinct trophies achievement
        checkAndSetAchievement(achievements, DISTINCT_TROPHY_ACHIEVEMENT_ID, distinctTrophies);

        // Find the medal for the current player
        var medal = medals.stream()
                .filter(item -> item.gameSavePlayer().id() == gameSavePlayer.id())
                .findFirst();
        if (medal.isPresent()) {
            var trophyId = medal.get().trophy().id();
            // Increment the total medals achievement
            checkAndAddValueAchievement(achievements, TOTAL_MEDALS_ACHIEVEMENT_ID, 1);
            if (medal.get().position() == GOLD_POSITION) {
                // Increment the gold medals achievement
                checkAndAddValueAchievement(achievements, GOLD_MEDALS_ACHIEVEMENT_ID, 1);
                // Check and update achievements based on the trophy type
                if (trophyId == TournamentUtils.LEAGUE_ID)
                    checkAndAddValueAchievement(achievements, LEAGUE_MEDALS_ACHIEVEMENT_ID, 1);
                if (TournamentUtils.KNOCKOUT_TOURNAMENT_TYPE_IDS.contains(trophyId)) {
                    checkAndAddValueAchievement(achievements, KO_MEDALS_ACHIEVEMENT_ID, 1);
                }
                if (TournamentUtils.CHALLENGE_TOURNAMENT_TYPE_IDS.contains(trophyId)) {
                    checkAndAddValueAchievement(achievements, CHALLENGE_MEDALS_ACHIEVEMENT_ID, 1);
                }
                if (TournamentUtils.SWISS_TOURNAMENT_TYPE_IDS.contains(trophyId)) {
                    checkAndAddValueAchievement(achievements, SWISS_MEDALS_ACHIEVEMENT_ID, 1);
                }
                if (TournamentUtils.CUP_TOURNAMENT_TYPE_IDS.contains(trophyId)) {
                    checkAndAddValueAchievement(achievements, CUP_ACHIEVEMENT_ID, 1);
                }
                if (trophyId == TournamentUtils.MASTERS_ID) {
                    checkAndAddValueAchievement(achievements, MASTERS_ACHIEVEMENT_ID, 1);
                }
            }
            // Check for a previous medal with the same trophy ID
            var previous = model.previousMedals().stream()
                    .filter(item -> item.trophy().id() == trophyId)
                    .findFirst();
            // Increment the medal defender achievement if the current medal position is not worse than the previous one
            if (previous.isPresent() && previous.get().position() <= medal.get().position()) {
                checkAndAddValueAchievement(achievements, MEDAL_DEFENDER_ACHIEVEMENT_ID, 1);
            }
        }
        return achievements;
    }

    /**
     * Updates the monthly achievements for a player based on the provided model.
     * <p>
     * This method processes various achievement updates, including
     * - Best global position
     * - Season-related achievements (e.g., best season position, total rating points)
     * - Monthly achievements (e.g., monthly trooper, steady top 100)
     * - Match-related achievements (e.g., games played, wins, losses)
     * </p>
     *
     * @param achievements The list of existing `GameSaveAchievement` objects to update.
     * @param model        The `MonthAchievementModel` containing the data for the current month.
     * @return The updated list of `GameSaveAchievement` objects.
     */
    public static List<GameSaveAchievement> updateMonthAchievements(List<GameSaveAchievement> achievements, MonthAchievementModel model) {
        var gameSavePlayerId = model.gameSave().gameSavePlayerId();

        // Update the best global position
        checkAndSetLowerAchievement(achievements, BEST_GLOBAL_POSITION_ACHIEVEMENT_ID, model.lastHistoryRanking().position());

        // Update season-related achievements if the player ranking exists
        findPlayerSeasonRanking(model.rankingSeasons(), gameSavePlayerId).ifPresent(rankingSeason -> {
            checkAndSetLowerAchievement(achievements, BEST_SEASON_POSITION_ACHIEVEMENT_ID, rankingSeason.position());
            checkAndSetAchievement(achievements, TOTAL_RATING_POINTS_ACHIEVEMENT_ID, rankingSeason.points());

            var winsWithHigherRanked = countPlayerWinsAgainstHigherRankedOpponents(gameSavePlayerId, model.games());
            if (winsWithHigherRanked > 0) {
                checkAndAddValueAchievement(achievements, WINS_WITH_HIGHER_RANKED_ACHIEVEMENT_ID, winsWithHigherRanked);
            }

            if (rankingSeason.difference() >= 0) {
                checkAndAddValueAchievement(achievements, MONTHS_WITHOUT_DROPS_ACHIEVEMENT_ID, 1);
                checkAndAddValueAchievement(achievements, RANKING_RISE_POSITION_ACHIEVEMENT_ID, rankingSeason.difference());
            }

            checkAndSetMVPGathererAchievement(achievements, model, rankingSeason);
        });

        // Update monthly achievements
        checkAndSetAchievement(achievements, MONTHLY_TROOPER_ACHIEVEMENT_ID, model.getCounterValue(MONTHLY_TROOPER_ACHIEVEMENT_ID));
        checkAndSetAchievement(achievements, STEADY_TOP_100_ACHIEVEMENT_ID, model.getCounterValue(STEADY_TOP_100_ACHIEVEMENT_ID));
        checkAndSetAchievement(achievements, MIN_MONTH_SCORE_ACHIEVEMENT_ID, model.getCounterValue(MIN_MONTH_SCORE_ACHIEVEMENT_ID));

        // Update match-related achievements
        updateMatchesAchievementGroups(achievements, model.games(), gameSavePlayerId);

        return achievements;
    }

    /**
     * Updates the achievement groups for a player based on their game statistics.
     * <p>
     * This method calculates various statistics from the provided list of games and updates
     * the corresponding achievements for the player. The achievements include metrics such as
     * total games played, games lost, games drawn, classical games, games against top 100 rivals,
     * games played as black, and games in specific tournament types (league, challenge, championship, masters).
     *
     * @param achievements     The list of existing `GameSaveAchievement` objects to update.
     * @param games            The list of `Game` objects representing the games played by the player.
     * @param gameSavePlayerId The unique identifier of the player whose achievements are being updated.
     */
    public static void updateMatchesAchievementGroups(List<GameSaveAchievement> achievements, List<Game> games, UUID gameSavePlayerId) {
        checkAndAddValueAchievement(achievements, MATCH_VETERAN_ACHIEVEMENT_ID, games.size());
        var lostGames = countPlayerLoses(gameSavePlayerId, games);
        checkAndAddValueAchievement(achievements, UNYIELDING_ACHIEVEMENT_ID, lostGames);
        var drawGames = countPlayerDraws(gameSavePlayerId, games);
        checkAndAddValueAchievement(achievements, DRAW_STRATEGIST_ACHIEVEMENT_ID, drawGames);
        var classicalGames = countClassicalGames(games);
        checkAndAddValueAchievement(achievements, CLASSICAL_PLAYER_ACHIEVEMENT_ID, classicalGames);
        var top100RivalsGames = countTopRivalsGames(gameSavePlayerId, games);
        checkAndAddValueAchievement(achievements, TOP_100_RIVALS_ACHIEVEMENT_ID, top100RivalsGames);
        var blackGames = countPlayerBlackGames(gameSavePlayerId, games);
        checkAndAddValueAchievement(achievements, BLACK_WARRIOR_ACHIEVEMENT_ID, blackGames);
        var leagueGames = countLeagueGames(games);
        checkAndAddValueAchievement(achievements, LEAGUE_PLAYER_ACHIEVEMENT_ID, leagueGames);
        var challengeGames = countChallengeGames(games);
        checkAndAddValueAchievement(achievements, CHALLENGER_ACHIEVEMENT_ID, challengeGames);
        var championshipGames = countChampionshipGames(games);
        checkAndAddValueAchievement(achievements, CHAMPIONSHIP_CONTENDER_ACHIEVEMENT_ID, championshipGames);
        var mastersGames = countMastersGames(games);
        checkAndAddValueAchievement(achievements, MASTERS_PLAYER_ACHIEVEMENT_ID, mastersGames);
    }


    /**
     * Updates the MVP Points Gatherer achievement for the player if they are ranked first
     * and have a positive point difference compared to the second-place player.
     *
     * @param achievements  The list of existing `GameSaveAchievement` objects to update.
     * @param model         The `MonthAchievementModel` containing the ranking data for the month.
     * @param rankingSeason The `GameSaveRankingSeason` of the player being evaluated.
     */
    private static void checkAndSetMVPGathererAchievement(List<GameSaveAchievement> achievements, MonthAchievementModel model, GameSaveRankingSeason rankingSeason) {
        if (rankingSeason.position() != 1) {
            return;
        }

        var secondPlaceRanking = model.rankingSeasons().stream()
                .filter(ranking -> ranking.position() == 2)
                .findFirst()
                .orElse(null);

        if (secondPlaceRanking == null) {
            return;
        }

        var pointDifference = rankingSeason.points() - secondPlaceRanking.points();
        if (pointDifference > 0) {
            checkAndAddValueAchievement(achievements, MVP_POINTS_GATHERER_ACHIEVEMENT_ID, pointDifference);
        }
    }

    /**
     * Counts the number of games where the player with the given ID has won against higher-ranked opponents.
     *
     * @param gameSavePlayerId The unique identifier of the player.
     * @param games            The list of games to analyze.
     * @return The count of games where the player won against higher-ranked opponents.
     */
    private static int countPlayerWinsAgainstHigherRankedOpponents(final UUID gameSavePlayerId, final List<Game> games) {
        return Math.toIntExact(games.stream()
                .filter(game -> isPlayerWin(game, gameSavePlayerId))
                .filter(game -> isOpponentHigherRanked(game, gameSavePlayerId))
                .count());
    }

    /**
     * Counts the number of games where the player with the given ID has lost.
     *
     * @param gameSavePlayerId The unique identifier of the player.
     * @param games            The list of games to analyze.
     * @return The count of games where the player lost.
     */
    private static int countPlayerLoses(final UUID gameSavePlayerId, final List<Game> games) {
        return Math.toIntExact(games.stream()
                .filter(game -> isPlayerLose(game, gameSavePlayerId))
                .count());
    }

    /**
     * Counts the number of games where the player with the given ID has drawn.
     *
     * @param gameSavePlayerId The unique identifier of the player.
     * @param games            The list of games to analyze.
     * @return The count of games where the player drew.
     */
    private static int countPlayerDraws(final UUID gameSavePlayerId, final List<Game> games) {
        return Math.toIntExact(games.stream()
                .filter(game -> isPlayerDraw(game, gameSavePlayerId))
                .count());
    }

    /**
     * Counts the number of classical games in the provided list of games.
     *
     * @param games The list of games to analyze.
     * @return The count of classical games.
     */
    private static int countClassicalGames(List<Game> games) {
        return Math.toIntExact(games.stream()
                .filter(item -> GameUtils.CLASSICAL_GAME_TYPE_IDS.contains(item.gameType().id()))
                .count());
    }

    /**
     * Counts the number of games where the opponent of the player with the given ID is ranked in the top 100.
     *
     * @param gameSavePlayerId The unique identifier of the player.
     * @param games            The list of games to analyze.
     * @return The count of games against top 100 ranked opponents.
     */
    private static int countTopRivalsGames(final UUID gameSavePlayerId, final List<Game> games) {
        return Math.toIntExact(games.stream()
                .filter(game -> isOpponentTopRanked(game, gameSavePlayerId))
                .count());
    }

    /**
     * Counts the number of games where the player with the given ID played as the black player.
     *
     * @param gameSavePlayerId The unique identifier of the player.
     * @param games            The list of games to analyze.
     * @return The count of games where the player played as black.
     */
    private static int countPlayerBlackGames(UUID gameSavePlayerId, List<Game> games) {
        return Math.toIntExact(games.stream()
                .filter(game -> game.blackPlayerId().equals(gameSavePlayerId))
                .count());
    }

    /**
     * Counts the number of league games in the provided list of games.
     *
     * @param games The list of games to analyze.
     * @return The count of league games.
     */
    private static int countLeagueGames(List<Game> games) {
        return Math.toIntExact(games.stream()
                .filter(game -> game.tournamentId() == TournamentUtils.LEAGUE_ID)
                .count());
    }

    /**
     * Counts the number of challenge games in the provided list of games.
     *
     * @param games The list of games to analyze.
     * @return The count of challenge games.
     */
    private static int countChallengeGames(List<Game> games) {
        return Math.toIntExact(games.stream()
                .filter(game -> TournamentUtils.CHALLENGE_TOURNAMENT_TYPE_IDS.contains(game.tournamentId()))
                .count());
    }

    /**
     * Counts the number of championship games in the provided list of games.
     *
     * @param games The list of games to analyze.
     * @return The count of championship games.
     */
    private static int countChampionshipGames(List<Game> games) {
        return Math.toIntExact(games.stream()
                .filter(game -> game.tournamentId() == TournamentUtils.WORLD_CUP_ID)
                .count());
    }

    /**
     * Counts the number of masters games in the provided list of games.
     *
     * @param games The list of games to analyze.
     * @return The count of masters games.
     */
    private static int countMastersGames(List<Game> games) {
        return Math.toIntExact(games.stream()
                .filter(game -> game.tournamentId() == TournamentUtils.MASTERS_ID)
                .count());
    }

    /**
     * Finds the ranking season for a specific player based on their unique identifier.
     *
     * @param gameSaveRankingSeasons The list of `GameSaveRankingSeason` objects to search through.
     * @param uuid                   The unique identifier of the player whose ranking season is to be found.
     * @return An `Optional` containing the `GameSaveRankingSeason` for the player if found, or an empty `Optional` if not.
     */
    private static Optional<GameSaveRankingSeason> findPlayerSeasonRanking(List<GameSaveRankingSeason> gameSaveRankingSeasons, UUID uuid) {
        return gameSaveRankingSeasons.stream()
                .filter(ranking -> ranking.gameSavePlayerId().equals(uuid))
                .findFirst();
    }

    /**
     * Checks if the player with the given ID has won the game.
     *
     * @param game             The game to check.
     * @param gameSavePlayerId The ID of the player to check.
     * @return True if the player has won, false otherwise.
     */
    private static boolean isPlayerWin(Game game, UUID gameSavePlayerId) {
        var whiteScore = game.whitePlayerScore();
        var blackScore = game.blackPlayerScore();
        if (whiteScore != null) {
            boolean isWhitePlayer = game.whitePlayerId().equals(gameSavePlayerId) || game.whitePlayerScore().playerId().equals(gameSavePlayerId);
            if (isWhitePlayer && whiteScore.isWinScore()) return true;
        }
        if (blackScore != null) {
            boolean isBlackPlayer = game.blackPlayerId().equals(gameSavePlayerId) || game.blackPlayerScore().playerId().equals(gameSavePlayerId);
            return isBlackPlayer && blackScore.isWinScore();
        }
        return false;
    }

    /**
     * Checks if the player with the given ID has lost the game.
     *
     * @param game             The game to check.
     * @param gameSavePlayerId The ID of the player to check.
     * @return True if the player has lost, false otherwise.
     */
    private static boolean isPlayerLose(Game game, UUID gameSavePlayerId) {
        var whiteScore = game.whitePlayerScore();
        var blackScore = game.blackPlayerScore();
        if (whiteScore != null) {
            boolean isWhitePlayer = game.whitePlayerId().equals(gameSavePlayerId) || game.whitePlayerScore().playerId().equals(gameSavePlayerId);
            if (isWhitePlayer && whiteScore.isLoseScore()) return true;
        }
        if (blackScore != null) {
            boolean isBlackPlayer = game.blackPlayerId().equals(gameSavePlayerId) || game.blackPlayerScore().playerId().equals(gameSavePlayerId);
            return isBlackPlayer && blackScore.isLoseScore();
        }
        return false;
    }

    /**
     * Checks if the player with the given ID has drawn the game.
     *
     * @param game             The game to check.
     * @param gameSavePlayerId The ID of the player to check.
     * @return True if the game is a draw for the player, false otherwise.
     */
    private static boolean isPlayerDraw(Game game, UUID gameSavePlayerId) {
        var whiteScore = game.whitePlayerScore();
        var blackScore = game.blackPlayerScore();
        if (whiteScore != null) {
            boolean isWhitePlayer = game.whitePlayerId().equals(gameSavePlayerId) || game.whitePlayerScore().playerId().equals(gameSavePlayerId);
            if (isWhitePlayer && whiteScore.isDrawScore()) return true;
        }
        if (blackScore != null) {
            boolean isBlackPlayer = game.blackPlayerId().equals(gameSavePlayerId) || game.blackPlayerScore().playerId().equals(gameSavePlayerId);
            return isBlackPlayer && blackScore.isDrawScore();
        }
        return false;
    }

    /**
     * Checks if the opponent of the player with the given ID is higher ranked.
     *
     * @param game             The game to check.
     * @param gameSavePlayerId The ID of the player to check.
     * @return True if the opponent is higher ranked, false otherwise.
     */
    private static boolean isOpponentHigherRanked(Game game, UUID gameSavePlayerId) {
        boolean isPlayerWhite = game.whitePlayerId().equals(gameSavePlayerId);
        var player = isPlayerWhite ? game.whitePlayer() : game.blackPlayer();
        var opponent = isPlayerWhite ? game.blackPlayer() : game.whitePlayer();
        var opponentRanking = opponent.rankingGlobal();
        var playerRanking = player.rankingGlobal();
        if (opponentRanking == null || playerRanking == null) {
            return false;
        }
        return opponentRanking.position() > playerRanking.position();
    }

    /**
     * Checks if the opponent of the player with the given ID is in the top 100 rankings.
     *
     * @param game             The game to check.
     * @param gameSavePlayerId The ID of the player to check.
     * @return True if the opponent is ranked in the top 100, false otherwise.
     */
    private static boolean isOpponentTopRanked(Game game, UUID gameSavePlayerId) {
        boolean isPlayerWhite = game.whitePlayerId().equals(gameSavePlayerId);
        var opponent = isPlayerWhite ? game.blackPlayer() : game.whitePlayer();
        var opponentRanking = opponent.rankingGlobal();
        return opponentRanking != null && opponentRanking.position() <= MIN_TOP_RANKED_POSITION_FOR_ACHIEVEMENT_15;
    }

    /**
     * Checks if the achievement with the given ID exists in the list and if its score is lower than the provided value.
     * If so, updates its score and recalculates its level and progresses to the next level.
     * The update is performed in-place on the provided list.
     *
     * @param achievements  The list of GameSaveAchievements to search and update.
     * @param achievementId The ID of the achievement to check.
     * @param score         The new score to set if it is higher than the current score.
     */
    public static void checkAndSetAchievement(List<GameSaveAchievement> achievements, int achievementId, double score) {
        for (int i = 0; i < achievements.size(); i++) {
            if (achievements.get(i).achievement().id() == achievementId) {
                if (achievements.get(i).score() < score) {
                    var achievement = achievements.get(i);
                    achievements.set(i, setScoreGameSaveAchievement(achievement, score));
                    return;
                }
            }
        }
    }

    /**
     * Adds the specified value to the score of the achievement with the given ID if it exists in the list.
     * The score, level, and progress to the next level are updated in-place.
     *
     * @param achievements  The list of GameSaveAchievements to search and update.
     * @param achievementId The ID of the achievement to update.
     * @param value         The value to add to the achievement's score.
     */
    public static void checkAndAddValueAchievement(List<GameSaveAchievement> achievements, int achievementId, double value) {
        for (int i = 0; i < achievements.size(); i++) {
            if (achievements.get(i).achievement().id() == achievementId) {
                var achievement = achievements.get(i);
                achievements.set(i, addScoreGameSaveAchievement(achievement, value));
                break;
            }
        }
    }

    /**
     * Checks if the achievement with the given ID exists in the list and if its score is higher than the provided value.
     * If so, updates its score to the lower value and recalculates its level and progresses to the next level.
     * The update is performed in-place on the provided list.
     *
     * @param achievements  The list of GameSaveAchievements to search and update.
     * @param achievementId The ID of the achievement to check.
     * @param score         The new score to set if it is lower than the current score.
     */
    public static void checkAndSetLowerAchievement(List<GameSaveAchievement> achievements, int achievementId, double score) {
        for (int i = 0; i < achievements.size(); i++) {
            if (achievements.get(i).achievement().id() == achievementId) {
                if (achievements.get(i).score() > score) {
                    var achievement = achievements.get(i);
                    achievements.set(i, setScoreGameSaveAchievement(achievement, score));
                    return;
                }
            }
        }
    }

    /**
     * Updates the list of GameSaveAchievements based on the provided list of GameSaveAwards.
     *
     * @param achievements The list of existing GameSaveAchievements.
     * @param awards       The list of GameSaveAwards to process.
     */
    public static void updateAwardAchievements(List<GameSaveAchievement> achievements, final List<GameSaveAward> awards) {
        for (var gameSaveAward : awards) {
            int achievementId = SEASON_AWARD_ACHIEVEMENT_START_POINT + gameSaveAward.award().id();
            for (int i = 0; i < achievements.size(); i++) {
                var achievement = achievements.get(i);
                if (achievement.achievement().id() == achievementId) {
                    achievements.set(i, addScoreGameSaveAchievement(achievement, 1));
                    break;
                }
            }
        }
    }

    /**
     * Adds a score to a GameSaveAchievement and recalculates its level and progress to the next level.
     *
     * @param gameSaveAchievement The GameSaveAchievement to update.
     * @param addValue            The value to add to the score.
     * @return A new GameSaveAchievement instance with updated values.
     */
    static GameSaveAchievement addScoreGameSaveAchievement(GameSaveAchievement gameSaveAchievement, double addValue) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        double score = gameSaveAchievement.score() + addValue;
        int level = calculateLevel(score, gameSaveAchievement.achievement().levels());
        double toNextLevel = calculateToNextLevel(score, gameSaveAchievement.achievement().levels(), level);
        return new GameSaveAchievement(
                gameSaveAchievement.gameSaveId(),
                gameSaveAchievement.achievement(),
                score,
                level,
                toNextLevel,
                gameSaveAchievement.createdAt(),
                now
        );
    }

    /**
     * Updates the score of the given GameSaveAchievement, recalculates its level and the distance to the next level.
     *
     * @param gameSaveAchievement The achievement to update.
     * @param newValue            The new score value to set.
     * @return A new GameSaveAchievement instance with the updated score, level, and distance to the next level.
     */
    static GameSaveAchievement setScoreGameSaveAchievement(GameSaveAchievement gameSaveAchievement, double newValue) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        int level = calculateLevel(newValue, gameSaveAchievement.achievement().levels());
        double toNextLevel = calculateToNextLevel(newValue, gameSaveAchievement.achievement().levels(), level);
        return new GameSaveAchievement(
                gameSaveAchievement.gameSaveId(),
                gameSaveAchievement.achievement(),
                newValue,
                level,
                toNextLevel,
                gameSaveAchievement.createdAt(),
                now
        );
    }

    /**
     * Calculates the level of an achievement based on the given score and levels.
     *
     * @param score  The current score of the achievement.
     * @param levels The set of levels associated with the achievement.
     * @return The calculated level.
     */
    static int calculateLevel(double score, Set<AchievementLevel> levels) {
        return levels.stream()
                .filter(level -> score >= level.value())
                .mapToInt(AchievementLevel::level)
                .max()
                .orElse(0);
    }

    /**
     * Calculates the remaining score required to reach the next level of an achievement.
     *
     * @param score  The current score of the achievement.
     * @param levels The set of levels associated with the achievement.
     * @param level  The current level of the achievement.
     * @return The score required to reach the next level, or 0.0 if no next level exists.
     */
    static double calculateToNextLevel(double score, Set<AchievementLevel> levels, int level) {
        return levels.stream()
                .filter(item -> item.level() == (level + 1))
                .findFirst()
                .map(item -> item.value() - score)
                .orElse(0.0);
    }

    /**
     * Resets the value of an existing GameSaveAchievementCounter to 0.0 while retaining
     * its other properties such as achievement ID, game save ID, creation timestamp,
     * and update timestamp.
     *
     * @param existing The existing GameSaveAchievementCounter to reset.
     * @return A new GameSaveAchievementCounter instance with the value reset to 0.0.
     */
    public static GameSaveAchievementCounter resetCounter(GameSaveAchievementCounter existing) {
        return new GameSaveAchievementCounter(
                existing.achievementId(),
                existing.gameSaveId(),
                0.0,
                existing.createdAt(),
                existing.updatedAt()
        );
    }

    /**
     * Creates a new GameSaveAchievementCounter with the specified achievement ID.
     * If the provided list of counters is not empty, the game save ID of the first
     * counter in the list is used; otherwise, the game save ID is set to null.
     * The value is initialized to 0.0, and the creation and update timestamps are set to the current time.
     *
     * @param model         The list of existing GameSaveAchievementCounters.
     * @param achievementId The ID of the achievement for the new counter.
     * @return A new GameSaveAchievementCounter instance.
     */
    public static GameSaveAchievementCounter createNewCounter(List<GameSaveAchievementCounter> model, int achievementId) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        var gameSaveId = model.isEmpty() ? null : model.getFirst().gameSaveId();
        return new GameSaveAchievementCounter(
                achievementId,
                gameSaveId,
                0.0,
                now,
                now
        );
    }

    /**
     * Updates the event achievements for a player based on their game results and counters.
     *
     * @param achievements The list of existing `GameSaveAchievement` objects to update.
     * @param counters     The list of `GameSaveAchievementCounter` objects representing achievement counters.
     * @param games        The list of `Game` objects representing the games played by the player.
     * @param player       The `GameSavePlayer` object representing the player whose achievements are being updated.
     * @return The updated list of `GameSaveAchievement` objects.
     */
    public static List<GameSaveAchievement> updateEventAchievements(List<GameSaveAchievement> achievements, List<GameSaveAchievementCounter> counters, List<Game> games, GameSavePlayer player) {
        // Update achievements based on counters
        AchievementCountersUtils.getValidResetEventCounters(counters).forEach(counter ->
                checkAndAddValueAchievement(achievements, counter.achievementId(), counter.value())
        );

        // Update player ranking achievements
        checkAndSetAchievement(achievements, VICTOR_ACHIEVEMENT_ID, player.rankingGlobal().wins());
        checkAndSetAchievement(achievements, WINNING_STREAK_ACHIEVEMENT_ID, player.rankingGlobal().bestWinInRow());

        // Count the number of games the player won as the black player
        long blackWins = games.stream()
                .filter(game -> game.blackPlayerId().equals(player.id()) && game.blackPlayerScore().isWinScore())
                .count();
        if (blackWins > 0) checkAndAddValueAchievement(achievements, BLACK_TRIUMPH_ACHIEVEMENT_ID, blackWins);

        // Filter the games where the player won
        var wins = games.stream()
                .filter(game -> isPlayerWin(game, player.id()))
                .toList();

        // Count the number of wins against grandmasters
        long winsAgainstGrandMasters = wins.stream()
                .filter(game -> isOpponentGrandMaster(game, player.id()))
                .count();
        if (winsAgainstGrandMasters > 0)
            checkAndAddValueAchievement(achievements, GRANDMASTER_SLAYER_ACHIEVEMENT_ID, winsAgainstGrandMasters);

        // Count the number of wins by checkmate
        long winsByCheck = wins.stream()
                .filter(GameSaveAchievementUtil::isWinByCheck)
                .count();
        if (winsByCheck > 0)
            checkAndAddValueAchievement(achievements, CHESS_TRIUMPH_ACHIEVEMENT_ID, winsByCheck);

        // Count the number of wins in classical games
        long winsClassicGames = wins.stream()
                .filter(game -> GameUtils.CLASSICAL_GAME_TYPE_IDS.contains(game.gameType().id()))
                .count();
        if (winsClassicGames > 0)
            checkAndAddValueAchievement(achievements, CLASSIC_MASTER_ACHIEVEMENT_ID, winsClassicGames);

        return achievements;
    }

    /**
     * Checks if the opponent in the given game is a grandmaster.
     *
     * @param game     The `Game` object representing the game to check.
     * @param playerId The ID of the player whose opponent is being checked.
     * @return `true` if the opponent is a grandmaster, `false` otherwise.
     */
    private static boolean isOpponentGrandMaster(final Game game, final UUID playerId) {
        if (game.whitePlayerId().equals(playerId)) {
            return game.blackPlayer().titles().stream()
                    .anyMatch(title -> ChessTitlesUtil.GRAND_MASTER_TITLES.contains(title.id()));
        } else if (game.blackPlayerId().equals(playerId)) {
            return game.whitePlayer().titles().stream()
                    .anyMatch(title -> ChessTitlesUtil.GRAND_MASTER_TITLES.contains(title.id()));
        }
        return false;
    }

    /**
     * Checks if checkmate won the game.
     *
     * @param game The `Game` object representing the game to check.
     * @return `true` if the game was won by checkmate, `false` otherwise.
     */
    private static boolean isWinByCheck(final Game game) {
        return game.whitePlayerScore().isCheckmateScore() || game.blackPlayerScore().isCheckmateScore();
    }
}
