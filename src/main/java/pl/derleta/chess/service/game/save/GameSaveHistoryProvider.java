package pl.derleta.chess.service.game.save;

import org.springframework.data.domain.Page;
import pl.derleta.chess.domain.model.game.save.GameSaveHistorySeason;

import java.util.UUID;


public interface GameSaveHistoryProvider {

    Page<GameSaveHistorySeason> getPageSeason(UUID gameSaveId, UUID playerId, Integer page, Integer size);

}
