package dev.larrox.challengeTimer.utils;

import dev.larrox.challengeTimer.ChallengeTimer;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.concurrent.TimeUnit;

public class Timer {

    private boolean isRunning = false;
    private int time = 0;
    private boolean isTimerHidden = false;
    public ChallengeTimer plugin;
    private final MiniMessage miniMessages = MiniMessage.miniMessage();
    private volatile double offset = 0.0;
    private final Object offsetLock = new Object();
    private double offsetStep = 0.01;
    private long updateInterval = 50;
    private String gradientColor1 = "#707CF7";
    private String gradientColor2 = "#F658CF";
    private String formatRunning = "%time%";
    private String formatPaused = "Timer paused (%time%)";
    private String timeFormatDays = "%d";
    private String timeFormatHours = "%02d";
    private String timeFormatMinutes = "%02d";
    private String timeFormatSeconds = "%02d";
    private String timeSeparator = ":";
    private boolean showLabels = true;
    private String dayLabel = "d";
    private String hourLabel = "h";
    private String minuteLabel = "m";
    private String secondLabel = "s";

    private ScheduledTask asyncTask;
    private BukkitTask displayTask;
    private BukkitTask timerTask;

    public Timer(ChallengeTimer plugin) {
        this.plugin = plugin;
        if (plugin != null && plugin.getConfiguration() != null) {
            var config = plugin.getConfiguration().config;

            if (plugin.getTimerData() != null) {
                this.time = plugin.getTimerData().getTime();
            }

            try {
                offsetStep = config.getDouble("timer.offsetStep", 0.01);
                if (offsetStep <= 0 || offsetStep > 1.0) offsetStep = 0.01;

                updateInterval = config.getLong("timer.updateInterval", 50);
                if (updateInterval <= 0) updateInterval = 50;

                gradientColor1 = config.getString("timer.gradient.color1", "#707CF7");
                gradientColor2 = config.getString("timer.gradient.color2", "#F658CF");

                formatRunning = config.getString("timer.format.running", "%time%");
                formatPaused = config.getString("timer.format.paused", "Timer paused (%time%)");

                timeFormatDays = config.getString("timer.timeFormat.days", "%d");
                timeFormatHours = config.getString("timer.timeFormat.hours", "%02d");
                timeFormatMinutes = config.getString("timer.timeFormat.minutes", "%02d");
                timeFormatSeconds = config.getString("timer.timeFormat.seconds", "%02d");
                timeSeparator = config.getString("timer.timeFormat.separator", ":");
                showLabels = config.getBoolean("timer.timeFormat.showLabels", true);
                dayLabel = config.getString("timer.timeFormat.dayLabel", "d");
                hourLabel = config.getString("timer.timeFormat.hourLabel", "h");
                minuteLabel = config.getString("timer.timeFormat.minuteLabel", "m");
                secondLabel = config.getString("timer.timeFormat.secondLabel", "s");
            } catch (Exception ignored) {
            }
        }
        runTimerTask();
    }

    public boolean isRunning() {
        return isRunning;
    }

    public void setRunning(boolean running) {
        isRunning = running;
    }

    public int getTime() {
        return time;
    }

    public void setTime(int time) {
        this.time = time;
    }

    public boolean isTimerHidden() {
        return isTimerHidden;
    }

    public void setTimerHidden(boolean timerHidden) {
        isTimerHidden = timerHidden;
    }

    public void sendActionBar() {
        int totalSeconds = time;
        int days = totalSeconds / 86400;
        int hours = (totalSeconds % 86400) / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;

        StringBuilder timeStringBuilder = new StringBuilder();

        if (showLabels) {
            if (days > 0) {
                timeStringBuilder.append(String.format(timeFormatDays + dayLabel, days));
            }
            if (hours > 0 || days > 0) {
                if (!timeStringBuilder.isEmpty()) timeStringBuilder.append(" ");
                timeStringBuilder.append(String.format(timeFormatHours + hourLabel, hours));
            }
            if (!timeStringBuilder.isEmpty()) timeStringBuilder.append(" ");
            timeStringBuilder.append(String.format(timeFormatMinutes + minuteLabel, minutes));
            timeStringBuilder.append(" ");
            timeStringBuilder.append(String.format(timeFormatSeconds + secondLabel, seconds));
        } else {
            if (days > 0) {
                timeStringBuilder.append(String.format(timeFormatDays, days));
                timeStringBuilder.append(timeSeparator);
            }
            if (hours > 0 || days > 0) {
                timeStringBuilder.append(String.format(timeFormatHours, hours));
                timeStringBuilder.append(timeSeparator);
            }
            timeStringBuilder.append(String.format(timeFormatMinutes, minutes));
            timeStringBuilder.append(timeSeparator);
            timeStringBuilder.append(String.format(timeFormatSeconds, seconds));
        }

        String timeString = timeStringBuilder.toString();
        String suffix = (!isRunning) ? formatPaused.replace("%time%", timeString) : formatRunning.replace("%time%", timeString);

        double currentOffset;
        synchronized (offsetLock) {
            currentOffset = offset;
        }

        var component = miniMessages.deserialize("<gradient:" + gradientColor1 + ":" + gradientColor2 + ":" + currentOffset + "><b>" + suffix + "</b></gradient>");

        for (var player : Bukkit.getOnlinePlayers()) {
            player.sendActionBar(component);
        }
    }

    public void removeActionbar() {
        var empty = miniMessages.deserialize("");
        for (var player : Bukkit.getOnlinePlayers()) {
            player.sendActionBar(empty);
        }
        isTimerHidden = true;
    }

    private void runTimerTask() {
        ChallengeTimer schedulerPlugin = (this.plugin != null) ? this.plugin : ChallengeTimer.getInstance();
        if (schedulerPlugin == null) {
            return;
        }

        asyncTask = schedulerPlugin.getServer().getAsyncScheduler().runAtFixedRate(schedulerPlugin, task -> {
            synchronized (offsetLock) {
                offset += offsetStep;
                if (offset > 1.0) offset -= 2;
            }
        }, updateInterval, updateInterval, TimeUnit.MILLISECONDS);

        displayTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (!isTimerHidden) {
                    sendActionBar();
                }
            }
        }.runTaskTimer(schedulerPlugin, 0L, 1L);

        timerTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (isRunning) {
                    time += 1;
                    if (time % 60 == 0) {
                        save();
                    }
                }
            }
        }.runTaskTimer(schedulerPlugin, 0L, 20L);
    }

    public void save() {
        ChallengeTimer plugin = ChallengeTimer.getInstance();
        if (plugin != null && plugin.getTimerData() != null) {
            plugin.getTimerData().setTime(time);
            plugin.getTimerData().save();
        }
    }

    public void stop() {
        if (asyncTask != null) {
            asyncTask.cancel();
        }
        if (displayTask != null) {
            displayTask.cancel();
        }
        if (timerTask != null) {
            timerTask.cancel();
        }
    }
}
