package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import pl.derleta.chess.domain.entity.game.save.GameSaveEntity;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingHistory;
import pl.derleta.chess.domain.model.settings.Settings;
import pl.derleta.chess.domain.request.game.save.GameSaveCreateDataRequest;
import pl.derleta.chess.domain.request.game.save.GameSaveRequest;
import pl.derleta.chess.domain.request.game.save.UserDataRequest;
import pl.derleta.chess.exceptions.GameSaveCreateOperationException;
import pl.derleta.chess.exceptions.InvalidRequestObjectException;
import pl.derleta.chess.factory.PlayerTestFactory;
import pl.derleta.chess.service.step.GameSaveNextStepService;
import pl.derleta.chess.mapper.game.save.GameSaveMapper;
import pl.derleta.chess.repository.game.save.GameSaveRepository;
import pl.derleta.chess.service.settings.SettingsUpdater;

import java.sql.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;


class GameSaveUpdaterImplTest {

    @Mock private GameSaveRepository repository;
    @Mock private GameSaveMapper mapper;
    @Mock private GameSaveAchievementUpdater achievementUpdater;
    @Mock private GameSavePlayerUpdater playerUpdater;
    @Mock private GameSaveChessTitleUpdater chessTitleUpdater;
    @Mock private GameSaveRankingGlobalUpdater rankingGlobalUpdater;
    @Mock private GameSaveRankingHistoryUpdater rankingHistoryUpdater;
    @Mock private SettingsUpdater settingsUpdater;
    @Mock private GameSaveNextStepService gameSaveNextStepService;
    @InjectMocks
    private GameSaveUpdaterImpl updater;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void create_whenAllStepsSucceed_shouldReturnGameSave() {
        // Arrange
        GameSaveCreateDataRequest request = mock(GameSaveCreateDataRequest.class);
        when(request.getUserData()).thenReturn(mock(UserDataRequest.class));
        GameSaveEntity entity = mock(GameSaveEntity.class);
        GameSaveEntity savedEntity = mock(GameSaveEntity.class);
        UUID gameSaveId = UUID.randomUUID();
        List<GameSavePlayer> players = List.of(PlayerTestFactory.createGameSavePlayerCpu());
        GameSaveRankingGlobal rankingGlobal = mock(GameSaveRankingGlobal.class);
        GameSaveRankingHistory rankingHistory = mock(GameSaveRankingHistory.class);
        Settings settings = mock(Settings.class);
        GameSave expected = mock(GameSave.class);

        when(mapper.toEntity(any())).thenReturn(entity);
        when(repository.save(entity)).thenReturn(savedEntity);
        when(savedEntity.getId()).thenReturn(gameSaveId);
        when(savedEntity.getCurrentGameDate()).thenReturn(new Date(System.currentTimeMillis()));
        when(achievementUpdater.createFromGameSaveId(gameSaveId)).thenReturn(true);
        when(playerUpdater.create(eq(gameSaveId), any(), any())).thenReturn(players);
        when(chessTitleUpdater.create(gameSaveId)).thenReturn(true);
        when(rankingGlobalUpdater.createAndReturnHumanGlobalRanking(eq(players), any())).thenReturn(rankingGlobal);
        when(rankingHistoryUpdater.create(eq(rankingGlobal), any())).thenReturn(rankingHistory);
        when(settingsUpdater.create(request, gameSaveId)).thenReturn(settings);
        when(mapper.toModel(savedEntity)).thenReturn(expected);

        // Act
        GameSave result = updater.create(request);

        // Assert
        assertThat(result).isEqualTo(expected);
        verify(repository).save(entity);
        verify(achievementUpdater).createFromGameSaveId(gameSaveId);
        verify(playerUpdater).create(eq(gameSaveId), any(), any());
        verify(chessTitleUpdater).create(gameSaveId);
        verify(rankingGlobalUpdater).createAndReturnHumanGlobalRanking(eq(players), any());
        verify(rankingHistoryUpdater).create(eq(rankingGlobal), any());
        verify(settingsUpdater).create(request, gameSaveId);
        verify(mapper).toModel(savedEntity);
    }

