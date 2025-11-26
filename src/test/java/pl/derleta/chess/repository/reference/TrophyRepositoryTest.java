package pl.derleta.chess.repository.reference;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.reference.TrophyEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.tuple;

@ActiveProfiles("test")
@SpringBootTest
public class TrophyRepositoryTest {

    @Autowired
    private TrophyRepository repository;

    @Test
    @Transactional
    void findAll_TrophiesExist_returnsList() {
        // Act
        final List<TrophyEntity> result = repository.findAll();

        // Assert
        assertThat(result)
                .isNotEmpty()
                .hasSize(12)
                .extracting("id", "name")
                .containsExactlyInAnyOrder(
                        tuple(1, "League Trophy"),
                        tuple(2, "Derby Trophy"),
                        tuple(3, "World Cup Trophy"),
                        tuple(4, "Continental Trophy"),
                        tuple(5, "Swiss National Trophy"),
                        tuple(6, "Swiss Continental Trophy"),
                        tuple(7, "Swiss World Trophy"),
                        tuple(8, "Swiss Random Trophy"),
                        tuple(9, "Cup of Nations Trophy"),
                        tuple(10, "Winners Trophy"),
                        tuple(11, "Fourth Trophy"),
                        tuple(12, "MASTERS Trophy")

                );
    }

}