package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementEntity;
import pl.derleta.chess.domain.entity.game.save.id.GameSaveAchievementId;
import pl.derleta.chess.domain.entity.reference.achievement.AchievementEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementMapper;
import pl.derleta.chess.repository.game.save.GameSaveAchievementRepository;
import pl.derleta.chess.repository.reference.achievement.AchievementRepository;

import java.sql.Timestamp;
import java.util.Collection;
import java.util.List;
import java.util.UUID;


/**
 * Service implementation for updating game save achievements.
 * This class provides methods to create and save game save achievement entities
 * associated with a specific game save.
 */
@Service
@RequiredArgsConstructor
public class GameSaveAchievementUpdaterImpl implements GameSaveAchievementUpdater {

    // Repository for managing GameSaveAchievementEntity persistence
    @NonNull
    private final GameSaveAchievementRepository repository;

    // Mapper for converting between GameSaveAchievementEntity and GameSaveAchievement models
    @NonNull
    private final GameSaveAchievementMapper mapper;

    // Repository for accessing achievement data
    @NonNull
    private final AchievementRepository achievementRepository;

    /**
     * Creates and saves game save achievement entities for a specific game save.
     *
     * @param gameSaveId the unique identifier of the game save
     * @return true if all achievements were successfully saved, false otherwise
     */
    @Override
    public boolean createFromGameSaveId(final UUID gameSaveId) {
        var achievements = achievementRepository.findAll();
        if (achievements.isEmpty()) return false;
        var gameSaveAchievements = createGameSaveAchievements(gameSaveId, achievements);
        return repository.saveAll(gameSaveAchievements).size() == achievements.size();
    }

    /**
     * Creates a list of GameSaveAchievementEntity objects based on the provided achievements.
     *
     * @param gameSaveId   the unique identifier of the game save
     * @param achievements the list of AchievementEntity objects to create game save achievements from
     * @return a list of GameSaveAchievementEntity objects
     */
    private List<GameSaveAchievementEntity> createGameSaveAchievements(final UUID gameSaveId, final List<AchievementEntity> achievements) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        return achievements.stream()
                .map(achievementEntity -> {
                    GameSaveAchievementId id = new GameSaveAchievementId();
                    id.setAchievementId(achievementEntity.getId());
                    id.setGameSaveId(gameSaveId);
                    GameSaveAchievementEntity entity = new GameSaveAchievementEntity();
                    entity.setId(id);
                    entity.setAchievement(achievementEntity);
                    entity.setScore(0.0);
                    entity.setLevel(0);
                    entity.setToNextLevel(
                            achievementEntity.getLevels().stream()
                                    .findFirst()
                                    .map(level -> level.getValue().doubleValue())
                                    .orElse(0.0)
                    );
                    entity.setCreatedAt(now);
                    entity.setUpdatedAt(now);
                    return entity;
                })
                .toList();
    }

    /**
     * Saves a single GameSaveAchievementEntity to the repository.
     *
     * @param data the GameSaveAchievementEntity to save
     * @return the saved entity mapped to a GameSaveAchievement model
     * @throws NullPointerException if the provided entity is null
     */
    @Override
    public GameSaveAchievement save(final GameSaveAchievementEntity data) {
        if (data == null) {
            throw new NullPointerException("GameSaveAchievementEntity cannot be null");
        }
        var result = repository.save(data);
        return mapper.toModel(result);
    }

    /**
     * Saves a collection of GameSaveAchievementEntity objects to the repository.
     *
     * @param data the collection of GameSaveAchievementEntity objects to save
     * @return a list of saved entities mapped to GameSaveAchievement models
     * @throws NullPointerException if the provided collection is null
     */
    @Override
    public List<GameSaveAchievement> saveAll(final Collection<GameSaveAchievementEntity> data) {
        if (data == null) {
            throw new NullPointerException("Collection of GameSaveAchievementEntity cannot be null");
        }
        var result = repository.saveAll(data);
        return result.stream().map(mapper::toModel).toList();
    }

}
