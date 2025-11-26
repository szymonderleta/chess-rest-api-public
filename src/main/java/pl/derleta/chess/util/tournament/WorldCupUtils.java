package pl.derleta.chess.util.tournament;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;
import pl.derleta.chess.util.tournament.record.WorldCupPlayersBuildData;

import java.util.*;
import java.util.stream.Collectors;


/**
 * Utility class providing helper methods for building and validating World Cup
 * tournament structures based on global and regional player rankings.
 * <p>
 * The methods in this class are responsible for:
 * <ul>
 *     <li>Selecting and validating promoted players from global rankings</li>
 *     <li>Grouping players by regions and creating group\-phase player lists</li>
 *     <li>Filling and updating groups using previous tournament data and rankings</li>
 *     <li>Logging diagnostic information related to World Cup group creation</li>
 * </ul>
 * <p>
 * This class is stateless and cannot be instantiated.
 */
public final class WorldCupUtils {

    private WorldCupUtils() {
    }

    public static final int TOP_PLAYERS_GROUP_ID = 0;
    public static final int REGION_COUNTS = 7;
    public static final int TOTAL_WORLD_CUP_PLAYERS = 64;
    public static final int GROUP_PHASE_ID = 1;

    public static final int TOP_RANKING_REGION_PROMOTED = 6;
    public static final int WORLD_CUP_GROUP_SIZE = 8;

    private static final Logger logger = LoggerFactory.getLogger(WorldCupUtils.class);

    private static class OperationTimer {
        private final String operationName;
        private final long startTime;

        private OperationTimer(String operationName) {
            this.operationName = operationName;
            this.startTime = System.currentTimeMillis();
            logger.debug("Starting operation: {}", operationName);
        }

        public void stop() {
            long duration = System.currentTimeMillis() - startTime;
            logger.debug("Finished operation: {} (execution time: {} ms)", operationName, duration);
        }
    }

    /**
     * Logs a message along with a context map at the WARN level.
     * <p>
     * This method formats the context map into a string representation where each
     * key-value pair is joined by an equals sign (`=`) and pairs are separated by commas.
     * The formatted context is appended to the log message for better traceability.
     * </p>
     *
     * @param message the main log message to be logged
     * @param context a map containing additional context information to be included in the log
     */
    private static void logWithContext(String message, Map<String, Object> context) {
        // Convert the context map into a formatted string: "key1=value1, key2=value2, ..."
        String contextString = context.entrySet().stream()
                .map(e -> String.format("%s=%s", e.getKey(), e.getValue()))
                .collect(Collectors.joining(", "));

        // Combine the message and the formatted context into the final log message
        String logMessage = "%s [%s]".formatted(message, contextString);

        // Log the message at the WARN level
        logger.warn(logMessage);
    }

    /**
     * Creates and distributes group players based on global rankings for the first phase of a tournament.
     *
     * @param phaseGroups          the list of tournament phase groups. These are the groups where players are placed.
     * @param rankingGlobals       the list of global rankings containing the ranked players who are eligible for group assignments.
     * @param tempTournamentPhases the list of temporary tournament phases used to determine the group phase template.
     * @return a list of {@code SeasonGroupPlayer} objects representing the grouped players after distribution.
     */
    public static List<SeasonGroupPlayer> createGroupPlayersBasedOnGlobalRanking(final List<SeasonPhaseGroup> phaseGroups,
                                                                                 final List<GameSaveRankingGlobal> rankingGlobals,
                                                                                 final List<TempTournamentPhase> tempTournamentPhases) {
        OperationTimer timer = new OperationTimer("createGroupPlayersBasedOnGlobalRanking");

        logger.info("Creating World Cup groups based on global ranking. Players in ranking: {}",
                rankingGlobals.size());
        TempTournamentPhase tempPhase = findWorldCupGroupPhaseTemplate(tempTournamentPhases);
        if (tempPhase == null) {
            return Collections.emptyList();
        }

        List<SeasonPhaseGroup> firstPhaseGroups = phaseGroups.stream()
                .filter(item -> item.getPhaseId() == GROUP_PHASE_ID)
                .sorted(Comparator.comparingInt(SeasonPhaseGroup::groupId))
                .toList();
        logger.debug("Found {} groups in first phase", firstPhaseGroups.size());
        checkSizes(rankingGlobals, firstPhaseGroups, tempPhase);

        List<GameSaveRankingGlobal> sortedRanking = rankingGlobals.stream()
                .sorted(Comparator.comparingInt(GameSaveRankingGlobal::position))
                .toList();
        logger.debug("Sorted global ranking, first player position: {}, last player position: {}",
                sortedRanking.isEmpty() ? "none" : sortedRanking.getFirst().position(),
                sortedRanking.isEmpty() ? "none" : sortedRanking.getLast().position());

        // key - regionId, value - list of players
        Map<Integer, List<GameSaveRankingGlobal>> rankingGroupingByRegion = getPromotedPlayersFromRanking(rankingGlobals, sortedRanking, tempPhase);
        List<SeasonGroupPlayer> result = createFirstPhaseGroupPlayers(firstPhaseGroups, rankingGroupingByRegion, tempPhase);
        logger.info("Finished creating World Cup groups. Created {} players in groups.", result.size());
        timer.stop();

        return result;
    }

