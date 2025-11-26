package pl.derleta.chess.util.tournament;

import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.derleta.chess.domain.model.game.Game;
import pl.derleta.chess.domain.model.game.GameScore;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.step.base.domain.model.MonthSeasonGroupPlayerModel;
import pl.derleta.chess.step.base.domain.model.PreviousSeasonGroupPlayerModel;
import pl.derleta.chess.util.tournament.record.ContinentalCupPlayersBuildData;
import pl.derleta.chess.util.tournament.record.WorldCupPlayersBuildData;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


/**
 * Utility class providing helper methods for creating and managing {@link SeasonGroupPlayer}
 * entities across different tournament types and phases.
 * <p>
 * All methods are static, and this class is not intended to be instantiated.
 * </p>
 */
public final class GroupPlayerUtils {

    public static final int CUP_FIRST_KO_PHASE_ID = 2;
    public static final int WIN_POINTS = 2;
    public static final int DRAW_POINTS = 1;

    private GroupPlayerUtils() {
    }

    private static final Logger logger = LoggerFactory.getLogger(GroupPlayerUtils.class);

    /**
     * Represents a ranking update for a player, tracking their performance in terms of points,
     * wins, draws, losses, and matches played.
     */
    @Getter
    private static class RankingUpdate {
        UUID playerId; // The unique identifier of the player.
        int points;    // The total points accumulated by the player.
        int wins;      // The number of wins achieved by the player.
        int draws;     // The number of draws achieved by the player.
        int loses;     // The number of losses incurred by the player.
        int matches;   // The total number of matches played by the player.

        /**
         * Constructs a new RankingUpdate instance for a specific player.
         *
         * @param playerId the unique identifier of the player.
         */
        public RankingUpdate(UUID playerId) {
            this.playerId = playerId;
            this.points = 0;
            this.wins = 0;
            this.draws = 0;
            this.loses = 0;
            this.matches = 0;
        }

        /**
         * Increments the win count for the player, updates the total matches played,
         * and adds the predefined win points to the player's total points.
         */
        public void incrementWins() {
            this.wins++;
            this.matches++;
            this.points += WIN_POINTS;
        }

        /**
         * Increments the draw count for the player, updates the total matches played,
         * and adds the predefined draw points to the player's total points.
         */
        public void incrementDraws() {
            this.draws++;
            this.matches++;
            this.points += DRAW_POINTS;
        }

        /**
         * Increments the loss count for the player and updates the total matches played.
         */
        public void incrementLoses() {
            this.loses++;
            this.matches++;
        }
    }

    /**
     * Updates the rankings and positions of players in a group based on the results of their games.
     *
     * @param groupPlayers a list of `SeasonGroupPlayer` objects representing the players in the group.
     *                     Each player must have a valid `gameSavePlayer` with a non-null ID.
     * @param games        a list of `Game` objects representing the games played by the players.
     *                     Each game contains the players and their respective scores.
     * @return a list of updated `SeasonGroupPlayer` objects with recalculated rankings and positions.
     */
    public static List<SeasonGroupPlayer> updateGroupPlayers(final List<SeasonGroupPlayer> groupPlayers, final List<Game> games) {
        // map grouped by groupId
        var sortedByPlayerId = groupPlayers.stream().
                filter(g -> g.gameSavePlayer().id() != null)
                .collect(Collectors.groupingBy(g -> g.gameSavePlayer().id()));

        Map<UUID, RankingUpdate> rankingUpdateMap = new HashMap<>();
        for (var game : games) {
            var whitePlayerId = game.whitePlayer().id();
            var blackPlayerId = game.blackPlayer().id();
            updateGroupPlayer(rankingUpdateMap, whitePlayerId, game.whitePlayerScore());
            updateGroupPlayer(rankingUpdateMap, blackPlayerId, game.blackPlayerScore());
        }

        List<SeasonGroupPlayer> result = new ArrayList<>();
        for (var entry : rankingUpdateMap.entrySet()) {
            var playersById = sortedByPlayerId.get(entry.getKey());
            if (playersById == null || playersById.isEmpty()) {
                continue;
            }
            var current = playersById.stream().findFirst().orElse(null);
            var updated = updateSeasonPlayer(current, entry.getValue());
            result.add(updated);
        }

        return updatePositions(result);
    }

    /**
     * Updates the ranking for a specific player based on the game score.
     * If the player does not already exist in the ranking map, a new entry is created.
     *
     * @param rankingUpdateMap a map containing the ranking updates for players, keyed by player ID
     * @param playerId         the unique identifier of the player whose ranking is being updated
     * @param gameScore        the score of the game used to update the player's ranking
     */
    private static void updateGroupPlayer(Map<UUID, RankingUpdate> rankingUpdateMap, UUID playerId, GameScore gameScore) {
        var whiteRankingUpdate = rankingUpdateMap.getOrDefault(playerId, new RankingUpdate(playerId));
        var updatedWhiteRanking = updateRanking(whiteRankingUpdate, gameScore);
        rankingUpdateMap.put(playerId, updatedWhiteRanking);
    }

    /**
     * Updates the ranking details for a player based on the game result.
     * Increments the appropriate counters (wins, draws, or losses) based on the result.
     *
     * @param whiteRankingUpdate the current ranking update object for the player
     * @param gameScore          the score of the game used to update the player's ranking
     * @return the updated RankingUpdate object (currently returns null as a placeholder)
     */
    private static RankingUpdate updateRanking(RankingUpdate whiteRankingUpdate, GameScore gameScore) {
        if (gameScore.isWinScore()) whiteRankingUpdate.incrementWins();
        else if (gameScore.isDrawScore()) whiteRankingUpdate.incrementDraws();
        else if (gameScore.isLoseScore()) whiteRankingUpdate.incrementLoses();
        return whiteRankingUpdate;
    }

    /**
     * Updates a SeasonGroupPlayer object with new ranking details.
     * Adds the points, wins, draws, losses, and matches from the ranking update to the current player.
     *
     * @param current       the current SeasonGroupPlayer object to be updated
     * @param rankingUpdate the RankingUpdate object containing the new ranking details
     * @return a new SeasonGroupPlayer object with updated ranking details
     */
    private static SeasonGroupPlayer updateSeasonPlayer(SeasonGroupPlayer current, RankingUpdate rankingUpdate) {
        return new SeasonGroupPlayer(
                current.id(),
                current.gameSave(),
                current.season(),
                current.tournament(),
                current.phase(),
                current.group(),
                current.gameSavePlayer(),
                current.playerId(),
                current.position(),
                current.points() + rankingUpdate.getPoints(),
                current.wins() + rankingUpdate.getWins(),
                current.draws() + rankingUpdate.getDraws(),
                current.loses() + rankingUpdate.getLoses(),
                current.matches() + rankingUpdate.getMatches(),
                current.pairId(),
                current.createdAt(),
                Timestamp.from(Instant.now())
        );
    }

