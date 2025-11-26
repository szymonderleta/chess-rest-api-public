package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import pl.derleta.chess.domain.entity.game.save.GameSaveAchievementEntity;
import pl.derleta.chess.domain.entity.reference.achievement.AchievementEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAchievement;
import pl.derleta.chess.mapper.game.save.GameSaveAchievementMapper;
import pl.derleta.chess.repository.game.save.GameSaveAchievementRepository;
import pl.derleta.chess.repository.reference.achievement.AchievementRepository;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


class GameSaveAchievementUpdaterImplTest {

    @Mock
    private GameSaveAchievementRepository repository;
    @Mock
    private GameSaveAchievementMapper mapper;
    @Mock
    private AchievementRepository achievementRepository;

    @InjectMocks
    private GameSaveAchievementUpdaterImpl updater;

    private GameSaveAchievementEntity entity;
    private GameSaveAchievement model;

    private UUID gameSaveId;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        gameSaveId = UUID.randomUUID();
        entity = mock(GameSaveAchievementEntity.class);
        model = mock(GameSaveAchievement.class);
    }

    @Test
    void createFromGameSaveId_noAchievements_returnsFalse() {
        when(achievementRepository.findAll()).thenReturn(List.of());

        boolean result = updater.createFromGameSaveId(gameSaveId);

        assertThat(result).isFalse();
        verify(achievementRepository).findAll();
        verifyNoInteractions(repository);
    }

    @Test
    void createFromGameSaveId_achievementsExist_allSaved_returnsTrue() {
        AchievementEntity achievement1 = mock(AchievementEntity.class);
        AchievementEntity achievement2 = mock(AchievementEntity.class);
        when(achievementRepository.findAll()).thenReturn(List.of(achievement1, achievement2));
        when(achievement1.getId()).thenReturn(1);
        when(achievement2.getId()).thenReturn(2);
        when(achievement1.getLevels()).thenReturn(Set.of());
        when(achievement2.getLevels()).thenReturn(Set.of());

        when(repository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        boolean result = updater.createFromGameSaveId(gameSaveId);

        assertThat(result).isTrue();
        verify(achievementRepository).findAll();
        verify(repository).saveAll(anyList());
    }

    @Test
    void createFromGameSaveId_achievementsExist_notAllSaved_returnsFalse() {
        AchievementEntity achievement1 = mock(AchievementEntity.class);
        AchievementEntity achievement2 = mock(AchievementEntity.class);
        when(achievementRepository.findAll()).thenReturn(List.of(achievement1, achievement2));
        when(achievement1.getId()).thenReturn(1);
        when(achievement2.getId()).thenReturn(2);
        when(achievement1.getLevels()).thenReturn(Set.of());
        when(achievement2.getLevels()).thenReturn(Set.of());

        when(repository.saveAll(anyList())).thenReturn(List.of(new GameSaveAchievementEntity()));

        boolean result = updater.createFromGameSaveId(gameSaveId);

        assertThat(result).isFalse();
        verify(achievementRepository).findAll();
        verify(repository).saveAll(anyList());
    }

    @Test
    void createFromGameSaveId_nullGameSaveId_shouldNotThrow() {
        AchievementEntity achievement = mock(AchievementEntity.class);
        when(achievementRepository.findAll()).thenReturn(List.of(achievement));
        when(achievement.getId()).thenReturn(1);
        when(achievement.getLevels()).thenReturn(Set.of());

        when(repository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        boolean result = updater.createFromGameSaveId(null);

        assertThat(result).isTrue();
        verify(achievementRepository).findAll();
        verify(repository).saveAll(anyList());
    }

    @Test
    void save_givenEntity_returnsMappedModel() {
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        GameSaveAchievement result = updater.save(entity);

        assertThat(result).isEqualTo(model);
        verify(repository).save(entity);
        verify(mapper).toModel(entity);
    }

    @Test
    void save_givenNull_throwsException() {
        assertThatThrownBy(() -> updater.save(null))
                .isInstanceOf(NullPointerException.class);
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void saveAll_givenEntities_returnsMappedModels() {
        List<GameSaveAchievementEntity> entities = List.of(entity);
        when(repository.saveAll(entities)).thenReturn(entities);
        when(mapper.toModel(entity)).thenReturn(model);

        Collection<GameSaveAchievement> result = updater.saveAll(entities);

        assertThat(result).containsExactly(model);
        verify(repository).saveAll(entities);
        verify(mapper).toModel(entity);
    }

    @Test
    void saveAll_givenEmptyList_returnsEmptyList() {
        Collection<GameSaveAchievement> result = updater.saveAll(List.of());

        assertThat(result).isEmpty();
        verify(repository).saveAll(List.of());
        verifyNoInteractions(mapper);
    }

    @Test
    void saveAll_givenNull_throwsException() {
        assertThatThrownBy(() -> updater.saveAll(null))
                .isInstanceOf(NullPointerException.class);
        verifyNoInteractions(repository, mapper);
    }

}
