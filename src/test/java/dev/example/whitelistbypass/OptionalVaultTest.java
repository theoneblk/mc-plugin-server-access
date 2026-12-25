package dev.example.whitelistbypass;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class OptionalVaultTest {

    /**
     * Vault is a soft dependency. A Vault type in the main class makes the
     * plugin fail to enable with NoClassDefFoundError when Vault is missing.
     */
    @Test
    void mainClassDoesNotReferenceVaultTypes() throws IOException {
        try (var in = getClass().getResourceAsStream(
                "WhitelistBypassListener.class")) {
            String classFile = new String(
                    in.readAllBytes(), StandardCharsets.ISO_8859_1);
            assertFalse(classFile.contains("net/milkbowl/vault"));
        }
    }
}
