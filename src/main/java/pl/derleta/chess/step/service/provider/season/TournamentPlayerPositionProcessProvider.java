package pl.derleta.chess.step.service.provider.season;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.service.season.SeasonGroupPlayerProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.service.provider.DataProvider;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.UUID;


/**
 * Service provider for processing tournament player positions.
 * This class implements the DataProvider interface and provides
 * data related to a player's position in a tournament based on
 * the given game save ID and additional arguments.
 */
@Service
@RequiredArgsConstructor
public class TournamentPlayerPositionProcessProvider implements DataProvider {

    /**
     * Provider for accessing season group player data.
     */
    @NonNull
    private final SeasonGroupPlayerProvider provider;

    /**
     * Unsupported operation for this provider. This method is not implemented
     * and will throw an exception if called.
     *
     * @param gameSaveId the unique identifier of the game save
     * @throws UnsupportedOperationException always thrown when this method is called
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId) {
        throw new UnsupportedOperationException("This method is not supported for this provider");
    }

    /**
     * Retrieves data for processing a player's position in a tournament based on the provided
     * game save ID and additional arguments. The method extracts the tournament ID and player ID
     * from the arguments and fetches the tournament result for the specified player.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param args       additional arguments containing the tournament and player information
     * @return a StepDataResult containing the tournament result for the specified player
     */
    @Override
    public StepDataResult<? extends ModelData> getDataForProcessor(UUID gameSaveId, Object... args) {
        var gameSave = DataForProcessorUtil.extractSingleGameSaveArg(args);
        var tournamentUUID = DataForProcessorUtil.extractSingleGameSaveArg(args).tournamentId();
        var playerUUID = gameSave.gameSavePlayerId();
        var result = provider.findTournamentResultForPlayer(tournamentUUID, playerUUID);
        return new StepDataResult<>(result);
    }

}
