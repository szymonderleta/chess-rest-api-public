package pl.derleta.chess.service.settings;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.settings.SettingsSoundEntity;
import pl.derleta.chess.domain.model.settings.SettingsSound;
import pl.derleta.chess.exceptions.InvalidQueryParameterException;
import pl.derleta.chess.mapper.settings.SettingsSoundMapper;
import pl.derleta.chess.repository.settings.SettingsSoundRepository;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class SettingsSoundProviderImplTest {

    @Mock
    private SettingsSoundRepository repository;

    @Mock
    private SettingsSoundMapper mapper;

    @InjectMocks
    private SettingsSoundProviderImpl provider;

    @Test
    void shouldThrowException_whenGameSaveIdIsNull() {
        assertThatThrownBy(() -> provider.findById(null))
                .isInstanceOf(InvalidQueryParameterException.class);
    }

    @Test
    void shouldThrowNullPointerException_whenEntityNotFound() {
        UUID gameSaveId = UUID.randomUUID();
        when(repository.findById(gameSaveId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> provider.findById(gameSaveId))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldReturnMappedModel_whenEntityExists() {
        UUID gameSaveId = UUID.randomUUID();
        SettingsSoundEntity entity = mock(SettingsSoundEntity.class);
        SettingsSound model = mock(SettingsSound.class);

        when(repository.findById(gameSaveId)).thenReturn(Optional.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        SettingsSound result = provider.findById(gameSaveId);

        assertThat(result).isEqualTo(model);
        verify(repository).findById(gameSaveId);
        verify(mapper).toModel(entity);
    }

}
