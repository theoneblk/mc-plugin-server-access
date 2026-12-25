package dev.example;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

final class ConfigFile {
    private static final Pattern LINE = Pattern.compile("in 'reader', line (\\d+)");

    static boolean hasSettings(File dir) {
        return new File(dir, "config.yml").exists()
                || new File(dir, "BanSync/config.yml").exists()
                || new File(dir, "WhitelistSync/config.yml").exists();
    }

    static YamlConfiguration read(File dir, boolean firstLoad) throws IOException {
        File file = new File(dir, "config.yml");
        boolean migrate = firstLoad && Files.notExists(file.toPath());
        YamlConfiguration config = migrate ? migrate(dir) : load(file);
        for (String section : new String[]{"bans", "whitelist"}) {
            if (config.contains(section) && !config.isConfigurationSection(section)) {
                throw new IOException("Expected a mapping for " + section + " in config.yml");
            }
        }
        boolean changed = ensureId(config, "server-id");
        for (String path : new String[]{"bans.server-id", "whitelist.server-id"}) {
            if (config.contains(path)) changed |= ensureId(config, path);
        }
        if (migrate || changed) {
            var temp = Files.createTempFile(dir.toPath(), "settings-", ".tmp");
            try {
                config.save(temp.toFile());
                if (migrate) Files.move(temp, file.toPath());
                else Files.move(temp, file.toPath(), StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temp);
            }
        }
        return config;
    }

    private static boolean ensureId(YamlConfiguration config, String path) {
        try {
            String value = config.getString(path, "");
            String normalized = UUID.fromString(value.trim()).toString();
            if (!normalized.equals(value)) {
                config.set(path, normalized);
                return true;
            }
            return false;
        } catch (IllegalArgumentException invalid) {
            config.set(path, UUID.randomUUID().toString());
            return true;
        }
    }

    private static YamlConfiguration load(File file) throws IOException {
        var yaml = new YamlConfiguration();
        try {
            yaml.load(file);
            return yaml;
        } catch (InvalidConfigurationException error) {
            String lines = LINE.matcher(String.valueOf(error.getMessage())).results()
                    .map(match -> match.group(1)).distinct().collect(Collectors.joining(" and "));
            throw new IOException(file + " is not valid YAML"
                    + (lines.isEmpty() ? "" : ", see line " + lines));
        }
    }

    private static Map<String, Object> leaves(ConfigurationSection section) {
        Map<String, Object> values = new LinkedHashMap<>(section.getValues(true));
        values.values().removeIf(ConfigurationSection.class::isInstance);
        return values;
    }

    static YamlConfiguration forJob(YamlConfiguration root, String job) {
        var result = new YamlConfiguration();
        leaves(root).forEach((key, value) -> {
            if (!key.startsWith("bans.") && !key.startsWith("whitelist.")) result.set(key, value);
        });
        var overrides = root.getConfigurationSection(job);
        if (overrides != null) leaves(overrides).forEach(result::set);
        return result;
    }

    private static Map<String, Object> legacy(File file) throws IOException {
        return Files.notExists(file.toPath()) ? new LinkedHashMap<>() : leaves(load(file));
    }

    private static YamlConfiguration migrate(File dir) throws IOException {
        var bans = legacy(new File(dir, "BanSync/config.yml"));
        var whitelist = legacy(new File(dir, "WhitelistSync/config.yml"));
        var merged = new YamlConfiguration();
        bans.forEach((key, value) -> {
            if (value.equals(whitelist.get(key))) {
                merged.set(key, value);
                whitelist.remove(key);
            } else {
                merged.set("bans." + key, value);
            }
        });
        whitelist.forEach((key, value) -> merged.set("whitelist." + key, value));
        return merged;
    }
}
