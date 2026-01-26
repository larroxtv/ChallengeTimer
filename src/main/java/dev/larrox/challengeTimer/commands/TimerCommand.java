package dev.larrox.challengeTimer.commands;

import dev.larrox.challengeTimer.ChallengeTimer;
import dev.larrox.challengeTimer.utils.Timer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class TimerCommand implements CommandExecutor, TabCompleter {

    private String getMessage(String key) {
        var config = ChallengeTimer.getInstance().getConfiguration().config;
        return ChatColor.translateAlternateColorCodes('&', config.getString("messages." + key, ""));
    }

    private String getPrefix() {
        return getMessage("prefix");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        var timer = ChallengeTimer.getInstance().getTimer();

        if (timer == null) {
            sender.sendMessage(getPrefix() + " " + getMessage("timer-not-initialized"));
            return true;
        }

        if (args.length == 0) {
            sendUsage(sender);
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "resume":
                if (timer.isRunning()) {
                    sender.sendMessage(getPrefix() + " " + getMessage("already-running"));
                    return true;
                }
                timer.setRunning(true);
                String messageResume = (timer.getTime() != 0)
                        ? getPrefix() + " " + getMessage("resumed").replace("%player%", sender.getName())
                        : getPrefix() + " " + getMessage("started").replace("%player%", sender.getName());
                Bukkit.broadcastMessage(messageResume);
                break;

            case "pause":
                if (!timer.isRunning()) {
                    sender.sendMessage(getPrefix() + " " + getMessage("not-running"));
                    return true;
                }
                timer.setRunning(false);
                timer.save();
                Bukkit.broadcastMessage(getPrefix() + " " + getMessage("paused").replace("%player%", sender.getName()));
                break;

            case "settime":
                if (args.length != 2) {
                    sender.sendMessage(getPrefix() + " " + getMessage("usage-settime"));
                    return true;
                }
                try {
                    int time = Integer.parseInt(args[1]);
                    timer.setRunning(false);
                    timer.setTime(time);
                    String msgKey = (time != 1) ? "time-set" : "time-set-singular";
                    String msgTime = getPrefix() + " " + getMessage(msgKey)
                            .replace("%time%", String.valueOf(time))
                            .replace("%player%", sender.getName());
                    Bukkit.broadcastMessage(msgTime);
                    timer.setRunning(true);
                } catch (NumberFormatException e) {
                    sender.sendMessage(getPrefix() + " " + getMessage("invalid-number"));
                }
                break;

            case "reset":
                timer.setRunning(false);
                timer.setTime(0);
                Bukkit.broadcastMessage(getPrefix() + " " + getMessage("reset").replace("%player%", sender.getName()));
                break;

            case "hide":
                if (timer.isRunning()) {
                    sender.sendMessage(getPrefix() + " " + getMessage("cannot-hide-running"));
                    return true;
                }
                if (timer.isTimerHidden()) {
                    sender.sendMessage(getPrefix() + " " + getMessage("already-hidden"));
                } else {
                    timer.removeActionbar();
                    timer.setTimerHidden(true);
                    Bukkit.broadcastMessage(getPrefix() + " " + getMessage("hidden").replace("%player%", sender.getName()));
                }
                break;

            case "show":
                if (!timer.isTimerHidden()) {
                    sender.sendMessage(getPrefix() + " " + getMessage("already-visible"));
                } else {
                    timer.setTimerHidden(false);
                    timer.sendActionBar();
                    Bukkit.broadcastMessage(getPrefix() + " " + getMessage("shown").replace("%player%", sender.getName()));
                }
                break;

            case "reload":
                ChallengeTimer.getInstance().reloadConfig();
                ChallengeTimer.getInstance().getConfiguration().reload();

                var oldTimer = ChallengeTimer.getInstance().getTimer();
                if (oldTimer != null) {
                    int savedTime = oldTimer.getTime();
                    boolean wasRunning = oldTimer.isRunning();
                    boolean wasHidden = oldTimer.isTimerHidden();

                    oldTimer.stop();

                    var newTimer = new Timer(ChallengeTimer.getInstance());
                    newTimer.setTime(savedTime);
                    newTimer.setRunning(wasRunning);
                    newTimer.setTimerHidden(wasHidden);

                    ChallengeTimer.getInstance().setTimer(newTimer);
                }

                sender.sendMessage(getPrefix() + " " + getMessage("reloaded").replace("%player%", sender.getName()));
                break;

            case "help":
            default:
                sendUsage(sender);
                break;
        }

        return true;
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage(getPrefix() + " " + getMessage("usage-help"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            completions.addAll(Arrays.asList("resume", "pause", "settime", "reset", "hide", "show", "reload", "help"));
        } else if (args.length == 2 && args[0].equalsIgnoreCase("settime")) {
            completions.addAll(Arrays.asList("120", "60", "§cTime in seconds"));
        }
        String lastArg = args[args.length - 1];
        completions.removeIf(s -> !s.toLowerCase().startsWith(lastArg.toLowerCase()));
        return completions;
    }
}
