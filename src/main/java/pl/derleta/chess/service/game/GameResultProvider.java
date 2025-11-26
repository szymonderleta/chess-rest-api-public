package pl.derleta.chess.service.game;

import pl.derleta.chess.domain.model.dbenum.game.GameResult;

import java.util.List;


public interface GameResultProvider {

    List<GameResult> findAll();

}
