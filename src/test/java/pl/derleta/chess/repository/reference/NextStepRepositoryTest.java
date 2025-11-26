package pl.derleta.chess.repository.reference;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.reference.NextStepEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
public class NextStepRepositoryTest {

    @Autowired
    private NextStepRepository repository;

    @Test
    @Transactional
    void findAll_entitiesExist_returnsNonEmptyList() {
        // Act
        List<NextStepEntity> result = repository.findAll();

        // Assert
        assertThat(result)
                .isNotNull()
                .isNotEmpty()
                .allSatisfy(entity -> {
                    assertThat(entity.getId()).isNotNull();
                    assertThat(entity.getName()).isNotBlank();
                });
    }

    @Test
    @Transactional
    void findAll_calledMultipleTimes_returnsCachedResults() {
        // Act
        List<NextStepEntity> firstCall = repository.findAll();
        List<NextStepEntity> secondCall = repository.findAll();

        // Assert
        assertThat(firstCall)
                .isNotNull()
                .isNotEmpty()
                .hasSameSizeAs(secondCall);
        assertThat(firstCall).containsExactlyElementsOf(secondCall);
    }

}
