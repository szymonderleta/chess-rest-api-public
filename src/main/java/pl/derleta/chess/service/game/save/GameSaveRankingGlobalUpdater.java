package pl.derleta.chess.service.game.save;

import pl.derleta.chess.domain.entity.game.save.GameSaveRankingGlobalEntity;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.service.ServiceUpdater;

import java.util.List;
import java.util.UUID;


public interface GameSaveRankingGlobalUpdater extends ServiceUpdater<GameSaveRankingGlobalEntity, GameSaveRankingGlobal> {

    GameSaveRankingGlobal createAndReturnHumanGlobalRanking(List<GameSavePlayer> gameSavePlayers, UUID playerId);

}
