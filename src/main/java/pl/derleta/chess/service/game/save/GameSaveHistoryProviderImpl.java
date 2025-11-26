package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.model.game.save.GameSaveAward;
import pl.derleta.chess.domain.model.game.save.GameSaveHistorySeason;
import pl.derleta.chess.domain.model.game.save.GameSaveMedal;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.mapper.game.save.GameSaveMedalMapper;
import pl.derleta.chess.mapper.game.save.GameSaveRankingSeasonMapper;
import pl.derleta.chess.repository.game.save.GameSaveMedalRepository;
import pl.derleta.chess.repository.game.save.GameSaveRankingSeasonRepository;
import pl.derleta.chess.repository.game.save.GameSaveSeasonRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.util.List;
import java.util.UUID;


/**
 * Service implementation for providing game save history data.
 * This class is responsible for retrieving paginated game save history seasons
 * and mapping them to the appropriate model.
 */
@Service
@RequiredArgsConstructor
public class GameSaveHistoryProviderImpl implements GameSaveHistoryProvider {

    // Repository for accessing ranking season data
    private final GameSaveRankingSeasonRepository rankingSeasonRepository;
    // Repository for accessing season data
    private final GameSaveSeasonRepository seasonRepository;
    // Repository for accessing medal data
    private final GameSaveMedalRepository medalRepository;
    // Provider for retrieving game save awards
    private final GameSaveAwardProvider awardProvider;

    // Mapper for converting ranking season entities to models
    private final GameSaveRankingSeasonMapper mapper;
    // Mapper for converting medal entities to models
    private final GameSaveMedalMapper medalMapper;

    /**
     * Retrieves a paginated list of game save history seasons for a specific game save and player.
     *
     * @param gameSaveId the unique identifier of the game save
     * @param playerId   the unique identifier of the player
     * @param page       the page number to retrieve
     * @param size       the number of items per page
     * @return a paginated list of game save history seasons
     */
    @Override
    public Page<GameSaveHistorySeason> getPageSeason(final UUID gameSaveId, final UUID playerId,
                                                     final Integer page, final Integer size) {
        ParameterValidator.validateParameters(gameSaveId, playerId, page, size);
        PageRequest pageRequest = createPageRequest(page, size);

        Page<GameSaveRankingSeason> rankingSeasonPage = rankingSeasonRepository
                .findPageByGameSaveIdAndPlayerId(gameSaveId, playerId, pageRequest)
                .map(mapper::toModel);

        return rankingSeasonPage.map(rankingSeason -> mapToHistorySeason(gameSaveId, playerId, rankingSeason));
    }

    /**
     * Creates a PageRequest object for pagination.
     *
     * @param page the page number to retrieve
     * @param size the number of items per page
     * @return a PageRequest object with sorting by creation date in descending order
     */
    private PageRequest createPageRequest(final Integer page, final Integer size) {
        return PageRequest.of(page, size, Sort.by("createdAt").descending());
    }

    /**
     * Maps a ranking season to a game save history season.
     *
     * @param gameSaveId    the unique identifier of the game save
     * @param playerId      the unique identifier of the player
     * @param rankingSeason the ranking season to map
     * @return a GameSaveHistorySeason object containing the mapped data
     */
    private GameSaveHistorySeason mapToHistorySeason(final UUID gameSaveId, final UUID playerId,
                                                     final GameSaveRankingSeason rankingSeason) {
        UUID seasonId = seasonRepository.findSeasonIdByGameSaveIdAndRankingId(gameSaveId, rankingSeason.rankingId());
        List<GameSaveAward> awards = awardProvider.findByGameSaveIdAndSeasonId(gameSaveId, seasonId);
        List<GameSaveMedal> medals = medalRepository.findByGameSaveIdAndSeasonIdAndPlayerId(gameSaveId, seasonId, playerId)
                .stream()
                .map(medalMapper::toModel)
                .toList();

        return new GameSaveHistorySeason(rankingSeason, awards, medals, null, null);
    }

}
