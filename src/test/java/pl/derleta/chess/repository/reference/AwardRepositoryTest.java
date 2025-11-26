package pl.derleta.chess.repository.reference;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.reference.AwardEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.tuple;


@ActiveProfiles("test")
@SpringBootTest
public class AwardRepositoryTest {

    @Autowired
    private AwardRepository repository;

    @Test
    @Transactional
    void findAll_statusesExist_returnsList() {
        // Act
        final List<AwardEntity> result = repository.findAll();

        // Assert
        assertThat(result)
                .isNotEmpty()
                .hasSize(10)
                .extracting("id", "name")
                .containsExactlyInAnyOrder(
                        tuple(1, "MVP"),
                        tuple(2, "Consequencer"),
                        tuple(3, "Total Winner"),
                        tuple(4, "Trophier"),
                        tuple(5, "Ratiolation"),
                        tuple(6, "Battler"),
                        tuple(7, "Unbeatable"),
                        tuple(8, "Hardbreaker"),
                        tuple(9, "Checkmatter"),
                        tuple(10, "Swisterland")
                );
    }

}
