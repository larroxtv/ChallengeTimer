package dev.larrox.challengeTimer;

import dev.larrox.challengeTimer.commands.TimerBrigadierCommand;
import dev.larrox.challengeTimer.utils.Config;
import dev.larrox.challengeTimer.utils.Timer;
import dev.larrox.challengeTimer.utils.TimerData;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public class ChallengeTimer extends JavaPlugin {

    private Timer timer;
    private Config configuration;
    private TimerData timerData;
    private static ChallengeTimer instance;

    public Timer getTimer() {
        return timer;
    }

    public void setTimer(Timer timer) {
        this.timer = timer;
    }

    public Config getConfiguration() {
        return configuration;
    }

    public TimerData getTimerData() {
        return timerData;
    }

    public static ChallengeTimer getInstance() {
        return instance;
    }

    @Override
    public void onLoad() {
        instance = this;
        saveDefaultConfig();
        configuration = new Config();
        timerData = new TimerData();
    }

    @Override
    public void onEnable() {
        configuration.reload();

        String prefix = ChatColor.translateAlternateColorCodes('&',
            configuration.config.getString("messages.prefix", "&8[&6Timer&8]"));
        Bukkit.getConsoleSender().sendMessage(prefix + " &7Activated!");

        LifecycleEventManager<Plugin> manager = this.getLifecycleManager();
        manager.registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            final Commands commands = event.registrar();
            commands.register(TimerBrigadierCommand.createCommand(), "Timer command");
        });

        timer = new Timer(this);
    }

    @Override
    public void onDisable() {
        if (timer != null) timer.save();

        String prefix = ChatColor.translateAlternateColorCodes('&',
            configuration.config.getString("messages.prefix", "&8[&6Timer&8]"));
        Bukkit.getConsoleSender().sendMessage(prefix + " &7Deactivated!");
    }
}
