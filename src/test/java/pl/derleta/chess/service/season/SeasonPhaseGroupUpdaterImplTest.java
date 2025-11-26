package pl.derleta.chess.service.season;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import pl.derleta.chess.domain.entity.season.SeasonPhaseGroupEntity;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.mapper.season.SeasonPhaseGroupMapper;
import pl.derleta.chess.repository.season.SeasonPhaseGroupRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


class SeasonPhaseGroupUpdaterImplTest {

    @Mock
    private SeasonPhaseGroupRepository repository;
    @Mock
    private SeasonPhaseGroupMapper mapper;
    @InjectMocks
    private SeasonPhaseGroupUpdaterImpl updater;

    private SeasonPhaseGroupEntity entity;
    private SeasonPhaseGroup model;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        entity = mock(SeasonPhaseGroupEntity.class);
        model = mock(SeasonPhaseGroup.class);
    }

    @Test
    void save_givenEntity_returnsMappedModel() {
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toModel(entity)).thenReturn(model);

        SeasonPhaseGroup result = updater.save(entity);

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
        List<SeasonPhaseGroupEntity> entities = List.of(entity);
        when(repository.saveAll(entities)).thenReturn(entities);
        when(mapper.toModel(entity)).thenReturn(model);

        List<SeasonPhaseGroup> result = updater.saveAll(entities);

        assertThat(result).containsExactly(model);
        verify(repository).saveAll(entities);
        verify(mapper).toModel(entity);
    }

    @Test
    void saveAll_givenEmptyList_returnsEmptyList() {
        List<SeasonPhaseGroup> result = updater.saveAll(List.of());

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
