package pl.derleta.chess.step.base.handler;

import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.reference.NextStep;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.step.base.process.StepProcessor;

import java.util.List;


public interface GameSaveStepHandler {

    GameSave handle(GameSaveRequest request, List<StepProcessor> processors);

    NextStep getStep();

}
