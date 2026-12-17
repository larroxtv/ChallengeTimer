package dev.larrox.challengeTimer.utils;

import dev.larrox.challengeTimer.ChallengeTimer;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class Config {

    private final File file;
    public final YamlConfiguration config;

    public Config() {
        ChallengeTimer plugin = ChallengeTimer.getInstance();

        File dir;
        if (plugin != null) {
            dir = plugin.getDataFolder();
        } else {
            dir = new File("./plugins/ChallengeTimer/");
        }

        if (!dir.exists()) {
            boolean ok = dir.mkdirs();
            if (!ok && plugin != null) {
                plugin.getLogger().warning("Could not create data folder: " + dir.getAbsolutePath());
            }
        }

        this.file = new File(dir, "config.yml");

        this.config = YamlConfiguration.loadConfiguration(file);
    }

    public void reload() {
        try {
            config.load(file);
        } catch (Exception e) {
            ChallengeTimer plugin = ChallengeTimer.getInstance();
            if (plugin != null) {
                plugin.getLogger().severe("Failed to reload config file: " + e.getMessage());
            } else {
                e.printStackTrace();
            }
        }
    }
}
