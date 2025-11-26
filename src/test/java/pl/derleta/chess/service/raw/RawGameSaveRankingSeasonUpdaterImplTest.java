package pl.derleta.chess.service.raw;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingSeasonEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingSeason;
import pl.derleta.chess.domain.raw.GameSaveRankingSeasonRaw;
import pl.derleta.chess.mapper.game.save.GameSaveRankingSeasonMapper;
import pl.derleta.chess.repository.game.save.GameSavePlayerRepository;
import pl.derleta.chess.repository.game.save.GameSaveRankingSeasonRepository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class RawGameSaveRankingSeasonUpdaterImplTest {

    @Mock
    private GameSaveRankingSeasonRepository repository;
    @Mock
    private GameSaveRankingSeasonMapper mapper;
    @Mock
    private GameSavePlayerRepository gameSavePlayerRepository;

    @InjectMocks
    private RawGameSaveRankingSeasonUpdaterImpl updater;

    @Test
    void saveAll_givenRawList_returnsMappedModels() {
        // Arrange
        Timestamp now = Timestamp.from(Instant.now());
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        GameSaveRankingSeasonRaw raw = new GameSaveRankingSeasonRaw(
                id, gameSaveId, 1, playerId, 2, 3, 4, 5, 6, 0.5f, 7, 8, 9,
                now, now
        );
        GameSavePlayerEntity playerEntity = new GameSavePlayerEntity();
        GameSaveRankingSeasonEntity entity = new GameSaveRankingSeasonEntity();
        GameSaveRankingSeason model = mock(GameSaveRankingSeason.class);

        when(gameSavePlayerRepository.getReferenceById(playerId)).thenReturn(playerEntity);
        when(repository.saveAll(anyList())).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<GameSaveRankingSeason> result = updater.saveAll(List.of(raw));

        // Assert
        assertThat(result).containsExactly(model);
        verify(gameSavePlayerRepository).getReferenceById(playerId);
        verify(repository).saveAll(anyList());
        verify(mapper).toModel(entity);
    }

    @Test
    void saveAll_givenEmptyRawList_returnsEmptyList() {
        // Act
        List<GameSaveRankingSeason> result = updater.saveAll(List.of());

        // Assert
        assertThat(result).isEmpty();
        verifyNoInteractions(repository, mapper, gameSavePlayerRepository);
    }

    @Test
    void save_givenRaw_returnsMappedModel() {
        // Arrange
        Timestamp now = Timestamp.from(Instant.now());
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        GameSaveRankingSeasonRaw raw = new GameSaveRankingSeasonRaw(
                id, gameSaveId, 1, playerId, 2, 3, 4, 5, 6, 0.5f, 7, 8, 9,
                now, now
        );
        GameSavePlayerEntity playerEntity = new GameSavePlayerEntity();
        GameSaveRankingSeasonEntity entity = new GameSaveRankingSeasonEntity();
        GameSaveRankingSeason model = mock(GameSaveRankingSeason.class);

        when(gameSavePlayerRepository.getReferenceById(playerId)).thenReturn(playerEntity);
        when(repository.save(any())).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        GameSaveRankingSeason result = updater.save(raw);

        // Assert
        assertThat(result).isEqualTo(model);
        verify(gameSavePlayerRepository).getReferenceById(playerId);
        verify(repository).save(any());
        verify(mapper).toModel(entity);
    }

    @Test
    void save_givenNull_throwsException() {
        // Act & Assert
        assertThatThrownBy(() -> updater.save(null))
                .isInstanceOf(NullPointerException.class);
        verifyNoInteractions(repository, mapper, gameSavePlayerRepository);
    }

}
