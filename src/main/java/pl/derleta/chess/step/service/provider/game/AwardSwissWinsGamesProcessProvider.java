package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.game.GameProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


/**
 * Service provider for processing and retrieving games won by players with the most Swiss tournament wins.
 * <p>
 * This class implements the `DataProvider` interface and provides methods to retrieve data
 * for processors based on game save and season information. It uses a `GameProvider` to fetch
 * the relevant game data.
 */
@Service
@RequiredArgsConstructor
public class AwardSwissWinsGamesProcessProvider implements DataProvider {

    /**
     * The game provider used to fetch game data.
     * This dependency is required and injected via constructor.
     */
    @NonNull
    private final GameProvider provider;

    /**
     * Unsupported method for retrieving data for a processor using only a game save ID.
     *
     * @param gameSaveId the UUID of the game save
     * @throws UnsupportedOperationException always thrown as this method is not supported
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data for a processor based on the provided game save ID and additional arguments.
     * <p>
     * This method extracts the game save object from the provided arguments, retrieves the season ID,
     * and fetches two sets of data: the games won by players with the most Swiss tournament wins
     * and the games won by the specified player in Swiss tournaments. The results are merged into
     * a single list and returned as a `StepDataResult`.
     * </p>
     *
     * @param gameSaveId the UUID of the game save to filter by (not null)
     * @param args       additional arguments, expected to include a single `GameSave` object
     * @return a `StepDataResult` containing a merged list of `ModelData` objects representing the games
     * @throws IllegalArgumentException if the arguments are invalid or do not include a `GameSave` object
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var seasonId = gameSave.seasonId();
        var candidates = provider.findMostSwissWinPlayersGames(gameSaveId, seasonId);
        var playerScore = provider.findAllPlayerSwissWinGames(gameSaveId, seasonId, gameSave.gameSavePlayerId());

        List<ModelData> merged = new ArrayList<>();
        if (candidates != null) merged.addAll(candidates);
        if (playerScore != null) merged.addAll(playerScore);
        return new StepDataResult<>(merged);
    }

}