    /**
     * Processes a ranking list to determine and group promoted players based on their performance
     * and region, adding top players and region-specific groups.
     *
     * @param rankingGlobals the original list of all players and their rankings
     * @param sortedRanking  the list of players sorted based on their performance
     * @param tempPhase      the tournament phase containing configuration details, such as group size
     **/
    public static Map<Integer, List<GameSaveRankingGlobal>> getPromotedPlayersFromRanking(
            List<GameSaveRankingGlobal> rankingGlobals, List<GameSaveRankingGlobal> sortedRanking, TempTournamentPhase tempPhase) {
        OperationTimer timer = new OperationTimer("getPromotedPlayersFromRanking");

        logger.debug("Selecting promoted players from ranking. Group size: {}", tempPhase.groupSize());
        // key - regionId, value - list of players
        Map<Integer, List<GameSaveRankingGlobal>> rankingGroupingByRegion = new HashMap<>();
        // put top players to group TOP_PLAYERS_GROUP_ID
        List<GameSaveRankingGlobal> topPlayers = sortedRanking.subList(0, Math.min(tempPhase.groupSize(), sortedRanking.size()));
        rankingGroupingByRegion.put(TOP_PLAYERS_GROUP_ID, topPlayers);
        logger.debug("Selected {} top players for TOP_PLAYERS_GROUP_ID", topPlayers.size());
        // put players from regions
        Map<Integer, List<GameSaveRankingGlobal>> regionPlayers = groupPlayersByRegionWithSkipping(sortedRanking, tempPhase);
        rankingGroupingByRegion.putAll(regionPlayers);
        int totalRegionPlayers = regionPlayers.values().stream().mapToInt(List::size).sum();
        logger.debug("Selected {} players from regions", totalRegionPlayers);

        validateRanking(rankingGroupingByRegion, rankingGlobals, tempPhase.groupSize());
        int totalPlayerCount = rankingGroupingByRegion.values().stream().mapToInt(List::size).sum();
        logger.info("Total of {} players selected for promotion", totalPlayerCount);

        timer.stop();
        return rankingGroupingByRegion;
    }

