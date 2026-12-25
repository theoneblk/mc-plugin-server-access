package dev.example.whitelistbypass;

import com.destroystokyo.paper.event.profile.ProfileWhitelistVerifyEvent;

/** Decides which denials the bypass may lift. */
final class WhitelistBypassPolicy {

    private WhitelistBypassPolicy() {
    }

    /**
     * Returns whether the server's own whitelist denied the player. The server
     * lets in everyone while the whitelist is off, and always lets in
     * operators and listed players, so any other denial is another plugin's.
     *
     * @param onWhitelist the player is on the server's whitelist
     */
    static boolean isWhitelistDenial(
            ProfileWhitelistVerifyEvent event, boolean onWhitelist
    ) {
        return !event.isWhitelisted()
                && event.isWhitelistEnabled()
                && !event.isOp()
                && !onWhitelist;
    }
}
