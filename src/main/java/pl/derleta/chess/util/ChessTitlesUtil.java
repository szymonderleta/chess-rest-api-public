package pl.derleta.chess.util;

import pl.derleta.chess.domain.model.game.save.GameSaveChessTitle;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.model.reference.ChessTitle;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Utility class for assigning and retrieving chess titles based on season and tournament results.
 *
 * <p>This class centralizes title-related logic and constants:
 * <ul>
 *   <li>Predefined chess title constants (e.g., GRANDMASTER, FIDE_MASTER).</li>
 *   <li>Helpers to compute new season titles from season rankings.</li>
 *   <li>Helpers to generate tournament and league titles based on tournament phases.</li>
 *   <li>Lookup methods for promoted, degradation and no-change titles per phase.</li>
 * </ul>
 *
 * <p>All members are static and the class is not instantiable.
 *
 * <p>Thread-safety: stateless; methods produce new instances and may be used concurrently.
 *
 * @see pl.derleta.chess.domain.model.reference.ChessTitle
 * @see pl.derleta.chess.domain.model.game.save.GameSaveChessTitle
 * @since 1.0
 */
public final class ChessTitlesUtil {

    private ChessTitlesUtil() {
    }

    public static final List<Integer> GRAND_MASTER_TITLES = List.of(1, 5); // GM and WGM Titles

    public static final int GENDER_FEMALE_ID = 1;

    public static final int SEASON_RANKING_MIN_POS_FOR_CHESS_TITLE = 200;

    public static final int SEASON_RANKING_POS_BEST_PLAYER = 1;
    public static final int SEASON_RANKING_POS_GRANDMASTER = 10;
    public static final int SEASON_RANKING_POS_INTERNATIONAL_MASTER = 25;
    public static final int SEASON_RANKING_POS_FIDE_MASTER = 50;
    public static final int SEASON_RANKING_POS_CANDIDATE_MASTER = 100;
    public static final int SEASON_RANKING_POS_WOMEN_GRANDMASTER = 20;
    public static final int SEASON_RANKING_POS_WOMEN_INTERNATIONAL_MASTER = 50;
    public static final int SEASON_RANKING_POS_WOMEN_FIDE_MASTER = 100;
    public static final int SEASON_RANKING_POS_WOMEN_CANDIDATE_MASTER = 200;

    public static final ChessTitle GRANDMASTER = new ChessTitle(1, "Grandmaster", "GM", "Added at the end of season to male players in top 10 of season ranking");
    public static final ChessTitle INTERNATIONAL_MASTER = new ChessTitle(2, "International Master", "IM", "Added at the end of season to male players in top 25 of season ranking");
    public static final ChessTitle FIDE_MASTER = new ChessTitle(3, "FIDE Master", "FM", "Added at the end of season to male players in top 50 of season ranking");
    public static final ChessTitle CANDIDATE_MASTER = new ChessTitle(4, "Candidate Master", "CM", "Added at the end of season to male players in top 100 of season ranking");
    public static final ChessTitle WOMEN_GRANDMASTER = new ChessTitle(5, "Women Grandmaster", "WGM", "Added at the end of season to female players in top 20 of season ranking");
    public static final ChessTitle WOMEN_INTERNATIONAL_MASTER = new ChessTitle(6, "Women International Master", "WIM", "Added at the end of season to female players in top 50 of season ranking");
    public static final ChessTitle WOMEN_FIDE_MASTER = new ChessTitle(7, "Women FIDE Master", "WFM", "Added at the end of season to female players in top 100 of season ranking");
    public static final ChessTitle WOMEN_CANDIDATE_MASTER = new ChessTitle(8, "Women Candidate Master", "WCM", "Added at the end of season to female players in top 200 of season ranking");
    public static final ChessTitle NATIONAL_MASTER = new ChessTitle(9, "National Master", "NM", "Added for winning Swiss National Cup");
    public static final ChessTitle CONTINENTAL_CHAMPION = new ChessTitle(10, "Continental Champion", "CC", "Added for winning Swiss Continental Cup");
    public static final ChessTitle TOURNAMENT_MASTER = new ChessTitle(11, "Tournament Master", "TM", "Added for winning Tournament");
    public static final ChessTitle MASTER_OF_PUPPETS = new ChessTitle(12, "Master of Puppets", "MP", "Added for winning MASTERS Tournament");
    public static final ChessTitle BEST_RANK_PLAYER = new ChessTitle(13, "Best Rank Player", "BR", "Added for best player in ranking, at the end of season");
    public static final ChessTitle WORLD_CHAMPION = new ChessTitle(14, "World Champion", "WC", "Added for winning World Cup");
    public static final ChessTitle MASTER_DIVISION_PLAYER = new ChessTitle(15, "Master Division Player", "MD", "Added for players that are promoted do Master League");
    public static final ChessTitle DIVISION_1_PLAYER = new ChessTitle(16, "Division 1 Player", "D1", "Added for players that are promoted do Division 1 League");
    public static final ChessTitle DIVISION_2_PLAYER = new ChessTitle(17, "Division 2 Player", "D2", "Added for players that are promoted do Division 2 League");
    public static final ChessTitle DIVISION_3_PLAYER = new ChessTitle(18, "Division 3 Player", "D3", "Added for players that are promoted do Division 3 League");
    public static final ChessTitle DIVISION_4_PLAYER = new ChessTitle(19, "Division 4 Player", "D4", "Added for players that are promoted do Division 4 League");
    public static final ChessTitle DIVISION_5_PLAYER = new ChessTitle(20, "Division 5 Plater", "D5", "Added for players that are promoted do Division 5 League");

