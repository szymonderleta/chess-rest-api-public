package pl.derleta.chess.util.tournament.record;

import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.domain.model.temp.TempTournamentPhase;

import java.util.List;

/**
 * Represents the build data required for configuring World Cup players and associated metadata.
 * This record aggregates various collections of data pertinent to organizing, ranking,
 * and initializing players and phases for a World Cup tournament.
 *
 * @param currentPhaseGroups             The active phase groups specific to the current World Cup.
 * @param lastWorldCupGroupPlayers       The list of top-performing players from the previous World Cup.
 * @param lastContinentalCupGroupPlayers The list of top-performing players from the previous Continental Cup.
 * @param rankingGlobal                  The global rankings, representing either the latest rankings or those from the previous season.
 * @param tempTournamentPhases           Template data specifying World Cup phases, including configurations for promotions, degradations, and group structures.
 */
public record WorldCupPlayersBuildData(
        List<SeasonPhaseGroup> currentPhaseGroups, // actual phase groups for the world cup
        List<SeasonGroupPlayer> lastWorldCupGroupPlayers, // top candidate players from a previous world cup
        List<SeasonGroupPlayer> lastContinentalCupGroupPlayers,// top candidate players from a previous continental cup
        List<GameSaveRankingGlobal> rankingGlobal,// current global ranking, or global ranking from the previous season
        List<TempTournamentPhase> tempTournamentPhases// template data of world cup phases like promotion or degradation position, group size, etc.
) {
}
