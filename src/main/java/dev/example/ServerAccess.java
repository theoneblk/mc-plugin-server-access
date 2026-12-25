package dev.example;

import dev.example.bansync.BanSync;
import dev.example.whitelistsync.WhitelistSync;
import dev.example.fulljoinbypass.FullJoinBypassListener;
import dev.example.whitelistbypass.WhitelistBypassListener;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.configuration.file.YamlConfiguration;

public class ServerAccess extends JavaPlugin {
    private BanSync bansync;
    private WhitelistSync whitelistsync;

    private YamlConfiguration settings;

    public YamlConfiguration settings() { return settings; }

    public String readSettings() {
        try {
            settings = ConfigFile.read(getDataFolder(), settings == null);
            return null;
        } catch (java.io.IOException error) {
            return error.getMessage();
        }
    }

    @Override
    public void onEnable() {
        if (!ConfigFile.hasSettings(getDataFolder())) saveDefaultConfig();
        String problem = readSettings();
        if (problem != null) {
            getLogger().severe(problem + ". ServerAccess disabled.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        bansync = new BanSync(this);
        whitelistsync = new WhitelistSync(this);
        bansync.onEnable();
        if (!isEnabled()) return;
        whitelistsync.onEnable();
        if (!isEnabled()) return;
        getCommand("bansync").setExecutor(bansync);
        getCommand("whitelistsync").setExecutor(whitelistsync);
        var manager = getServer().getPluginManager();
        manager.registerEvents(new FullJoinBypassListener(this), this);
        manager.registerEvents(new WhitelistBypassListener(this), this);
    }

    @Override
    public void onDisable() {
        try {
            if (whitelistsync != null) whitelistsync.onDisable();
        } finally {
            if (bansync != null) bansync.onDisable();
        }
    }
}
