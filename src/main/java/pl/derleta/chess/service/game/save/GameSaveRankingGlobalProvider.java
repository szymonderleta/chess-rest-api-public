package pl.derleta.chess.service.game.save;

import org.springframework.data.domain.Page;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;

import java.util.List;
import java.util.UUID;


public interface GameSaveRankingGlobalProvider {

    Page<GameSaveRankingGlobal> findPageByGameSaveId(UUID gameSaveId, Integer page, Integer size);

    GameSaveRankingGlobal findByGameSaveIdAndPlayerId(UUID gameSaveId, UUID playerId);

    List<GameSaveRankingGlobal> findAllByGameSaveId(UUID gameSaveId);

}
