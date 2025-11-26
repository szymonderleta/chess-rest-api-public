package pl.derleta.chess.util.tournament;

import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.step.base.domain.model.MonthSeasonGroupPlayerModel;

import java.util.*;
import java.util.stream.Collectors;


/**
 * Utility class providing helper methods for building and processing
 * Swiss-style tournament groups and players (national, continental and world).
 * <p>
 * All methods are static, and the class is not intended to be instantiated.
 * </p>
 */
public final class SwissTournamentUtils {

    private SwissTournamentUtils() {
    }

    /**
     * Creates a collection of players for Swiss national groups by analyzing phase groups and global rankings.
     * Groups rankings by nationality and identifies underrepresented regions, mapping these rankings to generate
     * players for each phase group.
     *
     * @param phaseGroups       a list of {@link SeasonPhaseGroup} representing the phase groups of the tournament season
     * @param globalRankingData a list of {@link GameSaveRankingGlobal} containing global ranking information
     *                          used to group players by nationality
     * @return a collection of {@link SeasonGroupPlayer} representing the players assigned to Swiss national groups
     */
    public static Collection<SeasonGroupPlayer> createSwissNationalPlayers(List<SeasonPhaseGroup> phaseGroups,
                                                                           List<GameSaveRankingGlobal> globalRankingData) {
        // Group rankings by nationality
        var rankingByNationality = GroupPlayerUtils.splitIntoNationalGroups(globalRankingData);
        var underrepresentedRegions = new HashMap<Integer, List<GameSaveRankingGlobal>>();

        // Identify underrepresented nationalities and group them by region
        rankingByNationality.forEach((_, players) -> {
            if (players.size() < TournamentUtils.MINIMUM_PLAYERS_COUNT_FOR_SWISS_NATIONAL_GROUP && !players.isEmpty()) {
                int regionId = players.getFirst().nationalityRegionId();
                underrepresentedRegions
                        .computeIfAbsent(regionId, _ -> new ArrayList<>())
                        .addAll(players);
            }
        });

        // Create players for each phase group
        return getSeasonGroupPlayers(phaseGroups, underrepresentedRegions, rankingByNationality);
    }

    /**
     * Creates a list of players for Swiss Continental groups using the provided model and phase groups.
     * This method filters and organizes players based on the specific tournament ID associated
     * with the Swiss Continental Championship.
     *
     * @param model  the {@link MonthSeasonGroupPlayerModel} containing data for Swiss tournaments,
     *               including the list of group players eligible for continental-phase groups
     * @param groups the list of {@link SeasonPhaseGroup} representing the phase groups within
     *               the tournament for organizing players
     * @return a list of {@link SeasonGroupPlayer} representing the players assigned to Swiss Continental groups
     */
    public static List<SeasonGroupPlayer> createSwissContinentalPlayers(MonthSeasonGroupPlayerModel model, List<SeasonPhaseGroup> groups) {
        return createNextSwissTournamentPlayers(model, groups, TournamentUtils.SWISS_CONTINENTAL_ID);
    }

    /**
     * Creates a list of players for Swiss world championship groups by using the provided model
     * and phase groups. Filters and organizes players for the specific tournament based on the
     * tournament ID for the Swiss World Championship.
     *
     * @param model  the {@link MonthSeasonGroupPlayerModel} containing data for Swiss tournaments,
     *               including the list of group players eligible for world-phase groups
     * @param groups the list of {@link SeasonPhaseGroup} representing the phase groups within
     *               the tournament for organizing players
     * @return a list of {@link SeasonGroupPlayer} representing the players assigned to Swiss world groups
     */
    public static List<SeasonGroupPlayer> createSwissWorldPlayers(MonthSeasonGroupPlayerModel model, List<SeasonPhaseGroup> groups) {
        return createNextSwissTournamentPlayers(model, groups, TournamentUtils.SWISS_WORLD_ID);

    }

