package dev.larrox.challengeTimer.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import dev.larrox.challengeTimer.ChallengeTimer;
import dev.larrox.challengeTimer.utils.Timer;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;

public class TimerBrigadierCommand {

    public static LiteralCommandNode<CommandSourceStack> createCommand() {
        return Commands.literal("timer")
                .requires(source -> source.getSender().hasPermission("challengetimer.admin"))
                .executes(context -> {
                    sendUsage(context.getSource());
                    return Command.SINGLE_SUCCESS;
                })
                .then(Commands.literal("resume")
                        .executes(context -> {
                            var sender = context.getSource().getSender();
                            var timer = ChallengeTimer.getInstance().getTimer();

                            if (timer == null) {
                                sender.sendMessage(getPrefix() + " " + getMessage("timer-not-initialized"));
                                return Command.SINGLE_SUCCESS;
                            }

                            if (timer.isRunning()) {
                                sender.sendMessage(getPrefix() + " " + getMessage("already-running"));
                                return Command.SINGLE_SUCCESS;
                            }

                            timer.setRunning(true);
                            String messageResume = (timer.getTime() != 0)
                                    ? getPrefix() + " " + getMessage("resumed").replace("%player%", sender.getName())
                                    : getPrefix() + " " + getMessage("started").replace("%player%", sender.getName());
                            Bukkit.broadcastMessage(messageResume);
                            return Command.SINGLE_SUCCESS;
                        })
                )
                .then(Commands.literal("pause")
                        .executes(context -> {
                            var sender = context.getSource().getSender();
                            var timer = ChallengeTimer.getInstance().getTimer();

                            if (timer == null) {
                                sender.sendMessage(getPrefix() + " " + getMessage("timer-not-initialized"));
                                return Command.SINGLE_SUCCESS;
                            }

                            if (!timer.isRunning()) {
                                sender.sendMessage(getPrefix() + " " + getMessage("not-running"));
                                return Command.SINGLE_SUCCESS;
                            }

                            timer.setRunning(false);
                            timer.save();
                            Bukkit.broadcastMessage(getPrefix() + " " + getMessage("paused").replace("%player%", sender.getName()));
                            return Command.SINGLE_SUCCESS;
                        })
                )
                .then(Commands.literal("settime")
                        .then(Commands.argument("time", IntegerArgumentType.integer(0))
                                .executes(context -> {
                                    var sender = context.getSource().getSender();
                                    var timer = ChallengeTimer.getInstance().getTimer();

                                    if (timer == null) {
                                        sender.sendMessage(getPrefix() + " " + getMessage("timer-not-initialized"));
                                        return Command.SINGLE_SUCCESS;
                                    }

                                    int time = IntegerArgumentType.getInteger(context, "time");
                                    timer.setTime(time);
                                    timer.save();
                                    String msgKey = (time != 1) ? "time-set" : "time-set-singular";
                                    String msgTime = getPrefix() + " " + getMessage(msgKey)
                                            .replace("%time%", String.valueOf(time))
                                            .replace("%player%", sender.getName());
                                    Bukkit.broadcastMessage(msgTime);
                                    return Command.SINGLE_SUCCESS;
                                })
                        )
                        .executes(context -> {
                            context.getSource().getSender().sendMessage(getPrefix() + " " + getMessage("usage-settime"));
                            return Command.SINGLE_SUCCESS;
                        })
                )
                .then(Commands.literal("reset")
                        .executes(context -> {
                            var sender = context.getSource().getSender();
                            var timer = ChallengeTimer.getInstance().getTimer();

                            if (timer == null) {
                                sender.sendMessage(getPrefix() + " " + getMessage("timer-not-initialized"));
                                return Command.SINGLE_SUCCESS;
                            }

                            timer.setRunning(false);
                            timer.setTime(0);
                            timer.save();
                            Bukkit.broadcastMessage(getPrefix() + " " + getMessage("reset").replace("%player%", sender.getName()));
                            return Command.SINGLE_SUCCESS;
                        })
                )
                .then(Commands.literal("hide")
                        .executes(context -> {
                            var sender = context.getSource().getSender();
                            var timer = ChallengeTimer.getInstance().getTimer();

                            if (timer == null) {
                                sender.sendMessage(getPrefix() + " " + getMessage("timer-not-initialized"));
                                return Command.SINGLE_SUCCESS;
                            }

                            if (timer.isRunning()) {
                                sender.sendMessage(getPrefix() + " " + getMessage("cannot-hide-running"));
                                return Command.SINGLE_SUCCESS;
                            }

                            if (timer.isTimerHidden()) {
                                sender.sendMessage(getPrefix() + " " + getMessage("already-hidden"));
                            } else {
                                timer.removeActionbar();
                                timer.setTimerHidden(true);
                                Bukkit.broadcastMessage(getPrefix() + " " + getMessage("hidden").replace("%player%", sender.getName()));
                            }
                            return Command.SINGLE_SUCCESS;
                        })
                )
                .then(Commands.literal("show")
                        .executes(context -> {
                            var sender = context.getSource().getSender();
                            var timer = ChallengeTimer.getInstance().getTimer();

                            if (timer == null) {
                                sender.sendMessage(getPrefix() + " " + getMessage("timer-not-initialized"));
                                return Command.SINGLE_SUCCESS;
                            }

                            if (!timer.isTimerHidden()) {
                                sender.sendMessage(getPrefix() + " " + getMessage("already-visible"));
                            } else {
                                timer.setTimerHidden(false);
                                timer.sendActionBar();
                                Bukkit.broadcastMessage(getPrefix() + " " + getMessage("shown").replace("%player%", sender.getName()));
                            }
                            return Command.SINGLE_SUCCESS;
                        })
                )
                .then(Commands.literal("reload")
                        .executes(context -> {
                            var sender = context.getSource().getSender();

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
                            return Command.SINGLE_SUCCESS;
                        })
                )
                .then(Commands.literal("help")
                        .executes(context -> {
                            sendUsage(context.getSource());
                            return Command.SINGLE_SUCCESS;
                        })
                )
                .build();
    }

    private static String getMessage(String key) {
        var config = ChallengeTimer.getInstance().getConfiguration().config;
        return ChatColor.translateAlternateColorCodes('&', config.getString("messages." + key, ""));
    }

    private static String getPrefix() {
        return getMessage("prefix");
    }

    private static void sendUsage(CommandSourceStack source) {
        source.getSender().sendMessage(getPrefix() + " " + getMessage("usage-help"));
    }
}

