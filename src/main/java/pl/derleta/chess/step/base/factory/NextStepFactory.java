package pl.derleta.chess.step.base.factory;

import pl.derleta.chess.domain.model.game.save.GameSaveStep;
import pl.derleta.chess.domain.model.reference.NextStep;
import pl.derleta.chess.step.base.domain.type.StepType;


/**
 * A factory class for creating instances of {@link GameSaveStep} using step identifiers or step names.
 * This class provides utility methods to facilitate retrieving the appropriate {@link StepType}
 * and converting it to its corresponding {@link GameSaveStep}.
 * <p>
 * The available steps and their descriptions are defined in the {@link StepType} enumeration.
 * Each {@link StepType} has a unique identifier and name that can be used for lookup.
 * <p>
 * Methods in this class return a {@link GameSaveStep} instance if a matching {@link StepType}
 * is found, or null if no match exists.
 * <p>
 * This class is not intended to be instantiated, and all functionality is provided through
 * its static methods.
 */
public final class NextStepFactory {

    public static final NextStep CREATE_SEASON = StepType.CREATE_SEASON.toNextStep();
    public static final NextStep CLOSE_SEASON = StepType.CLOSE_SEASON.toNextStep();
    public static final NextStep CREATE_PHASES = StepType.CREATE_PHASES.toNextStep();
    public static final NextStep START_MONTH = StepType.START_MONTH.toNextStep();
    public static final NextStep UPDATE_PHASE = StepType.UPDATE_PHASE.toNextStep();
    public static final NextStep START_EVENT = StepType.START_EVENT.toNextStep();
    public static final NextStep PLAYER_GAME = StepType.PLAYER_GAME.toNextStep();
    public static final NextStep COMPLETE_EVENT = StepType.COMPLETE_EVENT.toNextStep();
    public static final NextStep CLOSE_PHASE = StepType.CLOSE_PHASE.toNextStep();
    public static final NextStep CLOSE_TOURNAMENT = StepType.CLOSE_TOURNAMENT.toNextStep();
    public static final NextStep CLOSE_MONTH = StepType.CLOSE_MONTH.toNextStep();

}
