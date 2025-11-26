package pl.derleta.chess.service.reference;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.reference.achievement.AchievementTypeEntity;
import pl.derleta.chess.domain.model.reference.achievement.AchievementType;
import pl.derleta.chess.mapper.reference.achievement.AchievementTypeMapper;
import pl.derleta.chess.repository.reference.achievement.AchievementTypeRepository;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class AchievementTypeProviderImplTest {

    @Mock
    private AchievementTypeRepository repository;

    @Mock
    private AchievementTypeMapper mapper;

    @InjectMocks
    private AchievementTypeProviderImpl achievementTypeProvider;

    @Test
    void getAll_noAchievementTypesExist_returnsEmptyList() {
        // Arrange
        when(repository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<AchievementType> result = achievementTypeProvider.getAll();

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findAll();
        verify(mapper, never()).toModel(any());
    }

    @Test
    void getAll_oneAchievementTypeExists_returnsSingleItem() {
        // Arrange
        AchievementTypeEntity entity = new AchievementTypeEntity();
        entity.setId(1);
        entity.setName("General");
        entity.setDescription("General achievements covering a wide range of chess player activities");

        AchievementType expectedType = new AchievementType(1, "General",
                "General achievements covering a wide range of chess player activities");

        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(expectedType);

        // Act
        List<AchievementType> result = achievementTypeProvider.getAll();

        // Assert
        assertThat(result)
                .hasSize(1)
                .containsExactly(expectedType);
        verify(repository).findAll();
        verify(mapper).toModel(entity);
    }

    @Test
    void getAll_multipleAchievementTypesExist_returnsMultipleItems() {
        // Arrange
        AchievementTypeEntity entity1 = new AchievementTypeEntity();
        entity1.setId(1);
        entity1.setName("General");
        entity1.setDescription("General achievements");

        AchievementTypeEntity entity2 = new AchievementTypeEntity();
        entity2.setId(2);
        entity2.setName("Matches");
        entity2.setDescription("Match achievements");

        List<AchievementTypeEntity> entities = List.of(entity1, entity2);

        AchievementType type1 = new AchievementType(1, "General", "General achievements");
        AchievementType type2 = new AchievementType(2, "Matches", "Match achievements");

        when(repository.findAll()).thenReturn(entities);
        when(mapper.toModel(entity1)).thenReturn(type1);
        when(mapper.toModel(entity2)).thenReturn(type2);

        // Act
        List<AchievementType> result = achievementTypeProvider.getAll();

        // Assert
        assertThat(result)
                .hasSize(2)
                .containsExactly(type1, type2);
        verify(repository).findAll();
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }

    @Test
    void getAll_repositoryFails_throwsException() {
        // Arrange
        when(repository.findAll()).thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        assertThatThrownBy(() -> achievementTypeProvider.getAll())
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Database error");
        verify(repository).findAll();
        verify(mapper, never()).toModel(any());
    }

    @Test
    void getAll_mapperFails_throwsException() {
        // Arrange
        AchievementTypeEntity entity = new AchievementTypeEntity();
        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenThrow(new RuntimeException("Mapping error"));

        // Act & Assert
        assertThatThrownBy(() -> achievementTypeProvider.getAll())
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Mapping error");
        verify(repository).findAll();
        verify(mapper).toModel(entity);
    }

}
