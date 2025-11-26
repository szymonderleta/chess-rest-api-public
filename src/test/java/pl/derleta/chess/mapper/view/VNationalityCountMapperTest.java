package pl.derleta.chess.mapper.view;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.view.VNationalityCountEntity;
import pl.derleta.chess.domain.model.view.VNationalityCount;
import pl.derleta.chess.factory.NationalityTestFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class VNationalityCountMapperTest {

    private final VNationalityCountMapper mapper = new VNationalityCountMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        VNationalityCountEntity entity = NationalityTestFactory.createVNationalityCountEntity();

        // Act
        VNationalityCount result = mapper.toModel(entity);

        // Assert
        assertNotNull(result);
        assertEquals(entity.getNationalityId(), result.nationalityId());
        assertEquals(entity.getGameSaveId(), result.gameSaveId());
        assertThat(entity.getNationality()).isNotNull()
                .satisfies(nationality -> {
                            assertEquals(nationality.getId(), result.nationality().id());
                            assertEquals(nationality.getName(), result.nationality().name());
                            assertEquals(nationality.getCode(), result.nationality().code());
                            if (nationality.getRegion() != null) {
                                assertEquals(nationality.getRegion().getId(), result.nationality().region().id());
                                assertEquals(nationality.getRegion().getName(), result.nationality().region().name());
                            } else {
                                assertNull(result.nationality().region());
                            }
                        }
                );
        assertEquals(entity.getCounts(), result.counts());
    }

}
