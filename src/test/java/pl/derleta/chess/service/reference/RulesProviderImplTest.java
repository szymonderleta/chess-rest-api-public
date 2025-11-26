package pl.derleta.chess.service.reference;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.reference.RulesEntity;
import pl.derleta.chess.domain.model.reference.Rules;
import pl.derleta.chess.mapper.reference.RulesMapper;
import pl.derleta.chess.repository.reference.RulesRepository;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class RulesProviderImplTest {

    @Mock
    private RulesRepository repository;

    @Mock
    private RulesMapper mapper;

    @InjectMocks
    private RulesProviderImpl rulesProvider;

    @Test
    void findAll_noRulesExist_returnsEmptyList() {
        // Arrange
        when(repository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<Rules> result = rulesProvider.findAll();

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findAll();
        verify(mapper, never()).toModel(any());
    }

    @Test
    void findAll_oneRuleExists_returnsSingleItem() {
        // Arrange
        RulesEntity entity = new RulesEntity();
        entity.setId(1);
        entity.setName("Test Rules");
        entity.setTotalTime(1000);
        entity.setTimePerMove(10);
        Rules expected = new Rules(1, "Test Rules", 1000, 10);
        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(expected);

        // Act
        List<Rules> result = rulesProvider.findAll();

        // Assert
        assertThat(result).hasSize(1).containsExactly(expected);
        verify(repository).findAll();
        verify(mapper).toModel(entity);
    }

    @Test
    void findAll_multipleRulesExist_returnsMultipleItems() {
        // Arrange
        RulesEntity entity1 = new RulesEntity();
        entity1.setId(1);
        entity1.setName("Test Rules");
        entity1.setTotalTime(1000);
        entity1.setTimePerMove(10);
        RulesEntity entity2 = new RulesEntity();
        entity2.setId(2);
        entity2.setName("Test Rule2");
        entity2.setTotalTime(900);
        entity2.setTimePerMove(90);

        Rules rule1 = new Rules(1, "Test Rule1", 1000, 10);
        Rules rule2 = new Rules(2, "Test Rule2", 900, 90);
        when(repository.findAll()).thenReturn(List.of(entity1, entity2));
        when(mapper.toModel(entity1)).thenReturn(rule1);
        when(mapper.toModel(entity2)).thenReturn(rule2);

        // Act
        List<Rules> result = rulesProvider.findAll();

        // Assert
        assertThat(result).hasSize(2).containsExactly(rule1, rule2);
        verify(repository).findAll();
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }

    @Test
    void findAll_repositoryThrowsException_throwsException() {
        // Arrange
        when(repository.findAll()).thenThrow(new RuntimeException("DB error"));

        // Act & Assert
        assertThatThrownBy(() -> rulesProvider.findAll())
                .isInstanceOf(RuntimeException.class)
                .hasMessage("DB error");
        verify(repository).findAll();
        verify(mapper, never()).toModel(any());
    }

    @Test
    void findAll_mapperThrowsException_throwsException() {
        // Arrange
        RulesEntity entity = new RulesEntity();
        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenThrow(new RuntimeException("Mapping error"));

        // Act & Assert
        assertThatThrownBy(() -> rulesProvider.findAll())
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Mapping error");
        verify(repository).findAll();
        verify(mapper).toModel(entity);
    }

}
