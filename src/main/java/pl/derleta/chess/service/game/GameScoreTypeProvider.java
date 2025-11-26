package pl.derleta.chess.service.game;

import pl.derleta.chess.domain.model.dbenum.game.GameScoreType;

import java.util.List;


public interface GameScoreTypeProvider {

    List<GameScoreType> findAll();

}
