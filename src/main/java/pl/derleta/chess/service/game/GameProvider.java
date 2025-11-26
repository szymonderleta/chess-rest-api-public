package pl.derleta.chess.service.game;

import org.springframework.data.domain.Page;
import pl.derleta.chess.domain.model.game.Game;

import java.sql.Date;
import java.util.List;
import java.util.UUID;


public interface GameProvider {

    Page<Game> findFinishedByGameSaveIdAndPlayerId(UUID gameSaveId, UUID playerId, Integer page, Integer size);

    List<Game> findByGameSaveIdAndPlayerIdAndDateBetween(UUID gameSaveId, UUID playerId, Date startDate, Date endDate);

    List<Game> findUnfinishedByGameSaveIdAndSeasonId(UUID gameSaveId, UUID seasonId);

    int countGamesAgainstGrandMastersInSeason(UUID gameSaveId, UUID seasonId, UUID gameSavePlayerId);

    int countSwissWinsInSeason(UUID gameSaveId, UUID seasonId, UUID gameSavePlayerId);

    List<Game> findUnfinishedByGameSaveIdAndTournamentId(UUID gameSaveId, UUID tournamentId);

    List<Game> findGamesInYearMonthFromDate(UUID gameSaveId, Date date);

    List<Game> findPlayerGamesInYearMonthFromDate(UUID gameSaveId, Date date, UUID gameSavePlayerId);

    List<Game> findMostBlackWinGamesPlayer(UUID gameSaveId, UUID seasonId);

    List<Game> findMostCheckmateWinGamesPlayer(UUID gameSaveId, UUID seasonId);

    List<Game> findMostSwissWinPlayersGames(UUID gameSaveId, UUID seasonId);

    List<Game> findAllPlayerBlackWinGames(UUID gameSaveId, UUID seasonId, UUID gameSavePlayerId);

    List<Game> findAllPlayerCheckmateWinGames(UUID gameSaveId, UUID seasonId, UUID gameSavePlayerId);

    List<Game> findAllPlayerSwissWinGames(UUID gameSaveId, UUID seasonId, UUID gameSavePlayerId);

    List<Game> findEventGames(UUID gameSaveId, Date date);

    Integer countPlayerWinGamesInTournament(UUID gameSaveId, UUID gameSavePlayerId, UUID tournamentId);

    List<Game> findEventGamesForPlayer(UUID gameSaveId, UUID playerId, Date date);
}
