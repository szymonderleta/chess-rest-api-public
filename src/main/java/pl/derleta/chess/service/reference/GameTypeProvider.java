package pl.derleta.chess.service.reference;

import pl.derleta.chess.domain.model.reference.GameType;

import java.util.List;


public interface GameTypeProvider {

    List<GameType> findAll();

}