    /**
     * Groups players by their region while skipping a specified number of top-ranking players per region.
     *
     * @param sortedRanking a sorted list of GameSaveRankingGlobal objects, representing player rankings
     * @param tempPhase     an instance of TempTournamentPhase containing information about group sizes and counts
     * @return a map where the key is the region ID (Integer) and the value is a list of GameSaveRankingGlobal objects representing players from that region
     */
    public static Map<Integer, List<GameSaveRankingGlobal>> groupPlayersByRegionWithSkipping(List<GameSaveRankingGlobal> sortedRanking,
                                                                                             TempTournamentPhase tempPhase) {
        final int topRankingGroups = Math.max(0, tempPhase.groupsCount() - REGION_COUNTS);
        Map<Integer, List<GameSaveRankingGlobal>> rankingGroupingByRegion = new HashMap<>();
        logger.debug("Grouping players by region with skipping {} top groups", topRankingGroups);
        for (int regionId = 1; regionId <= REGION_COUNTS; regionId++) {
            int finalRegionId = regionId;
            List<GameSaveRankingGlobal> regionPlayers = sortedRanking.stream()
                    .filter(rg -> rg.nationalityRegionId() == finalRegionId)
                    .skip((long) topRankingGroups * tempPhase.groupSize()) // skip top ranking players
                    .limit(tempPhase.groupSize())
                    .collect(Collectors.toList());
            logger.debug("Region {}: found {} players after skipping top players", regionId, regionPlayers.size());
            rankingGroupingByRegion.put(regionId, regionPlayers);
        }
        return rankingGroupingByRegion;
    }

    /**
     * Validates the sizes of provided lists and logs warnings if they do not meet expected requirements.
     *
     * @param rankingGlobals   the list of global rankings for the game saves
     * @param firstPhaseGroups the list of groups in the first phase of the season
     * @param tempPhase        the temporary tournament phase containing metadata, such as the expected number of groups
     */
    private static void checkSizes(List<GameSaveRankingGlobal> rankingGlobals, List<SeasonPhaseGroup> firstPhaseGroups, TempTournamentPhase tempPhase) {
        if (rankingGlobals.size() < TOTAL_WORLD_CUP_PLAYERS) {
            Map<String, Object> context = Map.of(
                    "expectedSize", TOTAL_WORLD_CUP_PLAYERS,
                    "actualSize", rankingGlobals.size(),
                    "deficit", TOTAL_WORLD_CUP_PLAYERS - rankingGlobals.size(),
                    "operation", "checkSizes"
            );
            logWithContext("Not enough players in ranking to create World Cup", context);
        }

        if (firstPhaseGroups.size() != tempPhase.groupsCount()) {
            Map<String, Object> context = Map.of(
                    "phaseId", GROUP_PHASE_ID,
                    "expectedGroups", tempPhase.groupsCount(),
                    "actualGroups", firstPhaseGroups.size(),
                    "deficit", Math.abs(tempPhase.groupsCount() - firstPhaseGroups.size()),
                    "operation", "checkSizes"
            );
            logWithContext("Incorrect number of groups in phase", context);
        }
    }

    /**
     * Finds and returns the template for the group phase of the World Cup from a list of temporary tournament phases.
     *
     * @param tempTournamentPhases a list of temporary tournament phases to search through
     * @return the template for the World Cup group phase if found, otherwise null
     */
    static TempTournamentPhase findWorldCupGroupPhaseTemplate(List<TempTournamentPhase> tempTournamentPhases) {
        TempTournamentPhase result = tempTournamentPhases.stream()
                .filter(temp -> temp.tournamentId() == TournamentUtils.WORLD_CUP_ID)
                .filter(temp -> temp.phaseId() == GROUP_PHASE_ID)
                .limit(1)
                .findFirst().orElse(null);

        if (result == null) {
            logger.warn("World Cup group phase template not found. Operation will be aborted.");
        } else {
            logger.debug("Found World Cup group phase template: ID={}, groups count={}",
                    result.phaseId(), result.groupsCount());
        }

        return result;
    }

