package pl.derleta.chess.controller.assembler;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.Link;
import pl.derleta.chess.controller.AchievementTypeController;
import pl.derleta.chess.domain.model.reference.achievement.AchievementType;
import pl.derleta.chess.domain.response.reference.AchievementTypeResponse;
import pl.derleta.chess.mapper.reference.achievement.AchievementTypeMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

@ExtendWith(MockitoExtension.class)
class AchievementTypeAssemblerTest {

    @Mock
    private AchievementTypeMapper mapper;

    @InjectMocks
    private AchievementTypeAssembler assembler;

    @Test
    void toModel_correctData_shouldAddCollectionLinkToResponse() {
        // Arrange
        AchievementType domainObject = new AchievementType(
                1,
                "Test Save",
                "Test Description"
        );

        AchievementTypeResponse mappedResponse = AchievementTypeResponse.builder()
                .id(1)
                .name("Test Save")
                .description("Test Description")
                .build();

        when(mapper.toResponse(domainObject)).thenReturn(mappedResponse);

        Link expectedLink = linkTo(AchievementTypeController.class)
                .withRel("achievementTypes");

        // Act
        AchievementTypeResponse result = assembler.toModel(domainObject);

        // Assert
        assertThat(result.getLinks())
                .isNotEmpty()
                .hasSize(1)
                .contains(expectedLink);
        verify(mapper).toResponse(domainObject);
    }

    @Test
    void toModel_validDomainObject_preservesResponseData() {
        // Arrange
        AchievementType domainObject = new AchievementType(
                1,
                "Test Save",
                "Test Description"
        );

        AchievementTypeResponse mappedResponse = AchievementTypeResponse.builder()
                .id(1)
                .name("Test Save")
                .description("Test Description")
                .build();

        when(mapper.toResponse(domainObject)).thenReturn(mappedResponse);

        // Act
        AchievementTypeResponse result = assembler.toModel(domainObject);

        // Assert
        assertThat(result.getId()).isEqualTo(domainObject.id());
        assertThat(result.getName()).isEqualTo(domainObject.name());
        assertThat(result.getDescription()).isEqualTo(domainObject.description());
        verify(mapper).toResponse(domainObject);
    }

}