    @Test
    void create_whenRepositoryReturnsNull_shouldThrow() {
        // Arrange
        GameSaveCreateDataRequest request = mock(GameSaveCreateDataRequest.class);
        when(request.getUserData()).thenReturn(mock(UserDataRequest.class));
        when(mapper.toEntity(any())).thenReturn(mock(GameSaveEntity.class));
        when(repository.save(any())).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> updater.create(request))
                .isInstanceOf(GameSaveCreateOperationException.class);
    }

    @Test
    void create_whenAchievementsNotCreated_shouldThrow() {
        // Arrange
        GameSaveCreateDataRequest request = mock(GameSaveCreateDataRequest.class);
        when(request.getUserData()).thenReturn(mock(UserDataRequest.class));
        GameSaveEntity entity = mock(GameSaveEntity.class);
        UUID gameSaveId = UUID.randomUUID();
        when(mapper.toEntity(any())).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(entity.getId()).thenReturn(gameSaveId);
        when(achievementUpdater.createFromGameSaveId(gameSaveId)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> updater.create(request))
                .isInstanceOf(GameSaveCreateOperationException.class);
    }

    @Test
    void create_whenPlayersNotCreated_shouldThrow() {
        // Arrange
        GameSaveCreateDataRequest request = mock(GameSaveCreateDataRequest.class);
        when(request.getUserData()).thenReturn(mock(UserDataRequest.class));
        GameSaveEntity entity = mock(GameSaveEntity.class);
        UUID gameSaveId = UUID.randomUUID();
        when(mapper.toEntity(any())).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(entity.getId()).thenReturn(gameSaveId);
        when(achievementUpdater.createFromGameSaveId(gameSaveId)).thenReturn(true);
        when(playerUpdater.create(eq(gameSaveId), any(), any())).thenReturn(List.of());

        // Act & Assert
        assertThatThrownBy(() -> updater.create(request))
                .isInstanceOf(GameSaveCreateOperationException.class);
    }

    @Test
    void create_whenChessTitlesNotCreated_shouldThrow() {
        // Arrange
        GameSaveCreateDataRequest request = mock(GameSaveCreateDataRequest.class);
        when(request.getUserData()).thenReturn(mock(UserDataRequest.class));
        GameSaveEntity entity = mock(GameSaveEntity.class);
        UUID gameSaveId = UUID.randomUUID();
        List<GameSavePlayer> players = List.of(PlayerTestFactory.createGameSavePlayerCpu());
        when(mapper.toEntity(any())).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(entity.getId()).thenReturn(gameSaveId);
        when(achievementUpdater.createFromGameSaveId(gameSaveId)).thenReturn(true);
        when(playerUpdater.create(eq(gameSaveId), any(), any())).thenReturn(players);
        when(chessTitleUpdater.create(gameSaveId)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> updater.create(request))
                .isInstanceOf(GameSaveCreateOperationException.class);
    }

    @Test
    void create_whenRankingGlobalNull_shouldThrow() {
        // Arrange
        GameSaveCreateDataRequest request = mock(GameSaveCreateDataRequest.class);
        when(request.getUserData()).thenReturn(mock(UserDataRequest.class));
        GameSaveEntity entity = mock(GameSaveEntity.class);
        UUID gameSaveId = UUID.randomUUID();
        List<GameSavePlayer> players = List.of(PlayerTestFactory.createGameSavePlayerCpu());
        when(mapper.toEntity(any())).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(entity.getId()).thenReturn(gameSaveId);
        when(achievementUpdater.createFromGameSaveId(gameSaveId)).thenReturn(true);
        when(playerUpdater.create(eq(gameSaveId), any(), any())).thenReturn(players);
        when(chessTitleUpdater.create(gameSaveId)).thenReturn(true);
        when(rankingGlobalUpdater.createAndReturnHumanGlobalRanking(eq(players), any())).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> updater.create(request))
                .isInstanceOf(GameSaveCreateOperationException.class);
    }

    @Test
    void create_whenRankingHistoryNull_shouldThrow() {
        // Arrange
        GameSaveCreateDataRequest request = mock(GameSaveCreateDataRequest.class);
        when(request.getUserData()).thenReturn(mock(UserDataRequest.class));
        GameSaveEntity entity = mock(GameSaveEntity.class);
        UUID gameSaveId = UUID.randomUUID();
        List<GameSavePlayer> players = List.of(PlayerTestFactory.createGameSavePlayerCpu());
        GameSaveRankingGlobal rankingGlobal = mock(GameSaveRankingGlobal.class);
        when(mapper.toEntity(any())).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(entity.getId()).thenReturn(gameSaveId);
        when(entity.getCurrentGameDate()).thenReturn(new Date(System.currentTimeMillis()));
        when(achievementUpdater.createFromGameSaveId(gameSaveId)).thenReturn(true);
        when(playerUpdater.create(eq(gameSaveId), any(), any())).thenReturn(players);
        when(chessTitleUpdater.create(gameSaveId)).thenReturn(true);
        when(rankingGlobalUpdater.createAndReturnHumanGlobalRanking(eq(players), any())).thenReturn(rankingGlobal);
        when(rankingHistoryUpdater.create(eq(rankingGlobal), any())).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> updater.create(request))
                .isInstanceOf(GameSaveCreateOperationException.class);
    }

    @Test
    void create_whenSettingsNull_shouldThrow() {
        // Arrange
        GameSaveCreateDataRequest request = mock(GameSaveCreateDataRequest.class);
        when(request.getUserData()).thenReturn(mock(UserDataRequest.class));
        GameSaveEntity entity = mock(GameSaveEntity.class);
        UUID gameSaveId = UUID.randomUUID();
        List<GameSavePlayer> players = List.of(PlayerTestFactory.createGameSavePlayerCpu());
        GameSaveRankingGlobal rankingGlobal = mock(GameSaveRankingGlobal.class);
        GameSaveRankingHistory rankingHistory = mock(GameSaveRankingHistory.class);
        when(mapper.toEntity(any())).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(entity.getId()).thenReturn(gameSaveId);
        when(entity.getCurrentGameDate()).thenReturn(new Date(System.currentTimeMillis()));
        when(achievementUpdater.createFromGameSaveId(gameSaveId)).thenReturn(true);
        when(playerUpdater.create(eq(gameSaveId), any(), any())).thenReturn(players);
        when(chessTitleUpdater.create(gameSaveId)).thenReturn(true);
        when(rankingGlobalUpdater.createAndReturnHumanGlobalRanking(eq(players), any())).thenReturn(rankingGlobal);
        when(rankingHistoryUpdater.create(eq(rankingGlobal), any())).thenReturn(rankingHistory);
        when(settingsUpdater.create(request, gameSaveId)).thenReturn(null);

        // Act & Assert
        assertThatThrownBy(() -> updater.create(request))
                .isInstanceOf(GameSaveCreateOperationException.class);
    }

    @Test
    void updateName_whenEntityFound_thenUpdateNameAndReturnModel() {
        // Arrange
        UUID id = UUID.randomUUID();
        String newName = "New name";
        GameSaveEntity entity = mock(GameSaveEntity.class);
        GameSaveEntity updatedEntity = mock(GameSaveEntity.class);
        GameSave model = mock(GameSave.class);

        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(updatedEntity);
        when(mapper.toModel(updatedEntity)).thenReturn(model);

        // Act
        GameSave result = updater.updateName(id, newName);

        // Assert
        assertThat(result).isEqualTo(model);
        verify(entity).setName(newName);
        verify(repository).save(entity);
        verify(mapper).toModel(updatedEntity);
    }

    @Test
    void updateName_whenEntityNotFound_thenReturnNull() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        // Act
        GameSave result = updater.updateName(id, "irrelevant");

        // Assert
        assertThat(result).isNull();
        verify(repository, never()).save(any());
        verify(mapper, never()).toModel(any());
    }

    @Test
    void delete_whenEntityExists_thenDeleteAndReturnTrue() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(repository.existsById(id)).thenReturn(true);

        // Act
        Boolean result = updater.delete(id);

        // Assert
        assertThat(result).isTrue();
        verify(repository).deleteById(id);
    }

    @Test
    void delete_whenEntityDoesNotExist_thenReturnFalse() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(repository.existsById(id)).thenReturn(false);

        // Act
        Boolean result = updater.delete(id);

        // Assert
        assertThat(result).isFalse();
        verify(repository, never()).deleteById(any());
    }

    @Test
    void handleNextStep_shouldDelegateToNextStepServiceAndReturnResult() {
        // Arrange
        GameSaveRequest request = mock(GameSaveRequest.class);
        GameSave expected = mock(GameSave.class);
        when(gameSaveNextStepService.processNextStep(request)).thenReturn(expected);

        // Act
        GameSave result = updater.handleNextStep(request);

        // Assert
        assertThat(result).isEqualTo(expected);
        verify(gameSaveNextStepService).processNextStep(request);
    }

    @Test
    void handleNextStep_shouldThrowWhenRequestIsNull() {
        // Act & Assert
        assertThatThrownBy(() -> updater.handleNextStep(null))
                .isInstanceOf(InvalidRequestObjectException.class)
                .hasMessageContaining("GameSaveRequest cannot be null");
    }

}
