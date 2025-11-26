package pl.derleta.chess.controller;

import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pl.derleta.chess.controller.assembler.AchievementTypeAssembler;
import pl.derleta.chess.domain.model.reference.achievement.AchievementType;
import pl.derleta.chess.domain.response.reference.AchievementTypeResponse;
import pl.derleta.chess.service.reference.AchievementTypeProvider;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.catchThrowable;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class AchievementTypeControllerTest {

    @Mock
    private AchievementTypeProvider provider;

    @Mock
    private AchievementTypeAssembler modelAssembler;

    @InjectMocks
    private AchievementTypeController controller;

    @Test
    void getAll_noAchievementsExist_shouldReturnEmptyList() {
        // Arrange
        when(provider.getAll()).thenReturn(Collections.emptyList());
        when(modelAssembler.toCollectionModel(Collections.emptyList()))
                .thenReturn(CollectionModel.empty());

        // Act
        ResponseEntity<Collection<AchievementTypeResponse>> response = controller.getAll();

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .isNotNull()
                .asInstanceOf(InstanceOfAssertFactories.COLLECTION)
                .isEmpty();
        verify(provider).getAll();
        verify(modelAssembler).toCollectionModel(Collections.emptyList());
    }

    @Test
    void getAll_achievementsExist_shouldReturnList() {
        // Arrange
        List<AchievementType> achievements = List.of(
                new AchievementType(1, "Test1", "Description1"),
                new AchievementType(2, "Test2", "Description2")
        );

        List<AchievementTypeResponse> responses = List.of(
                AchievementTypeResponse.builder()
                        .id(1)
                        .name("Test1")
                        .description("Description1")
                        .build(),
                AchievementTypeResponse.builder()
                        .id(2)
                        .name("Test2")
                        .description("Description2")
                        .build()
        );

        when(provider.getAll()).thenReturn(achievements);
        when(modelAssembler.toCollectionModel(achievements))
                .thenReturn(CollectionModel.of(responses));

        // Act
        ResponseEntity<Collection<AchievementTypeResponse>> response = controller.getAll();

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .isNotNull()
                .asInstanceOf(InstanceOfAssertFactories.COLLECTION)
                .hasSize(2)
                .containsExactlyElementsOf(responses);
        verify(provider).getAll();
        verify(modelAssembler).toCollectionModel(achievements);
    }

    @Test
    void getAll_halJsonResponse_shouldProduceHalJson() {
        // Arrange
        when(provider.getAll()).thenReturn(Collections.emptyList());
        when(modelAssembler.toCollectionModel(Collections.emptyList()))
                .thenReturn(CollectionModel.empty());

        // Act
        ResponseEntity<Collection<AchievementTypeResponse>> response = controller.getAll();

        // Assert
        assertThat(response)
                .extracting(ResponseEntity::getHeaders)
                .extracting(HttpHeaders::getContentType)
                .isEqualTo(MediaTypes.HAL_JSON);
    }

    @Test
    void getAll_providerException_shouldPreserveProviderExceptions() {
        // Arrange
        when(provider.getAll()).thenThrow(new RuntimeException("Test exception"));

        // Act & Assert
        assertThat(catchThrowable(() -> controller.getAll()))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Test exception");
        verify(provider).getAll();
        verify(modelAssembler, never()).toCollectionModel(any());
    }

}
