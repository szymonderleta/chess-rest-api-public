package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import pl.derleta.chess.domain.entity.temp.TempGlobalRankingEntity;
import pl.derleta.chess.domain.entity.game.save.GameSaveRankingGlobalEntity;
import pl.derleta.chess.domain.entity.game.save.GameSavePlayerEntity;
import pl.derleta.chess.domain.model.game.save.GameSavePlayer;
import pl.derleta.chess.domain.model.game.save.GameSaveRankingGlobal;
import pl.derleta.chess.mapper.game.save.GameSavePlayerMapper;
import pl.derleta.chess.mapper.game.save.GameSaveRankingGlobalMapper;
import pl.derleta.chess.repository.game.save.GameSaveRankingGlobalRepository;
import pl.derleta.chess.repository.temp.TempGlobalRankingRepository;
import pl.derleta.chess.util.factory.GameSaveRankingGlobalEntityFactory;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameSaveRankingGlobalUpdaterImplTest {

    @Mock
    private GameSaveRankingGlobalRepository repository;
    @Mock
    private TempGlobalRankingRepository tempGlobalRankingRepository;
    @Mock
    private GameSavePlayerMapper playerMapper;
    @Mock
    private GameSaveRankingGlobalMapper mapper;

    @InjectMocks
    private GameSaveRankingGlobalUpdaterImpl updater;

    private UUID humanId;
    private UUID cpuId;
    private GameSavePlayer humanPlayer;
    private GameSavePlayer cpuPlayer;
    private TempGlobalRankingEntity tempCpu;
    private GameSavePlayerEntity humanEntity;
    private GameSaveRankingGlobalEntity humanRankingEntity;
    private GameSaveRankingGlobalEntity cpuRankingEntity;
    private GameSaveRankingGlobal humanRankingGlobal;

    @BeforeEach
    void setUp() {
        humanId = UUID.randomUUID();
        cpuId = UUID.randomUUID();

        humanPlayer = mock(GameSavePlayer.class);
        cpuPlayer = mock(GameSavePlayer.class);

        when(humanPlayer.id()).thenReturn(humanId);

        tempCpu = mock(TempGlobalRankingEntity.class);

        cpuRankingEntity = mock(GameSaveRankingGlobalEntity.class);
        humanRankingEntity = mock(GameSaveRankingGlobalEntity.class);

        humanRankingGlobal = mock(GameSaveRankingGlobal.class);
        humanEntity = mock(GameSavePlayerEntity.class);
    }

    @MockitoSettings(strictness = Strictness.LENIENT)
    @Test
    void save_validEntity_returnsMappedModel() {
        // Arrange
        GameSaveRankingGlobalEntity entity = mock(GameSaveRankingGlobalEntity.class);
        GameSaveRankingGlobalEntity savedEntity = mock(GameSaveRankingGlobalEntity.class);
        GameSaveRankingGlobal mappedModel = mock(GameSaveRankingGlobal.class);

        when(repository.save(entity)).thenReturn(savedEntity);
        when(mapper.toModel(savedEntity)).thenReturn(mappedModel);

        // Act
        GameSaveRankingGlobal result = updater.save(entity);

        // Assert
        assertThat(result).isEqualTo(mappedModel);
        verify(repository).save(entity);
        verify(mapper).toModel(savedEntity);
    }

    @MockitoSettings(strictness = Strictness.LENIENT)
    @Test
    void saveAll_multipleEntities_returnsMappedModels() {
        // Arrange
        GameSaveRankingGlobalEntity entity1 = mock(GameSaveRankingGlobalEntity.class);
        GameSaveRankingGlobalEntity entity2 = mock(GameSaveRankingGlobalEntity.class);
        List<GameSaveRankingGlobalEntity> entities = List.of(entity1, entity2);

        GameSaveRankingGlobalEntity savedEntity1 = mock(GameSaveRankingGlobalEntity.class);
        GameSaveRankingGlobalEntity savedEntity2 = mock(GameSaveRankingGlobalEntity.class);
        List<GameSaveRankingGlobalEntity> savedEntities = List.of(savedEntity1, savedEntity2);

        GameSaveRankingGlobal model1 = mock(GameSaveRankingGlobal.class);
        GameSaveRankingGlobal model2 = mock(GameSaveRankingGlobal.class);

        when(repository.saveAll(entities)).thenReturn(savedEntities);
        when(mapper.toModel(savedEntity1)).thenReturn(model1);
        when(mapper.toModel(savedEntity2)).thenReturn(model2);

        // Act
        Collection<GameSaveRankingGlobal> result = updater.saveAll(entities);

        // Assert
        assertThat(result).containsExactly(model1, model2);
        verify(repository).saveAll(entities);
        verify(mapper).toModel(savedEntity1);
        verify(mapper).toModel(savedEntity2);
    }

    @MockitoSettings(strictness = Strictness.LENIENT)
    @Test
    void saveAll_emptyCollection_returnsEmptyList() {
        // Arrange
        List<GameSaveRankingGlobalEntity> entities = List.of();
        List<GameSaveRankingGlobalEntity> savedEntities = List.of();

        when(repository.saveAll(entities)).thenReturn(savedEntities);

        // Act
        Collection<GameSaveRankingGlobal> result = updater.saveAll(entities);

        // Assert
        assertThat(result).isEmpty();
        verify(repository).saveAll(entities);
        verifyNoInteractions(mapper);
    }

    @Test
    void createAndReturnHumanGlobalRanking_tempCpuAndHumanPresent_returnsMappedHumanRanking() {
        // Arrange
        when(tempGlobalRankingRepository.findAll()).thenReturn(List.of(tempCpu));
        when(tempCpu.getPlayerId()).thenReturn(2L);
        when(cpuPlayer.id()).thenReturn(cpuId);

        GameSavePlayerEntity cpuEntity = mock(GameSavePlayerEntity.class);
        when(cpuEntity.getId()).thenReturn(cpuId);
        when(cpuRankingEntity.getGameSavePlayer()).thenReturn(cpuEntity);

        try (MockedStatic<GameSaveRankingGlobalEntityFactory> factory = mockStatic(GameSaveRankingGlobalEntityFactory.class)) {
            factory.when(() -> GameSaveRankingGlobalEntityFactory.fromTemp(eq(cpuPlayer), eq(tempCpu), any(), eq(playerMapper)))
                    .thenReturn(cpuRankingEntity);
            factory.when(() -> GameSaveRankingGlobalEntityFactory.forHuman(eq(humanPlayer), any(), anyInt(), eq(playerMapper)))
                    .thenReturn(humanRankingEntity);

            List<GameSaveRankingGlobalEntity> savedEntities = List.of(cpuRankingEntity, humanRankingEntity);
            when(repository.saveAll(anyList())).thenReturn(savedEntities);
            when(humanRankingEntity.getGameSavePlayer()).thenReturn(humanEntity);
            when(humanEntity.getId()).thenReturn(humanId);
            when(mapper.toModel(humanRankingEntity)).thenReturn(humanRankingGlobal);

            // Act
            GameSaveRankingGlobal result = updater.createAndReturnHumanGlobalRanking(List.of(humanPlayer, cpuPlayer), humanId);

            // Assert
            assertThat(result).isEqualTo(humanRankingGlobal);
            verify(repository).saveAll(anyList());
            verify(mapper).toModel(humanRankingEntity);
        }
    }

    @Test
    void createAndReturnHumanGlobalRanking_humanNotFound_shouldThrow() {
        // Arrange
        when(tempGlobalRankingRepository.findAll()).thenReturn(List.of(tempCpu));
        when(tempCpu.getPlayerId()).thenReturn(2L);
        when(cpuPlayer.id()).thenReturn(cpuId);

        try (MockedStatic<GameSaveRankingGlobalEntityFactory> factory = mockStatic(GameSaveRankingGlobalEntityFactory.class)) {
            factory.when(() -> GameSaveRankingGlobalEntityFactory.fromTemp(eq(cpuPlayer), eq(tempCpu), any(), eq(playerMapper)))
                    .thenReturn(cpuRankingEntity);

            // cpuRankingEntity.getGameSavePlayer().getId() != humanId
            GameSavePlayerEntity notHumanEntity = mock(GameSavePlayerEntity.class);
            when(cpuRankingEntity.getGameSavePlayer()).thenReturn(notHumanEntity);
            when(notHumanEntity.getId()).thenReturn(UUID.randomUUID());

            List<GameSaveRankingGlobalEntity> savedEntities = List.of(cpuRankingEntity);
            when(repository.saveAll(anyList())).thenReturn(savedEntities);

            // Act & Assert
            assertThrows(NoSuchElementException.class, () ->
                    updater.createAndReturnHumanGlobalRanking(List.of(humanPlayer, cpuPlayer), humanId)
            );
        }
    }

    @Test
    void createAndReturnHumanGlobalRanking_tempRankingEmpty_shouldStillReturnHuman() {
        // Arrange
        when(tempGlobalRankingRepository.findAll()).thenReturn(Collections.emptyList());

        try (MockedStatic<GameSaveRankingGlobalEntityFactory> factory = mockStatic(GameSaveRankingGlobalEntityFactory.class)) {
            factory.when(() -> GameSaveRankingGlobalEntityFactory.forHuman(eq(humanPlayer), any(), anyInt(), eq(playerMapper)))
                    .thenReturn(humanRankingEntity);

            List<GameSaveRankingGlobalEntity> savedEntities = List.of(humanRankingEntity);
            when(repository.saveAll(anyList())).thenReturn(savedEntities);
            when(humanRankingEntity.getGameSavePlayer()).thenReturn(humanEntity);
            when(humanEntity.getId()).thenReturn(humanId);
            when(mapper.toModel(humanRankingEntity)).thenReturn(humanRankingGlobal);

            // Act
            GameSaveRankingGlobal result = updater.createAndReturnHumanGlobalRanking(List.of(humanPlayer), humanId);

            // Assert
            assertThat(result).isEqualTo(humanRankingGlobal);
        }
    }

}