    /**
     * Creates the next set of players for higher-level Swiss tournament groups, filtering players and groups
     * based on the given tournament and phase criteria. Organizes players by regional groups and maps them
     * to corresponding phase groups.
     *
     * @param model        the {@link MonthSeasonGroupPlayerModel} containing data for Swiss tournaments,
     *                     including the list of Swiss group players eligible for higher phases
     * @param groups       the list of {@link SeasonPhaseGroup} representing the phase groups within the tournament,
     *                     to be filtered and matched with regional players
     * @param tournamentId the ID of the tournament used to filter the relevant phase groups and players
     * @return a list of {@link SeasonGroupPlayer} representing the players for the next Swiss tournament group,
     * or an empty list if no eligible players or groups are found
     */
    private static List<SeasonGroupPlayer> createNextSwissTournamentPlayers(MonthSeasonGroupPlayerModel model, List<SeasonPhaseGroup> groups, int tournamentId) {
        if (groups == null || groups.isEmpty() || model.swissGroupPlayers() == null || model.swissGroupPlayers().isEmpty()) {
            return Collections.emptyList();
        }

        var players = model.swissGroupPlayers();
        int phaseId = players.getFirst().phaseId();

        // filter current swiss continental groups
        var filteredGroups = groups.stream()
                .filter(item -> item.getTournamentIntId() == tournamentId)
                .filter(item -> item.getPhaseId() == phaseId)
                .toList();

        // sort candidate players by region
        var playersByContinent = players.stream()
                .filter(p -> p.gameSavePlayer() != null
                        && p.gameSavePlayer().nationality() != null
                        && p.gameSavePlayer().nationality().region() != null)
                .collect(Collectors.groupingBy(SeasonGroupPlayer::nationalityRegionId));

        return filteredGroups.stream()
                .flatMap(group -> getContinentalSwissPlayers(group, playersByContinent.get(group.groupId())).stream())
                .toList();
    }


    /**
     * Retrieves a list of players who qualify for the Continental Cup from the provided regional players,
     * based on their positions within their respective groups. The method calculates the minimum number
     * of players to be promoted per group and filters players accordingly.
     *
     * @param seasonPhaseGroup the {@code SeasonPhaseGroup} representing the phase group of the tournament season
     * @param regionPlayers    a list of {@code SeasonGroupPlayer} indicating the players to be considered
     *                         and grouped by their regional group IDs
     * @return a list of {@code SeasonGroupPlayer} representing the players qualified for the Continental Cup
     */
    public static List<SeasonGroupPlayer> getContinentalSwissPlayers(SeasonPhaseGroup seasonPhaseGroup, List<SeasonGroupPlayer> regionPlayers) {
        // Group players by their group ID
        var playersByGroup = regionPlayers.stream()
                .collect(Collectors.groupingBy(SeasonGroupPlayer::groupId));

        // Determine the number of players to promote per group
        int promoted = getMinimumPlayersPromotedForContinentalCup(playersByGroup.size());

        // Collect promoted players for each group
        return playersByGroup.values().stream()
                .flatMap(groupPlayers -> groupPlayers.stream()
                        .filter(player -> player.position() <= promoted))
                .map(player -> GroupPlayerUtils.createGroupPlayer(seasonPhaseGroup, player))
                .toList();
    }

    /**
     * Calculates the minimum number of players that need to be promoted to the Continental Cup
     * based on the number of groups in a Swiss tournament. Ensures that the total number of
     * promoted players meets the minimum required threshold while adhering to the default
     * promotion rules per group.
     *
     * @param groups the number of groups in the Swiss tournament must be greater than zero
     * @return the minimum number of players that must be promoted per group to satisfy
     * the overall tournament requirements
     * @throws ArithmeticException if the number of groups is less than or equal to zero
     */
    public static int getMinimumPlayersPromotedForContinentalCup(final int groups) {
        if (groups <= 0) {
            throw new ArithmeticException("Number of groups must be greater than zero");
        }
        int defaultPromoted = TournamentUtils.DEFAULT_PLAYERS_PROMOTED_IN_SWISS_GROUP;
        int minPlayers = TournamentUtils.MINIMUM_PLAYERS_COUNT_FOR_SWISS_NATIONAL_GROUP;

        return (groups * defaultPromoted < minPlayers)
                ? (int) Math.ceil((double) minPlayers / groups)
                : defaultPromoted;
    }


