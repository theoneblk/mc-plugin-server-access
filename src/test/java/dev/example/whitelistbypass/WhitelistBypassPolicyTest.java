package dev.example.whitelistbypass;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.destroystokyo.paper.event.profile.ProfileWhitelistVerifyEvent;
import org.junit.jupiter.api.Test;

class WhitelistBypassPolicyTest {

    @Test
    void whitelistDenialCanBeLifted() {
        assertTrue(WhitelistBypassPolicy.isWhitelistDenial(
                check(true, false, false), false));
    }

    @Test
    void allowedPlayerNeedsNoBypass() {
        assertFalse(WhitelistBypassPolicy.isWhitelistDenial(
                check(true, true, false), false));
    }

    @Test
    void anotherPluginsDenialStandsWhileTheWhitelistIsOff() {
        assertFalse(WhitelistBypassPolicy.isWhitelistDenial(
                check(false, false, false), false));
    }

    /** The server never denies operators, so another plugin did. */
    @Test
    void anotherPluginsDenialOfAnOperatorStands() {
        assertFalse(WhitelistBypassPolicy.isWhitelistDenial(
                check(true, false, true), false));
    }

    /** The server never denies listed players, so another plugin did. */
    @Test
    void anotherPluginsDenialOfAWhitelistedPlayerStands() {
        assertFalse(WhitelistBypassPolicy.isWhitelistDenial(
                check(true, false, false), true));
    }

    private static ProfileWhitelistVerifyEvent check(
            boolean whitelistEnabled, boolean whitelisted, boolean operator
    ) {
        return new ProfileWhitelistVerifyEvent(
                null, whitelistEnabled, whitelisted, operator, null);
    }
}