    /**
     * Updates the positions of players in a list based on their rankings.
     * Players are sorted by points (descending), wins (descending), losses (ascending), and matches (ascending).
     * The position is then updated sequentially based on the sorted order.
     *
     * @param result the list of SeasonGroupPlayer objects to be updated
     * @return a new list of SeasonGroupPlayer objects with updated positions
     */
    private static List<SeasonGroupPlayer> updatePositions(List<SeasonGroupPlayer> result) {
        // Sort players by points, wins, losses, and matches
        List<SeasonGroupPlayer> sortedPlayers = result.stream()
                .sorted(Comparator.comparing(SeasonGroupPlayer::points).reversed()
                        .thenComparing(SeasonGroupPlayer::wins, Comparator.reverseOrder())
                        .thenComparing(SeasonGroupPlayer::loses)
                        .thenComparing(SeasonGroupPlayer::matches))
                .toList();

        // Update positions directly in a single loop
        return IntStream.range(0, sortedPlayers.size())
                .mapToObj(i -> updateRank(sortedPlayers.get(i), i + 1))
                .toList();
    }

    /**
     * Updates the rank of a player by creating a new SeasonGroupPlayer object with the updated position.
     *
     * @param currentPlayer the current SeasonGroupPlayer object to be updated
     * @param rank          the new rank to be assigned to the player
     * @return a new SeasonGroupPlayer object with the updated rank
     */
    private static SeasonGroupPlayer updateRank(SeasonGroupPlayer currentPlayer, int rank) {
        return new SeasonGroupPlayer(
                currentPlayer.id(),
                currentPlayer.gameSave(),
                currentPlayer.season(),
                currentPlayer.tournament(),
                currentPlayer.phase(),
                currentPlayer.group(),
                currentPlayer.gameSavePlayer(),
                currentPlayer.playerId(),
                rank, // Set the new position
                currentPlayer.points(),
                currentPlayer.wins(),
                currentPlayer.draws(),
                currentPlayer.loses(),
                currentPlayer.matches(),
                currentPlayer.pairId(),
                currentPlayer.createdAt(),
                Timestamp.from(Instant.now())
        );
    }


    /**
     * Builds a list of SeasonGroupPlayer instances based on the provided MonthSeasonGroupPlayerModel
     * and the corresponding SeasonPhaseGroup list. The behavior of the method depends on the
     * month indicated in the MonthSeasonGroupPlayerModel.
     *
     * @param monthSeasonGroupPlayerModel the model representing the month and related details
     *                                    for player grouping in a season.
     * @param groups                      a list of SeasonPhaseGroup objects used in processing and group creation.
     * @return a list of SeasonGroupPlayer objects created for the specified month and groups,
     * or an empty list if the month does not match any specific handling logic.
     */
    public static List<SeasonGroupPlayer> buildMonthSeasonPhaseGroups(final MonthSeasonGroupPlayerModel monthSeasonGroupPlayerModel,
                                                                      final List<SeasonPhaseGroup> groups) {
        return switch (monthSeasonGroupPlayerModel.month()) {
            case MARCH, JUNE -> SwissTournamentUtils.createSwissContinentalPlayers(monthSeasonGroupPlayerModel, groups);
            case JULY -> SwissTournamentUtils.createSwissWorldPlayers(monthSeasonGroupPlayerModel, groups);
            case AUGUST -> createAugustPlayers(monthSeasonGroupPlayerModel, groups);
            case OCTOBER -> createOctoberPlayers(monthSeasonGroupPlayerModel, groups);
            case DECEMBER -> createDecemberPlayers(monthSeasonGroupPlayerModel, groups);
            default -> List.of();
        };
    }

    /**
     * Creates a list of SeasonGroupPlayer objects for August by combining players
     * from Swiss Continental tournaments and the Cup of Nations first phase groups.
     *
     * @param monthSeasonGroupPlayerModel the model containing the metadata and configurations
     *                                    for the given month's season group players
     * @param groups                      the list of season phase groups to generate players for
     * @return a list of SeasonGroupPlayer objects created from the Swiss Continental tournaments
     * and Cup of Nations first phase groups
     */
    public static List<SeasonGroupPlayer> createAugustPlayers(final MonthSeasonGroupPlayerModel monthSeasonGroupPlayerModel,
                                                              final List<SeasonPhaseGroup> groups) {
        var swissContinental3 = SwissTournamentUtils.createSwissContinentalPlayers(monthSeasonGroupPlayerModel, groups);
        List<SeasonGroupPlayer> result = new ArrayList<>(swissContinental3);
        var cupOfNationsPlayers = CupOfNationsUtils.createFirstPhaseGroupPlayers(monthSeasonGroupPlayerModel.rankingSeasons(), groups);
        result.addAll(cupOfNationsPlayers);
        return result;
    }

    /**
     * Creates a list of players for the October season by combining players
     * from Swiss tournament and derby groups.
     *
     * @param monthSeasonGroupPlayerModel the model containing information about the
     *                                    month season group players and their league groups
     * @param groups                      a list of season phase groups to be used in player creation
     * @return a list of {@code SeasonGroupPlayer} combining players from both
     * Swiss tournament and derby group players
     */
    private static List<SeasonGroupPlayer> createOctoberPlayers(MonthSeasonGroupPlayerModel monthSeasonGroupPlayerModel, List<SeasonPhaseGroup> groups) {
        var swissWorld = SwissTournamentUtils.createSwissWorldPlayers(monthSeasonGroupPlayerModel, groups);
        List<SeasonGroupPlayer> result = new ArrayList<>(swissWorld);
        var derbyPlayers = DerbyUtils.createFirstPhaseGroupPlayers(groups, monthSeasonGroupPlayerModel.leagueGroupPlayers());
        result.addAll(derbyPlayers);
        return result;
    }

    /**
     * Creates a list of SeasonGroupPlayer objects representing December players
     * by combining Swiss World players and Masters players.
     *
     * @param monthSeasonGroupPlayerModel the model containing data related to the season group players
     * @param groups                      the list of season phase groups used to generate players
     * @return a list of SeasonGroupPlayer objects representing the December players
     */
    private static List<SeasonGroupPlayer> createDecemberPlayers(MonthSeasonGroupPlayerModel monthSeasonGroupPlayerModel, List<SeasonPhaseGroup> groups) {
        var swissWorld = SwissTournamentUtils.createSwissWorldPlayers(monthSeasonGroupPlayerModel, groups);
        List<SeasonGroupPlayer> result = new ArrayList<>(swissWorld);
        var mastersPlayers = MastersUtils.createPhaseGroupPlayers(groups, monthSeasonGroupPlayerModel.medals());
        result.addAll(mastersPlayers);
        return result;
    }

