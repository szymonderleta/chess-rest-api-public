package pl.derleta.chess.step.process.season.create;

import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.raw.GameSaveSeasonRaw;
import pl.derleta.chess.step.base.domain.type.StepType;
import pl.derleta.chess.step.base.process.ProcessorOrder;
import pl.derleta.chess.step.base.process.StepProcessor;
import pl.derleta.chess.step.base.processor.AItemProcessor;
import pl.derleta.chess.step.base.registry.StepProcessorFor;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.service.provider.game.GameSavePlayerProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveProcessProvider;
import pl.derleta.chess.step.service.provider.game.GameSaveSeasonProcessProvider;
import pl.derleta.chess.step.service.raw.game.RawGameSaveSeasonProcessUpdater;

import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * CreateGameSeasonProcessor is responsible for processing the creation of a new game season.
 * It uses the provided data to generate a raw representation of the next game season
 * and integrates it into the system workflow. The processing adheres to a predefined step type
 * and order within a larger processing pipeline.
 * <p>
 * This processor works as a specialized {@code AItemProcessor}, enabling it to handle
 * the logic for creating and managing game seasons based on provided data and contextual
 * processing requirements.
 * <p>
 * The class leverages various data providers and result maps to ensure the correctness and
 * continuity of the processing flow, using the {@code ProcessorOrder.CREATE_SEASON_CREATE_GAME_SAVE_SEASON}
 * as its execution order.
 * <p>
 * The value for the first season year is predefined as {@code 2023}.
 * <p>
 * Dependencies:
 * - {@code RawGameSaveSeasonProcessUpdater}: Manages the updates and storage for raw game save season data.
 * - {@code GameSaveProcessProvider} and {@code GameSaveSeasonProcessProvider}: Used as data providers.
 * <p>
 * Annotation:
 * - {@code @Component}: Marks this class as a Spring component for dependency injection.
 * - {@code @StepProcessorFor(StepType.CREATE_SEASON)}: Maps this processor to handle the CREATE_SEASON step.
 */
@Component
@StepProcessorFor(StepType.CREATE_SEASON)
public class CreateGameSeasonProcessor extends AItemProcessor<GameSaveSeasonRaw> {

    public static final int FIRST_SEASON_YEAR = 2023;

    /**
     * Constructs an instance of the CreateGameSeasonProcessor. This processor is responsible for
     * initiating the process of creating a new game save season within the system. It integrates
     * necessary data providers and defines the processing order.
     *
     * @param updater the {@code RawGameSaveSeasonProcessUpdater} responsible for updating and managing
     *                the raw game save season process data.
     */
    public CreateGameSeasonProcessor(@NonNull RawGameSaveSeasonProcessUpdater updater) {
        super(
                updater,
                List.of(GameSaveProcessProvider.class, GameSaveSeasonProcessProvider.class),
                ProcessorOrder.CREATE_SEASON_CREATE_GAME_SAVE_SEASON
        );
    }

    /**
     * Processes the game save data to create a raw representation of the next game save season.
     *
     * @param dataMap   the map containing data required for processing, where the keys are
     *                  classes implementing {@code DataProvider} and the values are objects
     *                  related to the processing.
     * @param resultMap the map containing results from previous processing steps, where the
     *                  keys are classes implementing {@code StepProcessor} and the values
     *                  are results of those steps.
     * @return a {@code GameSaveSeasonRaw} object representing the newly created game save season.
     * @throws NullPointerException if the {@code gameSave} object retrieved from {@code dataMap}
     *                              is null.
     */
    @Override
    protected GameSaveSeasonRaw processItem(Map<Class<? extends DataProvider>, Object> dataMap, Map<Class<? extends StepProcessor>, Object> resultMap) {
        GameSave gameSave = getTypedItem(dataMap, GameSavePlayerProcessProvider.class, GameSave.class);
        Objects.requireNonNull(gameSave, "GameSave cannot be null");
        GameSaveSeason previousSeason = getTypedItem(dataMap, GameSaveSeasonProcessProvider.class, GameSaveSeason.class);

        int year = FIRST_SEASON_YEAR;
        if (previousSeason != null) year = previousSeason.year();
        int nextYear = year + 1;

        return new GameSaveSeasonRaw(gameSave.id(), nextYear);
    }

}
