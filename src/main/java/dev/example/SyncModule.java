package dev.example;

import java.io.File;
import java.util.logging.Logger;
import org.bukkit.command.TabExecutor;
import org.bukkit.configuration.file.YamlConfiguration;

public abstract class SyncModule implements TabExecutor {
    protected final ServerAccess plugin;
    private final String directory;

    protected SyncModule(ServerAccess plugin, String directory) {
        this.plugin = plugin;
        this.directory = directory;
    }

    protected File getDataFolder() { return new File(plugin.getDataFolder(), directory); }
    protected Logger getLogger() { return plugin.getLogger(); }
    protected boolean isEnabled() { return plugin.isEnabled(); }

    protected YamlConfiguration getConfig() {
        return ConfigFile.forJob(plugin.settings(), directory.equals("BanSync") ? "bans" : "whitelist");
    }

    public abstract void onEnable();
    public abstract void onDisable();
}
