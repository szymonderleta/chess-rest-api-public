package pl.derleta.chess.domain.entity.view.id;

        import org.junit.jupiter.api.Assertions;
        import org.junit.jupiter.api.Test;

        import java.util.UUID;

        class VPlayerAwardTrophyStatIdTest {

            private VPlayerAwardTrophyStatId build(UUID gameSaveId, UUID seasonId, UUID playerId) {
                VPlayerAwardTrophyStatId id = new VPlayerAwardTrophyStatId();
                id.setGameSaveId(gameSaveId);
                id.setSeasonId(seasonId);
                id.setPlayerId(playerId);
                return id;
            }

            @Test
            void equals_sameInstance_true() {
                // Arrange
                VPlayerAwardTrophyStatId id = build(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
                // Act
                boolean result = id.equals(id);
                // Assert
                Assertions.assertTrue(result);
            }

            @Test
            void equals_null_false() {
                // Arrange
                VPlayerAwardTrophyStatId id = build(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
                // Act
                boolean result = id.equals(null);
                // Assert
                Assertions.assertFalse(result);
            }

            @Test
            void equals_differentClass_false() {
                // Arrange
                VPlayerAwardTrophyStatId id = build(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
                Object other = new Object();
                // Act
                boolean result = id.equals(other);
                // Assert
                Assertions.assertFalse(result);
            }

            @Test
            void equals_sameFieldValues_true() {
                // Arrange
                UUID g = UUID.randomUUID();
                UUID s = UUID.randomUUID();
                UUID p = UUID.randomUUID();
                VPlayerAwardTrophyStatId a = build(g, s, p);
                VPlayerAwardTrophyStatId b = build(g, s, p);
                // Act
                boolean eq = a.equals(b);
                int h1 = a.hashCode();
                int h2 = b.hashCode();
                // Assert
                Assertions.assertTrue(eq);
                Assertions.assertEquals(h1, h2);
            }

            @Test
            void equals_seasonDiffers_false() {
                // Arrange
                UUID g = UUID.randomUUID();
                UUID p = UUID.randomUUID();
                VPlayerAwardTrophyStatId a = build(g, UUID.randomUUID(), p);
                VPlayerAwardTrophyStatId b = build(g, UUID.randomUUID(), p);
                // Act
                boolean result = a.equals(b);
                // Assert
                Assertions.assertFalse(result);
            }

            @Test
            void equals_gameSaveDiffers_false() {
                // Arrange
                UUID s = UUID.randomUUID();
                UUID p = UUID.randomUUID();
                VPlayerAwardTrophyStatId a = build(UUID.randomUUID(), s, p);
                VPlayerAwardTrophyStatId b = build(UUID.randomUUID(), s, p);
                // Act
                boolean result = a.equals(b);
                // Assert
                Assertions.assertFalse(result);
            }

            @Test
            void equals_playerDiffers_false() {
                // Arrange
                UUID g = UUID.randomUUID();
                UUID s = UUID.randomUUID();
                VPlayerAwardTrophyStatId a = build(g, s, UUID.randomUUID());
                VPlayerAwardTrophyStatId b = build(g, s, UUID.randomUUID());
                // Act
                boolean result = a.equals(b);
                // Assert
                Assertions.assertFalse(result);
            }

            @Test
            void hashCode_consistency_sameInstance_equal() {
                // Arrange
                VPlayerAwardTrophyStatId id = build(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
                // Act
                int h1 = id.hashCode();
                int h2 = id.hashCode();
                // Assert
                Assertions.assertEquals(h1, h2);
            }

            @Test
            void hashCode_differentFieldValues_probablyDifferent() {
                // Arrange
                VPlayerAwardTrophyStatId a = build(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
                VPlayerAwardTrophyStatId b = build(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
                // Act
                int h1 = a.hashCode();
                int h2 = b.hashCode();
                // Assert
                // They may collide, but extremely unlikely
                if (a.equals(b)) {
                    Assertions.assertEquals(h1, h2);
                } else {
                    Assertions.assertNotEquals(h1, h2);
                }
            }
        }