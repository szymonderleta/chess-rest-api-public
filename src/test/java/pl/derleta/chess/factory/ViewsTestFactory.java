package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.view.VPlayerAwardTrophyStatEntity;
import pl.derleta.chess.domain.entity.view.id.VPlayerAwardTrophyStatId;
import pl.derleta.chess.domain.model.view.VPlayerAwardTrophyStat;

import java.util.UUID;

public class ViewsTestFactory {

    private static final UUID GAME_SAVE_ID = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private static final UUID SEASON_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final UUID PLAYER_ID = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");

    public static VPlayerAwardTrophyStatEntity createVPlayerAwardTrophyStatEntity() {
        VPlayerAwardTrophyStatId id = new VPlayerAwardTrophyStatId();
        id.setGameSaveId(GAME_SAVE_ID);
        id.setSeasonId(SEASON_ID);
        id.setPlayerId(PLAYER_ID);

        VPlayerAwardTrophyStatEntity entity = new VPlayerAwardTrophyStatEntity();
        entity.setId(id);
        entity.setTotalAwards(1L);
        entity.setSeasonAwards(1L);
        entity.setTotalTrophies(2L);
        entity.setSeasonTrophies(2L);

        return entity;
    }

    public static VPlayerAwardTrophyStat createVPlayerAwardTrophyStat() {
        return new VPlayerAwardTrophyStat(
                GAME_SAVE_ID,
                SEASON_ID,
                PLAYER_ID,
                1L,
                1L,
                2L,
                2L
        );
    }


}