    /**
     * Retrieves a list of season group players by creating associations between phase groups and rankings
     * based on their respective group IDs, which may represent regions or nationalities.
     *
     * @param phaseGroups             a list of {@link SeasonPhaseGroup} representing the phase groups of the season
     * @param underrepresentedRegions a map where the key is a region ID and the value is a list of
     *                                {@link GameSaveRankingGlobal} representing rankings for underrepresented regions
     * @param rankingByNationality    a map where the key is a group ID and the value is a list of
     *                                {@link GameSaveRankingGlobal} representing rankings sorted by nationality
     * @return a list of {@link SeasonGroupPlayer} representing players grouped for each season phase group
     */
    private static ArrayList<SeasonGroupPlayer> getSeasonGroupPlayers(List<SeasonPhaseGroup> phaseGroups, HashMap<Integer, List<GameSaveRankingGlobal>> underrepresentedRegions, Map<Integer, List<GameSaveRankingGlobal>> rankingByNationality) {
        var seasonGroupPlayers = new ArrayList<SeasonGroupPlayer>();
        for (var phaseGroup : phaseGroups) {
            var players = (phaseGroup.groupId() > TournamentUtils.REGION_ID_MULTIPLIER)
                    ? underrepresentedRegions.getOrDefault(phaseGroup.groupId(), List.of())
                    : rankingByNationality.getOrDefault(phaseGroup.groupId(), List.of());

            seasonGroupPlayers.addAll(GroupPlayerUtils.getGroupPlayersForGroup(phaseGroup, players));
        }
        return seasonGroupPlayers;
    }

    /**
     * Creates a collection of players assigned to Swiss random groups by shuffling global ranking data
     * and distributing players across the provided phase groups.
     *
     * @param phaseGroups       a list of {@link SeasonPhaseGroup} representing the phase groups of the tournament season
     * @param globalRankingData a list of {@link GameSaveRankingGlobal} containing global ranking information
     *                          to be shuffled and distributed among the phase groups
     * @return a collection of {@link SeasonGroupPlayer} representing the players assigned to Swiss random groups
     */
    public static Collection<SeasonGroupPlayer> createSwissRandomPlayers(List<SeasonPhaseGroup> phaseGroups,
                                                                         List<GameSaveRankingGlobal> globalRankingData) {
        int groupSize = calculateSwissRandomGroupSize(globalRankingData.size(), phaseGroups.size());

        var shuffledRanking = new ArrayList<>(globalRankingData);
        Collections.shuffle(shuffledRanking);

        List<SeasonGroupPlayer> result = new ArrayList<>();
        int fromIndex = 0;

        for (var phaseGroup : phaseGroups) {
            int toIndex = Math.min(fromIndex + groupSize, shuffledRanking.size());
            var sublist = shuffledRanking.subList(fromIndex, toIndex);
            result.addAll(
                    GroupPlayerUtils.getGroupPlayersForGroup(phaseGroup, sublist)
            );
            fromIndex = toIndex;
            if (fromIndex >= shuffledRanking.size()) break;
        }
        return result;
    }

    /**
     * Calculates the size of a group for a Swiss national tournament based on the number
     * of players and groups, ensuring that each group meets the minimum required size.
     * The group count will be adjusted downward if necessary to satisfy the minimum size constraint.
     *
     * @param players the total number of players participating in the tournament
     * @param groups  the initial number of groups specified for the tournament
     * @return the size of each group after adjusting the group count to meet the minimum size requirement
     */
    public static int calculateSwissRandomGroupSize(final int players, int groups) {
        int minGroupSize = TournamentUtils.MINIMUM_PLAYERS_COUNT_FOR_SWISS_NATIONAL_GROUP;

        while (groups > 1 && Math.ceil((double) players / groups) < minGroupSize) {
            groups--;
        }

        return (int) Math.ceil((double) players / groups);
    }

}
