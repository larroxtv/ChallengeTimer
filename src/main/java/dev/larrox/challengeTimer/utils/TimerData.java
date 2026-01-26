package dev.larrox.challengeTimer.utils;

import dev.larrox.challengeTimer.ChallengeTimer;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

public class TimerData {

    private final File file;
    private final YamlConfiguration data;

    public TimerData() {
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

        this.file = new File(dir, "timer-data.yml");

        if (!file.exists()) {
            try {
                boolean created = file.createNewFile();
                if (!created && plugin != null) {
                    plugin.getLogger().warning("Could not create timer-data file: " + file.getAbsolutePath());
                }
            } catch (IOException e) {
                if (plugin != null) {
                    plugin.getLogger().severe("Failed to create timer-data file: " + e.getMessage());
                } else {
                    e.printStackTrace();
                }
            }
        }

        this.data = YamlConfiguration.loadConfiguration(file);
    }

    public int getTime() {
        return data.getInt("time", 0);
    }

    public void setTime(int time) {
        data.set("time", time);
    }

    public void save() {
        try {
            data.save(file);
        } catch (IOException e) {
            ChallengeTimer plugin = ChallengeTimer.getInstance();
            if (plugin != null) {
                plugin.getLogger().severe("Failed to save timer-data file: " + e.getMessage());
            } else {
                e.printStackTrace();
            }
        }
    }

    public void reload() {
        try {
            data.load(file);
        } catch (Exception e) {
            ChallengeTimer plugin = ChallengeTimer.getInstance();
            if (plugin != null) {
                plugin.getLogger().severe("Failed to reload timer-data file: " + e.getMessage());
            } else {
                e.printStackTrace();
            }
        }
    }
}

