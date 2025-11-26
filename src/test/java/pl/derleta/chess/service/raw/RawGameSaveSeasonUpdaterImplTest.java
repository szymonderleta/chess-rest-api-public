package pl.derleta.chess.service.raw;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveSeasonEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveSeason;
import pl.derleta.chess.domain.model.reference.Status;
import pl.derleta.chess.domain.raw.GameSaveSeasonRaw;
import pl.derleta.chess.mapper.game.save.GameSaveSeasonMapper;
import pl.derleta.chess.repository.game.save.GameSaveRepository;
import pl.derleta.chess.repository.game.save.GameSaveSeasonRepository;
import pl.derleta.chess.repository.reference.RankingRepository;
import pl.derleta.chess.repository.reference.StatusRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class RawGameSaveSeasonUpdaterImplTest {

    @Mock
    private GameSaveSeasonRepository repository;

    @Mock
    private GameSaveSeasonMapper mapper;

    @Mock
    @SuppressWarnings("unused")
    private GameSaveRepository gameSaveRepository;

    @Mock
    @SuppressWarnings("unused")
    private StatusRepository statusRepository;

    @Mock
    @SuppressWarnings("unused")
    private RankingRepository rankingRepository;

    @InjectMocks
    private RawGameSaveSeasonUpdaterImpl service;

    @Test
    void save_shouldReturnMappedModel() {
        // Arrange
        GameSaveSeasonRaw raw = mock(GameSaveSeasonRaw.class);
        Status status = mock(Status.class);
        when(status.id()).thenReturn(1);
        when(raw.status()).thenReturn(status);

        GameSaveSeasonEntity savedEntity = new GameSaveSeasonEntity();
        GameSaveSeason model = mock(GameSaveSeason.class);

        when(repository.save(any())).thenReturn(savedEntity);
        when(mapper.toModel(savedEntity)).thenReturn(model);

        // Act
        GameSaveSeason result = service.save(raw);

        // Assert
        assertEquals(model, result);
        verify(repository).save(any());
        verify(mapper).toModel(savedEntity);
    }

    @Test
    void saveAll_shouldReturnMappedModels() {
        // Arrange
        GameSaveSeasonRaw raw1 = mock(GameSaveSeasonRaw.class);
        GameSaveSeasonRaw raw2 = mock(GameSaveSeasonRaw.class);
        Status status = mock(Status.class);
        when(status.id()).thenReturn(1);
        when(raw1.status()).thenReturn(status);
        when(raw2.status()).thenReturn(status);
        GameSaveSeasonEntity entity1 = new GameSaveSeasonEntity();
        GameSaveSeasonEntity entity2 = new GameSaveSeasonEntity();
        GameSaveSeason model1 = mock(GameSaveSeason.class);
        GameSaveSeason model2 = mock(GameSaveSeason.class);

        List<GameSaveSeasonRaw> rawList = List.of(raw1, raw2);
        List<GameSaveSeasonEntity> savedEntities = List.of(entity1, entity2);

        when(repository.saveAll(any())).thenReturn(savedEntities);
        when(mapper.toModel(entity1)).thenReturn(model1);
        when(mapper.toModel(entity2)).thenReturn(model2);

        // Act
        List<GameSaveSeason> result = service.saveAll(rawList);

        // Assert
        assertEquals(List.of(model1, model2), result);
        verify(repository).saveAll(any());
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }

    @Test
    void saveAll_shouldReturnEmptyListForNullOrEmptyInput() {
        // Act & Assert
        assertTrue(service.saveAll(null).isEmpty());
        assertTrue(service.saveAll(List.of()).isEmpty());
    }
}
