package pl.derleta.chess.step.service.provider.model;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.service.game.save.GameSaveMedalProvider;
import pl.derleta.chess.service.game.save.GameSaveRankingSeasonProvider;
import pl.derleta.chess.service.game.save.GameSaveSeasonProvider;
import pl.derleta.chess.service.season.SeasonGroupPlayerProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.domain.model.MonthSeasonGroupPlayerModel;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.util.tournament.TournamentUtils;

import java.time.Month;
import java.util.List;
import java.util.UUID;

import static java.time.Month.*;
import static pl.derleta.chess.util.tournament.TournamentUtils.SWISS_CONTINENTAL_ID;
import static pl.derleta.chess.util.tournament.TournamentUtils.SWISS_NATIONAL_ID;


/**
 * A service provider responsible for processing and retrieving data related to monthly
 * seasonal group players for a game save. This includes handling Swiss group players,
 * ranking seasons, league players, and medals for a specific month and season
 * within a game save context.
 * <p>
 * The class relies on various providers to gather the necessary data and organizes
 * it into a structured model for use in downstream processes.
 */
@Service
@RequiredArgsConstructor
public class MonthSeasonGroupPlayerProcessProvider implements DataProvider {

    private final GameSaveSeasonProvider gameSaveSeasonProvider;
    private final SeasonGroupPlayerProvider seasonGroupPlayerProvider;
    private final GameSaveRankingSeasonProvider gameSaveRankingSeasonProvider;
    private final GameSaveMedalProvider gameSaveMedalProvider;

    /**
     * Retrieves data required for the processor based on a game save ID. The method
     * processes multiple entities such as Swiss group players, ranking seasons, league players,
     * and medals for a specific game save and season, considering the current month.
     *
     * @param gameSaveId the unique identifier of the game save
     * @return a {@code StepDataResult} containing the {@code MonthSeasonGroupPlayerModel}
     * which includes processed data such as the month, associated season, Swiss group players,
     * ranking seasons, league players, and medals
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        GameSaveSeason currentSeason = gameSaveSeasonProvider.findLastByGameSaveId(gameSaveId);
        var month = currentSeason.gameSave().gameStepMonth();

        List<SeasonGroupPlayer> swissGroupPlayers = getSwissGroupPlayers(gameSaveId, currentSeason, month);
        List<GameSaveRankingSeason> rankingSeasons = getRankingSeasons(gameSaveId, currentSeason, month);
        List<SeasonGroupPlayer> leaguePlayers = getLeaguePlayers(gameSaveId, currentSeason, month);
        List<GameSaveMedal> medals = getMedals(gameSaveId, currentSeason, month);

        MonthSeasonGroupPlayerModel modelData = new MonthSeasonGroupPlayerModel(
                month, currentSeason, swissGroupPlayers, rankingSeasons, leaguePlayers, medals
        );
        return new StepDataResult<>(modelData);
    }

    /**
     * Fetches a list of Swiss group players for a specific game save, season, and month.
     * Depending on the provided month, it retrieves either national or continental Swiss group players.
     * Returns an empty list if the month does not match any predefined criteria.
     *
     * @param gameSaveId    the unique identifier of the game save
     * @param currentSeason the current season associated with the game save
     * @param month         the month for which Swiss group players are being retrieved
     * @return a list of Swiss group players matching the given criteria,
     * or an empty list if the month is not applicable
     */
    private List<SeasonGroupPlayer> getSwissGroupPlayers(UUID gameSaveId, GameSaveSeason currentSeason, Month month) {
        if (List.of(MARCH, JUNE, AUGUST).contains(month)) {
            return seasonGroupPlayerProvider.findAllByParamsWithPhaseIds(
                    gameSaveId, currentSeason.id(), SWISS_NATIONAL_ID, List.of(getPhaseId(month))
            );
        } else if (List.of(JULY, OCTOBER, DECEMBER).contains(month)) {
            return seasonGroupPlayerProvider.findAllByParamsWithPhaseIds(
                    gameSaveId, currentSeason.id(), SWISS_CONTINENTAL_ID, List.of(getPhaseId(month))
            );
        }
        return List.of();
    }

    /**
     * Determines the phase ID based on the given month.
     * Specific months map to specific phase IDs, while others throw an exception for invalid input.
     *
     * @param month the month for which the phase ID is to be determined
     * @return the phase ID corresponding to the given month
     * @throws IllegalArgumentException if the provided month is not valid for a phase ID
     */
    private int getPhaseId(Month month) {
        return switch (month) {
            case MARCH, JULY -> 1;
            case JUNE, OCTOBER -> 2;
            case AUGUST, DECEMBER -> 3;
            default -> throw new IllegalArgumentException("Invalid month for phase ID");
        };
    }

    /**
     * Retrieves a list of ranking seasons for a specific game save and season during a given month.
     * The method fetches the best nationality players' rankings if the month is August
     * based on the provided criteria; otherwise, it returns an empty list.
     *
     * @param gameSaveId    the unique identifier of the game save
     * @param currentSeason the season associated with the game save
     * @param month         the month for which ranking seasons are being retrieved
     * @return a list of ranking seasons for the given criteria in August,
     * or an empty list if the month is not August
     */
    private List<GameSaveRankingSeason> getRankingSeasons(UUID gameSaveId, GameSaveSeason currentSeason, Month month) {
        if (month == AUGUST) {
            return gameSaveRankingSeasonProvider.findBestNationalityPlayers(
                    gameSaveId, currentSeason.rankingId(), TournamentUtils.CUP_OF_NATIONS_PLAYERS
            );
        }
        return List.of();
    }

    /**
     * Retrieves a list of league players for a specific game save, season, and month.
     * The method returns a list of league players if the month is October and an empty list otherwise.
     *
     * @param gameSaveId    the unique identifier of the game save
     * @param currentSeason the season associated with the game save
     * @param month         the month for which league players are being retrieved
     * @return a list of league players if the month is October, or an empty list for other months
     */
    private List<SeasonGroupPlayer> getLeaguePlayers(UUID gameSaveId, GameSaveSeason currentSeason, Month month) {
        if (month == OCTOBER) {
            return seasonGroupPlayerProvider.findAllByGameSaveIdAndSeasonIdAndTournamentId(
                    gameSaveId, currentSeason.id(), TournamentUtils.LEAGUE_ID
            );
        }
        return List.of();
    }

    /**
     * Retrieves a list of medals for a specific game save in a season and month.
     * The method returns a list of medals if the month is December
     * and no medals for other months.
     *
     * @param gameSaveId    the unique identifier of the game save
     * @param currentSeason the season associated with the game save
     * @param month         the month for which medals are being retrieved
     * @return a list of game save medals, containing medals if the month is December,
     * or an empty list for other months
     */
    private List<GameSaveMedal> getMedals(UUID gameSaveId, GameSaveSeason currentSeason, Month month) {
        if (month == DECEMBER) {
            return gameSaveMedalProvider.findByGameSaveIdAndSeasonIdAndTournamentIds(
                    gameSaveId, currentSeason.id(), TournamentUtils.TOURNAMENTS_PROMOTED_TO_MASTERS
            );
        }
        return List.of();
    }

}
