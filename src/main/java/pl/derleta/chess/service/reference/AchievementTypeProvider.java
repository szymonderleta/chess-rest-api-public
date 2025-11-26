package pl.derleta.chess.service.reference;

import pl.derleta.chess.domain.model.reference.achievement.AchievementType;

import java.util.List;


public interface AchievementTypeProvider {

    List<AchievementType> getAll();

}
