package pl.derleta.chess.service.reference;

import pl.derleta.chess.domain.model.reference.Rules;

import java.util.List;


public interface RulesProvider {

    List<Rules> findAll();

}