    /**
     * Builds a list of preseason phase group players based on the previous season data and current groups.
     * Filters and processes the data by grouping based on tournament IDs and calls specific methods to create phase group players
     * depending on the tournament type.
     *
     * @param previousSeasonData The data model containing information about the previous season's group players, tournaments, and rankings.
     * @param groups             A list of current season phase groups, each associated with a tournament and its respective phase details.
     * @return A list of {@code SeasonGroupPlayer} objects representing the preseason phase results grouped and processed according to tournament types.
     */
    public static List<SeasonGroupPlayer> buildPreSeasonPhaseGroups(final PreviousSeasonGroupPlayerModel previousSeasonData, final List<SeasonPhaseGroup> groups) {
        Map<Integer, List<SeasonPhaseGroup>> groupsGroupedByTournamentId = groups.stream()
                .collect(Collectors.groupingBy(
                        SeasonPhaseGroup::getTournamentIntId
                ));

        // filter data for previous season
        Map<Integer, List<TempTournamentPhase>> tempPhaseGroupingByTournament = previousSeasonData.tempTournamentPhases().stream()
                .collect(Collectors.groupingBy(
                        TempTournamentPhase::tournamentId
                ));

        List<SeasonGroupPlayer> result = new ArrayList<>();
        for (var item : groupsGroupedByTournamentId.entrySet()) {
            switch (item.getKey()) {
                case TournamentUtils.LEAGUE_ID -> result.addAll(createLeagueGroupPlayers(
                        item.getValue(),
                        previousSeasonData,
                        tempPhaseGroupingByTournament.get(TournamentUtils.LEAGUE_ID)
                ));
                case TournamentUtils.WORLD_CUP_ID -> result.addAll(createWorldCupGroupPlayers(
                        item.getValue(),
                        previousSeasonData,
                        tempPhaseGroupingByTournament.get(TournamentUtils.WORLD_CUP_ID)
                ));
                case TournamentUtils.CONTINENTAL_CUP_ID -> result.addAll(createContinentalCupGroupPlayers(
                        item.getValue(),
                        previousSeasonData,
                        tempPhaseGroupingByTournament.get(TournamentUtils.CONTINENTAL_CUP_ID)
                ));
                case TournamentUtils.SWISS_NATIONAL_ID -> result.addAll(createSwissNationalPlayers(
                        item.getValue(),
                        previousSeasonData.rankingGlobal()
                ));
                case TournamentUtils.SWISS_RANDOM_ID -> result.addAll(createSwissRandomPlayers(
                        item.getValue(),
                        previousSeasonData.rankingGlobal()
                ));
                case TournamentUtils.WINNING_CHALLENGE_ID -> result.addAll(createWinningChallengePlayers(
                        item.getValue(),
                        previousSeasonData.rankingSeason()
                ));
                case TournamentUtils.FOURTH_CHALLENGE_ID -> result.addAll(createFourthChallengePlayers(
                        item.getValue(),
                        previousSeasonData.rankingSeason()
                ));
            }
        }
        return result;
    }

    /**
     * Creates a collection of league group players based on the provided data for the given season phase groups.
     * If previous league group data exists, builds new players based on promotion, degradation,
     * and continuity rules. Otherwise, initializes players using global ranking and tournament phase templates.
     *
     * @param phaseGroups          List of SeasonPhaseGroup instances containing phase group information for the league.
     * @param previousSeasonData   PreviousSeasonGroupPlayerModel containing previous season's league group players
     *                             and related data such as rankings and tournament phase templates.
     * @param tempTournamentPhases List of TempTournamentPhase objects containing templates for promotion, degradation,
     *                             group size, and other tournament phase details.
     * @return A collection of SeasonGroupPlayer objects representing the generated or updated league group players.
     */
    public static Collection<SeasonGroupPlayer> createLeagueGroupPlayers(final List<SeasonPhaseGroup> phaseGroups,
                                                                         final PreviousSeasonGroupPlayerModel previousSeasonData,
                                                                         final List<TempTournamentPhase> tempTournamentPhases) {
        List<SeasonGroupPlayer> leagueGroupPlayers = previousSeasonData.leagueGroupPlayers();
        if (leagueGroupPlayers == null || leagueGroupPlayers.isEmpty()) {
            return LeagueUtils.buildLeagueGroupPlayersBasedOnGlobalRanking(
                    phaseGroups,
                    previousSeasonData.rankingGlobal(),
                    tempTournamentPhases
            );
        }
        return LeagueUtils.buildLeagueGroupPlayers(
                phaseGroups,
                previousSeasonData.leagueGroupPlayers(),
                tempTournamentPhases
        );
    }

    /**
     * Creates a collection of players for a World Cup group based on the provided phase groups,
     * previous season's group player data, and temporary tournament phase templates. If fewer than
     * two seasons have been completed, players are generated using global ranking data. If two or
     * more seasons have been completed, players are created using previous World Cup and
     * Continental Cup data along with global ranking information.
     *
     * @param phaseGroups          A list of SeasonPhaseGroup instances representing phase group
     *                             details for the World Cup, including tournament, season, and
     *                             group information.
     * @param previousSeasonData   An instance of PreviousSeasonGroupPlayerModel containing
     *                             historical data such as players from the previous World Cup
     *                             and Continental Cup, global rankings, and the number of
     *                             completed seasons.
     * @param tempTournamentPhases A list of TempTournamentPhase objects that define the structure
     *                             and rules for tournament phases, including group size, promotion
     *                             or degradation criteria, and other tournament details.
     * @return A collection of SeasonGroupPlayer objects representing the players for the World Cup groups,
     * generated or updated based on the input parameters and historical data.
     */
    public static Collection<SeasonGroupPlayer> createWorldCupGroupPlayers(final List<SeasonPhaseGroup> phaseGroups,
                                                                           final PreviousSeasonGroupPlayerModel previousSeasonData,
                                                                           final List<TempTournamentPhase> tempTournamentPhases) {
        if (previousSeasonData.finishedSeasons() < TournamentUtils.MINIMUM_COMPLETED_SEASONS_FOR_CUP_TOURNAMENTS) {
            return WorldCupUtils.createGroupPlayersBasedOnGlobalRanking(
                    phaseGroups,
                    previousSeasonData.rankingGlobal(),
                    tempTournamentPhases
            );
        } else {
            WorldCupPlayersBuildData playersBuildData = new WorldCupPlayersBuildData(
                    phaseGroups,
                    previousSeasonData.worldCupGroupPlayers(),
                    previousSeasonData.continentalCupGroupPlayers(),
                    previousSeasonData.rankingGlobal(),
                    tempTournamentPhases
            );
            return WorldCupUtils.createGroupPlayer(playersBuildData);
        }
    }

