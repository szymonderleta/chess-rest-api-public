package pl.derleta.chess.step.service.provider.reference;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.reference.ChessTitle;
import pl.derleta.chess.service.reference.ChessTitleProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class ChessTitleProcessProviderTest {

    @Mock
    private ChessTitleProvider provider;

    @InjectMocks
    private ChessTitleProcessProvider processorProvider;

    @Test
    void getDataForProcessor_providerReturnsEmptyList_emptyListReturned() {
        // Arrange
        when(provider.getAll()).thenReturn(List.of());

        // Act
        StepDataResult<? extends ModelData> result = processorProvider.getDataForProcessor(UUID.randomUUID());

        // Assert
        assertThat(result.getList()).isEmpty();
        verify(provider).getAll();
    }

    @Test
    void getDataForProcessor_providerReturnsSingleItem_singleItemReturned() {
        // Arrange
        ChessTitle singleTitle = mock(ChessTitle.class);
        when(provider.getAll()).thenReturn(List.of(singleTitle));

        // Act
        StepDataResult<? extends ModelData> result = processorProvider.getDataForProcessor(UUID.randomUUID());

        // Assert
        assertThat(result.getSingle()).isNotNull();
        assertThat(result.getSingle()).isSameAs(singleTitle);
        verify(provider).getAll();
    }

    @Test
    void getDataForProcessor_providerReturnsMultipleItems_listReturned() {
        // Arrange
        ChessTitle title1 = mock(ChessTitle.class);
        ChessTitle title2 = mock(ChessTitle.class);
        when(provider.getAll()).thenReturn(List.of(title1, title2));

        // Act
        StepDataResult<? extends ModelData> result = processorProvider.getDataForProcessor(UUID.randomUUID());

        // Assert
        assertThat(result.getList()).hasSize(2);
        assertThat(result.getList().get(0)).isSameAs(title1);
        assertThat(result.getList().get(1)).isSameAs(title2);
        verify(provider).getAll();
    }
}
