package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.domain.model.view.VAchievementProgress;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementMapper;
import pl.derleta.chess.mapper.view.VAchievementProgressMapper;
import pl.derleta.chess.repository.game.save.GameSaveAchievementRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.util.List;
import java.util.UUID;

import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;


/**
 * Implementation of the {@link GameSaveAchievementProvider} interface.
 * This service is responsible for retrieving game save achievements
 * from the underlying data repository and mapping them to domain models.
 * It acts as a bridge between the persistence layer and the business logic layer.
 * <p>
 * The class uses the {@code GameSaveAchievementRepository} for data access
 * operations and the {@code GameSaveAchievementMapper} for data transformation.
 * <p>
 * It ensures that game save achievement data can be queried based on specific criteria
 * such as the game save ID and achievement type ID, aligning with the application's
 * business requirements.
 */
@Service
@RequiredArgsConstructor
public class GameSaveAchievementProviderImpl implements GameSaveAchievementProvider {

    @NonNull
    private final GameSaveAchievementRepository repository;

    @NonNull
    private final GameSaveAchievementMapper mapper;

    @NonNull
    private final VAchievementProgressMapper progressMapper;

    /**
     * Retrieves a list of game save achievements based on the provided game save ID and achievement type ID.
     * The method filters the achievements using the specified criteria and transforms the retrieved entities
     * into domain models.
     *
     * @param gameSaveId the unique identifier of the game save; must not be null
     * @param typeId     the identifier of the achievement type; must not be null
     * @return a list of game save achievements matching the provided ID and type criteria,
     * or an empty list if no achievements are found
     */
    @Override
    public List<GameSaveAchievement> findByGameSaveIdAndTypeId(final UUID gameSaveId, final Integer typeId) {
        ParameterValidator.validateParameters(gameSaveId, typeId);
        var list = repository.findByGameSaveIdAndTypeId(gameSaveId, typeId);
        return list.stream().map(mapper::toModel).toList();
    }

    /**
     * Retrieves the progress of achievements for a specific game save.
     * The method validates the provided game save ID, retrieves the progress entity
     * from the repository, and maps it to a domain model.
     *
     * @param gameSaveId the unique identifier of the game save; must not be null
     * @return the achievement progress for the specified game save, or null if no progress is found
     * @throws IllegalArgumentException if the gameSaveId is null
     */
    @Override
    public VAchievementProgress findProgressByGameSaveId(final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        var entity = repository.findProgressByGameSaveId(gameSaveId);
        return entity != null ? progressMapper.toModel(entity) : null;
    }

    /**
     * Retrieves a list of all achievements for a specific game save.
     * The method validates the provided game save ID, retrieves the achievements
     * from the repository, and maps them to domain models.
     *
     * @param gameSaveId the unique identifier of the game save; must not be null
     * @return a list of achievements for the specified game save, or an empty list if no achievements are found
     * @throws IllegalArgumentException if the gameSaveId is null
     */
    @Override
    public List<GameSaveAchievement> findByGameSaveId(final UUID gameSaveId) {
        ParameterValidator.validateQueryParameter(gameSaveId, NULL_GAME_SAVE_ID);
        var result = repository.findAllByGameSaveId(gameSaveId);
        return result.stream().map(mapper::toModel).toList();
    }

}
