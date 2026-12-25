package dev.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class ConfigFileTest {
    @TempDir Path dir;

    private Path legacy(String name, String contents) throws IOException {
        return Files.writeString(Files.createDirectory(dir.resolve(name)).resolve("config.yml"), contents);
    }

    @Test
    void migratesOnceAndKeepsOverrides() throws Exception {
        String shared = "database-type: h2\nsync-interval-seconds: 8\nserver-id: ";
        String a = java.util.UUID.randomUUID().toString();
        String b = java.util.UUID.randomUUID().toString();
        var old = legacy("BanSync", shared + a + "\nh2:\n  file: one\n");
        legacy("WhitelistSync", shared + b + "\nh2:\n  file: two\n");
        var root = ConfigFile.read(dir.toFile(), true);
        assertEquals(8, root.getInt("sync-interval-seconds"));
        assertFalse(root.contains("bans.sync-interval-seconds"));
        assertEquals(a, ConfigFile.forJob(root, "bans").getString("server-id"));
        assertEquals(b, ConfigFile.forJob(root, "whitelist").getString("server-id"));
        assertEquals("two", ConfigFile.forJob(root, "whitelist").getString("h2.file"));
        Files.writeString(old, "[broken");
        var reloaded = ConfigFile.read(dir.toFile(), true);
        assertEquals("one", ConfigFile.forJob(reloaded, "bans").getString("h2.file"));
    }

    @Test
    void invalidLegacyFileStopsMigration() throws Exception {
        var good = legacy("BanSync", "verbose-logging: false");
        var bad = legacy("WhitelistSync", "password: [secret");
        assertThrows(IOException.class, () -> ConfigFile.read(dir.toFile(), true));
        assertFalse(Files.exists(dir.resolve("config.yml")));
        assertEquals("verbose-logging: false", Files.readString(good));
        assertEquals("password: [secret", Files.readString(bad));
    }
}