    /**
     * Creates a collection of players for a Continental Cup group based on phase group information,
     * previous season's player data, and temporary tournament phase templates. If fewer than two seasons
     * have been completed, players are generated using the global ranking. Otherwise, players are generated
     * based on data from the previous Continental Cup and ranking information.
     *
     * @param phaseGroups          List of SeasonPhaseGroup instances containing information about phase groups
     *                             for the Continental Cup, such as group properties and associated metadata.
     * @param previousSeasonData   PreviousSeasonGroupPlayerModel containing historical data related to the
     *                             Continental Cup, including previous players, global rankings, and completed seasons.
     * @param tempTournamentPhases List of TempTournamentPhase objects defining the structure and rules for tournament phases,
     *                             such as group sizes, promotion or degradation positions, and points multipliers.
     * @return A collection of SeasonGroupPlayer objects generated or updated for the Continental Cup's group.
     */
    public static Collection<SeasonGroupPlayer> createContinentalCupGroupPlayers(final List<SeasonPhaseGroup> phaseGroups,
                                                                                 final PreviousSeasonGroupPlayerModel previousSeasonData,
                                                                                 final List<TempTournamentPhase> tempTournamentPhases) {
        if (previousSeasonData.finishedSeasons() < TournamentUtils.MINIMUM_COMPLETED_SEASONS_FOR_CUP_TOURNAMENTS) {
            return ContinentalCupUtils.createGroupPlayersBasedOnGlobalRanking(
                    phaseGroups,
                    previousSeasonData.rankingGlobal(),
                    tempTournamentPhases
            );
        } else {
            ContinentalCupPlayersBuildData playersBuildData = new ContinentalCupPlayersBuildData(
                    phaseGroups,
                    previousSeasonData.continentalCupGroupPlayers(),
                    previousSeasonData.rankingGlobal(),
                    tempTournamentPhases
            );
            return ContinentalCupUtils.createGroupPlayer(playersBuildData);
        }
    }

    /**
     * Creates a collection of Swiss national players based on the provided phase groups and global ranking data.
     *
     * @param phaseGroups       the list of season phase groups used to determine the players
     * @param globalRankingData the list of game save global ranking data used for player ranking
     * @return a collection of SeasonGroupPlayer representing the Swiss national players
     */
    public static Collection<SeasonGroupPlayer> createSwissNationalPlayers(final List<SeasonPhaseGroup> phaseGroups,
                                                                           final List<GameSaveRankingGlobal> globalRankingData) {
        logger.debug("Swiss national: global ranking size: {}", globalRankingData.size());
        return SwissTournamentUtils.createSwissNationalPlayers(
                phaseGroups,
                globalRankingData
        );
    }

    /**
     * Generates a collection of SeasonGroupPlayer objects for a Swiss-style tournament
     * by randomizing player pairings based on phase groups and global ranking data.
     *
     * @param phaseGroups       A list of SeasonPhaseGroup objects representing the tournament phase groups.
     * @param globalRankingData A list of GameSaveRankingGlobal objects containing the global ranking data for players.
     * @return A collection of SeasonGroupPlayer objects created for the tournament.
     */
    public static Collection<SeasonGroupPlayer> createSwissRandomPlayers(final List<SeasonPhaseGroup> phaseGroups,
                                                                         final List<GameSaveRankingGlobal> globalRankingData) {
        logger.debug("Swiss Random: global ranking size: {}", globalRankingData.size());
        return SwissTournamentUtils.createSwissRandomPlayers(
                phaseGroups,
                globalRankingData
        );
    }

    /**
     * Creates a collection of winning challenge players based on the provided phase groups and ranking seasons.
     *
     * @param phaseGroups    the list of season phase groups used to create the winning challenge players
     * @param rankingSeasons the list of game save ranking seasons used for determining winning players
     * @return a collection of SeasonGroupPlayer objects representing the winning challenge players
     */
    public static Collection<SeasonGroupPlayer> createWinningChallengePlayers(List<SeasonPhaseGroup> phaseGroups, List<GameSaveRankingSeason> rankingSeasons) {
        logger.debug("Winning Challenge: season ranking size: {}", rankingSeasons.size());
        return WinningChallengeUtils.createEntryPlayers(
                phaseGroups,
                rankingSeasons
        );
    }

    /**
     * Creates a collection of players for the fourth challenge by using the provided phase groups
     * and ranking season data.
     *
     * @param phaseGroups    a list of SeasonPhaseGroup objects representing the groups for the current phase.
     * @param rankingSeasons a list of GameSaveRankingSeason objects containing ranking data for the season.
     * @return a collection of SeasonGroupPlayer objects that represent players participating in the fourth challenge.
     */
    public static Collection<SeasonGroupPlayer> createFourthChallengePlayers(List<SeasonPhaseGroup> phaseGroups, List<GameSaveRankingSeason> rankingSeasons) {
        logger.debug("Fourth Challenge: season ranking size: {}", rankingSeasons.size());
        return FourthChallengeUtils.createEntryPlayers(
                phaseGroups,
                rankingSeasons
        );
    }

    /**
     * Splits a list of players into a specified number of subgroups and maps each subgroup
     * to an integer representing its index.
     * <p>
     * The players will be shuffled randomly before being split into groups. If the number
     * of players is not evenly divisible by the group count, the first few groups will
     * contain one extra player to distribute the remainder.
     *
     * @param players    The list of {@code SeasonGroupPlayer} objects to be split into subgroups.
     *                   This list will be shuffled during execution, so the original order will
     *                   not be preserved.
     * @param groupCount The number of subgroups to divide the players into. Each subgroup will
     *                   be mapped to an integer key in the resulting map.
     * @return A {@code Map<Integer, List<SeasonGroupPlayer>>} where the keys represent group
     * indices (starting from 0) and the values are lists of {@code SeasonGroupPlayer}
     * objects in each subgroup.
     */
    public static Map<Integer, List<SeasonGroupPlayer>> splitIntoSubgroupsMap(List<SeasonGroupPlayer> players, int groupCount) {
        List<SeasonGroupPlayer> modifiable = new ArrayList<>(players);
        Collections.shuffle(modifiable);
        Map<Integer, List<SeasonGroupPlayer>> subgroups = new HashMap<>();
        int baseSize = modifiable.size() / groupCount;
        int remainder = modifiable.size() % groupCount;
        if (remainder > 0) {
            logger.debug("Creating unequal groups. Adding one extra player to first {} groups", remainder);
        }
        int index = 0;
        for (int i = 0; i < groupCount; i++) {
            int currentGroupSize = baseSize + (i < remainder ? 1 : 0);
            List<SeasonGroupPlayer> subgroup = modifiable.subList(index, index + currentGroupSize);
            subgroups.put(i, new ArrayList<>(subgroup));
            index += currentGroupSize;
        }
        return subgroups;
    }

