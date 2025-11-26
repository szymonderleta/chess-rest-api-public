package pl.derleta.chess.service.reference;

import pl.derleta.chess.domain.model.reference.ChessTitle;

import java.util.List;


public interface ChessTitleProvider {

    List<ChessTitle> getAll();

}
