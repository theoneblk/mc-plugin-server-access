package dev.example.fulljoinbypass;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.papermc.paper.event.player.PlayerServerFullCheckEvent;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.Test;

class BypassPolicyTest {

    @Test
    void serverFullDenialCanBeLifted() {
        assertTrue(BypassPolicy.isServerFullDenial(check(true), 20, 20));
        assertTrue(BypassPolicy.isServerFullDenial(check(true), 21, 20));
    }

    /** The check also runs, and other plugins can deny, with free slots. */
    @Test
    void anotherPluginsDenialStandsWhileSlotsAreFree() {
        PlayerServerFullCheckEvent event = check(false);
        event.deny(Component.text("Maintenance"));

        assertFalse(BypassPolicy.isServerFullDenial(event, 19, 20));
    }

    @Test
    void allowedPlayerNeedsNoBypass() {
        assertFalse(BypassPolicy.isServerFullDenial(check(false), 20, 20));
    }

    private static PlayerServerFullCheckEvent check(boolean shouldKick) {
        return new PlayerServerFullCheckEvent(
                null, Component.text("Server full"), shouldKick);
    }
}
