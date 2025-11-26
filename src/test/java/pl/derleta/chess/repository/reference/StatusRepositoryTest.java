package pl.derleta.chess.repository.reference;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.reference.StatusEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.tuple;


@ActiveProfiles("test")
@SpringBootTest
public class StatusRepositoryTest {

    @Autowired
    private StatusRepository repository;

    @Test
    @Transactional
    void findAll_statusesExist_returnsList() {
        // Act
        final List<StatusEntity> result = repository.findAll();

        // Assert
        assertThat(result)
                .isNotEmpty()
                .hasSize(5)
                .extracting("id", "name")
                .containsExactlyInAnyOrder(
                        tuple(1, "Not started"),
                        tuple(2, "In progress"),
                        tuple(3, "Cancelled"),
                        tuple(4, "Finished"),
                        tuple(5, "Closed")
                );
    }

}
