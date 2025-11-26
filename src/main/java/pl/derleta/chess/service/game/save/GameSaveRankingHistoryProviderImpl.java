package pl.derleta.chess.service.game.save;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingHistoryEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;
import pl.derleta.chess.mapper.game.save.GameSaveRankingHistoryMapper;
import pl.derleta.chess.repository.game.save.GameSaveRankingHistoryRepository;
import pl.derleta.chess.util.ParameterValidator;

import java.sql.Date;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;


/**
 * Service implementation for providing game save ranking history data.
 * This class interacts with the repository to retrieve and group ranking history
 * data based on specific criteria, such as time range and grouping strategy.
 */
@Service
@RequiredArgsConstructor
public class GameSaveRankingHistoryProviderImpl implements GameSaveRankingHistoryProvider {

    /**
     * Repository for accessing and managing GameSaveRankingHistory entities.
     */
    private final GameSaveRankingHistoryRepository repository;

    /**
     * Mapper for converting between GameSaveRankingHistory entities and models.
     */
    private final GameSaveRankingHistoryMapper mapper;

    /**
     * Retrieves the ranking history for a specific game save and player from the last year.
     * Groups the results by month.
     *
     * @param gameSaveId the ID of the game save
     * @param playerId   the ID of the player
     * @return a list of grouped GameSaveRankingHistory models from the last year
     */
    @Override
    public List<GameSaveRankingHistory> findByGameSaveIdAndSeasonIdFromLastYear(final UUID gameSaveId, final Long playerId) {
        ParameterValidator.validateParameters(gameSaveId, playerId);
        LocalDate lastYearDate = LocalDate.now().minusYears(1);
        return getGroupedHistoryResults(gameSaveId, playerId, lastYearDate, true);
    }

    /**
     * Retrieves the ranking history for a specific game save and player from the last ten years.
     * Groups the results by year.
     *
     * @param gameSaveId the ID of the game save
     * @param playerId   the ID of the player
     * @return a list of grouped GameSaveRankingHistory models from the last ten years
     */
    @Override
    public List<GameSaveRankingHistory> findByGameSaveIdAndSeasonIdFromLastTenYears(final UUID gameSaveId, final Long playerId) {
        ParameterValidator.validateParameters(gameSaveId, playerId);
        LocalDate lastTenYearsDate = LocalDate.now().minusYears(10);
        return getGroupedHistoryResults(gameSaveId, playerId, lastTenYearsDate, false);
    }

    /**
     * Retrieves and group ranking history results based on the specified criteria.
     *
     * @param gameSaveId   the ID of the game save
     * @param playerId     the ID of the player
     * @param sinceDate    the starting date for filtering results
     * @param groupByMonth whether to group results by month (true) or year (false)
     * @return a list of grouped GameSaveRankingHistory models
     */
    private List<GameSaveRankingHistory> getGroupedHistoryResults(final UUID gameSaveId, final Long playerId,
                                                                  final LocalDate sinceDate, final boolean groupByMonth) {
        Date sqlDate = Date.valueOf(sinceDate);
        List<GameSaveRankingHistoryEntity> results = repository.findByGameSaveIdAndPlayerIdAndDateGreaterThan(
                gameSaveId, playerId, sqlDate);

        if (results == null || results.isEmpty()) {
            return Collections.emptyList();
        }

        return results.stream()
                .collect(getGroupingCollector(groupByMonth))
                .values()
                .stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(mapper::toModel)
                .collect(Collectors.toList());
    }

    /**
     * Returns a collector for grouping ranking history entities by month or year.
     *
     * @param groupByMonth whether to group by month (true) or year (false)
     * @return a collector for grouping entities
     */
    private Collector<GameSaveRankingHistoryEntity, ?, Map<Object, Optional<GameSaveRankingHistoryEntity>>>
    getGroupingCollector(boolean groupByMonth) {
        return groupByMonth
                ? GroupingStrategy.BY_MONTH.getCollector()
                : GroupingStrategy.BY_YEAR.getCollector();
    }

    /**
     * Enum representing grouping strategies for ranking history entities.
     * Provides collectors for grouping by month or year.
     */
    private enum GroupingStrategy {
        BY_MONTH(e -> {
            LocalDate date = e.getDate().toLocalDate();
            return "%d-%d".formatted(date.getYear(), date.getMonthValue());
        }),
        BY_YEAR(e -> e.getDate().toLocalDate().getYear());

        private final Function<GameSaveRankingHistoryEntity, Object> keyExtractor;

        GroupingStrategy(Function<GameSaveRankingHistoryEntity, Object> keyExtractor) {
            this.keyExtractor = keyExtractor;
        }

        /**
         * Returns a collector for grouping entities based on the strategy's key extractor.
         *
         * @return a collector for grouping entities
         */
        public Collector<GameSaveRankingHistoryEntity, ?, Map<Object, Optional<GameSaveRankingHistoryEntity>>> getCollector() {
            return Collectors.groupingBy(
                    keyExtractor,
                    LinkedHashMap::new,
                    Collectors.minBy(Comparator.comparing(GameSaveRankingHistoryEntity::getDate)));
        }
    }

}
