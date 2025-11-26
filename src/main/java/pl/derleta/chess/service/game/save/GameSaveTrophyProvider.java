package pl.derleta.chess.service.game.save;

import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;

import java.util.List;
import java.util.UUID;


public interface GameSaveTrophyProvider {

    List<GameSaveTrophy> findByGameSaveId(UUID gameSaveId);

    List<GameSaveTrophy> findUniqueByGameSaveId(UUID gameSaveId);

    GameSaveTrophy findByGameSaveIdAndSeasonTournamentId(UUID gameSaveId, UUID seasonTournamentId);

}
