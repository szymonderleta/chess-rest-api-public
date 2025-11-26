package pl.derleta.chess.domain.model.season;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.factory.SeasonTestFactory;
import pl.derleta.chess.util.StatusUtils;

import java.sql.Timestamp;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SeasonPhaseGroupTest {

    @Test
    void gameSave_phaseWithGameSave_returnsGameSave() {
        // Arrange
        SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup();

        // Act
        GameSave result = group.gameSave();

        // Assert
        assertNotNull(result);
        assertEquals(group.phase().gameSave().id(), result.id());
    }

    @Test
    void season_phaseWithSeason_returnsSeason() {
        // Arrange
        SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup();

        // Act
        GameSaveSeason result = group.season();

        // Assert
        assertNotNull(result);
        assertEquals(group.phase().season().id(), result.id());
    }

    @Test
    void tournament_phaseWithTournament_returnsTournament() {
        // Arrange
        SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup();

        // Act
        SeasonTournament result = group.tournament();

        // Assert
        assertNotNull(result);
        assertEquals(group.phase().tournament().id(), result.id());
    }

    @Test
    void withInProgressStatus_anyStatus_changesStatusToInProgress() {
        // Arrange
        SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup();
        Timestamp originalUpdatedAt = group.updatedAt();

        // Act
        SeasonPhaseGroup result = group.withInProgressStatus();

        // Assert
        assertEquals(StatusUtils.IN_PROGRESS_STATUS, result.status());
        assertEquals(group.id(), result.id());
        assertEquals(group.name(), result.name());
        assertEquals(group.phase(), result.phase());
        assertEquals(group.groupId(), result.groupId());
        assertEquals(group.createdAt(), result.createdAt());
        assertNotEquals(originalUpdatedAt, result.updatedAt());
    }

    @Test
    void withFinishedStatus_anyStatus_changesStatusToFinished() {
        // Arrange
        SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup();
        Timestamp originalUpdatedAt = group.updatedAt();

        // Act
        SeasonPhaseGroup result = group.withFinishedStatus();

        // Assert
        assertEquals(StatusUtils.FINISHED, result.status());
        assertEquals(group.id(), result.id());
        assertEquals(group.name(), result.name());
        assertEquals(group.phase(), result.phase());
        assertEquals(group.groupId(), result.groupId());
        assertEquals(group.createdAt(), result.createdAt());
        assertNotEquals(originalUpdatedAt, result.updatedAt());
    }

    @Test
    void withInProgressStatus_originalObjectUnchanged() {
        // Arrange
        SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup();
        Status originalStatus = group.status();
        Timestamp originalUpdatedAt = group.updatedAt();

        // Act
        group.withInProgressStatus();

        // Assert
        assertEquals(originalStatus, group.status());
        assertEquals(originalUpdatedAt, group.updatedAt());
    }

    @Test
    void withFinishedStatus_originalObjectUnchanged() {
        // Arrange
        SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup();
        Status originalStatus = group.status();
        Timestamp originalUpdatedAt = group.updatedAt();

        // Act
        group.withFinishedStatus();

        // Assert
        assertEquals(originalStatus, group.status());
        assertEquals(originalUpdatedAt, group.updatedAt());
    }


    @Test
    void getTournamentName_valid_returnsName() {
        // Arrange
        SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup();

        // Act
        String result = group.getTournamentName();

        // Assert
        assertEquals(group.phase().tournament().tournament().name(), result);
    }

    @Test
    void getTournamentName_nullPhase_throwsNullPointerException() {
        // Arrange
        SeasonPhaseGroup base = SeasonTestFactory.createSeasonPhaseGroup();
        SeasonPhaseGroup group = new SeasonPhaseGroup(
                base.id(), base.name(), null, base.groupId(), base.status(), base.createdAt(), base.updatedAt()
        );

        // Act / Assert
        assertThrows(NullPointerException.class, group::getTournamentName);
    }

    @Test
    void getTournamentIntId_valid_returnsId() {
        // Arrange
        SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup();

        // Act
        Integer result = group.getTournamentIntId();

        // Assert
        assertEquals(group.phase().tournament().tournament().id(), result);
    }

    @Test
    void getTournamentIntId_nullPhase_throwsNullPointerException() {
        // Arrange
        SeasonPhaseGroup base = SeasonTestFactory.createSeasonPhaseGroup();
        SeasonPhaseGroup group = new SeasonPhaseGroup(
                base.id(), base.name(), null, base.groupId(), base.status(), base.createdAt(), base.updatedAt()
        );

        // Act / Assert
        assertThrows(NullPointerException.class, group::getTournamentIntId);
    }

    @Test
    void getPhaseName_valid_returnsName() {
        // Arrange
        SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup();

        // Act
        String result = group.getPhaseName();

        // Assert
        assertEquals(group.phase().name(), result);
    }

    @Test
    void getPhaseName_nullPhase_throwsNullPointerException() {
        // Arrange
        SeasonPhaseGroup base = SeasonTestFactory.createSeasonPhaseGroup();
        SeasonPhaseGroup group = new SeasonPhaseGroup(
                base.id(), base.name(), null, base.groupId(), base.status(), base.createdAt(), base.updatedAt()
        );

        // Act / Assert
        assertThrows(NullPointerException.class, group::getPhaseName);
    }

    @Test
    void getPhaseId_valid_returnsId() {
        // Arrange
        SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup();

        // Act
        Integer result = group.getPhaseId();

        // Assert
        assertEquals(group.phase().phaseId(), result);
    }

    @Test
    void getPhaseId_nullPhase_throwsNullPointerException() {
        // Arrange
        SeasonPhaseGroup base = SeasonTestFactory.createSeasonPhaseGroup();
        SeasonPhaseGroup group = new SeasonPhaseGroup(
                base.id(), base.name(), null, base.groupId(), base.status(), base.createdAt(), base.updatedAt()
        );

        // Act / Assert
        assertThrows(NullPointerException.class, group::getPhaseId);
    }

    @Test
    void getSeasonYear_valid_returnsYear() {
        // Arrange
        SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup();

        // Act
        Integer result = group.getSeasonYear();

        // Assert
        assertEquals(group.phase().season().year(), result);
    }

    @Test
    void getSeasonYear_nullPhase_throwsNullPointerException() {
        // Arrange
        SeasonPhaseGroup base = SeasonTestFactory.createSeasonPhaseGroup();
        SeasonPhaseGroup group = new SeasonPhaseGroup(
                base.id(), base.name(), null, base.groupId(), base.status(), base.createdAt(), base.updatedAt()
        );

        // Act / Assert
        assertThrows(NullPointerException.class, group::getSeasonYear);
    }

    @Test
    void getTournament_valid_returnsTournament() {
        // Arrange
        SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup();

        // Act
        pl.derleta.chess.domain.model.reference.tournament.Tournament result = group.getTournament();

        // Assert
        assertEquals(group.phase().tournament().tournament().id(), result.id());
    }

    @Test
    void getTournament_nullPhase_throwsNullPointerException() {
        // Arrange
        SeasonPhaseGroup base = SeasonTestFactory.createSeasonPhaseGroup();
        SeasonPhaseGroup group = new SeasonPhaseGroup(
                base.id(), base.name(), null, base.groupId(), base.status(), base.createdAt(), base.updatedAt()
        );

        // Act / Assert
        assertThrows(NullPointerException.class, group::getTournament);
    }

    @Test
    void getGameSaveId_valid_returnsId() {
        // Arrange
        SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup();

        // Act
        UUID result = group.getGameSaveId();

        // Assert
        assertEquals(group.phase().gameSave().id(), result);
    }

    @Test
    void getGameSaveId_nullPhase_throwsNullPointerException() {
        // Arrange
        SeasonPhaseGroup base = SeasonTestFactory.createSeasonPhaseGroup();
        SeasonPhaseGroup group = new SeasonPhaseGroup(
                base.id(), base.name(), null, base.groupId(), base.status(), base.createdAt(), base.updatedAt()
        );

        // Act / Assert
        assertThrows(NullPointerException.class, group::getGameSaveId);
    }

    @Test
    void getSeasonId_valid_returnsId() {
        // Arrange
        SeasonPhaseGroup group = SeasonTestFactory.createSeasonPhaseGroup();

        // Act
        UUID result = group.getSeasonId();

        // Assert
        assertEquals(group.phase().season().id(), result);
    }

    @Test
    void getSeasonId_nullPhase_throwsNullPointerException() {
        // Arrange
        SeasonPhaseGroup base = SeasonTestFactory.createSeasonPhaseGroup();
        SeasonPhaseGroup group = new SeasonPhaseGroup(
                base.id(), base.name(), null, base.groupId(), base.status(), base.createdAt(), base.updatedAt()
        );

        // Act / Assert
        assertThrows(NullPointerException.class, group::getSeasonId);
    }

}
