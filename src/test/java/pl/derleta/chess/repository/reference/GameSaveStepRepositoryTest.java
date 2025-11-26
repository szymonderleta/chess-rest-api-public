package pl.derleta.chess.repository.reference;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.game.save.GameSaveStepEntity;
import pl.derleta.chess.domain.entity.reference.NextStepEntity;
import pl.derleta.chess.repository.game.save.GameSaveStepRepository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;


@ActiveProfiles("test")
@SpringBootTest
public class GameSaveStepRepositoryTest {

    @Autowired
    private NextStepRepository nextStepRepository;

    @Autowired
    private GameSaveStepRepository repository;

    @Test
    @Transactional
    void findAll_nextStepsExist_returnsList() {
        // Act
        final List<NextStepEntity> result = nextStepRepository.findAll();

        // Assert
        assertThat(result)
                .isNotEmpty()
                .hasSize(11)
                .extracting("id", "name")
                .containsExactlyInAnyOrder(
                        tuple(1, "CREATE_SEASON"),
                        tuple(2, "CLOSE_SEASON"),
                        tuple(3, "CREATE_PHASES"),
                        tuple(4, "START_MONTH"),
                        tuple(5, "UPDATE_PHASE"),
                        tuple(6, "START_EVENT"),
                        tuple(7, "PLAYER_GAME"),
                        tuple(8, "COMPLETE_EVENT"),
                        tuple(9, "CLOSE_PHASE"),
                        tuple(10, "CLOSE_TOURNAMENT"),
                        tuple(11, "CLOSE_MONTH")
                );
    }

    @Test
    @Transactional
    void findNext_sameDateSamePriorityHigherOrder_returnsNextOrder() {
        // Arrange
        UUID gameSaveId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        Date date = Date.valueOf(LocalDate.of(2025, 1, 1));

        // Act
        Optional<GameSaveStepEntity> next = repository.findNext(gameSaveId, date, 1, 1);

        // Assert
        assertThat(next).isPresent();
        assertThat(next.get().getOrder()).isEqualTo(2);
        assertThat(next.get().getPriority()).isEqualTo(1);
    }

    @Test
    @Transactional
    void findNext_sameDateHigherPriority_returnsHighestPriorityNext() {
        // Arrange
        UUID gameSaveId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        Date date = Date.valueOf(LocalDate.of(2025, 1, 1));

        // Act: starting after order 3 on the same date should pick priority 2 / order 1 (seed id ...0004)
        Optional<GameSaveStepEntity> next = repository.findNext(gameSaveId, date, 1, 3);

        // Assert
        assertThat(next).isPresent();
        assertThat(next.get().getPriority()).isEqualTo(2);
        assertThat(next.get().getOrder()).isEqualTo(1);
    }

    @Test
    @Transactional
    void findNext_laterDate_returnsEarliestLaterDate() {
        // Arrange
        UUID gameSaveId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        Date start = Date.valueOf(LocalDate.of(2025, 1, 1));

        // Act
        Optional<GameSaveStepEntity> next = repository.findNext(gameSaveId, start, 99, 99);

        // Assert
        assertThat(next).isPresent();
        assertThat(next.get().getDate()).isEqualTo(Date.valueOf(LocalDate.of(2025, 1, 2)));
    }

    @Test
    @Transactional
    void findNext_noNext_returnsEmpty() {
        // Arrange
        UUID gameSaveId = UUID.fromString("33333333-3333-3333-3333-333333333333");
        Date start = Date.valueOf(LocalDate.of(2025, 1, 1));

        // Act
        Optional<GameSaveStepEntity> next = repository.findNext(gameSaveId, start, 0, 0);

        // Assert
        assertThat(next).isEmpty();
    }

    @Test
    @Transactional
    void findNext_ignoresDifferentGameSaveId_returnsNextForGivenGameSaveOnly() {
        // Arrange
        UUID gameSaveId = UUID.fromString("22222222-2222-2222-2222-222222222222");
        Date date = Date.valueOf(LocalDate.of(2025, 2, 1));

        // Act
        Optional<GameSaveStepEntity> next = repository.findNext(gameSaveId, date, 1, 1);

        // Assert
        assertThat(next).isPresent();
        assertThat(next.get().getGameSaveId()).isEqualTo(gameSaveId);
        assertThat(next.get().getOrder()).isEqualTo(2);
    }

    @Test
    @Transactional
    void findNext_candidatesPresent_returnsFirst() {
        // Arrange
        GameSaveStepEntity candidate = new GameSaveStepEntity();
        candidate.setId(UUID.randomUUID());
        candidate.setGameSaveId(UUID.randomUUID());
        candidate.setDate(Date.valueOf(LocalDate.of(2025, 7, 1)));
        candidate.setPriority(1);
        candidate.setOrder(1);

        GameSaveStepRepository repo = mock(GameSaveStepRepository.class, withSettings().defaultAnswer(CALLS_REAL_METHODS));
        when(repo.findNextCandidates(any(), any(), any(), any(), any())).thenReturn(List.of(candidate));

        // Act
        Optional<GameSaveStepEntity> result = repo.findNext(candidate.getGameSaveId(), candidate.getDate(), 0, 0);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get()).isSameAs(candidate);
        verify(repo, times(1)).findNextCandidates(eq(candidate.getGameSaveId()), eq(candidate.getDate()), eq(0), eq(0), any());
    }

    @Test
    @Transactional
    void findNext_noCandidates_returnsEmpty() {
        // Arrange
        GameSaveStepRepository repo = mock(GameSaveStepRepository.class, withSettings().defaultAnswer(CALLS_REAL_METHODS));
        when(repo.findNextCandidates(any(), any(), any(), any(), any())).thenReturn(List.of());

        // Act
        Optional<GameSaveStepEntity> result = repo.findNext(UUID.randomUUID(), Date.valueOf(LocalDate.of(2025, 8, 1)), 1, 1);

        // Assert
        assertThat(result).isEmpty();
        verify(repo, times(1)).findNextCandidates(any(), any(), any(), any(), any());
    }

}
