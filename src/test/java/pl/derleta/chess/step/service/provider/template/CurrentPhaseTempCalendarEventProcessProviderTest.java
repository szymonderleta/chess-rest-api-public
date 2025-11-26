package pl.derleta.chess.step.service.provider.template;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.temp.TempCalendarEvent;
import pl.derleta.chess.service.temp.TempCalendarEventProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CurrentPhaseTempCalendarEventProcessProviderTest {

    @Mock
    private TempCalendarEventProvider provider;

    @InjectMocks
    private CurrentPhaseTempCalendarEventProcessProvider dataProvider;

    @Test
    void getDataForProcessor_noArgs_throwsUnsupportedOperationException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> dataProvider.getDataForProcessor(gameSaveId))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("This method is not supported for this provider");
        verifyNoInteractions(provider);
    }

    @Test
    @SuppressWarnings("unchecked")
    void getDataForProcessor_validArgs_returnsStepDataResultWithList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        UUID phaseId = UUID.randomUUID();

        GameSave gameSave = mock(GameSave.class);
        when(gameSave.tournamentId()).thenReturn(tournamentId);
        when(gameSave.phaseId()).thenReturn(phaseId);

        List<TempCalendarEvent> items = List.of(mock(TempCalendarEvent.class), mock(TempCalendarEvent.class));
        when(provider.findByParams(tournamentId, phaseId)).thenReturn(items);

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(gameSave);

            // Act
            StepDataResult<? extends ModelData> result = dataProvider.getDataForProcessor(gameSaveId, gameSave);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.isList()).isTrue();
            assertThat((List<TempCalendarEvent>) result.getList()).containsExactlyElementsOf(items);
            verify(provider).findByParams(tournamentId, phaseId);
        }
    }

    @Test
    void getDataForProcessor_providerReturnsEmpty_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        UUID phaseId = UUID.randomUUID();

        GameSave gameSave = mock(GameSave.class);
        when(gameSave.tournamentId()).thenReturn(tournamentId);
        when(gameSave.phaseId()).thenReturn(phaseId);

        when(provider.findByParams(tournamentId, phaseId)).thenReturn(List.of());

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(gameSave);

            // Act
            StepDataResult<? extends ModelData> result = dataProvider.getDataForProcessor(gameSaveId, gameSave);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.isList()).isTrue();
            assertThat(result.getList()).isEmpty();
            verify(provider).findByParams(tournamentId, phaseId);
        }
    }

    @Test
    void getDataForProcessor_providerReturnsNull_returnsNullList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        UUID phaseId = UUID.randomUUID();

        GameSave gameSave = mock(GameSave.class);
        when(gameSave.tournamentId()).thenReturn(tournamentId);
        when(gameSave.phaseId()).thenReturn(phaseId);

        when(provider.findByParams(tournamentId, phaseId)).thenReturn(null);

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(gameSave);

            // Act
            StepDataResult<? extends ModelData> result = dataProvider.getDataForProcessor(gameSaveId, gameSave);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getList()).isNull();
            verify(provider).findByParams(tournamentId, phaseId);
        }
    }

    @Test
    void getDataForProcessor_invalidArgs_throwsIllegalArgumentException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> dataProvider.getDataForProcessor(gameSaveId, "not a GameSave"))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(provider);
    }

    @Test
    void getDataForProcessor_utilThrowsException_propagates() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        Object[] args = new Object[]{null};

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(args))
                    .thenThrow(new IllegalStateException("Util error"));

            // Act & Assert
            assertThatThrownBy(() -> dataProvider.getDataForProcessor(gameSaveId, args))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Util error");
            verifyNoInteractions(provider);
        }
    }

    @Test
    void getDataForProcessor_providerThrowsException_propagates() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID tournamentId = UUID.randomUUID();
        UUID phaseId = UUID.randomUUID();

        GameSave gameSave = mock(GameSave.class);
        when(gameSave.tournamentId()).thenReturn(tournamentId);
        when(gameSave.phaseId()).thenReturn(phaseId);

        RuntimeException ex = new RuntimeException("Provider failure");
        when(provider.findByParams(tournamentId, phaseId)).thenThrow(ex);

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(gameSave);

            // Act & Assert
            assertThatThrownBy(() -> dataProvider.getDataForProcessor(gameSaveId, gameSave))
                    .isSameAs(ex);
            verify(provider).findByParams(tournamentId, phaseId);
        }
    }
}
