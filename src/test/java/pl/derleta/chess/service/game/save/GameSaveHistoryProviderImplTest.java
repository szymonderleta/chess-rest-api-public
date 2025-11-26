package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingSeasonEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveHistorySeason;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.exceptions.InvalidPaginationParametersException;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.factory.RankingTestFactory;
import pl.derleta.chess.mapper.game.save.GameSaveMedalMapper;
import pl.derleta.chess.mapper.game.save.GameSaveRankingSeasonMapper;
import pl.derleta.chess.repository.game.save.GameSaveMedalRepository;
import pl.derleta.chess.repository.game.save.GameSaveRankingSeasonRepository;
import pl.derleta.chess.repository.game.save.GameSaveSeasonRepository;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class GameSaveHistoryProviderImplTest {

    @Mock
    private GameSaveRankingSeasonRepository rankingSeasonRepository;
    @Mock
    private GameSaveSeasonRepository seasonRepository;
    @Mock
    private GameSaveAwardProvider awardProvider;
    @Mock
    private GameSaveMedalRepository medalRepository;
    @Mock
    private GameSaveRankingSeasonMapper rankingSeasonMapper;
    @Mock
    @SuppressWarnings("unused")
    private GameSaveMedalMapper medalMapper;

    @InjectMocks
    private GameSaveHistoryProviderImpl provider;

    private final UUID gameSaveId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
    private final UUID seasonId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private final UUID playerId = UUID.fromString("713e4567-e89b-12d3-a456-426614174000");

    @Test
    void getPageSeason_validParameters_returnsCorrectPage() {
        // Arrange
        PageRequest pageRequest = PageRequest.of(0, 10, Sort.by("createdAt").descending());
        GameSaveRankingSeason rankingSeason = RankingTestFactory.createGameSaveRankingSeason();
        Page<GameSaveRankingSeasonEntity> entityPage = new PageImpl<>(List.of(new GameSaveRankingSeasonEntity()));

        when(rankingSeasonRepository.findPageByGameSaveIdAndPlayerId(gameSaveId, playerId, pageRequest))
                .thenReturn(entityPage);
        when(rankingSeasonMapper.toModel(any())).thenReturn(rankingSeason);
        when(seasonRepository.findSeasonIdByGameSaveIdAndRankingId(gameSaveId, rankingSeason.rankingId()))
                .thenReturn(seasonId);
        when(awardProvider.findByGameSaveIdAndSeasonId(gameSaveId, seasonId))
                .thenReturn(List.of());
        when(medalRepository.findByGameSaveIdAndSeasonIdAndPlayerId(gameSaveId, seasonId, playerId))
                .thenReturn(Collections.emptyList());

        // Act
        Page<GameSaveHistorySeason> result = provider.getPageSeason(gameSaveId, playerId, 0, 10);

        // Assert
        assertThat(result).isNotNull();
        verify(rankingSeasonRepository).findPageByGameSaveIdAndPlayerId(eq(gameSaveId), eq(playerId), any(Pageable.class));
        verify(seasonRepository).findSeasonIdByGameSaveIdAndRankingId(gameSaveId, rankingSeason.rankingId());
        verify(awardProvider).findByGameSaveIdAndSeasonId(gameSaveId, seasonId);
        verify(medalRepository).findByGameSaveIdAndSeasonIdAndPlayerId(gameSaveId, seasonId, playerId);
    }


    @Test
    void getPageSeason_nullGameSaveId_throwsInvalidQueryParameterException() {
        assertThrows(InvalidQueryParameterException.class,
                () -> provider.getPageSeason(null, playerId, 0, 10));
    }

    @Test
    void getPageSeason_nullPlayerId_throwsInvalidQueryParameterException() {
        assertThrows(InvalidQueryParameterException.class,
                () -> provider.getPageSeason(gameSaveId, null, 0, 10));
    }

    @Test
    void getPageSeason_nullPage_throwsInvalidPaginationParametersException() {
        assertThrows(InvalidPaginationParametersException.class,
                () -> provider.getPageSeason(gameSaveId, playerId, null, 10));
    }

    @Test
    void getPageSeason_nullSize_throwsInvalidPaginationParametersException() {
        assertThrows(InvalidPaginationParametersException.class,
                () -> provider.getPageSeason(gameSaveId, playerId, 0, null));
    }

    @Test
    void getPageSeason_invalidSize_throwsInvalidPaginationParametersException() {
        assertThrows(InvalidPaginationParametersException.class,
                () -> provider.getPageSeason(gameSaveId, playerId, 0, 0));
    }

    @Test
    void getPageSeason_noResults_returnsEmptyPage() {
        // Arrange
        when(rankingSeasonRepository.findPageByGameSaveIdAndPlayerId(eq(gameSaveId), eq(playerId), any(Pageable.class)))
                .thenReturn(Page.empty());

        // Act
        Page<GameSaveHistorySeason> result = provider.getPageSeason(gameSaveId, playerId, 0, 10);

        // Assert
        assertThat(result).isEmpty();
    }

}
