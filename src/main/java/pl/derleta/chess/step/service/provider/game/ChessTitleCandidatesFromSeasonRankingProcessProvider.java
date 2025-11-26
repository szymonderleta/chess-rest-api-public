package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.game.save.GameSaveRankingSeasonProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;
import pl.derleta.chess.util.ChessTitlesUtil;

import java.util.UUID;


/**
 * A service provider for processing chess title candidates based on season rankings.
 * This class interacts with the {@code GameSaveRankingSeasonProvider} to retrieve
 * the top players from a specific game save and ranking and encapsulates the data
 * in a {@code StepDataResult}.
 * <p>
 * The service is designed to fetch data necessary for awarding chess titles to
 * candidates who meet the criteria defined in season rankings.
 * <p>
 * This implementation also ensures argument validation using helper utilities
 * such as {@code DataForProcessorUtil}.
 */
@Service
@RequiredArgsConstructor
public class ChessTitleCandidatesFromSeasonRankingProcessProvider implements DataProvider {

    @NonNull
    private final GameSaveRankingSeasonProvider provider;

    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data for the processor by finding the top players based on a specified ranking.
     * <p>
     * This method uses the {@code provider.findTopPlayers} to query for top players from
     * a specific game save and ranking, and returns the result encapsulated in a {@code StepDataResult}.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param args       a variable-length list of additional arguments, where the first argument
     *                   must be an Integer representing the ranking ID
     * @return a {@code StepDataResult} containing the list of top players matching the specified parameters
     * @throws IllegalArgumentException if the provided arguments do not meet the required specifications
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        Integer rankingId = DataForProcessorUtil.extractSingleIntegerArg(args);
        var result = provider.findTopPlayers(gameSaveId, rankingId, ChessTitlesUtil.SEASON_RANKING_MIN_POS_FOR_CHESS_TITLE);
        return new StepDataResult<>(result);
    }

}
