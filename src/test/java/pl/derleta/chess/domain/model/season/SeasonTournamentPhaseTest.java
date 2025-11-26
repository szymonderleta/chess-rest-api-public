package pl.derleta.chess.domain.model.season;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.util.StatusUtils;

import java.sql.Timestamp;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


class SeasonTournamentPhaseTest {

    @Test
    void getIntTournamentId_validTournament_returnsId() {
        // Arrange
        SeasonTournamentPhase phase = SeasonTestFactory.createSeasonTournamentPhase();

        // Act
        Integer result = phase.getIntTournamentId();

        // Assert
        assertNotNull(result);
        assertEquals(phase.tournament().tournament().id(), result);
    }

    @Test
    void withInProgressStatus_anyStatus_changesStatusToInProgress() {
        // Arrange
        SeasonTournamentPhase phase = SeasonTestFactory.createSeasonTournamentPhase();
        Timestamp originalUpdatedAt = phase.updatedAt();

        // Act
        SeasonTournamentPhase result = phase.withInProgressStatus();

        // Assert
        assertEquals(StatusUtils.IN_PROGRESS_STATUS, result.status());
        assertEquals(phase.id(), result.id());
        assertEquals(phase.name(), result.name());
        assertEquals(phase.gameSave(), result.gameSave());
        assertEquals(phase.season(), result.season());
        assertEquals(phase.tournament(), result.tournament());
        assertEquals(phase.phaseId(), result.phaseId());
        assertEquals(phase.groupsCount(), result.groupsCount());
        assertEquals(phase.groupsSize(), result.groupsSize());
        assertEquals(phase.type(), result.type());
        assertEquals(phase.createdAt(), result.createdAt());
        assertNotEquals(originalUpdatedAt, result.updatedAt());
    }

    @Test
    void withFinishedStatus_anyStatus_changesStatusToFinished() {
        // Arrange
        SeasonTournamentPhase phase = SeasonTestFactory.createSeasonTournamentPhase();
        Timestamp originalUpdatedAt = phase.updatedAt();

        // Act
        SeasonTournamentPhase result = phase.withFinishedStatus();

        // Assert
        assertEquals(StatusUtils.FINISHED, result.status());
        assertEquals(phase.id(), result.id());
        assertEquals(phase.name(), result.name());
        assertEquals(phase.gameSave(), result.gameSave());
        assertEquals(phase.season(), result.season());
        assertEquals(phase.tournament(), result.tournament());
        assertEquals(phase.phaseId(), result.phaseId());
        assertEquals(phase.groupsCount(), result.groupsCount());
        assertEquals(phase.groupsSize(), result.groupsSize());
        assertEquals(phase.type(), result.type());
        assertEquals(phase.createdAt(), result.createdAt());
        assertNotEquals(originalUpdatedAt, result.updatedAt());
    }

    @Test
    void withInProgressStatus_originalObjectUnchanged() {
        // Arrange
        SeasonTournamentPhase phase = SeasonTestFactory.createSeasonTournamentPhase();
        Status originalStatus = phase.status();
        Timestamp originalUpdatedAt = phase.updatedAt();

        // Act
        phase.withInProgressStatus();

        // Assert
        assertEquals(originalStatus, phase.status());
        assertEquals(originalUpdatedAt, phase.updatedAt());
    }

    @Test
    void withFinishedStatus_originalObjectUnchanged() {
        // Arrange
        SeasonTournamentPhase phase = SeasonTestFactory.createSeasonTournamentPhase();
        Status originalStatus = phase.status();
        Timestamp originalUpdatedAt = phase.updatedAt();

        // Act
        phase.withFinishedStatus();

        // Assert
        assertEquals(originalStatus, phase.status());
        assertEquals(originalUpdatedAt, phase.updatedAt());
    }


    @Test
    void getGameSaveId_valid_returnsId() {
        // Arrange
        SeasonTournamentPhase phase = SeasonTestFactory.createSeasonTournamentPhase();

        // Act
        UUID result = phase.getGameSaveId();

        // Assert
        assertNotNull(result);
        assertEquals(phase.gameSave().id(), result);
    }

