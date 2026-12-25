package dev.example;

import net.milkbowl.vault.permission.Permission;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.plugin.RegisteredServiceProvider;

/**
 * The only class that names a Vault type. Vault is a soft dependency: if the
 * plugin's main class named one, it could not be enabled without Vault.
 */
public final class VaultPermissions {

    private final Permission provider;

    private VaultPermissions(Permission provider) {
        this.provider = provider;
    }

    /**
     * Returns the current provider, or null if Vault is not installed or no
     * provider is registered. Look it up for every check rather than caching
     * it, so a provider that registers late is found and one that was
     * replaced is no longer used.
     */
    public static VaultPermissions find(Server server) {
        try {
            RegisteredServiceProvider<Permission> registration =
                    server.getServicesManager()
                            .getRegistration(Permission.class);
            return registration == null
                    ? null
                    : new VaultPermissions(registration.getProvider());
        } catch (NoClassDefFoundError vaultNotInstalled) {
            return null;
        }
    }

    public String providerName() {
        return provider.getName();
    }

    public boolean playerHas(OfflinePlayer player, String permission) {
        return provider.playerHas(null, player, permission);
    }
}
