package pl.derleta.chess.service.raw;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.season.SeasonTournamentEntity;
import pl.derleta.chess.domain.model.season.SeasonTournament;
import pl.derleta.chess.domain.raw.SeasonTournamentRaw;
import pl.derleta.chess.mapper.season.SeasonTournamentMapper;
import pl.derleta.chess.repository.game.save.GameSaveRepository;
import pl.derleta.chess.repository.game.save.GameSaveSeasonRepository;
import pl.derleta.chess.repository.reference.StatusRepository;
import pl.derleta.chess.repository.reference.TournamentRepository;
import pl.derleta.chess.repository.season.SeasonTournamentRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class RawSeasonTournamentUpdaterImplTest {

    @Mock
    private SeasonTournamentRepository repository;
    @Mock
    @SuppressWarnings("unused")
    private GameSaveRepository gameSaveRepository;
    @Mock
    @SuppressWarnings("unused")
    private GameSaveSeasonRepository seasonRepository;
    @Mock
    @SuppressWarnings("unused")
    private TournamentRepository tournamentRepository;
    @Mock
    @SuppressWarnings("unused")
    private StatusRepository statusRepository;
    @Mock
    private SeasonTournamentMapper mapper;

    @InjectMocks
    private RawSeasonTournamentUpdaterImpl updater;

    @Test
    void saveAll_mapsAndSavesEntities_returnsMappedModels() {
        // Arrange
        SeasonTournamentRaw raw = mock(SeasonTournamentRaw.class);
        SeasonTournamentEntity savedEntity = mock(SeasonTournamentEntity.class);
        SeasonTournament model = mock(SeasonTournament.class);

        when(repository.saveAll(anyList())).thenReturn(List.of(savedEntity));
        when(mapper.toModel(savedEntity)).thenReturn(model);

        // Act
        List<SeasonTournament> result = updater.saveAll(List.of(raw));

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).saveAll(anyList());
        verify(mapper).toModel(savedEntity);
    }

    @Test
    void saveAll_withEmptyList_returnsEmptyList() {
        // Act
        List<SeasonTournament> result = updater.saveAll(List.of());

        // Assert
        assertThat(result).isEmpty();
        verify(repository).saveAll(List.of());
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void saveAll_withNull_throwsException() {
        // Act & Assert
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> updater.saveAll(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void save_mapsAndSavesEntity_returnsMappedModel() {
        // Arrange
        SeasonTournamentRaw raw = mock(SeasonTournamentRaw.class);
        SeasonTournamentEntity savedEntity = mock(SeasonTournamentEntity.class);
        SeasonTournament model = mock(SeasonTournament.class);

        when(repository.save(any())).thenReturn(savedEntity);
        when(mapper.toModel(savedEntity)).thenReturn(model);

        // Act
        SeasonTournament result = updater.save(raw);

        // Assert
        assertThat(result).isEqualTo(model);
        verify(repository).save(any());
        verify(mapper).toModel(savedEntity);
    }

    @Test
    void save_withNull_throwsException() {
        // Act & Assert
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> updater.save(null))
                .isInstanceOf(NullPointerException.class);
    }

}
