package pl.derleta.chess.service.profile;

import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.view.id.VPlayerAwardTrophyStatId;
import pl.derleta.chess.domain.model.profile.PlayerProfileData;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.view.VAchievementProgress;
import pl.derleta.chess.domain.model.view.VPlayerAwardTrophyStat;
import pl.derleta.chess.mapper.game.save.GameSavePlayerMapper;
import pl.derleta.chess.mapper.view.VAchievementProgressMapper;
import pl.derleta.chess.mapper.view.VPlayerAwardTrophyStatMapper;
import pl.derleta.chess.repository.game.save.GameSavePlayerRepository;
import pl.derleta.chess.repository.view.VAchievementProgressRepository;
import pl.derleta.chess.repository.view.VPlayerAwardTrophyStatRepository;
import pl.derleta.chess.service.game.save.GameSaveAwardProvider;
import pl.derleta.chess.service.game.save.GameSaveRankingGlobalProvider;
import pl.derleta.chess.service.game.save.GameSaveRankingSeasonProvider;
import pl.derleta.chess.service.game.save.GameSaveTrophyProvider;
import pl.derleta.chess.util.ParameterValidator;

import java.util.UUID;


/**
 * Service implementation for providing player profile data.
 * This class is annotated with `@Service` to indicate that it is a Spring service component.
 * It uses constructor-based dependency injection to initialize the required dependencies.
 */
@Service
@RequiredArgsConstructor
public class PlayerProfileDataProviderImpl implements PlayerProfileDataProvider {

    // Provider for retrieving seasonal ranking data
    @NonNull
    private final GameSaveRankingSeasonProvider rankingSeasonProvider;

    // Provider for retrieving global ranking data
    @NonNull
    private final GameSaveRankingGlobalProvider rankingGlobalProvider;

    // Provider for retrieving trophy data
    @NonNull
    private final GameSaveTrophyProvider trophyProvider;

    // Provider for retrieving award data
    @NonNull
    private final GameSaveAwardProvider awardProvider;

    // Repository for managing GameSavePlayer entities
    @NonNull
    private final GameSavePlayerRepository playerRepository;

    // Repository for managing VPlayerAwardTrophyStat entities
    @NonNull
    private final VPlayerAwardTrophyStatRepository playerAwardTrophyStatRepository;

    // Repository for managing VAchievementProgress entities
    @NonNull
    private final VAchievementProgressRepository achievementProgressRepository;

    // Mapper for converting GameSavePlayer entities to domain models
    @NonNull
    private final GameSavePlayerMapper playerMapper;

    // Mapper for converting VPlayerAwardTrophyStat entities to domain models
    @NonNull
    private final VPlayerAwardTrophyStatMapper playerAwardTrophyStatMapper;

    // Mapper for converting VAchievementProgress entities to domain models
    @NonNull
    private final VAchievementProgressMapper achievementProgressMapper;

    /**
     * Retrieves the finished player profile data for a specific game save, season, and player.
     * The method validates the provided parameters, retrieves the necessary data from various
     * providers and repositories, and constructs a PlayerProfileData object.
     *
     * @param gameSaveId the unique identifier of the game save; must not be null
     * @param seasonID the unique identifier of the season; must not be null
     * @param playerId the unique identifier of the player; must not be null
     * @return the constructed PlayerProfileData object containing the player's profile data
     * @throws IllegalArgumentException if any of the provided parameters are null
     */
    @Override
    public PlayerProfileData findFinishedByGameSaveIdAndPlayerId(final UUID gameSaveId, final UUID seasonID, final UUID playerId) {
        ParameterValidator.validateParameters(gameSaveId, seasonID, playerId);
        var player = findPlayerById(playerId);
        var achievementProgress = findAchievementProgress(gameSaveId);
        var rankingSeason = rankingSeasonProvider.findLastByGameSaveIdAndPlayerId(gameSaveId, playerId);
        var rankingGlobal = rankingGlobalProvider.findByGameSaveIdAndPlayerId(gameSaveId, playerId);
        var awardTrophyStatId = findAwardTrophyStat(gameSaveId, seasonID, playerId);
        var uniqueTrophy = trophyProvider.findUniqueByGameSaveId(gameSaveId);
        var uniqueAwards = awardProvider.findUniqueByGameSaveIdAndPlayerId(gameSaveId, playerId);

        return new PlayerProfileData(
                player,
                achievementProgress,
                rankingGlobal,
                rankingSeason,
                awardTrophyStatId,
                uniqueTrophy,
                uniqueAwards);
    }

    /**
     * Retrieves a GameSavePlayer entity by its ID and maps it to a domain model.
     *
     * @param playerId the unique identifier of the player; must not be null
     * @return the mapped GameSavePlayer domain model, or null if no entity is found
     */
    private GameSavePlayer findPlayerById(final UUID playerId) {
        return playerRepository.findById(playerId)
                .map(playerMapper::toModel)
                .orElse(null);
    }

    /**
     * Retrieves a VAchievementProgress entity by the game save ID and maps it to a domain model.
     *
     * @param gameSaveId the unique identifier of the game save; must not be null
     * @return the mapped VAchievementProgress domain model, or null if no entity is found
     */
    private VAchievementProgress findAchievementProgress(final UUID gameSaveId) {
        return achievementProgressRepository.findById(gameSaveId)
                .map(achievementProgressMapper::toModel)
                .orElse(null);
    }

    /**
     * Retrieves a VPlayerAwardTrophyStat entity by its composite ID and maps it to a domain model.
     *
     * @param gameSaveId the unique identifier of the game save; must not be null
     * @param seasonID the unique identifier of the season; must not be null
     * @param playerId the unique identifier of the player; must not be null
     * @return the mapped VPlayerAwardTrophyStat domain model, or null if no entity is found
     */
    private VPlayerAwardTrophyStat findAwardTrophyStat(final UUID gameSaveId, final UUID seasonID, final UUID playerId) {
        VPlayerAwardTrophyStatId id = new VPlayerAwardTrophyStatId();
        id.setGameSaveId(gameSaveId);
        id.setSeasonId(seasonID);
        id.setPlayerId(playerId);
        return playerAwardTrophyStatRepository.findById(id)
                .map(playerAwardTrophyStatMapper::toModel)
                .orElse(null);
    }

}
