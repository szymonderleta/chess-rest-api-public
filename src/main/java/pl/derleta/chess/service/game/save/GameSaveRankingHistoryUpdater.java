package pl.derleta.chess.service.game.save;

import pl.derleta.chess.domain.entity.game.save.GameSaveRankingHistoryEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;
import pl.derleta.chess.service.ServiceUpdater;

import java.sql.Date;


public interface GameSaveRankingHistoryUpdater extends ServiceUpdater<GameSaveRankingHistoryEntity, GameSaveRankingHistory> {

    GameSaveRankingHistory create(GameSaveRankingGlobal gameSaveRankingGlobal, Date date);

}
