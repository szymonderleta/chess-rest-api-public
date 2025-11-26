package pl.derleta.chess.repository.reference;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.derleta.chess.domain.entity.reference.RankingEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;


@ActiveProfiles("test")
@SpringBootTest
class RankingRepositoryTest {

    @Autowired
    RankingRepository rankingRepository;

    @Test
    void findFirstSeason_returnsLowestIdGreaterThanOne_whenRecordsExist() {
        // Arrange

        // Act
        var result = rankingRepository.findFirstSeason();

        // Assert
        assertTrue(result.isPresent(), "Expected a ranking entity to be present");
        assertEquals(2023, (int) result.get().getId(), "Expected the ID to be 2023");

    }

    @Test
    void findByYear_existingYear_returnsEntity() {
        // Arrange
        int year = 2023;

        // Act
        Optional<RankingEntity> result = rankingRepository.findByYear(year);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(year, result.get().getId());
        assertEquals("Season Ranking 2023", result.get().getName());
    }

    @Test
    void findByYear_globalRanking_returnsEntity() {
        // Arrange
        int year = 1;

        // Act
        Optional<RankingEntity> result = rankingRepository.findByYear(year);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(year, result.get().getId());
        assertEquals("Global Ranking", result.get().getName());
    }

    @Test
    void findByYear_nonExistingYear_returnsEmpty() {
        // Arrange
        int year = 9999;

        // Act
        Optional<RankingEntity> result = rankingRepository.findByYear(year);

        // Assert
        assertFalse(result.isPresent());
    }

}
