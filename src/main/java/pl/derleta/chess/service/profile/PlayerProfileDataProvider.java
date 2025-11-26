package pl.derleta.chess.service.profile;

import pl.derleta.chess.domain.model.profile.PlayerProfileData;

import java.util.UUID;

public interface PlayerProfileDataProvider {

    PlayerProfileData findFinishedByGameSaveIdAndPlayerId(UUID gameSaveId, UUID seasonID, UUID playerId);

}
