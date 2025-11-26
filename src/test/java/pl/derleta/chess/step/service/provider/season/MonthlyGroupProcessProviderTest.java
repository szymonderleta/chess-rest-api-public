package pl.derleta.chess.step.service.provider.season;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.game.save.GameSave;
import pl.derleta.chess.domain.model.season.SeasonPhaseGroup;
import pl.derleta.chess.service.season.SeasonPhaseGroupProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;
import pl.derleta.chess.step.base.util.DataForProcessorUtil;

import java.time.Month;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class MonthlyGroupProcessProviderTest {

    @Mock
    private SeasonPhaseGroupProvider provider;

    @InjectMocks
    private MonthlyGroupProcessProvider dataProvider;

    @Test
    @SuppressWarnings("unchecked")
    void getDataForProcessor_validArgs_returnsStepDataResultWithList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.gameStepMonth()).thenReturn(Month.JANUARY);
        when(gameSave.seasonId()).thenReturn(seasonId);


        SeasonPhaseGroup group = mock(SeasonPhaseGroup.class);
        when(provider.findGroupsStartsInMonth(gameSaveId, seasonId, Month.JANUARY)).thenReturn(List.of(group));

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(gameSave);

            // Act
            StepDataResult<? extends ModelData> result = dataProvider.getDataForProcessor(gameSaveId, gameSave);

            // Assert
            assertThat(result).isNotNull();
            assertThat((List<SeasonPhaseGroup>) result.getList()).containsExactly(group);
            verify(provider).findGroupsStartsInMonth(gameSaveId, seasonId, Month.JANUARY);
        }
    }

    @Test
    void getDataForProcessor_providerReturnsEmpty_returnsEmptyList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.gameStepMonth()).thenReturn(Month.FEBRUARY);
        when(gameSave.seasonId()).thenReturn(seasonId);

        when(provider.findGroupsStartsInMonth(gameSaveId, seasonId, Month.FEBRUARY)).thenReturn(List.of());

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(gameSave);

            // Act
            StepDataResult<? extends ModelData> result = dataProvider.getDataForProcessor(gameSaveId, gameSave);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getList()).isEmpty();
            verify(provider).findGroupsStartsInMonth(gameSaveId, seasonId, Month.FEBRUARY);
        }
    }

    @Test
    void getDataForProcessor_providerReturnsNull_returnsNullList() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        UUID seasonId = UUID.randomUUID();
        GameSave gameSave = mock(GameSave.class);
        when(gameSave.gameStepMonth()).thenReturn(Month.MARCH);
        when(gameSave.seasonId()).thenReturn(seasonId);

        when(provider.findGroupsStartsInMonth(gameSaveId, seasonId, Month.MARCH)).thenReturn(null);

        try (MockedStatic<DataForProcessorUtil> util = mockStatic(DataForProcessorUtil.class)) {
            util.when(() -> DataForProcessorUtil.extractSingleGameSaveArg(any())).thenReturn(gameSave);

            // Act
            StepDataResult<? extends ModelData> result = dataProvider.getDataForProcessor(gameSaveId, gameSave);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.getList()).isNull();
            verify(provider).findGroupsStartsInMonth(gameSaveId, seasonId, Month.MARCH);
        }
    }

    @Test
    void getDataForProcessor_invalidArgs_throwsException() {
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
        // Mock static util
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
    void getDataForProcessor_noArgMethod_throwsUnsupportedOperationException() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();

        // Act & Assert
        assertThatThrownBy(() -> dataProvider.getDataForProcessor(gameSaveId))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessage("This method is not supported for this provider");
        verifyNoInteractions(provider);
    }

}
