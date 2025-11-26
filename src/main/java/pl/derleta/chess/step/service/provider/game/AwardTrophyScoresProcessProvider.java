package pl.derleta.chess.step.service.provider.game;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.service.game.save.GameSaveMedalProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


/**
 * Service provider for processing game save medal candidates.
 * This class implements the DataProvider interface and provides methods
 * to retrieve data for processors based on game save and season information.
 */
@Service
@RequiredArgsConstructor
public class AwardTrophyScoresProcessProvider implements DataProvider {

    /**
     * The provider responsible for retrieving achievement candidates.
     * This dependency is required and injected via constructor.
     */
    @NonNull
    private final GameSaveMedalProvider provider;

    /**
     * This method is not supported for this provider and will always throw
     * an UnsupportedOperationException.
     *
     * @param gameSaveId the unique identifier of the game save
     * @return nothing, as this method always throws an exception
     * @throws UnsupportedOperationException always thrown when this method is called
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }


    /**
     * Retrieves data for the processor based on the provided game save ID and additional arguments.
     * This method fetches achievement candidates and player scores for the given game save and merges them
     * into a single list, which is then wrapped in a `StepDataResult`.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param args       additional arguments, expected to contain a single `GameSave` object
     * @return a `StepDataResult` containing a merged list of achievement candidates and player scores
     * @throws IllegalArgumentException if the arguments are invalid or do not contain a `GameSave` object
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        GameSave gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var currentSeasonId = gameSave.seasonId();
        var candidates = provider.getAchievementCandidates(gameSaveId, currentSeasonId);

        var year = gameSave.currentGameYear();
        var playerScore = provider.findByGameSaveIdAndPlayerIdAndYear(gameSaveId, gameSave.gameSavePlayerId(), year);

        List<ModelData> merged = new ArrayList<>();
        if (candidates != null) merged.addAll(candidates);
        if (playerScore != null) merged.addAll(playerScore);

        return new StepDataResult<>(merged);
    }

}