    @Test
    void getGameSaveId_nullGameSave_throwsNullPointerException() {
        // Arrange
        SeasonTournamentPhase base = SeasonTestFactory.createSeasonTournamentPhase();
        SeasonTournamentPhase phase = new SeasonTournamentPhase(
                base.id(), base.name(), null, base.season(), base.tournament(),
                base.phaseId(), base.status(), base.groupsCount(), base.groupsSize(),
                base.type(), base.createdAt(), base.updatedAt()
        );

        // Act / Assert
        assertThrows(NullPointerException.class, phase::getGameSaveId);
    }

    @Test
    void getSeasonId_valid_returnsId() {
        // Arrange
        SeasonTournamentPhase phase = SeasonTestFactory.createSeasonTournamentPhase();

        // Act
        UUID result = phase.getSeasonId();

        // Assert
        assertNotNull(result);
        assertEquals(phase.season().id(), result);
    }

    @Test
    void getSeasonId_nullSeason_throwsNullPointerException() {
        // Arrange
        SeasonTournamentPhase base = SeasonTestFactory.createSeasonTournamentPhase();
        SeasonTournamentPhase phase = new SeasonTournamentPhase(
                base.id(), base.name(), base.gameSave(), null, base.tournament(),
                base.phaseId(), base.status(), base.groupsCount(), base.groupsSize(),
                base.type(), base.createdAt(), base.updatedAt()
        );

        // Act / Assert
        assertThrows(NullPointerException.class, phase::getSeasonId);
    }

    @Test
    void getTournamentId_valid_returnsId() {
        // Arrange
        SeasonTournamentPhase phase = SeasonTestFactory.createSeasonTournamentPhase();

        // Act
        UUID result = phase.getTournamentId();

        // Assert
        assertNotNull(result);
        assertEquals(phase.tournament().id(), result);
    }

    @Test
    void getTournamentId_nullTournament_throwsNullPointerException() {
        // Arrange
        SeasonTournamentPhase base = SeasonTestFactory.createSeasonTournamentPhase();
        SeasonTournamentPhase phase = new SeasonTournamentPhase(
                base.id(), base.name(), base.gameSave(), base.season(), null,
                base.phaseId(), base.status(), base.groupsCount(), base.groupsSize(),
                base.type(), base.createdAt(), base.updatedAt()
        );

        // Act / Assert
        assertThrows(NullPointerException.class, phase::getTournamentId);
    }

    @Test
    void seasonYear_valid_returnsYear() {
        // Arrange
        SeasonTournamentPhase phase = SeasonTestFactory.createSeasonTournamentPhase();

        // Act
        Integer result = phase.seasonYear();

        // Assert
        assertEquals(phase.season().year(), result);
    }

    @Test
    void seasonYear_nullSeason_throwsNullPointerException() {
        // Arrange
        SeasonTournamentPhase base = SeasonTestFactory.createSeasonTournamentPhase();
        SeasonTournamentPhase phase = new SeasonTournamentPhase(
                base.id(), base.name(), base.gameSave(), null, base.tournament(),
                base.phaseId(), base.status(), base.groupsCount(), base.groupsSize(),
                base.type(), base.createdAt(), base.updatedAt()
        );

        // Act / Assert
        assertThrows(NullPointerException.class, phase::seasonYear);
    }

    @Test
    void gameSavePlayerId_valid_returnsId() {
        // Arrange
        SeasonTournamentPhase phase = SeasonTestFactory.createSeasonTournamentPhase();

        // Act
        UUID result = phase.gameSavePlayerId();

        // Assert
        assertEquals(phase.gameSave().gameSavePlayerId(), result);
    }

    @Test
    void gameSavePlayerId_nullGameSave_throwsNullPointerException() {
        // Arrange
        SeasonTournamentPhase base = SeasonTestFactory.createSeasonTournamentPhase();
        SeasonTournamentPhase phase = new SeasonTournamentPhase(
                base.id(), base.name(), null, base.season(), base.tournament(),
                base.phaseId(), base.status(), base.groupsCount(), base.groupsSize(),
                base.type(), base.createdAt(), base.updatedAt()
        );

        // Act / Assert
        assertThrows(NullPointerException.class, phase::gameSavePlayerId);
    }

}
