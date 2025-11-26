package pl.derleta.chess.repository.game.save;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;

import java.sql.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Repository
public interface GameSaveStepRepository extends JpaRepository<GameSaveStepEntity, UUID> {

    /**
     * Repository method to find the next set of GameSaveStepEntity candidates based on the given parameters.
     * The query uses lexicographic ordering to determine the next steps:
     * - First by `date` (ascending),
     * - Then by `priority` (ascending),
     * - Finally by `order` (ascending).
     *
     * @param gameSaveId The unique identifier of the game save to filter by.
     * @param date       The reference date to find the next steps.
     * @param priority   The reference priority to find the next steps.
     * @param order      The reference order to find the next steps.
     * @param pageable   The pagination information to limit the number of results.
     * @return A list of GameSaveStepEntity objects that match the criteria, ordered lexicographically.
     */
    @Query("""
            SELECT gss FROM GameSaveStepEntity gss
            WHERE gss.gameSaveId = :gameSaveId
            AND (
                            gss.date > :date
                                    OR (gss.date = :date AND gss.priority > :priority)
            OR (gss.date = :date AND gss.priority = :priority AND gss.order > :order)
                      )
            ORDER BY gss.date ASC, gss.priority ASC, gss.order ASC
            """)
    List<GameSaveStepEntity> findNextCandidates(@NotNull @Param("gameSaveId") UUID gameSaveId,
                                                @NotNull @Param("date") Date date,
                                                @NotNull @Param("priority") Integer priority,
                                                @NotNull @Param("order") Integer order,
                                                Pageable pageable);

    /**
     * Finds the next GameSaveStepEntity after the given (date, priority, order) tuple.
     * This method uses the `findNextCandidates` query to retrieve the next step based on lexicographic ordering:
     * - First by `date` (ascending),
     * - Then by `priority` (ascending),
     * - Finally by `order` (ascending).
     *
     * @param gameSaveId The unique identifier of the game save to filter by.
     * @param date       The reference date to find the next step.
     * @param priority   The reference priority to find the next step.
     * @param order      The reference order to find the next step.
     * @return An Optional containing the next GameSaveStepEntity if found, or empty if no next step exists.
     */
    default Optional<GameSaveStepEntity> findNext(@NotNull UUID gameSaveId,
                                                  @NotNull Date date,
                                                  @NotNull Integer priority,
                                                  @NotNull Integer order) {
        List<GameSaveStepEntity> list = findNextCandidates(gameSaveId, date, priority, order, PageRequest.of(0, 1));
        return list.stream().findFirst();
    }

}