    /**
     * Creates the initial list of players for the first-phase groups of a tournament.
     * Distributes players from different regions into groups and shuffles them to ensure randomness.
     *
     * @param phaseGroups             the list of phase groups in the tournament, each representing a separate group of players
     * @param rankingGroupingByRegion a map where the key represents the region ID and the value is a list of players (rankings) from that region
     * @param tempPhase               the temporary tournament phase that contains configuration details such as the number of groups
     * @return a list of {@code SeasonGroupPlayer} instances representing the players assigned to their respective phase groups
     */
    public static List<SeasonGroupPlayer> createFirstPhaseGroupPlayers(final List<SeasonPhaseGroup> phaseGroups,
                                                                       final Map<Integer, List<GameSaveRankingGlobal>> rankingGroupingByRegion,
                                                                       final TempTournamentPhase tempPhase) {
        // key - group id, value - list of players
        List<SeasonGroupPlayer> result = new ArrayList<>();
        int groupCount = tempPhase.groupsCount();

        if (phaseGroups == null || phaseGroups.size() < groupCount) {
            logger.warn("Phase groups list size {} is less than expected groupCount {}",
                    phaseGroups == null ? 0 : phaseGroups.size(), groupCount);
        }

        for (var items : rankingGroupingByRegion.values()) {
            if (items == null || items.isEmpty()) {
                logger.warn("No players provided for one of regions/groups in rankingGroupingByRegion");
                continue;
            }
            List<GameSaveRankingGlobal> shuffled = new ArrayList<>(items);
            Collections.shuffle(shuffled);

            for (int idx = 0; idx < shuffled.size(); idx++) {
                int groupIndex = idx % groupCount;
                if (phaseGroups == null || groupIndex >= phaseGroups.size()) {
                    logger.warn("Computed groupIndex {} exceeds available phaseGroups size {}. Skipping player.", groupIndex, phaseGroups == null ? 0 : phaseGroups.size());
                    continue;
                }
                SeasonPhaseGroup targetGroup = phaseGroups.get(groupIndex);
                SeasonGroupPlayer seasonGroupPlayer = GroupPlayerUtils.createGroupPlayer(targetGroup, shuffled.get(idx));
                result.add(seasonGroupPlayer);
            }
        }
        return result;
    }

    /**
     * Validates and adjusts the rankings grouped by region, ensuring that each region's group contains a specified number of unique players from the rankings.
     *
     * @param rankingGroupingByRegion A map containing rankings grouped by region, where the key represents the region ID and the value is a list of rankings specific to that region.
     * @param rankingGlobals          A global list of all rankings that can be used to fill missing entries in the regional rankings.
     * @param groupSize               The required number of players expected for each region in the rankings.
     */
    public static void validateRanking(Map<Integer, List<GameSaveRankingGlobal>> rankingGroupingByRegion,
                                       final List<GameSaveRankingGlobal> rankingGlobals,
                                       final Integer groupSize) {
        List<Integer> keys = new ArrayList<>(rankingGroupingByRegion.keySet());
        keys.sort(Comparator.naturalOrder());

        Set<Long> alreadyChosen = new HashSet<>();
        for (Integer key : keys) {
            List<GameSaveRankingGlobal> original = rankingGroupingByRegion.getOrDefault(key, new ArrayList<>());
            // select unique players from regional ranking list
            List<GameSaveRankingGlobal> unique = original.stream()
                    .filter(rg -> alreadyChosen.add(rg.gameSavePlayerLongId()))
                    .collect(Collectors.toList());

            if (unique.size() < groupSize) {
                logger.warn("Not enough players in ranking for region {}. Expected {}, but got {}", key, groupSize, unique.size());
                // fill missing players with top ranking players from a global ranking list
                Set<Long> uniqueIds = unique.stream()
                        .map(GameSaveRankingGlobal::gameSavePlayerLongId)
                        .collect(Collectors.toSet());
                List<GameSaveRankingGlobal> fillPlayers = rankingGlobals.stream()
                        .filter(rg -> !alreadyChosen.contains(rg.gameSavePlayerLongId()))
                        .filter(rg -> !uniqueIds.contains(rg.gameSavePlayerLongId()))
                        .limit(groupSize - unique.size())
                        .toList();
                fillPlayers.forEach(rg -> alreadyChosen.add(rg.gameSavePlayerLongId()));
                unique.addAll(fillPlayers);
                logger.info("Region {} was filled {} top ranking players out of region.", key, fillPlayers.size());
            }
            rankingGroupingByRegion.put(key, unique);
        }

    }

