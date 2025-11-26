package pl.derleta.chess.step.service.provider.view;

import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import pl.derleta.chess.domain.model.ModelData;
import pl.derleta.chess.domain.model.view.VNationalityCount;
import pl.derleta.chess.factory.NationalityTestFactory;
import pl.derleta.chess.service.view.VNationalityCountProvider;
import pl.derleta.chess.step.base.domain.StepDataResult;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;


class VNationalityCountProcessProviderTest {

    @Mock
    private VNationalityCountProvider provider;

    @InjectMocks
    private VNationalityCountProcessProvider processorProvider;

    public VNationalityCountProcessProviderTest() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getDataForProcessor_WhenProviderReturnsData_ShouldReturnResult() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        VNationalityCount mockModelData = new VNationalityCount(1,
                UUID.randomUUID(),
                NationalityTestFactory.createNationality(),
                2L); // substitute with actual initialization
        List<VNationalityCount> mockDataList = List.of(mockModelData);

        when(provider.countForGameSaveId(gameSaveId)).thenReturn(mockDataList);

        // Act
        StepDataResult<? extends ModelData> result = processorProvider.getDataForProcessor(gameSaveId);

        // Assert
        assertEquals(mockDataList, result.getList());
        assertTrue(result.isList());
    }

    @Test
    void getDataForProcessor_WhenProviderReturnsEmptyList_ShouldReturnEmptyResult() {
        // Arrange
        UUID gameSaveId = UUID.randomUUID();
        List<VNationalityCount> emptyList = List.of();

        when(provider.countForGameSaveId(gameSaveId)).thenReturn(emptyList);

        // Act
        StepDataResult<? extends ModelData> result = processorProvider.getDataForProcessor(gameSaveId);

        // Assert
        assertEquals(emptyList, result.getList());
        assertTrue(result.isList());
    }
}
