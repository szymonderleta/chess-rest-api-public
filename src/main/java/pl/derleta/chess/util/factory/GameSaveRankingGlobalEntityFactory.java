package pl.derleta.chess.util.factory;

import pl.derleta.chess.domain.entity.game.save.GameSaveRankingGlobalEntity;
import pl.derleta.chess.domain.entity.temp.TempGlobalRankingEntity;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.mapper.game.save.GameSavePlayerMapper;

import java.sql.Timestamp;
import java.util.UUID;


/**
 * Factory class for creating instances of GameSaveRankingGlobalEntity.
 * This class provides utility methods to generate entities based on temporary data
 * or predefined values for human players.
 */
public final class GameSaveRankingGlobalEntityFactory {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private GameSaveRankingGlobalEntityFactory() {
    }

    /**
     * Creates a GameSaveRankingGlobalEntity from a temporary global ranking entity.
     *
     * @param gameSavePlayer    the player associated with the game save.
     * @param tempGlobalRanking the temporary global ranking entity containing ranking data.
     * @param id                the unique identifier for the new GameSaveRankingGlobalEntity.
     * @param playerMapper      the mapper used to convert GameSavePlayer to its entity representation.
     * @return a new instance of GameSaveRankingGlobalEntity populated with data from the temporary ranking entity.
     */
    public static GameSaveRankingGlobalEntity fromTemp(
            GameSavePlayer gameSavePlayer,
            TempGlobalRankingEntity tempGlobalRanking,
            UUID id,
            GameSavePlayerMapper playerMapper
    ) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        GameSaveRankingGlobalEntity entity = new GameSaveRankingGlobalEntity();
        entity.setId(id);
        entity.setGameSaveId(gameSavePlayer.gameSaveId());
        entity.setGameSavePlayer(playerMapper.toEntity(gameSavePlayer));
        entity.setPosition(tempGlobalRanking.getPosition());
        entity.setDifference(0);
        entity.setPoints(tempGlobalRanking.getPoints());
        entity.setActualWinInRow(tempGlobalRanking.getActualWinInRow());
        entity.setBestWinInRow(tempGlobalRanking.getBestWinInRow());
        entity.setWinRatio(tempGlobalRanking.getWinRatio());
        entity.setWins(tempGlobalRanking.getWins());
        entity.setDraws(tempGlobalRanking.getDraws());
        entity.setLoses(tempGlobalRanking.getLoses());
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return entity;
    }

    /**
     * Creates a GameSaveRankingGlobalEntity for a human player with default values.
     *
     * @param gameSavePlayer the player associated with the game save.
     * @param id             the unique identifier for the new GameSaveRankingGlobalEntity.
     * @param position       the ranking position of the player.
     * @param playerMapper   the mapper used to convert GameSavePlayer to its entity representation.
     * @return a new instance of GameSaveRankingGlobalEntity populated with default values for a human player.
     */
    public static GameSaveRankingGlobalEntity forHuman(
            GameSavePlayer gameSavePlayer,
            UUID id,
            int position,
            GameSavePlayerMapper playerMapper
    ) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        GameSaveRankingGlobalEntity entity = new GameSaveRankingGlobalEntity();
        entity.setId(id);
        entity.setGameSaveId(gameSavePlayer.gameSaveId());
        entity.setGameSavePlayer(playerMapper.toEntity(gameSavePlayer));
        entity.setPosition(position);
        entity.setDifference(0);
        entity.setPoints(100);
        entity.setActualWinInRow(0);
        entity.setBestWinInRow(0);
        entity.setWinRatio(0f);
        entity.setWins(0);
        entity.setDraws(0);
        entity.setLoses(0);
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return entity;
    }

}
