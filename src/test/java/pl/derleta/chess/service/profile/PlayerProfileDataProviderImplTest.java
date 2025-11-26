package pl.derleta.chess.service.profile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.entity.view.VAchievementProgressEntity;
import pl.derleta.chess.domain.entity.view.VPlayerAwardTrophyStatEntity;
import pl.derleta.chess.domain.model.game.save.*;
import pl.derleta.chess.domain.model.view.VAchievementProgress;
import pl.derleta.chess.domain.model.view.VPlayerAwardTrophyStat;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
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

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class PlayerProfileDataProviderImplTest {

    @Mock
    private GameSaveRankingSeasonProvider rankingSeasonProvider;

    @Mock
    private GameSaveRankingGlobalProvider rankingGlobalProvider;

    @Mock
    private GameSaveTrophyProvider trophyProvider;

    @Mock
    private GameSaveAwardProvider awardProvider;

    @Mock
    private GameSavePlayerRepository playerRepository;

    @Mock
    private VPlayerAwardTrophyStatRepository playerAwardTrophyStatRepository;

    @Mock
    private VAchievementProgressRepository achievementProgressRepository;

    @Mock
    private GameSavePlayerMapper playerMapper;

    @Mock
    private VPlayerAwardTrophyStatMapper playerAwardTrophyStatMapper;

    @Mock
    private VAchievementProgressMapper achievementProgressMapper;

    @InjectMocks
    private PlayerProfileDataProviderImpl provider;


    @Test
    void findFinishedByGameSaveIdAndPlayerId_allDataPresent_shouldReturnFullProfile() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        var player = mock(GameSavePlayer.class);
        var playerEntity = mock(GameSavePlayerEntity.class);
        var achievementProgress = mock(VAchievementProgress.class);
        var achievementProgressEntity = mock(VAchievementProgressEntity.class);
        var rankingSeason = mock(GameSaveRankingSeason.class);
        var rankingGlobal = mock(GameSaveRankingGlobal.class);
        var awardTrophyStat = mock(VPlayerAwardTrophyStat.class);
        var awardTrophyStatEntity = mock(VPlayerAwardTrophyStatEntity.class);
        var trophies = List.of(mock(GameSaveTrophy.class));
        var awards = List.of(mock(GameSaveAward.class));

        when(playerRepository.findById(playerId)).thenReturn(Optional.ofNullable(playerEntity));
        when(playerMapper.toModel(any())).thenReturn(player);
        when(achievementProgressRepository.findById(gameSaveId)).thenReturn(Optional.of(achievementProgressEntity));
        when(achievementProgressMapper.toModel(any())).thenReturn(achievementProgress);
        when(rankingSeasonProvider.findLastByGameSaveIdAndPlayerId(gameSaveId, playerId)).thenReturn(rankingSeason);
        when(rankingGlobalProvider.findByGameSaveIdAndPlayerId(gameSaveId, playerId)).thenReturn(rankingGlobal);
        when(playerAwardTrophyStatRepository.findById(any())).thenReturn(Optional.of(awardTrophyStatEntity));
        when(playerAwardTrophyStatMapper.toModel(any())).thenReturn(awardTrophyStat);
        when(trophyProvider.findUniqueByGameSaveId(gameSaveId)).thenReturn(trophies);
        when(awardProvider.findUniqueByGameSaveIdAndPlayerId(gameSaveId, playerId)).thenReturn(awards);

        // Act
        var result = provider.findFinishedByGameSaveIdAndPlayerId(gameSaveId, seasonId, playerId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.player()).isEqualTo(player);
        assertThat(result.achievementProgress()).isEqualTo(achievementProgress);
        assertThat(result.rankingSeason()).isEqualTo(rankingSeason);
        assertThat(result.rankingGlobal()).isEqualTo(rankingGlobal);
        assertThat(result.awardTrophyStat()).isEqualTo(awardTrophyStat);
        assertThat(result.uniqueTrophies()).isEqualTo(trophies);
        assertThat(result.uniqueAwards()).isEqualTo(awards);
    }

    @Test
    void findFinishedByGameSaveIdAndPlayerId_missingData_shouldReturnNullsOrEmptyLists() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        when(playerRepository.findById(playerId)).thenReturn(java.util.Optional.empty());
        when(achievementProgressRepository.findById(gameSaveId)).thenReturn(java.util.Optional.empty());
        when(playerAwardTrophyStatRepository.findById(any())).thenReturn(java.util.Optional.empty());
        when(trophyProvider.findUniqueByGameSaveId(gameSaveId)).thenReturn(List.of());
        when(awardProvider.findUniqueByGameSaveIdAndPlayerId(gameSaveId, playerId)).thenReturn(List.of());

        // Act
        var result = provider.findFinishedByGameSaveIdAndPlayerId(gameSaveId, seasonId, playerId);

        // Assert
        assertThat(result.player()).isNull();
        assertThat(result.achievementProgress()).isNull();
        assertThat(result.awardTrophyStat()).isNull();
        assertThat(result.uniqueTrophies()).isEmpty();
        assertThat(result.uniqueAwards()).isEmpty();
    }

    @Test
    void findFinishedByGameSaveIdAndPlayerId_invalidParameters_shouldThrowException() {
        // Act & Assert
        assertThatThrownBy(() -> provider.findFinishedByGameSaveIdAndPlayerId(null, null, null))
                .isInstanceOf(InvalidQueryParameterException.class);
        verifyNoInteractions(playerRepository, achievementProgressRepository, trophyProvider, awardProvider);
    }

    @Test
    void findFinishedByGameSaveIdAndPlayerId_repositoryThrows_shouldPropagateException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        when(playerRepository.findById(playerId)).thenThrow(new RuntimeException("DB error"));

        // Act & Assert
        assertThatThrownBy(() -> provider.findFinishedByGameSaveIdAndPlayerId(gameSaveId, seasonId, playerId))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("DB error");
    }

    @Test
    void findFinishedByGameSaveIdAndPlayerId_randomsUUID_shouldCallAllDependenciesWithCorrectParams() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();

        // Act
        provider.findFinishedByGameSaveIdAndPlayerId(gameSaveId, seasonId, playerId);

        // Assert
        verify(rankingSeasonProvider).findLastByGameSaveIdAndPlayerId(gameSaveId, playerId);
        verify(rankingGlobalProvider).findByGameSaveIdAndPlayerId(gameSaveId, playerId);
        verify(trophyProvider).findUniqueByGameSaveId(gameSaveId);
        verify(awardProvider).findUniqueByGameSaveIdAndPlayerId(gameSaveId, playerId);
    }

    @Test
    void findFinishedByGameSaveIdAndPlayerId_largeAwardsAndTrophies_shouldReturnAll() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        var trophies = java.util.stream.Stream.generate(() -> mock(GameSaveTrophy.class)).limit(1000).toList();
        var awards = java.util.stream.Stream.generate(() -> mock(GameSaveAward.class)).limit(1000).toList();
        when(trophyProvider.findUniqueByGameSaveId(gameSaveId)).thenReturn(trophies);
        when(awardProvider.findUniqueByGameSaveIdAndPlayerId(gameSaveId, playerId)).thenReturn(awards);

        // Act
        var result = provider.findFinishedByGameSaveIdAndPlayerId(gameSaveId, seasonId, playerId);

        // Assert
        assertThat(result.uniqueTrophies()).hasSize(1000);
        assertThat(result.uniqueAwards()).hasSize(1000);
    }

    @Test
    void findFinishedByGameSaveIdAndPlayerId_someDependenciesReturnNull_shouldReturnPartialProfile() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        var rankingSeason = mock(GameSaveRankingSeason.class);
        var trophies = List.of(mock(GameSaveTrophy.class));
        when(rankingSeasonProvider.findLastByGameSaveIdAndPlayerId(gameSaveId, playerId)).thenReturn(rankingSeason);
        when(trophyProvider.findUniqueByGameSaveId(gameSaveId)).thenReturn(trophies);

        // Act
        var result = provider.findFinishedByGameSaveIdAndPlayerId(gameSaveId, seasonId, playerId);

        // Assert
        assertThat(result.rankingSeason()).isEqualTo(rankingSeason);
        assertThat(result.uniqueTrophies()).isEqualTo(trophies);
        assertThat(result.player()).isNull();
        assertThat(result.achievementProgress()).isNull();
        assertThat(result.awardTrophyStat()).isNull();
        assertThat(result.rankingGlobal()).isNull();
        assertThat(result.uniqueAwards()).isEmpty();
    }

    @Test
    void findFinishedByGameSaveIdAndPlayerId_awardProviderThrows_shouldPropagateException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        when(awardProvider.findUniqueByGameSaveIdAndPlayerId(gameSaveId, playerId)).thenThrow(new IllegalStateException("Award error"));

        // Act & Assert
        assertThatThrownBy(() -> provider.findFinishedByGameSaveIdAndPlayerId(gameSaveId, seasonId, playerId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Award error");
    }

    @Test
    void findFinishedByGameSaveIdAndPlayerId_unusualUUID_shouldWorkCorrectly() {
        // Arrange
        UUID gameSaveId = new UUID(0L, 1L);
        UUID seasonId = new UUID(0L, 2L);
        UUID playerId = new UUID(0L, 3L);
        var trophies = List.of(mock(GameSaveTrophy.class));
        when(trophyProvider.findUniqueByGameSaveId(gameSaveId)).thenReturn(trophies);

        // Act
        var result = provider.findFinishedByGameSaveIdAndPlayerId(gameSaveId, seasonId, playerId);

        // Assert
        assertThat(result.uniqueTrophies()).isEqualTo(trophies);
    }

}
