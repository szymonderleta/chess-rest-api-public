package pl.derleta.chess.service.game.save;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.save.GameSaveEntity;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;
import pl.derleta.chess.domain.model.settings.Settings;
import pl.derleta.chess.domain.request.game.save.GameSaveCreateDataRequest;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.exceptions.GameSaveCreateOperationException;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;
import pl.derleta.chess.repository.game.save.GameSaveRepository;
import pl.derleta.chess.service.settings.SettingsUpdater;
import pl.derleta.chess.service.step.GameSaveNextStepService;
import pl.derleta.chess.util.ParameterValidator;
import pl.derleta.chess.util.factory.GameSaveFactory;

import java.util.UUID;

import static pl.derleta.chess.exceptions.GameSaveCreateOperationException.*;
import static pl.derleta.chess.exceptions.InvalidRequestObjectException.NULL_GAME_SAVE_REQUEST;


/**
 * Service implementation for managing and updating game save data.
 * This class provides methods for creating, updating, deleting, and handling
 * the next step in the game save workflow.
 */
@Service
@RequiredArgsConstructor
public class GameSaveUpdaterImpl implements GameSaveUpdater {

    /**
     * Repository for accessing and managing GameSave entities.
     */
    @NonNull
    private final GameSaveRepository repository;

    /**
     * Mapper for converting between GameSave entities and models.
     */
    @NonNull
    private final GameSaveMapper mapper;

    /**
     * Service for updating game save achievements.
     */
    @NonNull
    private final GameSaveAchievementUpdater gameSaveAchievementUpdater;

    /**
     * Service for updating game save players.
     */
    @NonNull
    private final GameSavePlayerUpdater gameSavePlayerUpdater;

    /**
     * Service for updating chess titles in the game save.
     */
    @NonNull
    private final GameSaveChessTitleUpdater gameSaveChessTitleUpdater;

    /**
     * Service for updating global rankings in the game save.
     */
    @NonNull
    private final GameSaveRankingGlobalUpdater gameSaveRankingGlobalUpdater;

    /**
     * Service for updating ranking history in the game save.
     */
    @NonNull
    private final GameSaveRankingHistoryUpdater gameSaveRankingHistoryUpdater;

    /**
     * Service for updating settings related to the game save.
     */
    @NonNull
    private final SettingsUpdater settingsUpdater;

    /**
     * Service for processing the next step in the game save workflow.
     */
    @NonNull
    private final GameSaveNextStepService nextStepService;

    /**
     * Creates a new game save based on the provided request data.
     * Validates the request, creates the game save entity, and updates related
     * components such as achievements, players, chess titles, rankings, and settings.
     *
     * @param request the data required to create a new game save
     * @return the created GameSave model
     * @throws GameSaveCreateOperationException if any part of the creation process fails
     */
    @Override
    @Transactional
    public GameSave create(final GameSaveCreateDataRequest request) {
        UUID gameSavePlayerId = UUID.randomUUID();
        GameSave gameSave = GameSaveFactory.createFromRequest(request, gameSavePlayerId);
        GameSaveEntity entity = mapper.toEntity(gameSave);
        var result = repository.save(entity);
        if (result == null) throw new GameSaveCreateOperationException(GAME_SAVE_ERROR);
        var createdGameSaveId = result.getId();

        boolean achievementsCreated = gameSaveAchievementUpdater.createFromGameSaveId(createdGameSaveId);
        if (!achievementsCreated) throw new GameSaveCreateOperationException(ACHIEVEMENTS_ERROR);

        var playersCreated = gameSavePlayerUpdater.create(createdGameSaveId, request.getUserData(), gameSavePlayerId);
        if (playersCreated == null || playersCreated.isEmpty())
            throw new GameSaveCreateOperationException(PLAYERS_ERROR);

        boolean chessTitlesCreated = gameSaveChessTitleUpdater.create(createdGameSaveId);
        if (!chessTitlesCreated) throw new GameSaveCreateOperationException(CHESS_TITLES_ERROR);

        var playerGlobalRanking = gameSaveRankingGlobalUpdater.createAndReturnHumanGlobalRanking(playersCreated, gameSavePlayerId);
        if (playerGlobalRanking == null) throw new GameSaveCreateOperationException(RANKING_GLOBAL_ERROR);

        GameSaveRankingHistory rankingHistoryCreated = gameSaveRankingHistoryUpdater.create(playerGlobalRanking, result.getCurrentGameDate());
        if (rankingHistoryCreated == null) throw new GameSaveCreateOperationException(RANKING_HISTORY_ERROR);

        Settings settingsCreated = settingsUpdater.create(request, createdGameSaveId);
        if (settingsCreated == null) throw new GameSaveCreateOperationException(SETTINGS_ERROR);

        return mapper.toModel(result);
    }

    /**
     * Updates the name of an existing game save.
     *
     * @param gameSaveId the ID of the gameSave to update
     * @param name       the new name to set
     * @return the updated GameSave model, or null if the game save does not exist
     */
    @Override
    @Transactional
    public GameSave updateName(final UUID gameSaveId, final String name) {
        var entityOpt = repository.findById(gameSaveId);
        if (entityOpt.isEmpty()) {
            return null;
        }
        var entity = entityOpt.get();
        entity.setName(name);
        var updated = repository.save(entity);
        return mapper.toModel(updated);
    }

    /**
     * Deletes a game save by its ID.
     *
     * @param gameSaveId the ID of the game save to delete
     * @return true if the game save was deleted, false if it does not exist
     */
    @Override
    public Boolean delete(final UUID gameSaveId) {
        if (!repository.existsById(gameSaveId)) {
            return false;
        }
        repository.deleteById(gameSaveId);
        return true;
    }

    /**
     * Handles the next step in the game save workflow.
     * Delegates the processing to the next step service.
     *
     * @param request the game save request containing the next step information
     * @return the updated GameSave model after processing the next step
     */
    @Override
    @Transactional
    public GameSave handleNextStep(final GameSaveRequest request) {
        ParameterValidator.validateRequestObject(request, NULL_GAME_SAVE_REQUEST);
        return nextStepService.processNextStep(request);
    }

}