    /**
     * Creates a list of {@code SeasonGroupPlayer} instances for the World Cup group phase
     * based on the provided player build data. The method retrieves and processes group
     * player mappings, fills groups with additional players based on rankings, and returns
     * the resulting list of players assigned to groups.
     *
     * @param playersBuildData the data required for building World Cup players, including
     *                         details about current phase groups, previous players, and
     *                         global rankings
     * @return a list of {@code SeasonGroupPlayer} instances representing the players
     * participating in the World Cup group phase
     */
    public static List<SeasonGroupPlayer> createGroupPlayer(final WorldCupPlayersBuildData playersBuildData) {
        OperationTimer timer = new OperationTimer("createGroupPlayer");
        logger.info("Starting creation of World Cup players. Players in ranking: {}",
                playersBuildData.rankingGlobal().size());
        Map<Integer, List<GameSavePlayer>> previousGroupPlayers = createPreviousGroupPlayers(
                playersBuildData
        ); // create a key map counting from
        logger.debug("Created previous group players map, groups count: {}", previousGroupPlayers.size());

        Map<Integer, List<GameSaveRankingGlobal>> regionRanking = groupPlayersByRegion(playersBuildData.rankingGlobal());
        logger.debug("Grouped players by regions: {}", regionRanking.keySet());

        Map<Integer, List<GameSavePlayer>> groupPlayers = updateEntryWithRankingPlayers(previousGroupPlayers, regionRanking);
        int totalPlayersAfterUpdate = groupPlayers.values().stream().mapToInt(List::size).sum();
        logger.debug("Updated group players list, current player count: {}", totalPlayersAfterUpdate);

        fillEntryGroups(groupPlayers, playersBuildData.rankingGlobal());
        int totalPlayersAfterFill = groupPlayers.values().stream().mapToInt(List::size).sum();
        logger.debug("Filled missing players in groups, final player count: {}", totalPlayersAfterFill);

        List<SeasonGroupPlayer> result = getEntryWorldCupPlayers(playersBuildData.currentPhaseGroups(), groupPlayers);
        logger.info("Completed World Cup players creation. Created {} players.", result.size());
        timer.stop();
        return result;
    }

    /**
     * Retrieves the players participating in the World Cup group phase from the provided season phase groups
     * and group player mappings. Filters the season phase groups to include only those belonging to the World Cup
     * tournament's group phase and collects the corresponding players.
     *
     * @param seasonPhaseGroups the list of {@code SeasonPhaseGroup} instances representing the tournament phase groups.
     *                          Only groups from the World Cup group phase are considered.
     * @param groupPlayers      a map where the key represents the group ID and the value is a list of
     *                          {@code GameSavePlayer} instances assigned to that group.
     * @return a list of {@code SeasonGroupPlayer} instances representing the players participating
     * in the filtered World Cup group phase.
     */
    public static List<SeasonGroupPlayer> getEntryWorldCupPlayers(List<SeasonPhaseGroup> seasonPhaseGroups, Map<Integer, List<GameSavePlayer>> groupPlayers) {
        List<SeasonPhaseGroup> filteredGroups = seasonPhaseGroups.stream()
                .filter(item -> item.getTournamentIntId() == TournamentUtils.WORLD_CUP_ID)
                .filter(item -> item.getPhaseId() == GROUP_PHASE_ID)
                .toList();

        List<SeasonGroupPlayer> result = new ArrayList<>();

        for (SeasonPhaseGroup group : filteredGroups) {
            int id = group.groupId();
            var players = groupPlayers.getOrDefault(id, Collections.emptyList());
            for (var player : players) {
                result.add(
                        GroupPlayerUtils.createGroupPlayerFromGameSavePlayer(group, player)
                );
            }
        }

        return result;
    }

