package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import pl.derleta.chess.domain.entity.game.save.GameSaveChessTitleEntity;
import pl.derleta.chess.domain.entity.temp.TempChessTitleEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveChessTitle;
import pl.derleta.chess.mapper.game.save.GameSaveChessTitleMapper;
import pl.derleta.chess.repository.game.save.GameSaveChessTitleRepository;
import pl.derleta.chess.repository.temp.TempChessTitleRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


class GameSaveChessTitleUpdaterImplTest {

    @Mock
    private GameSaveChessTitleRepository repository;
    @Mock
    private GameSaveChessTitleMapper mapper;
    @Mock
    private TempChessTitleRepository tempChessTitleRepository;

    @InjectMocks
    private GameSaveChessTitleUpdaterImpl updater;

    private GameSaveChessTitleEntity entity;
    private GameSaveChessTitle model;
    private UUID gameSaveId;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        gameSaveId = UUID.randomUUID();
        entity = mock(GameSaveChessTitleEntity.class);
        model = mock(GameSaveChessTitle.class);
    }

    @Test
    void create_shouldReturnFalse_whenNoTempTitles() {
        // Arrange
        when(tempChessTitleRepository.findAll()).thenReturn(List.of());

        // Act
        boolean result = updater.create(gameSaveId);

        // Assert
        assertThat(result).isFalse();
        verify(repository).saveAll(List.of());
    }

    @Test
    void create_shouldReturnFalse_whenSaveAllReturnsEmpty() {
        // Arrange
        TempChessTitleEntity temp = new TempChessTitleEntity();
        when(tempChessTitleRepository.findAll()).thenReturn(List.of(temp));
        when(repository.saveAll(any())).thenReturn(List.of());

        // Act
        boolean result = updater.create(gameSaveId);

        // Assert
        assertThat(result).isFalse();
        verify(repository).saveAll(any());
    }

    @Test
    void create_shouldReturnTrue_whenSaveAllReturnsEntities() {
        // Arrange
        UUID tempId = UUID.randomUUID();
        TempChessTitleEntity temp = new TempChessTitleEntity();
        temp.setId(tempId);
        temp.setPlayerId(2L);
        GameSaveChessTitleEntity saved = new GameSaveChessTitleEntity();
        saved.setId(tempId);

        when(tempChessTitleRepository.findAll()).thenReturn(List.of(temp));
        when(repository.saveAll(any())).thenReturn(List.of(saved));

        // Act
        boolean result = updater.create(gameSaveId);

        // Assert
        assertThat(result).isTrue();
        verify(repository).saveAll(any());
    }

    @Test
    void save_givenEntity_returnsMappedModel() {
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        GameSaveChessTitle result = updater.save(entity);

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
        List<GameSaveChessTitleEntity> entities = List.of(entity);
        when(repository.saveAll(entities)).thenReturn(entities);
        when(mapper.toModel(entity)).thenReturn(model);

        Collection<GameSaveChessTitle> result = updater.saveAll(entities);

        assertThat(result).containsExactly(model);
        verify(repository).saveAll(entities);
        verify(mapper).toModel(entity);
    }

    @Test
    void saveAll_givenEmptyList_returnsEmptyList() {
        Collection<GameSaveChessTitle> result = updater.saveAll(List.of());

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