    /**
     * Creates a collection of SeasonGroupPlayer instances by seeding players
     * from the provided sorted lists of phase groups and ranking seasons.
     * <p>
     * The method iterates over the specified number of groups and assigns players
     * from the rankingSeasons list into the corresponding groups based on their
     * indexed positions. The number of groups considered is the minimum of the
     * provided groupsCount or the size of the phaseGroups list.
     *
     * @param phaseGroups    a list of SeasonPhaseGroup objects representing the groups
     *                       in a specific season phase
     * @param rankingSeasons a list of GameSaveRankingSeason objects representing the
     *                       ranked players to be assigned to groups
     * @param groupsCount    the number of groups to use for seeding. The actual number of
     *                       groups may be limited by the size of the phaseGroups list
     * @return a collection of SeasonGroupPlayer objects representing the players
     * assigned to the groups
     */
    public static Collection<SeasonGroupPlayer> createSeedingPlayersFromSortedLists(
            List<SeasonPhaseGroup> phaseGroups,
            List<GameSaveRankingSeason> rankingSeasons,
            int groupsCount
    ) {
        List<SeasonGroupPlayer> result = new ArrayList<>();
        int maxGroups = Math.min(groupsCount, phaseGroups.size());

        for (int groupIdx = 0; groupIdx < maxGroups; groupIdx++) {
            SeasonPhaseGroup group = phaseGroups.get(groupIdx);
            for (int offset = 0; ; offset++) {
                int playerIdx = groupIdx + offset * groupsCount;
                if (playerIdx >= rankingSeasons.size()) break;
                GameSaveRankingSeason ranking = rankingSeasons.get(playerIdx);
                result.add(
                        GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(group, ranking.gameSavePlayer())
                );
            }
        }
        return result;
    }

    /**
     * Generates a collection of {@code SeasonGroupPlayer} objects for a specific season phase group
     * by using global ranking data.
     *
     * @param phaseGroup     The {@code SeasonPhaseGroup} instance representing the phase group for
     *                       which players are being generated. This parameter includes details such as
     *                       the game save, season, tournament, and phase.
     * @param rankingPlayers A {@code List} of {@code GameSaveRankingGlobal} objects containing the global
     *                       ranking information of players. Each entry provides data necessary to
     *                       initialize a corresponding {@code SeasonGroupPlayer}.
     * @return A {@code Collection<SeasonGroupPlayer>} containing players assigned to the specified phase group,
     * initialized using the ranking data provided in the input list.
     */
    public static Collection<SeasonGroupPlayer> getGroupPlayersForGroup(SeasonPhaseGroup phaseGroup, List<GameSaveRankingGlobal> rankingPlayers) {
        return rankingPlayers.stream()
                .map(item -> createGroupPlayer(phaseGroup, item))
                .collect(Collectors.toList());
    }

    /**
     * Converts a list of SeasonGroupPlayer objects using the given SeasonPhaseGroup and returns the modified list.
     *
     * @param seasonPhaseGroup The SeasonPhaseGroup object that provides context or data for the transformation.
     * @param players          The list of SeasonGroupPlayer objects to be transformed.
     * @return A list of SeasonGroupPlayer objects that have been processed based on the provided SeasonPhaseGroup.
     */
    public static List<SeasonGroupPlayer> getSeasonGroupPlayers(SeasonPhaseGroup seasonPhaseGroup, List<SeasonGroupPlayer> players) {
        return players.stream()
                .map(item -> GroupPlayerUtils.createGroupPlayer(seasonPhaseGroup, item))
                .collect(Collectors.toList());
    }

    /**
     * Creates a list of SeasonGroupPlayer objects for a given phase group based on the provided ranking players.
     *
     * @param phaseGroup     the phase group for which players are to be created
     * @param rankingPlayers the list of ranking players used to create the group players
     * @return a list of SeasonGroupPlayer objects created from the provided ranking players
     */
    public static List<SeasonGroupPlayer> createGroupPlayersFromRankingSeason(SeasonPhaseGroup phaseGroup, List<GameSaveRankingSeason> rankingPlayers) {
        return rankingPlayers.stream()
                .map(item -> createGroupPlayerFromGameSavePlayer(phaseGroup, item.gameSavePlayer()))
                .collect(Collectors.toList());
    }