    /**
     * Updates the provided group player entries by filling the missing slots with players from the global ranking list.
     * The method ensures no duplicate players are added and shuffles the selected players before distributing them into groups.
     *
     * @param groupPlayers  a map where the key represents the group ID and the value is a list of
     *                      {@code GameSavePlayer} instances currently in the group
     * @param rankingGlobal a list of {@code GameSaveRankingGlobal} instances representing the global ranking of players
     *                      to be used for filling the groups
     */
    public static void fillEntryGroups(Map<Integer, List<GameSavePlayer>> groupPlayers, List<GameSaveRankingGlobal> rankingGlobal) {
        //calculate missing players
        int missing = 0;
        for (var entry : groupPlayers.entrySet()) {
            if (entry.getValue().size() < WORLD_CUP_GROUP_SIZE) {
                missing += WORLD_CUP_GROUP_SIZE - entry.getValue().size();
            }
        }

        if (missing > 0) {
            // get unique ids of players already in a group
            Set<Long> alreadyChosenIds = TournamentUtils.getUniquePlayerIds(groupPlayers);

            // filter players from global ranking
            var candidates = new ArrayList<>(rankingGlobal.stream()
                    .sorted(Comparator.comparingInt(GameSaveRankingGlobal::position))
                    .filter(rg -> !alreadyChosenIds.contains(rg.gameSavePlayerLongId()))
                    .filter(rg -> alreadyChosenIds.add(rg.gameSavePlayerLongId()))
                    .limit(missing)
                    .map(GameSaveRankingGlobal::gameSavePlayer)
                    .toList());
            Collections.shuffle(candidates); // then shuffle players

            // add players to groups
            Iterator<GameSavePlayer> candidateIterator = candidates.iterator();
            for (var entry : groupPlayers.entrySet()) {
                while (entry.getValue().size() < WORLD_CUP_GROUP_SIZE && candidateIterator.hasNext()) {
                    entry.getValue().add(candidateIterator.next());
                }
            }
        }
    }

    /**
     * Updates group player entries with ranking players from the provided regional rankings.
     * The method processes regional rankings to promote top-ranked players
     * into the respective groups while ensuring that no duplicate players are added.
     * Shuffling is applied to the selected players for randomized distribution within groups.
     *
     * @param previousGroupPlayers a map where the key represents the group ID
     *                             and the value is a list of {@code GameSavePlayer} instances
     *                             currently assigned to that group
     * @param regionRanking        a map where the key represents the region ID and the value
     *                             is a list of {@code GameSaveRankingGlobal} instances representing
     *                             ranked players from the specific region
     * @return a map where the key represents the group ID and the value is a list of
     * {@code GameSavePlayer} instances that were updated based on the rankings
     */
    public static Map<Integer, List<GameSavePlayer>> updateEntryWithRankingPlayers(Map<Integer, List<GameSavePlayer>> previousGroupPlayers,
                                                                                   Map<Integer, List<GameSaveRankingGlobal>> regionRanking) {
        Set<Long> alreadyChosenIds = TournamentUtils.getUniquePlayerIds(previousGroupPlayers);
        Map<Integer, List<GameSavePlayer>> result = TournamentUtils.initEmptyMap(previousGroupPlayers.keySet());

        // copy previous group players to the result map
        for (var entry : previousGroupPlayers.entrySet()) {
            result.get(entry.getKey()).addAll(entry.getValue());
        }

        for (var entry : regionRanking.entrySet()) {
            var list = new ArrayList<>(entry.getValue().stream()
                    .sorted(Comparator.comparingInt(GameSaveRankingGlobal::position))
                    .limit(TOP_RANKING_REGION_PROMOTED)
                    .toList());
            Collections.shuffle(list);

            for (int i = 0; i < list.size(); i++) {
                result.putIfAbsent(i, new ArrayList<>());
                if (result.get(i).size() < WORLD_CUP_GROUP_SIZE) {
                    GameSavePlayer player = list.get(i).gameSavePlayer();
                    if (!alreadyChosenIds.contains(player.playerId())) {
                        result.get(i).add(player);
                        alreadyChosenIds.add(player.playerId());
                    }
                }
            }
        }
        return result;
    }

