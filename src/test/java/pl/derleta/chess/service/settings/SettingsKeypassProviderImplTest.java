package pl.derleta.chess.service.settings;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.settings.SettingsKeypassEntity;
import pl.derleta.chess.domain.model.settings.SettingsKeypass;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.settings.SettingsKeypassMapper;
import pl.derleta.chess.repository.settings.SettingsKeypassRepository;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class SettingsKeypassProviderImplTest {

    @Mock
    private SettingsKeypassRepository repository;

    @Mock
    private SettingsKeypassMapper mapper;

    @InjectMocks
    private SettingsKeypassProviderImpl provider;


    @Test
    void shouldThrowException_whenGameSaveIdIsNull() {
        assertThatThrownBy(() -> provider.findByGameSaveId(null))
                .isInstanceOf(InvalidQueryParameterException.class);
    }

    @Test
    void shouldReturnMappedList_whenEntitiesExist() {
        UUID gameSaveId = UUID.randomUUID();
        SettingsKeypassEntity entity = mock(SettingsKeypassEntity.class);
        SettingsKeypass model = mock(SettingsKeypass.class);

        when(repository.findByGameSaveId(gameSaveId)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        List<SettingsKeypass> result = provider.findByGameSaveId(gameSaveId);

        assertThat(result).containsExactly(model);
        verify(repository).findByGameSaveId(gameSaveId);
        verify(mapper).toModel(entity);
    }

    @Test
    void shouldReturnEmptyList_whenNoEntities() {
        UUID gameSaveId = UUID.randomUUID();
        when(repository.findByGameSaveId(gameSaveId)).thenReturn(List.of());

        List<SettingsKeypass> result = provider.findByGameSaveId(gameSaveId);

        assertThat(result).isEmpty();
        verify(repository).findByGameSaveId(gameSaveId);
        verifyNoInteractions(mapper);
    }

}