    /**
     * Generates a list of GameSaveChessTitle objects for players based on their rankings and gender.
     * <p>
     * This method assigns chess titles to players at the end of a season based on their ranking positions.
     * Male and female players are processed separately, and specific titles are assigned based on predefined
     * ranking thresholds.
     *
     * @param gameSaveRankingSeasonList A list of GameSaveRankingSeason objects representing the players and their rankings.
     *                                  Each object contains player information, gender and ranking position.
     * @return A list of GameSaveChessTitle objects representing the assigned chess titles for eligible players.
     * The list includes titles for both male and female players and the best-ranked player.
     */
    public static List<GameSaveChessTitle> getNewSeasonChessTitles(List<GameSaveRankingSeason> gameSaveRankingSeasonList) {
        // Filter the list into female and non-female players based on gender ID
        List<GameSaveRankingSeason> femalePlayers = gameSaveRankingSeasonList.stream()
                .filter(item -> item.gameSavePlayerGenderId().equals(GENDER_FEMALE_ID))
                .toList();
        List<GameSaveRankingSeason> notFemalePlayers = gameSaveRankingSeasonList.stream()
                .filter(item -> !item.gameSavePlayerGenderId().equals(GENDER_FEMALE_ID))
                .toList();

        // Initialize the list to store the resulting chess titles
        List<GameSaveChessTitle> chessTitles = new ArrayList<>();

        // Assign titles to non-female players based on their ranking positions
        chessTitles.addAll(getChessTitles(notFemalePlayers, GRANDMASTER, SEASON_RANKING_POS_GRANDMASTER));
        chessTitles.addAll(getChessTitles(notFemalePlayers, INTERNATIONAL_MASTER, SEASON_RANKING_POS_INTERNATIONAL_MASTER));
        chessTitles.addAll(getChessTitles(notFemalePlayers, FIDE_MASTER, SEASON_RANKING_POS_FIDE_MASTER));
        chessTitles.addAll(getChessTitles(notFemalePlayers, CANDIDATE_MASTER, SEASON_RANKING_POS_CANDIDATE_MASTER));

        // Assign titles to female players based on their ranking positions
        chessTitles.addAll(getChessTitles(femalePlayers, WOMEN_GRANDMASTER, SEASON_RANKING_POS_WOMEN_GRANDMASTER));
        chessTitles.addAll(getChessTitles(femalePlayers, WOMEN_INTERNATIONAL_MASTER, SEASON_RANKING_POS_WOMEN_INTERNATIONAL_MASTER));
        chessTitles.addAll(getChessTitles(femalePlayers, WOMEN_FIDE_MASTER, SEASON_RANKING_POS_WOMEN_FIDE_MASTER));
        chessTitles.addAll(getChessTitles(femalePlayers, WOMEN_CANDIDATE_MASTER, SEASON_RANKING_POS_WOMEN_CANDIDATE_MASTER));

        // Assign the "Best Rank Player" title to the top-ranked player
        chessTitles.addAll(getChessTitles(gameSaveRankingSeasonList, BEST_RANK_PLAYER, SEASON_RANKING_POS_BEST_PLAYER));

        // Return the list of assigned chess titles
        return chessTitles;
    }

