package dev.example.fulljoinbypass;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.papermc.paper.event.player.PlayerServerFullCheckEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.junit.jupiter.api.Test;

class CheckOrderTest {

    /** Running later would override denials made by other plugins. */
    @Test
    void bypassIsDecidedBeforeOtherPluginsCanDeny() throws Exception {
        EventHandler handler = FullJoinBypassListener.class
                .getMethod("onServerFullCheck", PlayerServerFullCheckEvent.class)
                .getAnnotation(EventHandler.class);

        assertEquals(EventPriority.LOWEST, handler.priority());
    }
}
