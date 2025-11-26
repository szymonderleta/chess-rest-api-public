package pl.derleta.chess.service.raw;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.season.SeasonGroupPlayerEntity;
import pl.derleta.chess.domain.entity.season.SeasonPhaseGroupEntity;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.model.season.SeasonGroupPlayer;
import pl.derleta.chess.domain.raw.SeasonGroupPlayerRaw;
import pl.derleta.chess.mapper.season.SeasonGroupPlayerMapper;
import pl.derleta.chess.repository.season.SeasonGroupPlayerRepository;
import pl.derleta.chess.repository.season.SeasonPhaseGroupRepository;
import pl.derleta.chess.repository.game.save.GameSavePlayerRepository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class RawSeasonGroupPlayerUpdaterImplTest {

    @Mock
    private SeasonGroupPlayerRepository repository;
    @Mock
    private SeasonGroupPlayerMapper mapper;
    @Mock
    private SeasonPhaseGroupRepository seasonPhaseGroupRepository;
    @Mock
    private GameSavePlayerRepository gameSavePlayerRepository;

    @InjectMocks
    private RawSeasonGroupPlayerUpdaterImpl updater;

    @Test
    void save_givenRaw_returnsMappedModel() {
        // Arrange
        UUID id = UUID.randomUUID();
        UUID groupId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Timestamp now = Timestamp.from(Instant.now());
        SeasonGroupPlayerRaw raw = new SeasonGroupPlayerRaw(
                id, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                groupId, playerId, 123L, 1, 2, 3, 4, 5, 6, 7, now, now
        );
        SeasonPhaseGroupEntity groupEntity = mock(SeasonPhaseGroupEntity.class);
        GameSavePlayerEntity playerEntity = new GameSavePlayerEntity();
        SeasonGroupPlayerEntity entity = new SeasonGroupPlayerEntity();
        SeasonGroupPlayer model = mock(SeasonGroupPlayer.class);

        when(seasonPhaseGroupRepository.getReferenceById(groupId)).thenReturn(groupEntity);
        when(gameSavePlayerRepository.getReferenceById(playerId)).thenReturn(playerEntity);
        when(repository.save(any())).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        SeasonGroupPlayer result = updater.save(raw);

        // Assert
        assertThat(result).isEqualTo(model);
        verify(seasonPhaseGroupRepository).getReferenceById(groupId);
        verify(gameSavePlayerRepository).getReferenceById(playerId);
        verify(repository).save(any());
        verify(mapper).toModel(entity);
    }

    @Test
    void saveAll_givenRawList_returnsMappedModels() {
        // Arrange
        UUID id = UUID.randomUUID();
        UUID groupId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        Timestamp now = Timestamp.from(Instant.now());
        SeasonGroupPlayerRaw raw = new SeasonGroupPlayerRaw(
                id, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                groupId, playerId, 123L, 1, 2, 3, 4, 5, 6, 7, now, now
        );
        SeasonPhaseGroupEntity groupEntity = mock(SeasonPhaseGroupEntity.class);
        GameSavePlayerEntity playerEntity = new GameSavePlayerEntity();
        SeasonGroupPlayerEntity entity = new SeasonGroupPlayerEntity();
        SeasonGroupPlayer model = mock(SeasonGroupPlayer.class);

        when(seasonPhaseGroupRepository.getReferenceById(groupId)).thenReturn(groupEntity);
        when(gameSavePlayerRepository.getReferenceById(playerId)).thenReturn(playerEntity);
        when(repository.saveAll(anyList())).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<SeasonGroupPlayer> result = updater.saveAll(List.of(raw));

        // Assert
        assertThat(result).containsExactly(model);
        verify(seasonPhaseGroupRepository).getReferenceById(groupId);
        verify(gameSavePlayerRepository).getReferenceById(playerId);
        verify(repository).saveAll(anyList());
        verify(mapper).toModel(entity);
    }

    @Test
    void saveAll_givenEmptyRawList_returnsEmptyList() {
        // Act
        List<SeasonGroupPlayer> result = updater.saveAll(List.of());

        // Assert
        assertThat(result).isEmpty();
        verifyNoInteractions(repository, mapper, seasonPhaseGroupRepository, gameSavePlayerRepository);
    }

    @Test
    void save_givenNull_throwsException() {
        // Act & Assert
        assertThatThrownBy(() -> updater.save(null))
                .isInstanceOf(NullPointerException.class);
        verifyNoInteractions(repository, mapper, seasonPhaseGroupRepository, gameSavePlayerRepository);
    }

}
