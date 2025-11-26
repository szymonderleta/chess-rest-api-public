package pl.derleta.chess.service.game.save;

import org.springframework.data.domain.Page;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;

import java.util.List;
import java.util.UUID;


public interface GameSaveRankingSeasonProvider {

    Page<GameSaveRankingSeason> findPageByGameSaveIdAndRankingId(UUID gameSaveId, Integer rankingId, Integer page, Integer size);

    GameSaveRankingSeason findLastByGameSaveIdAndPlayerId(UUID gameSaveId, UUID playerId);

    List<GameSaveRankingSeason> findTopPlayers(UUID gameSaveId, Integer rankingId, Integer positon);

    GameSaveRankingSeason findPlayerRankingByGameSaveIdAndRankingId(UUID gameSaveId, Integer rankingId, UUID gameSavePlayerId);

    List<GameSaveRankingSeason> findBestNationalityPlayers(UUID gameSaveId, Integer rankingId, int nationalitiesCount);

    List<GameSaveRankingSeason> findAllByGameSaveId(UUID gameSaveId);

}
