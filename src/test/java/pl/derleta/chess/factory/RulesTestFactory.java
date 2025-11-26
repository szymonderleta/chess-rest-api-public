package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.reference.RulesEntity;
import pl.derleta.chess.domain.model.reference.Rules;

public class RulesTestFactory {

    public static RulesEntity createRulesEntity() {
        RulesEntity entity = new RulesEntity();
        entity.setId(1);
        entity.setName("General Rules");
        entity.setTotalTime(300); // 5 minutes
        entity.setTimePerMove(30); // 30 seconds per move
        return entity;
    }

    public static Rules createRules() {
        return new Rules(
                1,
                "General Rules",
                300, // 5 minutes
                30 // 30 seconds per move
        );
    }

}
