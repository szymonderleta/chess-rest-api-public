package pl.derleta.chess.service.view;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.view.VNationalityCountEntity;
import pl.derleta.chess.domain.model.view.VNationalityCount;
import pl.derleta.chess.mapper.view.VNationalityCountMapper;
import pl.derleta.chess.repository.view.VNationalityCountRepository;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class VNationalityCountProviderImplTest {

    @Mock
    private VNationalityCountRepository repository;

    @Mock
    private VNationalityCountMapper mapper;

    @InjectMocks
    private VNationalityCountProviderImpl provider;

    @Test
    void countForGameSaveId_givenValidId_returnsMappedResults() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        VNationalityCountEntity entity = mock(VNationalityCountEntity.class);
        VNationalityCount model = mock(VNationalityCount.class);

        when(repository.countForGameSaveId(gameSaveId)).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(model);

        // Act
        List<VNationalityCount> result = provider.countForGameSaveId(gameSaveId);

        // Assert
        assertThat(result).containsExactly(model);
        verify(repository).countForGameSaveId(gameSaveId);
        verify(mapper).toModel(entity);
    }

    @Test
    void countForGameSaveId_givenNullId_throwsException() {
        // Arrange

        // Act & Assert
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> provider.countForGameSaveId(null))
                .isInstanceOf(pl.derleta.chess.exceptions.InvalidQueryParameterException.class);
        verifyNoInteractions(repository);
        verifyNoInteractions(mapper);
    }

}
