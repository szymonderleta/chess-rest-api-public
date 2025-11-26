package pl.derleta.chess.service.reference;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.derleta.chess.domain.entity.reference.GameTypeEntity;
import pl.derleta.chess.domain.model.reference.GameType;
import pl.derleta.chess.factory.GameTestFactory;
import pl.derleta.chess.mapper.reference.GameTypeMapper;
import pl.derleta.chess.repository.reference.GameTypeRepository;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class GameTypeProviderImplTest {

    @Mock
    private GameTypeRepository repository;

    @Mock
    private GameTypeMapper mapper;

    @InjectMocks
    private GameTypeProviderImpl gameTypeProvider;

    @Test
    void findAll_noGameTypesExist_returnsEmptyList() {
        // Arrange
        when(repository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<GameType> result = gameTypeProvider.findAll();

        // Assert
        assertThat(result).isEmpty();
        verify(repository).findAll();
        verify(mapper, never()).toModel(any());
    }

    @Test
    void findAll_oneGameTypeExists_returnsSingleItem() {
        // Arrange
        GameTypeEntity entity = new GameTypeEntity();
        GameType expected = GameTestFactory.createGameType();
        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenReturn(expected);

        // Act
        List<GameType> result = gameTypeProvider.findAll();

        // Assert
        assertThat(result).hasSize(1).containsExactly(expected);
        verify(repository).findAll();
        verify(mapper).toModel(entity);
    }

    @Test
    void findAll_multipleGameTypesExist_returnsMultipleItems() {
        // Arrange
        GameTypeEntity entity1 = new GameTypeEntity();
        GameTypeEntity entity2 = new GameTypeEntity();
        GameType type1 = GameTestFactory.createGameType();
        GameType type2 = GameTestFactory.createGameType();
        when(repository.findAll()).thenReturn(List.of(entity1, entity2));
        when(mapper.toModel(entity1)).thenReturn(type1);
        when(mapper.toModel(entity2)).thenReturn(type2);

        // Act
        List<GameType> result = gameTypeProvider.findAll();

        // Assert
        assertThat(result).hasSize(2).containsExactly(type1, type2);
        verify(repository).findAll();
        verify(mapper).toModel(entity1);
        verify(mapper).toModel(entity2);
    }

    @Test
    void findAll_repositoryThrowsException_throwsException() {
        // Arrange
        when(repository.findAll()).thenThrow(new RuntimeException("DB error"));

        // Act & Assert
        assertThatThrownBy(() -> gameTypeProvider.findAll())
                .isInstanceOf(RuntimeException.class)
                .hasMessage("DB error");
        verify(repository).findAll();
        verify(mapper, never()).toModel(any());
    }

    @Test
    void findAll_mapperThrowsException_throwsException() {
        // Arrange
        GameTypeEntity entity = new GameTypeEntity();
        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.toModel(entity)).thenThrow(new RuntimeException("Mapping error"));

        // Act & Assert
        assertThatThrownBy(() -> gameTypeProvider.findAll())
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Mapping error");
        verify(repository).findAll();
        verify(mapper).toModel(entity);
    }

}
