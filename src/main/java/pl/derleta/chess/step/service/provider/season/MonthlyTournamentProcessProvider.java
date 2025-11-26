package pl.derleta.chess.step.service.provider.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.season.SeasonTournamentProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.time.Month;
import java.util.UUID;


/**
 * A service class responsible for processing data related to monthly tournaments within a specific
 * game save. It implements the {@link DataProvider} interface and uses a {@link SeasonTournamentProvider}
 * to fetch tournament details.
 * <p>
 * This provider is designed to retrieve tournaments that start in a specific month, as determined
 * by the step details of a {@link GameSave}. It supports both a baseline method with only the game save ID
 * and an extended method that uses additional arguments for processing.
 */
@Service
@RequiredArgsConstructor
public class MonthlyTournamentProcessProvider implements DataProvider {

    @NonNull
    private final SeasonTournamentProvider provider;

    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data for a processor based on the provided game save ID and additional arguments.
     * The method extracts a single {@link GameSave} argument from the input, determines the season
     * ID and month from the game save's step details, and retrieves a list of tournaments starting
     * in the specified month using the game save ID and season ID.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param args       additional arguments, where exactly one instance of {@link GameSave} is expected
     * @return a {@link StepDataResult} containing the tournaments starting in the specified month
     * @throws IllegalArgumentException if the arguments do not include exactly one {@link GameSave} instance
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        UUID seasonId = gameSave.seasonId();
        Month month = gameSave.gameStepMonth();
        var result = provider.findTournamentsStartsInMonth(gameSaveId, seasonId, month);
        return new StepDataResult<>(result);
    }

}
