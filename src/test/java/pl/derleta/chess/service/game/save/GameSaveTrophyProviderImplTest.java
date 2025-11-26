package pl.derleta.chess.service.game.save;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.game.save.GameSaveTrophyEntity;
import pl.derleta.chess.domain.model.game.save.GameSaveTrophy;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.factory.TrophyTestFactory;
import pl.derleta.chess.mapper.game.save.GameSaveTrophyMapper;
import pl.derleta.chess.repository.game.save.GameSaveTrophyRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static pl.derleta.chess.exceptions.InvalidQueryParameterException.NULL_GAME_SAVE_ID;


@ExtendWith(MockitoExtension.class)
class GameSaveTrophyProviderImplTest {

    @Mock
    private GameSaveTrophyRepository repository;

    @Mock
    private GameSaveTrophyMapper mapper;

    @InjectMocks
    private GameSaveTrophyProviderImpl provider;

    private UUID gameSaveId;
    private GameSaveTrophyEntity entity;
    private GameSaveTrophy model;

    @BeforeEach
    void setUp() {
        UUID id = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        gameSaveId = UUID.randomUUID();

        entity = TrophyTestFactory.createGameSaveTrophyEntity(id, gameSaveId, seasonId);
        model = TrophyTestFactory.createGameSaveTrophy(id, gameSaveId, seasonId);
    }

    @Test
    void findByGameSaveId_dataExist_shouldReturnMappedList() {
        // Arrange
        when(repository.findByGameSaveId(gameSaveId))
                .thenReturn(List.of(entity));
        when(mapper.toModel(any(GameSaveTrophyEntity.class)))
                .thenReturn(model);

        // Act
        List<GameSaveTrophy> result = provider.findByGameSaveId(gameSaveId);

        // Assert
        assertThat(result)
                .isNotEmpty()
                .hasSize(1)
                .first()
                .satisfies(trophy -> {
                    assertThat(trophy.id()).isEqualTo(entity.getId());
                    assertThat(trophy.gameSaveId()).isEqualTo(entity.getGameSaveId());
                    assertThat(trophy.trophy().id()).isEqualTo(entity.getTrophy().getId());
                    assertThat(trophy.bestPlace()).isEqualTo(entity.getBestPlace());
                    assertThat(trophy.times()).isEqualTo(entity.getTimes());
                    assertThat(trophy.firstSeason().id()).isEqualTo(entity.getFirstSeason().getId());
                    assertThat(trophy.firstSeason().name()).isEqualTo(entity.getFirstSeason().getName());
                    assertThat(trophy.createdAt().getTime())
                            .isCloseTo(entity.getCreatedAt().getTime(), within(1000L));
                    assertThat(trophy.updatedAt().getTime())
                            .isCloseTo(entity.getUpdatedAt().getTime(), within(1000L));
                });
    }

    @Test
    void findByGameSaveId_noDataExist_shouldReturnEmptyList() {
        // Arrange
        when(repository.findByGameSaveId(gameSaveId))
                .thenReturn(List.of());

        // Act
        List<GameSaveTrophy> result = provider.findByGameSaveId(gameSaveId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void findByGameSaveId_gameSaveIdIsNull_shouldThrowException() {
        // Act & Assert
        InvalidQueryParameterException exception = assertThrows(InvalidQueryParameterException.class,
                () -> provider.findByGameSaveId(null));

        assertThat(exception).hasMessage(NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, mapper);
    }

    // Java
    @Test
    void findUniqueByGameSaveId_dataExist_shouldReturnMappedList() {
        // Arrange
        when(repository.findGoldsByGameSaveId(gameSaveId))
                .thenReturn(List.of(entity));
        when(mapper.toModel(any(GameSaveTrophyEntity.class)))
                .thenReturn(model);

        // Act
        List<GameSaveTrophy> result = provider.findUniqueByGameSaveId(gameSaveId);

        // Assert
        assertThat(result)
                .isNotEmpty()
                .hasSize(1)
                .first()
                .satisfies(trophy -> {
                    assertThat(trophy.id()).isEqualTo(entity.getId());
                    assertThat(trophy.gameSaveId()).isEqualTo(entity.getGameSaveId());
                    assertThat(trophy.trophy().id()).isEqualTo(entity.getTrophy().getId());
                });
    }

    @Test
    void findUniqueByGameSaveId_noDataExist_shouldReturnEmptyList() {
        // Arrange
        when(repository.findGoldsByGameSaveId(gameSaveId))
                .thenReturn(List.of());

        // Act
        List<GameSaveTrophy> result = provider.findUniqueByGameSaveId(gameSaveId);

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void findUniqueByGameSaveId_gameSaveIdIsNull_shouldThrowException() {
        // Act & Assert
        InvalidQueryParameterException exception = assertThrows(InvalidQueryParameterException.class,
                () -> provider.findUniqueByGameSaveId(null));

        assertThat(exception).hasMessage(NULL_GAME_SAVE_ID);
        verifyNoInteractions(repository, mapper);
    }


    @Test
    void findByGameSaveIdAndSeasonTournamentId_validParameters_entityExists_shouldReturnMappedModel() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonTournamentId = UUID.randomUUID();
        GameSaveTrophyEntity entity = TrophyTestFactory.createGameSaveTrophyEntity(UUID.randomUUID(), gameSaveId, seasonTournamentId);
        GameSaveTrophy model = TrophyTestFactory.createGameSaveTrophy(entity.getId(), gameSaveId, seasonTournamentId);

        when(repository.findByGameSaveIdAndSeasonTournamentId(gameSaveId, seasonTournamentId))
                .thenReturn(Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        GameSaveTrophy result = provider.findByGameSaveIdAndSeasonTournamentId(gameSaveId, seasonTournamentId);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(entity.getId());
        assertThat(result.gameSaveId()).isEqualTo(gameSaveId);
    }

    @Test
    void findByGameSaveIdAndSeasonTournamentId_validParameters_entityNotExists_shouldReturnNull() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonTournamentId = UUID.randomUUID();

        when(repository.findByGameSaveIdAndSeasonTournamentId(gameSaveId, seasonTournamentId))
                .thenReturn(Optional.empty());

        // Act
        GameSaveTrophy result = provider.findByGameSaveIdAndSeasonTournamentId(gameSaveId, seasonTournamentId);

        // Assert
        assertThat(result).isNull();
    }

    @Test
    void findByGameSaveIdAndSeasonTournamentId_nullGameSaveId_shouldThrowException() {
        // Arrange
        UUID seasonTournamentId = UUID.randomUUID();

        // Act & Assert
        assertThrows(InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndSeasonTournamentId(null, seasonTournamentId));
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findByGameSaveIdAndSeasonTournamentId_nullSeasonTournamentId_shouldThrowException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThrows(InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndSeasonTournamentId(gameSaveId, null));
        verifyNoInteractions(repository, mapper);
    }

    @Test
    void findByGameSaveIdAndSeasonTournamentId_bothParametersNull_shouldThrowException() {
        // Act & Assert
        assertThrows(InvalidQueryParameterException.class,
                () -> provider.findByGameSaveIdAndSeasonTournamentId(null, null));
        verifyNoInteractions(repository, mapper);
    }

}
