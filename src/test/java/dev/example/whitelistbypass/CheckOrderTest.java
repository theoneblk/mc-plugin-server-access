package dev.example.whitelistbypass;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.destroystokyo.paper.event.profile.ProfileWhitelistVerifyEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.junit.jupiter.api.Test;

class CheckOrderTest {

    /** Running later would override denials made by other plugins. */
    @Test
    void bypassIsDecidedBeforeOtherPluginsCanDeny() throws Exception {
        EventHandler handler = WhitelistBypassListener.class
                .getMethod("onProfileWhitelistVerify", ProfileWhitelistVerifyEvent.class)
                .getAnnotation(EventHandler.class);

        assertEquals(EventPriority.LOWEST, handler.priority());
    }
}
