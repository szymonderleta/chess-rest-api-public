package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveAwardEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveAward;
import pl.derleta.chess.mapper.game.save.GameSaveAwardMapper;
import pl.derleta.chess.repository.game.save.GameSaveAwardRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameSaveAwardUpdaterImplTest {

    @Mock
    private GameSaveAwardRepository repository;

    @Mock
    private GameSaveAwardMapper mapper;

    @InjectMocks
    private GameSaveAwardUpdaterImpl updater;

    @Test
    void save_null_throwsNullPointerException() {
        // Arrange
        // (no setup)

        // Act
        NullPointerException thrown = assertThrows(
                NullPointerException.class,
                () -> updater.save(null)
        );

        // Assert
        assertEquals("GameSaveAwardEntity cannot be null", thrown.getMessage());
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void save_valid_returnsMappedModel() {
        // Arrange
        var entity = mock(GameSaveAwardEntity.class);
        var model = mock(GameSaveAward.class);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        var result = updater.save(entity);

        // Assert
        assertSame(model, result);
        verify(repository).save(entity);
        verify(mapper).toModel(entity);
        verifyNoMoreInteractions(repository, mapper);
    }

    @Test
    void saveAll_null_throwsNullPointerException() {
        // Arrange
        // (no setup)

        // Act
        NullPointerException thrown = assertThrows(
                NullPointerException.class,
                () -> updater.saveAll(null)
        );

        // Assert
        assertEquals("Collection of GameSaveAwardEntity cannot be null", thrown.getMessage());
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void saveAll_valid_mapsAllAndReturnsList() {
        // Arrange
        var e1 = mock(GameSaveAwardEntity.class);
        var e2 = mock(GameSaveAwardEntity.class);
        var returnedList = List.of(e1, e2);

        var m1 = mock(GameSaveAward.class);
        var m2 = mock(GameSaveAward.class);

        when(repository.saveAll(returnedList)).thenReturn(returnedList);
        when(mapper.toModel(e1)).thenReturn(m1);
        when(mapper.toModel(e2)).thenReturn(m2);

        // Act
        var result = updater.saveAll(returnedList);

        // Assert
        assertEquals(List.of(m1, m2), result);
        verify(repository).saveAll(returnedList);
        verify(mapper).toModel(e1);
        verify(mapper).toModel(e2);
        verifyNoMoreInteractions(repository, mapper);
    }

}
