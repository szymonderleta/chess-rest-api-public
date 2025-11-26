package pl.derleta.chess.mapper.reference;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.entity.reference.ThemeEntity;
import pl.derleta.chess.domain.model.reference.Theme;
import pl.derleta.chess.factory.SettingsTestFactory;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class ThemeMapperTest {

    private final ThemeMapper mapper = new ThemeMapperImpl();

    @Test
    void toModel_validEntity_returnsModelObject() {
        // Arrange
        ThemeEntity entity = SettingsTestFactory.createThemeEntity();

        // Act
        Theme result = mapper.toModel(entity);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.id()).isEqualTo(entity.getId());
                    assertThat(item.name()).isEqualTo(entity.getName());
                });
    }

    @Test
    void toEntity_validEntity_returnsModelObject() {
        // Arrange
        Theme model = SettingsTestFactory.createTheme();

        // Act
        ThemeEntity result = mapper.toEntity(model);

        // Assert
        assertThat(result)
                .isNotNull()
                .satisfies(item -> {
                    assertThat(item.getId()).isEqualTo(model.id());
                    assertThat(item.getName()).isEqualTo(model.name());
                });
    }

}
