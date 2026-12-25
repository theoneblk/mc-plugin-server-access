package dev.example.whitelistbypass;

import java.util.logging.Level;

import dev.example.VaultPermissions;
import org.bukkit.OfflinePlayer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import com.destroystokyo.paper.event.profile.ProfileWhitelistVerifyEvent;

public final class WhitelistBypassListener 
        implements Listener {

    private static final String BYPASS_PERMISSION = "whitelist.bypass";

    private final JavaPlugin plugin;

    public WhitelistBypassListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Runs first, so that it lifts only the server's own whitelist denial. A
     * plugin that denies the player afterwards has the last word. Paper runs
     * this check twice per join: at login and when configuration finishes.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onProfileWhitelistVerify(
            ProfileWhitelistVerifyEvent event
    ) {
        if (event.isWhitelisted()) {
            return;
        }

        var profile = event.getPlayerProfile();

        if (profile.getId() == null || profile.getName() == null) {
            plugin.getLogger().warning("Missing UUID or player name.");
            return;
        }

        OfflinePlayer player = plugin.getServer().getOfflinePlayer(profile.getId());

        if (!WhitelistBypassPolicy.isWhitelistDenial(
                event, player.isWhitelisted()
        )) {
            return;
        }

        VaultPermissions vaultPermissions =
                VaultPermissions.find(plugin.getServer());

        if (vaultPermissions == null) {
            plugin.getLogger().warning(
                    "No Vault permission provider; "
                    + "cannot grant whitelist bypass."
            );
            return;
        }

        try {
            boolean hasPermission = vaultPermissions.playerHas(
                    player, BYPASS_PERMISSION
            );

            if (hasPermission) {
                event.setWhitelisted(true);
            }
            plugin.getLogger().info(
                    "Whitelist bypass "
                    + (hasPermission ? "granted" : "denied")
                    + " for " + profile.getName()
            );
        } catch (RuntimeException | LinkageError exception) {
            plugin.getLogger().log(
                    Level.WARNING,
                    "Permission lookup failed for " + profile.getName(),
                    exception
            );
        }
    }

    /**
     * Logged at FINE rather than INFO: it fires for every join, and is
     * informational only. The bypass decision is made from the Vault provider
     * in onProfileWhitelistVerify, not from this Bukkit check.
     */
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!plugin.getLogger().isLoggable(Level.FINE)) {
            return;
        }
        boolean hasPermission = event.getPlayer()
                .hasPermission(BYPASS_PERMISSION);

        plugin.getLogger().fine(
                event.getPlayer().getName()
                + (hasPermission
                        ? " has "
                        : " does not have ")
                + BYPASS_PERMISSION
                + " (Bukkit permission view, informational)"
        );
    }
}
