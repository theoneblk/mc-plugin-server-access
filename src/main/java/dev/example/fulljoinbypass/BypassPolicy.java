package dev.example.fulljoinbypass;

import io.papermc.paper.event.player.PlayerServerFullCheckEvent;

final class BypassPolicy {

    private BypassPolicy() {
    }

    /** False if the player is allowed, or was denied while slots are free. */
    static boolean isServerFullDenial(
            PlayerServerFullCheckEvent event, int onlinePlayers, int maxPlayers
    ) {
        return !event.isAllowed() && onlinePlayers >= maxPlayers;
    }
}
