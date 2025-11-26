package pl.derleta.chess.step.base.service.updater;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.SaveData;
import pl.derleta.chess.domain.model.ModelData;

import java.util.List;


class DataUpdaterTest {

    private static class TestSaveData implements SaveData {
    }

    private static class TestModelData implements ModelData {
    }

    private static class TestDataUpdater implements DataUpdater {
        @Override
        public List<ModelData> saveList(List<SaveData> data) {
            return data.stream()
                    .map(this::saveItem)
                    .toList();
        }

        @Override
        public ModelData saveItem(SaveData data) {
            return new TestModelData();
        }
    }

    private final DataUpdater updater = new TestDataUpdater();

    @Test
    void shouldSaveSingleItemWhenSaveDataProvided() {
        SaveData saveData = createMockSaveData();

        Object result = updater.save(saveData);

        Assertions.assertInstanceOf(ModelData.class, result);
    }

    @Test
    void shouldSaveListWhenListOfSaveDataProvided() {
        List<SaveData> saveDataList = List.of(createMockSaveData(), createMockSaveData());

        Object result = updater.save(saveDataList);

        Assertions.assertInstanceOf(List.class, result);
        List<?> list = (List<?>) result;
        Assertions.assertEquals(2, list.size());
        list.forEach(item -> Assertions.assertInstanceOf(ModelData.class, item));
    }

    @Test
    void shouldThrowExceptionWhenUnsupportedTypeProvided() {
        String unsupportedData = "invalid";

        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> updater.save(unsupportedData)
        );

        Assertions.assertTrue(exception.getMessage().contains("Unsupported data type"));
    }

    @Test
    void shouldReturnCorrectUpdaterType() {
        Class<? extends DataUpdater> type = updater.getUpdaterType();

        Assertions.assertEquals(TestDataUpdater.class, type);
    }

    private SaveData createMockSaveData() {
        return new TestSaveData();
    }
}