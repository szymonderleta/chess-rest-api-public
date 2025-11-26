package pl.derleta.chess.service.reference;

import pl.derleta.chess.domain.model.reference.tournament.Tournament;

import java.util.List;


public interface TournamentProvider {

    List<Tournament> getAll();

}