    /**
     * Creates a new SeasonGroupPlayer instance for a specific season phase group using data
     * from an existing group player. The new player record is initialized with default values,
     * including a unique identifier and timestamps, and is associated with the provided
     * phase group and group player data.
     *
     * @param phaseGroup  The SeasonPhaseGroup instance representing the phase group to which
     *                    the created player belongs. This parameter provides contextual
     *                    information such as game save, season, tournament, and phase details.
     * @param groupPlayer The SeasonGroupPlayer instance providing data for the new player's
     *                    initialization, such as game save player reference and player ID.
     * @return A new instance of SeasonGroupPlayer initialized using the provided phase group
     * and group player data, with default values for statistical fields.
     */
    public static SeasonGroupPlayer createGroupPlayer(SeasonPhaseGroup phaseGroup, SeasonGroupPlayer groupPlayer) {
        UUID id = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());
        return new SeasonGroupPlayer(
                id,
                phaseGroup.gameSave(),
                phaseGroup.season(),
                phaseGroup.tournament(),
                phaseGroup.phase(),
                phaseGroup,
                groupPlayer.gameSavePlayer(),
                groupPlayer.playerId(),
                0,
                0,
                0,
                0,
                0,
                0,
                TournamentUtils.DEFAULT_GROUP_PAIR,
                now,
                now
        );
    }

    /**
     * Creates a new instance of {@code SeasonGroupPlayer} for a specified phase group and global ranking information.
     *
     * @param phaseGroup    The {@code SeasonPhaseGroup} object representing the phase group details for which
     *                      the group player is being created. Includes information about the game save,
     *                      season, tournament, and phase.
     * @param rankingGlobal The {@code GameSaveRankingGlobal} object containing ranking and player details
     *                      pertaining to the global rankings of the game save.
     * @return A newly instantiated {@code SeasonGroupPlayer} object initialized with the provided phase group
     * and ranking data, along with default values for performance statistics and metadata.
     */
    public static SeasonGroupPlayer createGroupPlayer(SeasonPhaseGroup phaseGroup, GameSaveRankingGlobal rankingGlobal) {
        UUID id = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());
        return new SeasonGroupPlayer(
                id,
                phaseGroup.gameSave(),
                phaseGroup.season(),
                phaseGroup.tournament(),
                phaseGroup.phase(),
                phaseGroup,
                rankingGlobal.gameSavePlayer(),
                rankingGlobal.gameSavePlayerLongId(),
                0,
                0,
                0,
                0,
                0,
                0,
                TournamentUtils.DEFAULT_GROUP_PAIR,
                now,
                now
        );
    }

    /**
     * Creates a new {@code SeasonGroupPlayer} instance for a given season phase group using data
     * from an existing {@code GameSavePlayer}. The created player is initialized with default values,
     * including a unique identifier and timestamps, and is associated with the provided phase group
     * and game save player data.
     *
     * @param phaseGroup     The {@code SeasonPhaseGroup} representing the phase group for which the
     *                       player is being created. This includes information about the game save,
     *                       season, tournament, and phase.
     * @param gameSavePlayer The {@code GameSavePlayer} instance providing the player data for
     *                       initializing the new group player. This includes references to the player's
     *                       identifier and related metadata.
     * @return A newly created instance of {@code SeasonGroupPlayer} initialized with the provided
     * phase group and game save player data, along with default values for statistical fields
     * and metadata.
     */
    public static SeasonGroupPlayer createGroupPlayerFromGameSavePlayer(SeasonPhaseGroup phaseGroup, GameSavePlayer gameSavePlayer) {
        Objects.requireNonNull(phaseGroup);
        Objects.requireNonNull(gameSavePlayer);
        UUID id = UUID.randomUUID();
        Timestamp now = new Timestamp(System.currentTimeMillis());
        return new SeasonGroupPlayer(
                id,
                phaseGroup.gameSave(),
                phaseGroup.season(),
                phaseGroup.tournament(),
                phaseGroup.phase(),
                phaseGroup,
                gameSavePlayer,
                gameSavePlayer.playerId(),
                0,
                0,
                0,
                0,
                0,
                0,
                TournamentUtils.DEFAULT_GROUP_PAIR,
                now,
                now
        );
    }

    /**
     * Groups a list of global ranking data into a map, where the key represents the
     * national group ID (based on the player's nationality) and the value is a list of
     * corresponding global ranking data for that group.
     *
     * @param globalRanking the list of GameSaveRankingGlobal objects representing the global ranking data
     * @return a map where the keys are national group IDs and the values are lists of
     * GameSaveRankingGlobal objects grouped by those IDs
     */
    public static Map<Integer, List<GameSaveRankingGlobal>> splitIntoNationalGroups(List<GameSaveRankingGlobal> globalRanking) {
        return globalRanking.stream()
                .collect(Collectors.groupingBy(
                        GameSaveRankingGlobal::gameSavePlayerNationalityId
                ));
    }

    /**
     * Builds a list of SeasonGroupPlayer instances for the next group stage based on the current groups,
     * previous group players, and the previous temporary phase of the tournament.
     *
     * @param currentGroups        the list of current phase groups
     * @param previousGroupPlayers the list of players from the previous group stage of the tournament
     * @param previousTempPhase    the temporary phase of the tournament preceding the current phase
     * @return a list of SeasonGroupPlayers for the next group stage. Returns an empty list if
     * the tournament ID does not match any predefined cases
     */
    public static List<SeasonGroupPlayer> buildGroupPlayersForNextGroup(List<SeasonPhaseGroup> currentGroups,
                                                                        List<SeasonGroupPlayer> previousGroupPlayers,
                                                                        TempTournamentPhase previousTempPhase) {
        var tournamentId = currentGroups.getFirst().getTournamentIntId();
        Objects.requireNonNull(tournamentId, "tournament id instance cannot be null");
        return switch (tournamentId) {
            case TournamentUtils.DERBY_ID, TournamentUtils.WINNING_CHALLENGE_ID ->
                    buildGroupPlayersForNextKnockOutRound(currentGroups, previousGroupPlayers);
            case TournamentUtils.WORLD_CUP_ID, TournamentUtils.CONTINENTAL_CUP_ID ->
                    buildGroupPlayersForCup(currentGroups, previousGroupPlayers, previousTempPhase);
            case TournamentUtils.CUP_OF_NATIONS_ID ->
                    buildGroupPlayersForProgressiveTournament(currentGroups, previousGroupPlayers, previousTempPhase);
            case TournamentUtils.FOURTH_CHALLENGE_ID ->
                    buildGroupPlayersForNextFourthChallengePhase(currentGroups, previousGroupPlayers, previousTempPhase);
            default -> List.of();
        };
    }

    /**
     * Builds a list of players for the next cup phase of a tournament.
     * <p>
     * This method checks the phase ID of the current groups to determine
     * whether to build players for the first knock-out phase or the next
     * knock-out round.
     *
     * @param currentGroups        a list of {@link SeasonPhaseGroup} representing the current groups
     *                             in the tournament phase
     * @param previousGroupPlayers a list of {@link SeasonGroupPlayer} representing the players
     *                             from the previous round
     * @param previousTempPhase    a temporary instance of {@link TempTournamentPhase} used to store information about the previous phase structure
     * @return a list of {@link SeasonGroupPlayer} representing the players for the next cup phase
     * @throws NullPointerException if the phase ID of the first group is null
     * @implNote The method assumes that the phase ID is valid and does not perform additional validation.
     */
    public static List<SeasonGroupPlayer> buildGroupPlayersForCup(List<SeasonPhaseGroup> currentGroups, List<SeasonGroupPlayer> previousGroupPlayers, TempTournamentPhase previousTempPhase) {
        Objects.requireNonNull(previousTempPhase, "TempTournamentPhase cannot be null");
        if (previousTempPhase.phaseId() == CUP_FIRST_KO_PHASE_ID) {
            return buildGroupPlayersFromGroupToKnockOut(currentGroups, previousGroupPlayers, previousTempPhase);
        } else {
            return buildGroupPlayersForNextKnockOutRound(currentGroups, previousGroupPlayers);
        }
    }

    /**
     * Builds a list of players for the next knock-out round of a tournament.
     * <p>
     * This method sorts the current groups and previous group players by their group IDs.
     * It then filters the players to include only those who are winners (position = 1)
     * and seeds them into the next round using a round-robin distribution.
     *
     * @param currentGroups        a list of {@link SeasonPhaseGroup} representing the current groups
     *                             in the tournament phase
     * @param previousGroupPlayers a list of {@link SeasonGroupPlayer} representing the players
     *                             from the previous round
     * @return a list of {@link SeasonGroupPlayer} representing the players seeded for the next
     * knock-out round
     * @throws NullPointerException if either {@code currentGroups} or {@code previousGroupPlayers} is null
     * @implNote The method assumes that the input lists are sorted appropriately and does not perform
     * additional validation beyond null checks.
     */
    public static List<SeasonGroupPlayer> buildGroupPlayersForNextKnockOutRound(List<SeasonPhaseGroup> currentGroups, List<SeasonGroupPlayer> previousGroupPlayers) {
        // sort by groupId
        var sortedGroups = currentGroups.stream().sorted(Comparator.comparing(SeasonPhaseGroup::groupId)).toList();
        // filter players by group id and winners allowed to the next round
        var sortedPlayers = previousGroupPlayers.stream().sorted(Comparator.comparing(SeasonGroupPlayer::groupId)).toList();
        var promotedWinners = sortedPlayers.stream().filter(player -> player.position() == 1).toList();
        return createSeedingPlayersForNextKnockOutRound(sortedGroups, promotedWinners);
    }

    /**
     * Creates a list of seeded players for the next knock-out round of a tournament.
     * The method distributes players across groups in a round-robin fashion, ensuring
     * that players are assigned to groups based on their index and offset.
     *
     * @param phaseGroups a list of {@link SeasonPhaseGroup} representing the groups in the next phase
     * @param players     a list of {@link SeasonGroupPlayer} representing the players to be seeded
     * @return a list of {@link SeasonGroupPlayer} representing the seeded players for the next round
     * @throws NullPointerException if either {@code phaseGroups} or {@code players} is null
     * @implNote The method assumes that the input lists are sorted appropriately and does not perform
     * additional validation beyond null checks and emptiness.
     */
    public static List<SeasonGroupPlayer> createSeedingPlayersForNextKnockOutRound(List<SeasonPhaseGroup> phaseGroups,
                                                                                   List<SeasonGroupPlayer> players) {
        // Ensure the input lists are not null
        Objects.requireNonNull(phaseGroups, "phaseGroups cannot be null");
        Objects.requireNonNull(players, "players cannot be null");

        // Return an empty list if either input list is empty
        if (phaseGroups.isEmpty() || players.isEmpty()) {
            return List.of(); // nothing to seed
        }

        int groupsCount = phaseGroups.size();
        List<SeasonGroupPlayer> result = new ArrayList<>();

        // Iterate over each group and assign players in a round-robin fashion
        for (int groupIdx = 0; groupIdx < groupsCount; groupIdx++) {
            SeasonPhaseGroup group = phaseGroups.get(groupIdx);
            for (int offset = 0; ; offset++) {
                int playerIdx = groupIdx + offset * groupsCount;
                if (playerIdx >= players.size()) break;
                var player = players.get(playerIdx);
                result.add(
                        GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(group, player.gameSavePlayer())
                );
            }
        }
        return result;
    }

    /**
     * Builds a list of players for the knockout phase by matching qualified players from the previous group phase.
     * Creates optimal tournament bracket seeding where highest-ranked players meet later in the tournament.
     *
     * @param currentGroups        list of phase groups for the knockout phase
     * @param previousGroupPlayers list of players from the previous (group) phase
     * @param previousTempPhase    template of the previous tournament phase containing promotion criteria
     * @return list of SeasonGroupPlayer objects assigned to knockout phase groups
     * @throws IllegalArgumentException if qualified players count is not a power of 2 or doesn't match group requirements
     */
    public static List<SeasonGroupPlayer> buildGroupPlayersFromGroupToKnockOut(List<SeasonPhaseGroup> currentGroups, List<SeasonGroupPlayer> previousGroupPlayers, TempTournamentPhase previousTempPhase) {
        // Get promotion position from the phase template
        int promoted = previousTempPhase.promotionPosition();

        // Filter players who qualified (based on their position)
        var qualifiedPlayers = previousGroupPlayers.stream()
                .filter(player -> player.position() <= promoted)
                .sorted(Comparator
                        .comparing(SeasonGroupPlayer::groupId)
                        .thenComparing(SeasonGroupPlayer::position))
                .toList();

        int qualifiedCount = getQualifiedCount(currentGroups, qualifiedPlayers);

        // Sort groups by ID
        var sortedGroups = currentGroups.stream()
                .sorted(Comparator.comparing(SeasonPhaseGroup::groupId))
                .toList();

        // Create pairs using the tournament seeding method (1 vs. 16, 8 vs. 9, 5 vs. 12, etc.)
        List<SeasonGroupPlayer> result = new ArrayList<>();

        for (int i = 0; i < sortedGroups.size(); i++) {
            SeasonPhaseGroup group = sortedGroups.get(i);

            // Second player in a pair (lowest with appropriate seeding)
            int secondPlayerIndex = qualifiedCount - i - 1;

            // Add first player to group
            result.add(GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(
                    group, qualifiedPlayers.get(i).gameSavePlayer()));

            // Add a second player to the same group
            result.add(GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(
                    group, qualifiedPlayers.get(secondPlayerIndex).gameSavePlayer()));
        }

        return result;
    }

    /**
     * Validates the number of qualified players and ensures it matches the requirements
     * for the knockout phase of the tournament. Specifically, it checks that the number
     * of qualified players is a power of 2 and that the number of groups is half the number
     * of qualified players.
     *
     * @param currentGroups    the list of current season phase groups in the tournament
     * @param qualifiedPlayers the list of players who qualified for the knockout phase
     * @return the total number of qualified players
     * @throws IllegalArgumentException if the number of qualified players is not a power of 2,
     *                                  or if the number of groups does not match the required ratio
     */
    private static int getQualifiedCount(List<SeasonPhaseGroup> currentGroups, List<SeasonGroupPlayer> qualifiedPlayers) {
        int qualifiedCount = qualifiedPlayers.size();

        // Check if the number of qualified players is a power of 2
        if ((qualifiedCount & (qualifiedCount - 1)) != 0) {
            String message = String.format("Number of qualified players (%d) is not a power of 2", qualifiedCount);
            throw new IllegalArgumentException(message);
        }

        // Check if the number of groups is half the number of qualified players
        if (currentGroups.size() * 2 != qualifiedCount) {
            String messageCurrentGroups = String.format("Number of groups (%d) should be half the number of qualified players (%d)", currentGroups.size(), qualifiedCount);
            throw new IllegalArgumentException(messageCurrentGroups);
        }

        return qualifiedCount;
    }

    /**
     * Builds a list of players for the next phase of a progressive tournament.
     * <p>
     * This method filters and sorts players from the previous group stage based on their positions
     * and assigns them to new groups for the next phase. Each new group is formed by merging players
     * from two old groups.
     *
     * @param currentGroups        the list of current phase groups for the progressive tournament
     * @param previousGroupPlayers the list of players from the previous group stage
     * @param previousTempPhase    the temporary phase of the tournament containing promotion criteria
     * @return a list of {@link SeasonGroupPlayer} objects representing the players assigned to the new groups
     * @throws IllegalArgumentException if the number of new groups is not half the number of qualified groups
     */
    public static List<SeasonGroupPlayer> buildGroupPlayersForProgressiveTournament(List<SeasonPhaseGroup> currentGroups, List<SeasonGroupPlayer> previousGroupPlayers, TempTournamentPhase previousTempPhase) {
        if (currentGroups.isEmpty()) {
            return Collections.emptyList();
        }

        int promoted = previousTempPhase.promotionPosition();

        // Filter qualified players, sort them by position within their original group,
        // and then collect them into a map sorted by group ID.
        Map<Integer, List<SeasonGroupPlayer>> qualifiedPlayersByGroup = previousGroupPlayers.stream()
                .filter(player -> player.position() <= promoted)
                .sorted(Comparator.comparingInt(SeasonGroupPlayer::position)) // Sort players by position
                .collect(Collectors.groupingBy(
                        SeasonGroupPlayer::groupId,
                        TreeMap::new, // Use TreeMap to sort groups by key (groupId)
                        Collectors.toList()
                ));

        // Sort the new groups by their ID
        var sortedGroups = currentGroups.stream()
                .sorted(Comparator.comparing(SeasonPhaseGroup::groupId))
                .toList();

        validateGroupsSize(qualifiedPlayersByGroup.size(), sortedGroups.size());

        List<SeasonGroupPlayer> result = new ArrayList<>();
        var qualifiedGroupIterator = qualifiedPlayersByGroup.values().iterator();

        // Merge two old groups into one new group
        for (var newGroup : sortedGroups) {
            for (int i = 0; i < 2 && qualifiedGroupIterator.hasNext(); i++) {
                var oldGroupPlayers = qualifiedGroupIterator.next();
                result.addAll(createGroupPlayersFromGameSavePlayer(newGroup, oldGroupPlayers));
            }
        }

        return result;
    }

    /**
     * Creates a collection of {@link SeasonGroupPlayer} objects for a given group
     * by transforming a list of players from the previous group stage.
     *
     * @param group   the {@link SeasonPhaseGroup} representing the new group
     * @param players the list of {@link SeasonGroupPlayer} objects from the previous group stage
     * @return a collection of {@link SeasonGroupPlayer} objects assigned to the new group
     */
    public static Collection<SeasonGroupPlayer> createGroupPlayersFromGameSavePlayer(SeasonPhaseGroup group,
                                                                                     List<SeasonGroupPlayer> players) {
        return players.stream()
                .map(player -> createGroupPlayerFromGameSavePlayer(group, player.gameSavePlayer()))
                .collect(Collectors.toList());
    }

    /**
     * Validates that the number of new groups is half the number of qualified groups.
     *
     * @param qualifiedGroupCount the number of qualified groups from the previous stage
     * @param newGroupCount       the number of new groups for the current stage
     * @throws IllegalArgumentException if the number of new groups is not half the number of qualified groups
     */
    private static void validateGroupsSize(int qualifiedGroupCount, int newGroupCount) {
        if (newGroupCount * 2 != qualifiedGroupCount) {
            throw new IllegalArgumentException(String.format(
                    "Number of new groups (%d) should be half the number of qualified groups (%d)",
                    newGroupCount, qualifiedGroupCount));
        }
    }

    /**
     * Builds a list of players for the next phase of the fourth challenge tournament.
     * <p>
     * This method filters and shuffles players from the previous group stage based on their positions
     * and assigns them to new groups for the next phase. Each new group is filled sequentially
     * with the qualified players.
     *
     * @param currentGroups        the list of current phase groups for the fourth challenge tournament.
     *                             Each group must have a non-null phase.
     * @param previousGroupPlayers the list of players from the previous group stage.
     *                             Only players with positions less than or equal to the promotion position
     *                             will qualify for the next phase.
     * @param previousTempPhase    the temporary phase of the tournament containing promotion criteria.
     *                             This parameter determines the maximum position that qualifies players.
     * @return a list of {@link SeasonGroupPlayer} objects representing the players assigned to the new groups.
     * Returns an empty list if the current groups or previous group players are empty.
     * @throws NullPointerException if any of the parameters are null, or if a group's phase is null.
     */
    public static List<SeasonGroupPlayer> buildGroupPlayersForNextFourthChallengePhase(List<SeasonPhaseGroup> currentGroups,
                                                                                       List<SeasonGroupPlayer> previousGroupPlayers,
                                                                                       TempTournamentPhase previousTempPhase) {
        // Add null checks for all parameters
        Objects.requireNonNull(currentGroups, "Current groups cannot be null");
        Objects.requireNonNull(previousGroupPlayers, "Previous group players cannot be null");
        Objects.requireNonNull(previousTempPhase, "Previous temp phase cannot be null");

        if (currentGroups.isEmpty() || previousGroupPlayers.isEmpty()) {
            return Collections.emptyList();
        }
        int promoted = previousTempPhase.promotionPosition();

        List<SeasonGroupPlayer> qualifiedPlayers = previousGroupPlayers.stream()
                .filter(player -> player.position() <= promoted)
                .collect(Collectors.toCollection(ArrayList::new));
        Collections.shuffle(qualifiedPlayers);

        List<SeasonGroupPlayer> result = new ArrayList<>();
        Iterator<SeasonGroupPlayer> iterator = qualifiedPlayers.iterator();

        for (var newGroup : currentGroups) {
            String message = String.format("Group %d has no phase", newGroup.groupId());
            Objects.requireNonNull(newGroup.phase(), message);
            int size = newGroup.phase().groupsSize();
            for (int i = 0; i < size && iterator.hasNext(); i++) {
                var oldGroupPlayer = iterator.next();
                result.add(createGroupPlayerFromGameSavePlayer(newGroup, oldGroupPlayer.gameSavePlayer()));
            }
        }

        return result;
    }

}
