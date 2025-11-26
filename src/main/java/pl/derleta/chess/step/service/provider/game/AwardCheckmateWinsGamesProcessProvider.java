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
 * Service provider for awarding checkmate wins in chess games.
 * <p>
 * This class implements the DataProvider interface and provides data
 * for processing checkmate win games. It uses a GameProvider to fetch
 * the required data and processes it based on the provided arguments.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class AwardCheckmateWinsGamesProcessProvider implements DataProvider {

    /**
     * The GameProvider instance used to fetch game-related data.
     * This dependency is injected via constructor.
     */
    @NonNull
    private final GameProvider provider;

    /**
     * Unsupported operation for this provider.
     * <p>
     * This method is not implemented and will throw an exception
     * if called.
     * </p>
     *
     * @param gameSaveId the UUID of the game save
     * @throws UnsupportedOperationException always thrown when this method is called
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data for processing checkmate win games.
     * <p>
     * This method fetches and merges data for players with the most checkmate wins
     * and the current player's checkmate win scores within a specific game save and season.
     * The data is returned as a `StepDataResult` containing a list of `ModelData`.
     * </p>
     *
     * @param gameSaveId the UUID of the game save to filter by (not null)
     * @param args       additional arguments, expected to include a single `GameSave` object
     * @return a `StepDataResult` containing a merged list of `ModelData` for candidates and player scores
     * @throws IllegalArgumentException if the arguments do not include a valid `GameSave` object
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var seasonId = gameSave.seasonId();
        var candidates = provider.findMostCheckmateWinGamesPlayer(gameSaveId, seasonId);

        var playerScore = provider.findAllPlayerCheckmateWinGames(gameSaveId, seasonId, gameSave.gameSavePlayerId());

        List<ModelData> merged = new ArrayList<>();
        if (candidates != null) merged.addAll(candidates);
        if (playerScore != null) merged.addAll(playerScore);

        return new StepDataResult<>(merged);
    }

}