    /**
     * Creates a mapping of group IDs to lists of players for the previous World Cup groups.
     * This method processes both World Cup players and Continental Cup players from the
     * given build data, ensuring to evenly distribute the players into the available groups
     * while avoiding duplicates.
     *
     * @param playersBuildData the data required to build World Cup players, containing
     *                         information about the current phase groups, last World Cup
     *                         players, last Continental Cup players, and ranking data.
     * @return a map where the key represents the group ID, and the value is a list of
     * {@code GameSavePlayer} instances assigned to that group.
     */
    public static Map<Integer, List<GameSavePlayer>> createPreviousGroupPlayers(final WorldCupPlayersBuildData playersBuildData) {
        List<SeasonPhaseGroup> worldCupGroups = playersBuildData.currentPhaseGroups()
                .stream()
                .filter(item -> item.getTournamentIntId() == TournamentUtils.WORLD_CUP_ID)
                .filter(item -> item.getPhaseId() == GROUP_PHASE_ID)
                .toList();
        Set<Integer> groupIds = worldCupGroups.stream().map(SeasonPhaseGroup::groupId).collect(Collectors.toSet());
        final int groups = worldCupGroups.size();

        Map<Integer, List<GameSavePlayer>> result = TournamentUtils.initEmptyMap(groupIds);

        // Track used player IDs to prevent duplicates
        Set<Long> usedPlayerIds = new HashSet<>();

        // Collect and shuffle World Cup players
        List<GameSavePlayer> wcPlayers = collectAndShuffleCupPlayersWithUpdateUsedIds(
                playersBuildData.lastWorldCupGroupPlayers(),
                usedPlayerIds
        );

        // Distribute World Cup players evenly to groups
        ContinentalCupUtils.distributeCupPlayersToGroups(result, wcPlayers, groups);

        // Collect and shuffle Continental Cup players
        List<GameSavePlayer> ccPlayers = ContinentalCupUtils.collectAndShuffleCupPlayersWithUpdateUsedIds(
                playersBuildData.lastContinentalCupGroupPlayers(),
                usedPlayerIds
        );
        ContinentalCupUtils.distributeCupPlayersToGroups(result, ccPlayers, groups);
        return result;
    }

    /**
     * Collects and shuffles players from the provided list of SeasonGroupPlayer instances, ensuring
     * that each player is unique by updating the set of used player IDs. The method extracts
     * GameSavePlayer objects from the SeasonGroupPlayer list, adds their IDs to the used IDs set,
     * filters out duplicate players by checking the set, and then shuffles the resulting list.
     *
     * @param lastCupGroupPlayers the list of SeasonGroupPlayer instances representing players from
     *                            the last cup group.
     * @param usedPlayerIds       the set of player IDs that have already been used; this list will be
     *                            updated to include the IDs of players processed in this method.
     * @return a shuffled list of unique GameSavePlayer instances derived from the input list.
     */
    public static List<GameSavePlayer> collectAndShuffleCupPlayersWithUpdateUsedIds(List<SeasonGroupPlayer> lastCupGroupPlayers, Set<Long> usedPlayerIds) {
        List<GameSavePlayer> result = new ArrayList<>(lastCupGroupPlayers
                .stream()
                .map(SeasonGroupPlayer::gameSavePlayer)
                .filter(player -> usedPlayerIds.add(player.playerId())) // Avoid duplicates
                .toList());
        Collections.shuffle(result); // Shuffle the list to randomize
        return result;
    }

    /**
     * Groups players from the provided global rankings by their respective regions.
     * The method iterates through a predefined set of regions and organizes players
     * based on their regional identifiers, creating a mapping of region IDs to lists of players
     * belonging to those regions.
     *
     * @param sortedRanking the list of global rankings, sorted as required, containing player details
     *                      and their respective region information
     * @return a map where the key represents the region ID and the value is a list of players
     * belonging to that region
     */
    public static Map<Integer, List<GameSaveRankingGlobal>> groupPlayersByRegion(List<GameSaveRankingGlobal> sortedRanking) {
        Map<Integer, List<GameSaveRankingGlobal>> rankingGroupingByRegion = new HashMap<>();
        for (int regionId = 1; regionId <= REGION_COUNTS; regionId++) {
            int finalRegionId = regionId;
            List<GameSaveRankingGlobal> regionPlayers = sortedRanking.stream()
                    .filter(rg -> rg.nationalityRegionId() == finalRegionId)
                    .collect(Collectors.toList());
            rankingGroupingByRegion.put(regionId, regionPlayers);
        }
        return rankingGroupingByRegion;
    }

}