    /**
     * Generates a collection of GameSaveChessTitle objects for players who meet the criteria for a specific chess title.
     *
     * @param gameSaveRankingSeasonList A list of GameSaveRankingSeason objects representing the players and their rankings.
     *                                  Only players whose positions are less than or equal to the specified minimum position
     *                                  and who do not already have the given chess title are considered.
     * @param chessTitle                The ChessTitle to be assigned to eligible players. Must not be null.
     * @param minPosition               The maximum ranking position (inclusive) for a player to be eligible for the title.
     * @return A collection of GameSaveChessTitle objects representing the assigned titles for eligible players.
     */
    private static Collection<GameSaveChessTitle> getChessTitles(List<GameSaveRankingSeason> gameSaveRankingSeasonList, ChessTitle chessTitle, int minPosition) {
        int chessTitleId = chessTitle.id();

        List<GameSaveRankingSeason> candidates = gameSaveRankingSeasonList.stream()
                .filter(item -> item.position() <= minPosition)
                .filter(item -> item.gameSavePlayerTitles().stream()
                        .noneMatch(title -> title.id().equals(chessTitleId)))
                .toList();
        Timestamp now = new Timestamp(System.currentTimeMillis());

        return candidates.stream()
                .map(item -> new GameSaveChessTitle(
                        UUID.randomUUID(),
                        item.gameSaveId(),
                        item.gameSavePlayerLongId(),
                        chessTitle,
                        now,
                        now
                ))
                .toList();
    }

    /**
     * Generates a list of GameSaveChessTitle objects for a new tournament based on the tournament ID.
     *
     * @param titleCandidates A list of SeasonGroupPlayer objects representing the players eligible for the chess title.
     *                        If the list is empty, the method returns an empty list.
     * @param tempPhases      A list of TempTournamentPhase objects representing the tournament phases.
     *                        Used to determine promotion and degradation positions for league titles.
     * @return A list of GameSaveChessTitle objects containing the assigned chess titles and metadata.
     * Returns an empty list if titleCandidates is empty.
     */
    public static List<GameSaveChessTitle> getNewTournamentChessTitles(List<SeasonGroupPlayer> titleCandidates, List<TempTournamentPhase> tempPhases) {
        if (titleCandidates.isEmpty()) return List.of();
        var tournamentId = titleCandidates.getFirst().tournamentId();
        switch (tournamentId) {
            case TournamentUtils.LEAGUE_ID -> {
                return getLeagueTitles(titleCandidates, tempPhases);
            }
            case TournamentUtils.WORLD_CUP_ID -> {
                return getGameSaveChessTitles(titleCandidates, WORLD_CHAMPION);
            }
            case TournamentUtils.SWISS_NATIONAL_ID -> {
                return getGameSaveChessTitles(titleCandidates, NATIONAL_MASTER);
            }
            case TournamentUtils.SWISS_CONTINENTAL_ID -> {
                return getGameSaveChessTitles(titleCandidates, CONTINENTAL_CHAMPION);
            }
            case TournamentUtils.MASTERS_ID -> {
                return getGameSaveChessTitles(titleCandidates, MASTER_OF_PUPPETS);
            }
            default -> {
                return getGameSaveChessTitles(titleCandidates, TOURNAMENT_MASTER);
            }
        }
    }

    /**
     * Generates a list of GameSaveChessTitle objects for the given title candidates and chess title.
     *
     * @param titleCandidates A list of SeasonGroupPlayer objects representing the players eligible for the chess title.
     *                        If null or empty, the method returns an empty list.
     * @param chessTitle      The ChessTitle to be assigned to the players. Must not be null.
     * @return A list of GameSaveChessTitle objects containing the assigned chess titles and metadata.
     * Returns an empty list if titleCandidates is null or empty.
     * @throws NullPointerException if chessTitle is null.
     */
    public static List<GameSaveChessTitle> getGameSaveChessTitles(List<SeasonGroupPlayer> titleCandidates, ChessTitle chessTitle) {
        if (chessTitle == null) {
            throw new NullPointerException("chessTitle must not be null");
        }
        if (titleCandidates == null || titleCandidates.isEmpty()) {
            return List.of();
        }
        List<GameSaveChessTitle> result = new ArrayList<>();
        var now = new Timestamp(System.currentTimeMillis());
        for (var titleCandidate : titleCandidates) {
            result.add(getGameSaveChessTitle(titleCandidate, chessTitle, now));
        }
        return result;
    }

