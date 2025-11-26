package pl.derleta.chess.factory;

import pl.derleta.chess.domain.entity.dbenum.KeypassEntity;
import pl.derleta.chess.domain.entity.settings.SettingsKeypassEntity;
import pl.derleta.chess.domain.model.dbenum.Keypass;
import pl.derleta.chess.domain.model.settings.SettingsKeypass;
import pl.derleta.chess.domain.request.settings.SettingsKeypassRequest;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

public class KeypassTestFactory {

    public static KeypassEntity createKeypassEntity() {
        Byte id = 1;

        KeypassEntity entity = new KeypassEntity();
        entity.setId(id);
        entity.setCode("KEYPASS_1");
        entity.setName("Name of Keypass 1");
        entity.setDescription("Description of Keypass 1");
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));

        return entity;
    }

    public static SettingsKeypassEntity createSettingsKeypassEntity() {
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();

        SettingsKeypassEntity entity = new SettingsKeypassEntity();
        entity.setId(id);
        entity.setGameSaveId(gameSaveId);
        entity.setKeypass(createKeypassEntity());
        entity.setIsActive(true);
        entity.setCreatedAt(Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")));

        return entity;
    }

    public static Keypass createKeypass() {
        Byte id = 1;
        return new Keypass(
                id,
                "KEYPASS_1",
                "Name of Keypass 1",
                "Description of Keypass 1",
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z"))
        );
    }

    public static SettingsKeypass createSettingsKeypass() {
        UUID id = UUID.randomUUID();
        UUID gameSaveId = UUID.randomUUID();

        return new SettingsKeypass(
                id,
                gameSaveId,
                createKeypass(),
                true,
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z")),
                Timestamp.from(Instant.parse("2023-01-01T00:00:00Z"))
        );
    }

    public static SettingsKeypassRequest createSettingsKeypassRequest() {
        return SettingsKeypassRequest.builder()
                .id( UUID.randomUUID() )
                .keypass(createKeypass())
                .isActive(true)
                .build();
    }

    public static SettingsKeypassRequest createSettingsKeypassRequestWithId(UUID id) {
        return SettingsKeypassRequest.builder()
                .id(id)
                .keypass(createKeypass())
                .isActive(true)
                .build();
    }

}
