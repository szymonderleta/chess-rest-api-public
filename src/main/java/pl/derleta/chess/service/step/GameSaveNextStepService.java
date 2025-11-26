package pl.derleta.chess.service.step;

import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;

public interface GameSaveNextStepService {

    GameSave processNextStep(GameSaveRequest request);

}