    /**
     * Assigns league titles to players based on their positions and tournament phases.
     *
     * @param titleCandidates A list of players (SeasonGroupPlayer) who are candidates for league titles.
     *                        Each candidate contains information about their phase and position.
     * @param tempPhases      A list of temporary tournament phases (TempTournamentPhase) that define
     *                        promotion and degradation positions for each phase.
     * @return A list of GameSaveChessTitle objects representing the assigned titles for the players.
     */
    public static List<GameSaveChessTitle> getLeagueTitles(List<SeasonGroupPlayer> titleCandidates, List<TempTournamentPhase> tempPhases) {
        List<GameSaveChessTitle> result = new ArrayList<>();

        // Group candidates by phase ID
        var groupedByPhase = titleCandidates.stream()
                .collect(Collectors.groupingBy(SeasonGroupPlayer::phaseId));

        for (var entry : groupedByPhase.entrySet()) {
            var phaseId = entry.getKey();
            var candidates = entry.getValue();

            // Get titles for promotion, no change, and degradation
            var promotedTitle = getPromotedTitle(phaseId);
            var noChangeTitle = getNoChangeTitle(phaseId);
            var degradationTitle = getDegradationTitle(phaseId);

            // Find the corresponding tournament phase
            var tempPhase = tempPhases.stream()
                    .filter(phase -> Objects.equals(phase.phaseId(), phaseId) && phase.tournamentId() == TournamentUtils.LEAGUE_ID)
                    .findFirst()
                    .orElse(null);

            if (tempPhase == null) continue;

            // Assign titles based on player position
            var now = new Timestamp(System.currentTimeMillis());
            for (var candidate : candidates) {
                var position = candidate.position();
                if (position <= tempPhase.promotionPosition()) {
                    result.add(getGameSaveChessTitle(candidate, promotedTitle, now));
                } else if (position >= tempPhase.degradationPosition()) {
                    result.add(getGameSaveChessTitle(candidate, degradationTitle, now));
                } else {
                    result.add(getGameSaveChessTitle(candidate, noChangeTitle, now));
                }
            }
        }

        return result;
    }

    /**
     * Creates a new instance of GameSaveChessTitle for a given candidate, title and timestamp.
     *
     * @param candidate     The player candidate for whom the chess title is being assigned.
     *                      Must not be null and should contain valid game save and player information.
     * @param promotedTitle The chess title to be assigned to the candidate.
     *                      Must not be null.
     * @param now           The timestamp indicating when the title assignment is made.
     *                      Must not be null.
     * @return A new GameSaveChessTitle object containing the assigned title and metadata.
     */
    private static GameSaveChessTitle getGameSaveChessTitle(SeasonGroupPlayer candidate, ChessTitle promotedTitle, Timestamp now) {
        return new GameSaveChessTitle(
                UUID.randomUUID(),
                candidate.gameSaveId(),
                candidate.playerId(),
                promotedTitle,
                now,
                now
        );
    }

    /**
     * Retrieves the degradation title for a given phase ID.
     *
     * @param phaseId The ID of the phase for which the degradation title is required.
     *                If null, the method returns null.
     * @return The corresponding degradation ChessTitle for the phase ID or null if the phase ID is invalid or null.
     */
    public static ChessTitle getDegradationTitle(Integer phaseId) {
        if (phaseId == null) return null;
        return switch (phaseId) {
            case 1 -> DIVISION_1_PLAYER;
            case 2 -> DIVISION_2_PLAYER;
            case 3 -> DIVISION_3_PLAYER;
            case 4 -> DIVISION_4_PLAYER;
            case 5 -> DIVISION_5_PLAYER;
            default -> null;
        };
    }

    /**
     * Retrieves the "no change" title for a given phase ID.
     *
     * @param phaseId The ID of the phase for which the "no change" title is required.
     *                If null, the method returns null.
     * @return The corresponding "no change" ChessTitle for the phase ID, or null if the phase ID is invalid or null.
     */
    public static ChessTitle getNoChangeTitle(Integer phaseId) {
        if (phaseId == null) return null;
        return switch (phaseId) {
            case 1 -> MASTER_DIVISION_PLAYER;
            case 2 -> DIVISION_1_PLAYER;
            case 3 -> DIVISION_2_PLAYER;
            case 4 -> DIVISION_3_PLAYER;
            case 5 -> DIVISION_4_PLAYER;
            case 6 -> DIVISION_5_PLAYER;
            default -> null;
        };
    }

    /**
     * Retrieves the promoted title for a given phase ID.
     *
     * @param phaseId The ID of the phase for which the promoted title is required.
     *                If null, the method returns null.
     * @return The corresponding promoted ChessTitle for the phase ID, or null if the phase ID is invalid or null.
     */
    public static ChessTitle getPromotedTitle(Integer phaseId) {
        if (phaseId == null) return null;
        return switch (phaseId) {
            case 1, 2 -> MASTER_DIVISION_PLAYER;
            case 3 -> DIVISION_1_PLAYER;
            case 4 -> DIVISION_2_PLAYER;
            case 5 -> DIVISION_3_PLAYER;
            case 6 -> DIVISION_4_PLAYER;
            case 7 -> DIVISION_5_PLAYER;
            default -> null;
        };
    }
}
